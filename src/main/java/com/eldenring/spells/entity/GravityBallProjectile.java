package com.eldenring.spells.entity;

import com.eldenring.spells.registry.ModEntities;
import com.eldenring.spells.spell.purpleGlintstone.GravityBallSpell;
import com.eldenring.spells.spell.combat.GravityBallCombat;
import com.eldenring.spells.spell.fx.GravityBallFx;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * 重力球弹道：无追踪、无重力的直线紫球；无伤害，命中后按等级拉取格数吸敌。
 * <p>
 * 重力球与碎星共用本实体。飞行速度 / 射程 / 命中半径 / 身前停距 / 拉取格数
 * 均在出手时写入实例字段，不再写死读某个 Spell 静态值。
 */
public class GravityBallProjectile extends AbstractMagicProjectile {

    /**
     * 命中射线相对目标碰撞箱的外扩（方块）。
     */
    private static final float HIT_DETECTION_INFLATION_BLOCKS = 0.35f;

    private boolean hasResolvedImpact;

    /**
     * 本发弹道的最大拉取格数（由施法等级写入）。默认 1 级重力球 = 3。
     */
    private double pullDistanceBlocks = GravityBallSpell.SUCTION_PULL_BLOCKS_AT_LEVEL_1;

    /**
     * 飞行速度（方块/tick）。出手时由法术写入。
     */
    private float flightSpeed = GravityBallSpell.PROJECTILE_FLIGHT_SPEED;

    /**
     * 最大射程（方块）。飞过这段距离后 discard。
     */
    private double maxRangeBlocks = GravityBallSpell.PROJECTILE_MAX_RANGE_BLOCKS;

    /**
     * 命中搜敌半径（方块）。
     */
    private float hitRadiusBlocks = GravityBallSpell.HIT_RADIUS_BLOCKS;

    /**
     * 拉到身前时停在施法者中心前多少格（方块）。
     */
    private double standOffBlocks = GravityBallSpell.SUCTION_STAND_OFF_BLOCKS;

    /**
     * 出手后已飞行的路程（方块）。用于射程截断。
     */
    private double traveledDistanceBlocks;

    public GravityBallProjectile(
            EntityType<? extends GravityBallProjectile> entityType,
            Level level
    ) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public GravityBallProjectile(Level level, LivingEntity shooter) {
        this(ModEntities.GRAVITY_BALL.get(), level);
        setOwner(shooter);
        setNoGravity(true);
    }

    /** 本发最大拉取格数（方块）。 */
    public double pullDistanceBlocks() {
        return pullDistanceBlocks;
    }

    /** 出手时由法术写入本级拉取格数。 */
    public void setPullDistanceBlocks(double pullDistanceBlocks) {
        this.pullDistanceBlocks = Math.max(0.0, pullDistanceBlocks);
    }

    /** 飞行速度（方块/tick）。 */
    public float flightSpeed() {
        return flightSpeed;
    }

    /** 出手时由法术写入飞行速度。 */
    public void setFlightSpeed(float flightSpeed) {
        this.flightSpeed = Math.max(0.05f, flightSpeed);
    }

    /** 最大射程（方块）。 */
    public double maxRangeBlocks() {
        return maxRangeBlocks;
    }

    /** 出手时由法术写入最大射程。 */
    public void setMaxRangeBlocks(double maxRangeBlocks) {
        this.maxRangeBlocks = Math.max(1.0, maxRangeBlocks);
    }

    /** 命中搜敌半径（方块）。 */
    public float hitRadiusBlocks() {
        return hitRadiusBlocks;
    }

    /** 出手时由法术写入命中半径。 */
    public void setHitRadiusBlocks(float hitRadiusBlocks) {
        this.hitRadiusBlocks = Math.max(0.5f, hitRadiusBlocks);
    }

    /** 拉到身前时的停距（方块）。 */
    public double standOffBlocks() {
        return standOffBlocks;
    }

    /** 出手时由法术写入身前停距。 */
    public void setStandOffBlocks(double standOffBlocks) {
        this.standOffBlocks = Math.max(0.25, standOffBlocks);
    }

    @Override
    public void trailParticles() {
        GravityBallFx.spawnTrail(level(), position(), getDeltaMovement());
    }

    @Override
    public void impactParticles(double impactX, double impactY, double impactZ) {
        GravityBallFx.spawnImpact(level(), new Vec3(impactX, impactY, impactZ));
    }

    @Override
    public float getSpeed() {
        return flightSpeed;
    }

    @Override
    public float getHitDetectionInflation() {
        return HIT_DETECTION_INFLATION_BLOCKS;
    }

    /** 重力球命中不额外播紫水晶击打；吸敌音由 Combat / Fx 负责。 */
    @Override
    public Optional<Supplier<SoundEvent>> getImpactSound() {
        return Optional.empty();
    }

    @Override
    public void tick() {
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
        if (traveledDistanceBlocks >= maxRangeBlocks) {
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
     * 实体 / 方块同 tick 结算。生成清障由 {@link com.eldenring.spells.spell.helper.GravityCastHelper} 负责，
     * 不再用「前 N tick 忽略方块」（否则头几格会穿墙）。
     */
    @Override
    public void handleHitDetection() {
        Vec3 startPosition = position();
        Vec3 destination = startPosition.add(getDeltaMovement());
        BlockHitResult blockCollision = level().clip(new ClipContext(
                startPosition,
                destination,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                this
        ));
        if (blockCollision.getType() != HitResult.Type.MISS) {
            destination = blockCollision.getLocation();
        }

        for (var target : level().getEntities(this, getBoundingBox().expandTowards(getDeltaMovement()).inflate(0.2), this::canHitEntity)) {
            HitResult entityHit = io.redspace.ironsspellbooks.api.util.Utils.checkEntityIntersecting(
                    target,
                    startPosition,
                    destination,
                    getHitDetectionInflation()
            );
            if (entityHit.getType() != HitResult.Type.MISS
                    && entityHit instanceof EntityHitResult entityHitResult
                    // Forge 的 post(...) 直接返回「是否被取消」。
                    && !MinecraftForge.EVENT_BUS.post(new ProjectileImpactEvent(this, entityHitResult))) {
                onHit(entityHitResult);
            }
            if (this.isRemoved()) {
                return;
            }
        }

        if (blockCollision.getType() != HitResult.Type.MISS
                && !this.isRemoved()
                && !MinecraftForge.EVENT_BUS.post(new ProjectileImpactEvent(this, blockCollision))) {
            onHit(blockCollision);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        if (this.isRemoved() || hasResolvedImpact) {
            return;
        }
        hasResolvedImpact = true;
        Vec3 impactLocation = blockHitResult.getLocation();
        if (!level().isClientSide) {
            GravityBallCombat.resolve(this, level(), impactLocation);
            impactParticles(impactLocation.x, impactLocation.y, impactLocation.z);
        }
        discard();
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult entityHitResult) {
        if (this.isRemoved() || hasResolvedImpact) {
            return;
        }
        hasResolvedImpact = true;
        Vec3 impactLocation = entityHitResult.getLocation();
        if (!level().isClientSide) {
            GravityBallCombat.resolve(this, level(), impactLocation);
            impactParticles(impactLocation.x, impactLocation.y, impactLocation.z);
        }
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putDouble("PullDistanceBlocks", pullDistanceBlocks);
        tag.putFloat("FlightSpeed", flightSpeed);
        tag.putDouble("MaxRangeBlocks", maxRangeBlocks);
        tag.putFloat("HitRadiusBlocks", hitRadiusBlocks);
        tag.putDouble("StandOffBlocks", standOffBlocks);
        tag.putDouble("TraveledDistanceBlocks", traveledDistanceBlocks);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        pullDistanceBlocks = tag.getDouble("PullDistanceBlocks");
        if (tag.contains("FlightSpeed")) {
            flightSpeed = tag.getFloat("FlightSpeed");
        }
        if (tag.contains("MaxRangeBlocks")) {
            maxRangeBlocks = tag.getDouble("MaxRangeBlocks");
        }
        if (tag.contains("HitRadiusBlocks")) {
            hitRadiusBlocks = tag.getFloat("HitRadiusBlocks");
        }
        if (tag.contains("StandOffBlocks")) {
            standOffBlocks = tag.getDouble("StandOffBlocks");
        }
        traveledDistanceBlocks = tag.getDouble("TraveledDistanceBlocks");
    }
}
