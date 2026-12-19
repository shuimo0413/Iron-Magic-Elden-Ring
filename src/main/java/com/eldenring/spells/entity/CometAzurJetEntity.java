package com.eldenring.spells.entity;

import com.eldenring.spells.spell.originGlintstone.CometAzurSpell;

import com.eldenring.spells.registry.ModEntities;
import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.spell.data.CometAzurCastData;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * 一股喷流：实体坐标固定为发射原点，用同步的发射时间和速度重建前锋，避免每刻传送抖动。
 * <p>
 * Forge 1.20.1 的 {@link Projectile} 仍要求 NBT 读写钩子；本实体走 {@code noSave()}，
 * 钩子留空即可。同步数据用无参 {@link #defineSynchedData()}，不用 1.21 Builder 形参。
 */
public class CometAzurJetEntity extends Projectile implements AntiMagicSusceptible {

    private static final EntityDataAccessor<Float> DATA_BEAM_LENGTH_BLOCKS =
            SynchedEntityData.defineId(CometAzurJetEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_YAW_DEGREES =
            SynchedEntityData.defineId(CometAzurJetEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_PITCH_DEGREES =
            SynchedEntityData.defineId(CometAzurJetEntity.class, EntityDataSerializers.FLOAT);

    /** 尾迹长度相对于发射间距的倍数，越大越连贯，过大会叠亮相邻波头。 */
    private static final float TRAIL_SPACING_MULTIPLIER = 1.5f;

    private float damagePerHit;
    private int spellLevel = 1;
    private static final EntityDataAccessor<Long> DATA_LAUNCH_TICK =
            SynchedEntityData.defineId(CometAzurJetEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> DATA_SPEED =
            SynchedEntityData.defineId(CometAzurJetEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_INTERVAL =
            SynchedEntityData.defineId(CometAzurJetEntity.class, EntityDataSerializers.INT);

    /** 同一股跨 tick 扫过宽目标时也只结算一次；不同股各自记录。 */
    private final Set<Integer> hitTargetIds = new HashSet<>();
    private float travelledBlocks;

    public CometAzurJetEntity(EntityType<? extends CometAzurJetEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvisible(true);
    }

    public CometAzurJetEntity(
            Level level,
            LivingEntity caster,
            CometAzurCastData castData,
            float damagePerHit,
            int spellLevel
    ) {
        this(ModEntities.COMET_AZUR_JET.get(), level);
        setOwner(caster);
        this.damagePerHit = damagePerHit;
        this.spellLevel = Math.max(1, spellLevel);
        Vec3 mouth = castData.jetMouthWorld();
        setPos(mouth.x, mouth.y, mouth.z);
        setYRot(castData.yawDegrees());
        setXRot(castData.pitchDegrees());
        entityData.set(DATA_YAW_DEGREES, getYRot());
        entityData.set(DATA_PITCH_DEGREES, getXRot());
        entityData.set(DATA_LAUNCH_TICK, level.getGameTime());
        entityData.set(DATA_SPEED, CometAzurSpell.JET_SPEED_BLOCKS_PER_TICK);
        entityData.set(DATA_INTERVAL, CometAzurSpell.JET_BEAM_DAMAGE_INTERVAL_TICKS);
        // 喷口在眼前，先检查眼睛到喷口，避免贴墙把起点送到墙后。
        boolean blocked = clip(caster.getEyePosition(), mouth).getType() != HitResult.Type.MISS;
        entityData.set(DATA_BEAM_LENGTH_BLOCKS, blocked ? 0.0f : (float) CometAzurSpell.JET_BEAM_MAX_RANGE_BLOCKS);
        if (!blocked) {
            shortenAtWall(mouth, mouth.add(castData.lookDirection().scale(beamLengthBlocks())));
        }
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_LAUNCH_TICK, 0L);
        this.entityData.define(DATA_SPEED, 0.0f);
        this.entityData.define(DATA_INTERVAL, 0);
        this.entityData.define(DATA_BEAM_LENGTH_BLOCKS, 0.0f);
        this.entityData.define(DATA_YAW_DEGREES, 0.0f);
        this.entityData.define(DATA_PITCH_DEGREES, 0.0f);
    }

    /** 未截断的前锋行程（方块）；后续用它让尾迹在撞墙后继续收短。 */
    public float travelBlocks(float partialTicks) {
        long ageTicks = level().getGameTime() - entityData.get(DATA_LAUNCH_TICK);
        return Math.max(0.0f, ageTicks + partialTicks) * entityData.get(DATA_SPEED);
    }

    /** 相邻两股间距（方块），供客户端按实际发射节奏衔接尾迹。 */
    public float spacingBlocks() {
        return entityData.get(DATA_SPEED) * entityData.get(DATA_INTERVAL);
    }

    /** 服务端保留残影的距离和客户端绘制的尾长必须一致（方块）。 */
    public float trailLengthBlocks() {
        return spacingBlocks() * TRAIL_SPACING_MULTIPLIER;
    }

    /** 射程或首个障碍到发射点的距离，取小者。 */
    public float beamLengthBlocks() {
        return this.entityData.get(DATA_BEAM_LENGTH_BLOCKS);
    }

    public float syncedYawDegrees() {
        return this.entityData.get(DATA_YAW_DEGREES);
    }

    public float syncedPitchDegrees() {
        return this.entityData.get(DATA_PITCH_DEGREES);
    }

    private BlockHitResult clip(Vec3 start, Vec3 end) {
        return level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
    }

    /** 飞行途中新增方块也能截停前锋，移除之后不复活旧弹。 */
    private void shortenAtWall(Vec3 start, Vec3 end) {
        BlockHitResult hit = clip(start, end);
        if (hit.getType() != HitResult.Type.MISS) {
            entityData.set(DATA_BEAM_LENGTH_BLOCKS, (float) position().distanceTo(hit.getLocation()));
        }
    }

    @Override
    public void tick() {
        baseTick();
        if (level().isClientSide) {
            return;
        }
        if (!(getOwner() instanceof LivingEntity caster) || !caster.isAlive() || beamLengthBlocks() <= 0.0f
                || entityData.get(DATA_SPEED) <= 0.0f) {
            discard();
            return;
        }
        float travel = travelBlocks(0.0f);
        float next = Math.min(travel, beamLengthBlocks());
        if (next > travelledBlocks) {
            Vec3 direction = Vec3.directionFromRotation(syncedPitchDegrees(), syncedYawDegrees()).normalize();
            Vec3 start = position().add(direction.scale(travelledBlocks));
            shortenAtWall(start, position().add(direction.scale(next)));
            next = Math.min(next, beamLengthBlocks());
            if (next > travelledBlocks) {
                dealBeamDamage(caster, start, position().add(direction.scale(next)), direction);
                travelledBlocks = next;
            }
        }
        // 额外保留半个间距让前后两股的淡出区重合；残影不参与伤害。
        if (travel >= beamLengthBlocks() + trailLengthBlocks()) {
            discard();
        }
    }

    /** 只扫过本刻前锋实际移动的区间，不对已通过的整条尾迹反复结算。 */
    private void dealBeamDamage(LivingEntity caster, Vec3 mouth, Vec3 tip, Vec3 direction) {
        double inflate = CometAzurSpell.JET_BEAM_DAMAGE_RADIUS_BLOCKS;
        double segmentLength = tip.distanceTo(mouth);
        AABB searchBox = new AABB(mouth, tip).inflate(inflate);
        var damageSource = ModSpells.COMET_AZUR.get().getDamageSource(this, caster);
        float radiusBlocks = CometAzurSpell.JET_BEAM_DAMAGE_RADIUS_BLOCKS;
        double radiusSquared = radiusBlocks * radiusBlocks;

        for (LivingEntity target : level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                candidate -> candidate.isAlive()
                        && candidate != caster
                        && candidate.isPickable()
                        && !candidate.isSpectator()
        )) {
            Vec3 center = target.getBoundingBox().getCenter();
            double along = center.subtract(mouth).dot(direction);
            if (along < 0.0 || along > segmentLength
                    || center.distanceToSqr(mouth.add(direction.scale(along))) > radiusSquared
                    || !hitTargetIds.add(target.getId())) {
                continue;
            }
            DamageSources.applyDamage(target, this.damagePerHit, damageSource);
        }
    }

    @Override
    public void onAntiMagic(MagicData playerMagicData) {
        discard();
    }

    /** 本实体 {@code noSave()}，不跨存档恢复；钩子仅满足 Projectile 抽象要求。 */
    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    /** 本实体 {@code noSave()}，不跨存档恢复；钩子仅满足 Projectile 抽象要求。 */
    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double range = beamLengthBlocks() + 16.0;
        return distance < range * range;
    }

    public int spellLevel() {
        return this.spellLevel;
    }
}
