package com.eldenring.spells.entity;

import com.eldenring.spells.particle.foundingrain.FoundingRainFx;
import com.eldenring.spells.registry.ModEntities;
import com.eldenring.spells.spell.combat.FoundingRainCombat;
import com.eldenring.spells.spell.originGlintstone.FoundingRainOfStarsSpell;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 创星雨时序实体：整场星雨只有这一个实体，位置就是云心，驱动「聚云 → 粒子雨 → 散云」。
 * <ol>
 *   <li><b>聚云</b>（{@link FoundingRainFx#GATHER_TICKS}）：手边星云抽出光点升到云心；云淡入</li>
 *   <li><b>落雨</b>（{@link FoundingRainOfStarsSpell#RAIN_DURATION_TICKS}）：每 tick 刷下落粒子针；
 *       按间隔对落区圆柱内敌人脉冲结算</li>
 *   <li><b>散云</b>（{@link FoundingRainFx#OVERHEAD_CLOUD_FADE_OUT_TICKS}）：不再出雨，云慢慢淡掉</li>
 * </ol>
 * 雨针<strong>不用</strong> {@link FoundingRainDropEntity}，避免密雨卡顿；视觉走粒子，伤害走
 * {@link FoundingRainCombat#applyZonePulse}。云外观由 {@code FoundingRainNebulaRenderer} 绘制。
 */
public class FoundingRainOfStarsEntity extends Projectile {

    /** 落区半径（方块），同步给客户端画云。 */
    private static final EntityDataAccessor<Float> DATA_ZONE_RADIUS_BLOCKS =
            SynchedEntityData.defineId(FoundingRainOfStarsEntity.class, EntityDataSerializers.FLOAT);

    /** 整场星雨寿命（tick），同步给客户端算云的淡入淡出。 */
    private static final EntityDataAccessor<Integer> DATA_LIFETIME_TICKS =
            SynchedEntityData.defineId(FoundingRainOfStarsEntity.class, EntityDataSerializers.INT);

    /** 云心正下方的地面点，落区圆盘圆心。仅服务端用。 */
    private Vec3 groundCenter = Vec3.ZERO;

    /** 云层离地高度（方块）。仅服务端用。 */
    private double cloudHeightBlocks;

    /** 每次落区脉冲伤害。仅服务端用。 */
    private float damagePerPulse;

    private int spawnedAscentMoteCount;
    private boolean spawnedCloudStars;

    public FoundingRainOfStarsEntity(
            EntityType<? extends FoundingRainOfStarsEntity> entityType,
            Level level
    ) {
        super(entityType, level);
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setInvisible(true);
    }

    /**
     * @param level             世界，不允许为 null
     * @param caster            施法者，不允许为 null
     * @param damagePerPulse    每次脉冲伤害
     * @param groundCenter      落区圆心（地面点），不允许为 null
     * @param cloudHeightBlocks 云层相对地面的高度；实体本身就放在云心
     * @param zoneRadiusBlocks  落区半径
     */
    public FoundingRainOfStarsEntity(
            Level level,
            LivingEntity caster,
            float damagePerPulse,
            Vec3 groundCenter,
            double cloudHeightBlocks,
            double zoneRadiusBlocks
    ) {
        this(ModEntities.FOUNDING_RAIN_OF_STARS.get(), level);
        setOwner(caster);
        this.damagePerPulse = damagePerPulse;
        this.groundCenter = groundCenter;
        this.cloudHeightBlocks = cloudHeightBlocks;
        this.entityData.set(DATA_ZONE_RADIUS_BLOCKS, (float) zoneRadiusBlocks);
        this.entityData.set(DATA_LIFETIME_TICKS, FoundingRainFx.zoneLifetimeTicks());
        this.setPos(groundCenter.x, groundCenter.y + cloudHeightBlocks, groundCenter.z);
    }

    /** 落区半径（方块），客户端画云用。 */
    public float zoneRadiusBlocks() {
        return this.entityData.get(DATA_ZONE_RADIUS_BLOCKS);
    }

    /** 整场星雨寿命（tick），客户端算云淡入淡出用。 */
    public int lifetimeTicks() {
        return this.entityData.get(DATA_LIFETIME_TICKS);
    }

    @Override
    public void tick() {
        baseTick();
        // 客户端只负责让 tickCount 走起来给 Renderer 用；逻辑与粒子全部在服务端。
        if (level().isClientSide) {
            return;
        }

        if (!(getOwner() instanceof LivingEntity caster) || !caster.isAlive() || caster.isRemoved()) {
            discard();
            return;
        }
        if (tickCount >= lifetimeTicks()) {
            discard();
            return;
        }

        tickGatherEffects(caster);
        tickRain();
    }

    /**
     * 聚云：云里撒星、手边光点升空。不再刷地面预警涟漪圈。
     *
     * @param caster 施法者，不允许为 null
     */
    private void tickGatherEffects(LivingEntity caster) {
        if (!spawnedCloudStars) {
            spawnedCloudStars = true;
            FoundingRainFx.spawnOverheadStars(level(), position(), zoneRadiusBlocks());
        }
        maybeLaunchAscentMotes(caster);
    }

    /**
     * 从手边星云里把光点错峰射向云心。
     *
     * @param caster 施法者，不允许为 null
     */
    private void maybeLaunchAscentMotes(LivingEntity caster) {
        int launchStartTick = FoundingRainFx.ASCENT_LAUNCH_DELAY_TICKS;
        int staggerWindowTicks = Math.max(1, FoundingRainFx.ASCENT_STAGGER_WINDOW_TICKS);
        int totalMoteCount = FoundingRainFx.ASCENT_MOTE_COUNT;
        if (tickCount < launchStartTick || spawnedAscentMoteCount >= totalMoteCount) {
            return;
        }
        int tickInWindow = tickCount - launchStartTick;
        if (tickInWindow >= staggerWindowTicks) {
            return;
        }

        int remainingWindowTicks = staggerWindowTicks - tickInWindow;
        int remainingMoteCount = totalMoteCount - spawnedAscentMoteCount;
        int motesThisTick = Math.max(1, (remainingMoteCount + remainingWindowTicks - 1) / remainingWindowTicks);
        motesThisTick = Math.min(motesThisTick, remainingMoteCount);
        FoundingRainFx.starRiverAscent(level(), caster, motesThisTick, position());
        spawnedAscentMoteCount += motesThisTick;
    }

    /**
     * 落雨：每 tick 刷粒子针；按间隔对落区脉冲结算。不播射出音、不生成雨针实体。
     */
    private void tickRain() {
        int rainAgeTicks = tickCount - FoundingRainFx.GATHER_TICKS;
        if (rainAgeTicks < 0 || rainAgeTicks >= FoundingRainOfStarsSpell.RAIN_DURATION_TICKS) {
            return;
        }

        int needlesThisTick = Math.max(0, FoundingRainOfStarsSpell.RAIN_PARTICLES_PER_TICK);
        if (rainAgeTicks % FoundingRainFx.FALLING_NEEDLE_SPAWN_INTERVAL_TICKS == 0) {
            // 本 tick 刷出配置数量的下落粒子针
            for (int needleIndex = 0; needleIndex < needlesThisTick; needleIndex++) {
                FoundingRainFx.spawnFallingRainNeedle(level(), position(), groundCenter.y, zoneRadiusBlocks());
            }
        }
        // 雨幕期间在圆形落区内随机出现涟漪，不沿边缘排成固定警示环。
        FoundingRainFx.spawnRandomGroundRipples(level(), groundCenter, zoneRadiusBlocks());

        int damageIntervalTicks = Math.max(1, FoundingRainOfStarsSpell.RAIN_ZONE_DAMAGE_INTERVAL_TICKS);
        // 雨刚开始立刻结算一次，之后按间隔；避免站桩的人前半秒白站。
        if (rainAgeTicks % damageIntervalTicks == 0) {
            FoundingRainCombat.applyZonePulse(
                    this,
                    groundCenter,
                    cloudHeightBlocks,
                    zoneRadiusBlocks(),
                    damagePerPulse
            );
        }
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_ZONE_RADIUS_BLOCKS, 4.0f);
        this.entityData.define(DATA_LIFETIME_TICKS, 100);
    }

    /** 一次性时序实体，不进存档。 */
    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
