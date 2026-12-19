package com.eldenring.spells.entity;

import com.eldenring.spells.particle.foundingrain.FoundingRainFx;
import com.eldenring.spells.registry.ModEntities;
import com.eldenring.spells.spell.combat.FoundingRainCombat;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * 创星雨落下的一颗星：从云层直线坠向落点，撞到敌人或方块就在命中点爆开一小圈。
 * <p>
 * 视觉是白紫曲线光带，不画彗星晶核。伤害与爆炸半径由时序实体在出生时写入，
 * 结算见 {@link FoundingRainCombat}。同一施法者的星互不相撞，密集坠落时不会在半空互相引爆。
 * <p>
 * 当前施法路径已改为粒子雨，本实体仅保留防残留引用与编译兼容。
 */
public class FoundingRainDropEntity extends AbstractMagicProjectile {

    /** 命中射线相对目标碰撞箱的外扩（方块）。星很细，略宽一点才不容易从敌人身侧擦过。 */
    private static final float HIT_DETECTION_INFLATION_BLOCKS = 0.2f;

    /**
     * 仅客户端写入的真实下落路径。不参与同步与存档。
     */
    private final TrailHistoryBuffer clientTrailHistory = new TrailHistoryBuffer();

    /** 出生点世界坐标。第一次 {@link #tick()} 钉死，用来量「飞了多远」。 */
    private Vec3 spawnWorldPosition = Vec3.ZERO;

    private boolean recordedSpawnPosition;
    private double traveledDistanceBlocks;

    /** 本颗星落地爆炸半径（方块）。实体路径已停用，仅防残留引用。 */
    private float blastRadiusBlocks = 1.6f;

    /** 最近一次命中的是不是方块；决定要不要刷贴地涟漪。仅命中瞬间用。 */
    private boolean impactedBlock;

    public FoundingRainDropEntity(
            EntityType<? extends FoundingRainDropEntity> entityType,
            Level level
    ) {
        super(entityType, level);
        this.setNoGravity(true);
        this.setInvisible(true);
    }

    public FoundingRainDropEntity(Level level, LivingEntity shooter) {
        this(ModEntities.FOUNDING_RAIN_DROP.get(), level);
        setOwner(shooter);
    }

    /**
     * 出生时写入本颗星的结算参数。
     *
     * @param damageAmount 命中 / 爆炸对每个目标的伤害
     * @param blastRadius  爆炸半径（方块）
     */
    public void configureImpact(float damageAmount, float blastRadius) {
        setDamage(damageAmount);
        this.blastRadiusBlocks = blastRadius;
    }

    /**
     * @return 本颗星爆炸半径（方块）
     */
    public float blastRadiusBlocks() {
        return blastRadiusBlocks;
    }

    /**
     * 返回最旧 → 最新的客户端历史点，供光带 Renderer 重建下落曲线。
     *
     * @return 历史点快照，不允许为 null
     */
    public List<Vec3> trailHistoryWorldPositions() {
        return clientTrailHistory.snapshot();
    }

    /**
     * @return 雨针光带样式
     */
    public GlintstoneTrailStyle trailStyle() {
        return FoundingRainFx.RAIN_DROP_TRAIL_STYLE;
    }

    @Override
    public void trailParticles() {
        GlintstoneTrailStyle trailStyle = trailStyle();
        clientTrailHistory.record(
                position(),
                trailStyle.lengthBlocks(),
                trailStyle.maximumHistoryPointCount()
        );
    }

    @Override
    public void impactParticles(double impactX, double impactY, double impactZ) {
        FoundingRainFx.spawnRainImpact(level(), impactX, impactY, impactZ, impactedBlock, blastRadiusBlocks);
    }

    @Override
    public float getSpeed() {
        return 1.15f;
    }

    @Override
    public float getHitDetectionInflation() {
        return HIT_DETECTION_INFLATION_BLOCKS;
    }

    /** 实体路径已停用；即便残留生成也不播落地音，避免密雨吵死。1.20.1 基类要求 {@code Optional<Supplier<SoundEvent>>}。 */
    @Override
    public Optional<Supplier<SoundEvent>> getImpactSound() {
        return Optional.empty();
    }

    @Override
    public void tick() {
        if (!recordedSpawnPosition) {
            spawnWorldPosition = position();
            recordedSpawnPosition = true;
        }
        if (!isFinitePositionAndMotion()) {
            discard();
            return;
        }

        Vec3 positionBeforeTick = position();
        super.tick();
        if (this.isRemoved()) {
            return;
        }

        traveledDistanceBlocks += position().distanceTo(positionBeforeTick);
        double maximumTravelBlocks = FoundingRainFx.RAIN_DROP_MAXIMUM_TRAVEL_BLOCKS;
        if (traveledDistanceBlocks >= maximumTravelBlocks
                || position().distanceToSqr(spawnWorldPosition) >= maximumTravelBlocks * maximumTravelBlocks
                || tickCount >= FoundingRainFx.RAIN_DROP_MAXIMUM_LIFETIME_TICKS) {
            discard();
        }
    }

    private boolean isFinitePositionAndMotion() {
        Vec3 motion = getDeltaMovement();
        return Double.isFinite(getX())
                && Double.isFinite(getY())
                && Double.isFinite(getZ())
                && Double.isFinite(motion.x)
                && Double.isFinite(motion.y)
                && Double.isFinite(motion.z);
    }

    /**
     * 只撞「可被这场星雨伤害」的生物：施法者、友军、掉落物这类不会引爆星。
     */
    @Override
    protected boolean canHitEntity(@NotNull Entity targetEntity) {
        if (!(targetEntity instanceof LivingEntity livingTarget)
                || !FoundingRainCombat.canDamage(getOwner(), livingTarget)) {
            return false;
        }
        return super.canHitEntity(targetEntity);
    }

    /**
     * 必须在父类 {@code onHit} 刷命中粒子之前记下是不是方块，否则地面命中会丢涟漪。
     */
    @Override
    protected void onHit(@NotNull HitResult hitResult) {
        this.impactedBlock = hitResult.getType() == HitResult.Type.BLOCK;
        super.onHit(hitResult);
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult blockHitResult) {
        if (this.isRemoved()) {
            return;
        }
        this.impactedBlock = true;
        super.onHitBlock(blockHitResult);
        if (!level().isClientSide) {
            FoundingRainCombat.explode(this, blockHitResult.getLocation(), null);
        }
        discard();
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult entityHitResult) {
        if (this.isRemoved()) {
            return;
        }
        this.impactedBlock = false;
        super.onHitEntity(entityHitResult);
        if (this.isRemoved()) {
            return;
        }
        if (!level().isClientSide) {
            FoundingRainCombat.explode(this, entityHitResult.getLocation(), entityHitResult.getEntity());
        }
        discard();
    }

    /** 一次性弹道，不进存档。 */
    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
