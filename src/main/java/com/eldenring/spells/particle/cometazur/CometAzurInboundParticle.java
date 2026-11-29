package com.eldenring.spells.particle.cometazur;

import com.eldenring.spells.spell.originGlintstone.CometAzurSpell;

import com.eldenring.spells.client.render.AdditiveParticleRenderType;
import com.eldenring.spells.registry.ModSpells;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.redspace.ironsspellbooks.api.entity.IMagicEntity;
import io.redspace.ironsspellbooks.capabilities.magic.SyncedSpellData;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * 蓄力汇聚粒子：沿对数螺线 {@code r = 外半径 × e^(wA)} 走向中心。
 * <p>
 * {@code A} 从出生角走到 {@code 12π}，寿命固定 2 秒，和漩涡一起收完。
 * {@code xd/yd/zd} 分别是 w、出生角 A、臂相位；平面坐标由漩涡通过 {@link #bindSpiralFrame} 注入。
 */
public class CometAzurInboundParticle extends TextureSheetParticle {

    /**
     * 同一主漩涡与其入流共享的施法者坐标系。仅持有明确身份，不搜索附近玩家。
     * 失效标记一旦置位就不恢复，避免取消后快速重施使旧粒子重新附着。
     */
    public static final class SpiralFrame {
        /** 首包施法同步宽限（tick）；5 tick = 0.25 秒，仅未见过施法状态时允许等待。 */
        private static final int INITIAL_CAST_SYNC_GRACE_TICKS = 5;

        private final ClientLevel level;
        private final int casterEntityId;
        private final UUID casterUuid;
        private final long creationGameTimeTicks;
        private boolean castingObserved;
        private boolean invalid;

        /** 为本次起手保存身份和首次同步等待起点，不保留可被替换的玩家引用。 */
        public SpiralFrame(ClientLevel level, CometAzurVortexOptions options) {
            this.level = level;
            this.casterEntityId = options.casterEntityId();
            this.casterUuid = options.casterUuid();
            this.creationGameTimeTicks = level.getGameTime();
        }

        /**
         * 检查当前世界、实体身份与存活；可读取施法同步的玩家 / IMagicEntity 额外检查取消。
         * 起手粒子可能先于铁魔法施法同步到达，因此只给首次确认保留短暂宽限。
         * 未接入该同步接口的非玩家施法者保守使用原粒子寿命，不把缺少状态误判为取消。
         */
        public boolean isActive() {
            if (this.invalid) {
                return false;
            }
            Entity trackedEntity = this.level.getEntity(this.casterEntityId);
            if (Minecraft.getInstance().level != this.level
                    || !(trackedEntity instanceof LivingEntity caster)
                    || !this.casterUuid.equals(caster.getUUID())
                    || !caster.isAlive() || caster.isRemoved()) {
                this.invalid = true;
                return false;
            }
            // 女仆等第三方施法者可能仅同步自有动画状态，并不实现 IMagicEntity。
            // ClientMagicData 对这些实体返回空施法状态，不代表已经取消；保留原起手寿命，
            // 但上面的死亡、实体消失、世界与 UUID 校验始终生效，且不引入可选模组硬依赖。
            if (!(caster instanceof Player) && !(caster instanceof IMagicEntity)) {
                return true;
            }
            boolean castingCometAzur;
            if (caster == Minecraft.getInstance().player) {
                castingCometAzur = ClientMagicData.isCasting()
                        && ModSpells.COMET_AZUR.get().getSpellId().equals(ClientMagicData.getCastingSpellId());
            } else {
                SyncedSpellData syncedSpellData = ClientMagicData.getSyncedSpellData(caster);
                castingCometAzur = syncedSpellData != null && syncedSpellData.isCasting()
                        && ModSpells.COMET_AZUR.get().getSpellId().equals(syncedSpellData.getCastingSpellId());
            }
            if (castingCometAzur) {
                this.castingObserved = true;
                return true;
            }
            if (this.castingObserved
                    || this.level.getGameTime() - this.creationGameTimeTicks >= INITIAL_CAST_SYNC_GRACE_TICKS) {
                this.invalid = true;
                return false;
            }
            return true;
        }

        /** 以帧内插值重建眼前圆心与正交轴；绕竖直方向转头也不会发生叉积退化翻面。 */
        public FramePose sample(float partialTick) {
            LivingEntity caster = (LivingEntity) this.level.getEntity(this.casterEntityId);
            float yawDegrees = Mth.rotLerp(partialTick, caster.yRotO, caster.getYRot());
            float pitchDegrees = Mth.lerp(partialTick, caster.xRotO, caster.getXRot());
            Vec3 lookDirection = Vec3.directionFromRotation(pitchDegrees, yawDegrees);
            double yawRadians = Math.toRadians(yawDegrees);
            Vec3 rightAxis = new Vec3(-Math.cos(yawRadians), 0.0, -Math.sin(yawRadians));
            Vec3 upAxis = rightAxis.cross(lookDirection).normalize();
            Vec3 center = caster.getEyePosition(partialTick)
                    .add(lookDirection.scale(CometAzurFx.STARTUP_VORTEX_FORWARD_OFFSET_BLOCKS))
                    .subtract(0.0, CometAzurFx.STARTUP_VORTEX_DOWN_OFFSET_BLOCKS, 0.0);
            return new FramePose(center, rightAxis, upAxis);
        }
    }

    /** 当前插值帧的世界坐标系；中心及半径均以方块为单位。 */
    public record FramePose(Vec3 center, Vec3 rightAxis, Vec3 upAxis) {
    }

    /**
     * 客户端 {@code addParticle} → Provider 同步调用链上的平面。
     * SimpleParticleType 带不下 9 个 double，故用 ThreadLocal；仅漩涡铺螺线时写入。
     */
    private static final ThreadLocal<SpiralFrame> CLIENT_SPIRAL_FRAME = new ThreadLocal<>();

    /** 只在客户端同步 Provider 调用期间传递共享坐标系，finally 中必须清除。 */
    public static void bindSpiralFrame(SpiralFrame spiralFrame) {
        CLIENT_SPIRAL_FRAME.set(spiralFrame);
    }

    /** 释放临时构造上下文，避免下一位施法者继承本次绑定。 */
    public static void clearSpiralFrame() {
        CLIENT_SPIRAL_FRAME.remove();
    }

    /**
     * 周围粒子贴图种类。寿命相同，只是四边形大小和闪星选帧不一样。
     */
    public enum Kind {
        /** mote_1 / mote_2 十字闪星。 */
        MOTE(CometAzurFx.STARTUP_MOTE_QUAD_SIZE_BLOCKS, true),
        /** impact 八芒星。 */
        IMPACT(CometAzurFx.STARTUP_IMPACT_QUAD_SIZE_BLOCKS, false),
        /** head 星团。 */
        HEAD(CometAzurFx.STARTUP_HEAD_QUAD_SIZE_BLOCKS, false),
        /** dust 碎星尘。 */
        DUST(CometAzurFx.STARTUP_DUST_QUAD_SIZE_BLOCKS, false);

        final float quadSizeBlocks;
        /** true：只取 mote 序列里的 mote_1 / mote_2。 */
        final boolean pickMoteSpriteFromLastTwoFrames;

        Kind(float quadSizeBlocks, boolean pickMoteSpriteFromLastTwoFrames) {
            this.quadSizeBlocks = quadSizeBlocks;
            this.pickMoteSpriteFromLastTwoFrames = pickMoteSpriteFromLastTwoFrames;
        }
    }

    private final SpiralFrame spiralFrame;
    private final float spiralW;
    private final float angleBirthRadians;
    private final float armPhaseRadians;
    private final float birthQuadSize;
    private final float birthAlpha;

    protected CometAzurInboundParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double spiralWPayload,
            double angleBirthPayload,
            double armPhasePayload,
            SpriteSet sprites,
            Kind kind
    ) {
        super(level, x, y, z);
        SpiralFrame boundFrame = CLIENT_SPIRAL_FRAME.get();
        this.spiralFrame = boundFrame;
        this.spiralW = (float) spiralWPayload;
        this.angleBirthRadians = (float) angleBirthPayload;
        this.armPhaseRadians = (float) armPhasePayload;
        this.xd = 0.0;
        this.yd = 0.0;
        this.zd = 0.0;
        this.hasPhysics = false;
        this.gravity = 0.0f;
        this.lifetime = CometAzurSpell.STARTUP_DURATION_TICKS;
        this.birthQuadSize = kind.quadSizeBlocks * (0.82f + level.random.nextFloat() * 0.36f);
        this.quadSize = this.birthQuadSize;
        this.birthAlpha = 0.90f;
        this.alpha = this.birthAlpha;
        // 蓄力螺线偏墨绿，和喷流星河统一。
        this.rCol = 0.48f;
        this.gCol = 0.92f;
        this.bCol = 0.84f;
        if (kind.pickMoteSpriteFromLastTwoFrames) {
            int moteFrameIndex = 1 + level.random.nextInt(2);
            setSprite(sprites.get(moteFrameIndex, 2));
        } else {
            setSprite(sprites.get(0, 1));
        }
        // 缺少漩涡上下文时不创建悬空入流，尤其不能退回“最近玩家”推测。
        if (this.spiralFrame == null || !this.spiralFrame.isActive()) {
            remove();
            return;
        }
        moveToAngle(this.angleBirthRadians, this.spiralFrame.sample(1.0f));
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        this.age++;
        if (this.age >= this.lifetime || this.spiralFrame == null || !this.spiralFrame.isActive()) {
            remove();
            return;
        }

        float lifeFraction = (float) this.age / (float) this.lifetime;
        float currentAngleRadians = Mth.lerp(
                lifeFraction,
                this.angleBirthRadians,
                CometAzurFx.STARTUP_SPIRAL_MAX_ANGLE_RADIANS
        );
        moveToAngle(currentAngleRadians, this.spiralFrame.sample(1.0f));

        if (lifeFraction < 0.82f) {
            this.alpha = this.birthAlpha;
            this.quadSize = this.birthQuadSize * (1.0f - 0.35f * lifeFraction);
        } else {
            float fade = (1.0f - lifeFraction) / 0.18f;
            this.alpha = this.birthAlpha * fade;
            this.quadSize = this.birthQuadSize * 0.45f * fade;
        }
    }

    /**
     * {@code r = 外半径 × e^(wA)}，平面角 = {@code A + 臂相位}。
     */
    private void moveToAngle(float angleRadians, FramePose framePose) {
        double radiusBlocks = CometAzurFx.STARTUP_SPIRAL_OUTER_RADIUS_BLOCKS
                * Math.exp(this.spiralW * angleRadians);
        double planeAngleRadians = angleRadians + this.armPhaseRadians;
        double cosineAngle = Math.cos(planeAngleRadians);
        double sineAngle = Math.sin(planeAngleRadians);
        Vec3 worldOffset = framePose.rightAxis().scale(radiusBlocks * cosineAngle)
                .add(framePose.upAxis().scale(radiusBlocks * sineAngle));
        Vec3 worldPosition = framePose.center().add(worldOffset);
        setPos(worldPosition.x, worldPosition.y, worldPosition.z);
    }

    /**
     * 每帧先插值施法者姿态，再变换螺线局部坐标；不能只插值两个 tick 的世界坐标，
     * 否则快速转身时入流会切弦、主盘会落后一拍。渲染后恢复 tick 状态。
     */
    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        if (this.spiralFrame == null || !this.spiralFrame.isActive()) {
            remove();
            return;
        }
        double tickX = this.x;
        double tickY = this.y;
        double tickZ = this.z;
        double previousX = this.xo;
        double previousY = this.yo;
        double previousZ = this.zo;
        float lifeFraction = Mth.clamp((this.age - 1.0f + partialTick) / this.lifetime, 0.0f, 1.0f);
        moveToAngle(Mth.lerp(lifeFraction, this.angleBirthRadians,
                CometAzurFx.STARTUP_SPIRAL_MAX_ANGLE_RADIANS), this.spiralFrame.sample(partialTick));
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        try {
            super.render(buffer, camera, partialTick);
        } finally {
            setPos(tickX, tickY, tickZ);
            this.xo = previousX;
            this.yo = previousY;
            this.zo = previousZ;
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return AdditiveParticleRenderType.ADDITIVE;
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        private final Kind kind;

        public Provider(SpriteSet sprites, Kind kind) {
            this.sprites = sprites;
            this.kind = kind;
        }

        @Override
        public Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double xd,
                double yd,
                double zd
        ) {
            return new CometAzurInboundParticle(level, x, y, z, xd, yd, zd, this.sprites, this.kind);
        }
    }
}
