package com.eldenring.spells.particle.foundingrain;

import com.eldenring.spells.entity.GlintstoneTrailStyle;
import com.eldenring.spells.particle.foundingrain.OverheadNebulaAccentOptions.Accent;
import com.eldenring.spells.particle.glintstone.GlintstoneFx;
import com.eldenring.spells.registry.ModParticles;
import com.eldenring.spells.spell.helper.FoundingRainTargeting;
import com.eldenring.spells.spell.originGlintstone.FoundingRainOfStarsSpell;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 创星雨视觉助手。施法瞬间手里的星云走 {@code GlintstoneFx.starRiver}；
 * 云层本体由 {@code FoundingRainNebulaRenderer} 画，这里负责升空光点、云里白星、
 * 下落粒子雨针，以及落区脉冲时的稀疏地面涟漪。
 * <p>
 * 本类数字都是纯视觉 / 节拍，不进 toml。玩法数字见 {@link FoundingRainOfStarsSpell}。
 */
public final class FoundingRainFx {

    /**
     * 出手瞬间铺星云的强度，传给 {@code GlintstoneFx.starRiver}。
     * 调大 → 核/雾/臂更密；调小 → 更稀薄。
     */
    public static final float CAST_NEBULA_INTENSITY = 1.65f;

    /**
     * 云层离地高度（方块）。调大 → 雨柱更高；调小 → 更突然。头顶有顶棚时会被自动压低。
     */
    public static final double CLOUD_HEIGHT_ABOVE_GROUND_BLOCKS = 10.0;

    /**
     * 聚云阶段时长（tick）：从出手到开始落雨。20 tick = 1 秒。
     * 调大 → 预警更久；调小 → 几乎出手即下雨。
     */
    public static final int GATHER_TICKS = 20;

    /**
     * 出手后等待多少 tick 再从手边星云里抽光点。
     */
    public static final int ASCENT_LAUNCH_DELAY_TICKS = 2;

    /**
     * 光点从星云里错峰飞出的窗口（tick）。
     */
    public static final int ASCENT_STAGGER_WINDOW_TICKS = 4;

    /**
     * 整波升空光点总数。
     */
    public static final int ASCENT_MOTE_COUNT = 16;

    /**
     * 光点汇聚到云层时的水平散布半径（方块）。
     */
    public static final double ASCENT_TARGET_SCATTER_RADIUS_BLOCKS = 1.6;

    /**
     * 汇聚点高度额外抖动半幅（方块）。
     */
    public static final double ASCENT_TARGET_HEIGHT_JITTER_BLOCKS = 0.45;

    /**
     * 单颗光点从星云飞到云层的基础寿命（tick）。必须明显短于 {@link #GATHER_TICKS}。
     */
    public static final int ASCENT_FLIGHT_DURATION_TICKS = 13;

    /**
     * 飞升寿命额外随机上限（tick）。
     */
    public static final int ASCENT_FLIGHT_DURATION_RANDOM_TICKS = 4;

    /**
     * 升空光点出生时四边形边长（方块）。
     */
    public static final float ASCENT_MOTE_QUAD_SIZE_BLOCKS = 0.11f;

    /**
     * 升空光点尺寸额外随机（方块）。
     */
    public static final float ASCENT_MOTE_QUAD_SIZE_RANDOM_BLOCKS = 0.05f;

    /**
     * 每隔多少 tick 在光点身后刷一颗拖尾。
     */
    public static final int ASCENT_TRAIL_INTERVAL_TICKS = 1;

    /**
     * 拖尾粒子沿飞升方向的速度（方块/tick）。
     */
    public static final double ASCENT_TRAIL_STRETCH_SPEED_BLOCKS_PER_TICK = 0.04;

    /**
     * 云层竖直厚度（方块）。只给层与层之间留一点点错开。
     */
    public static final double OVERHEAD_CLOUD_SHEET_THICKNESS_BLOCKS = 0.12;

    /**
     * 半径 4 方块的云里撒多少颗白色闪星；更大 / 更小的云按面积等比缩放。
     */
    public static final int OVERHEAD_STAR_COUNT = 56;

    /**
     * 云淡入时长（tick）。
     */
    public static final int OVERHEAD_CLOUD_FADE_IN_TICKS = 14;

    /**
     * 云淡出时长（tick）。
     */
    public static final int OVERHEAD_CLOUD_FADE_OUT_TICKS = 12;

    /**
     * 单颗云里粒子寿命额外随机上限（tick）。
     */
    public static final int OVERHEAD_CLOUD_LIFETIME_RANDOM_TICKS = 6;

    /**
     * 云里粒子出生后的水平游走（方块/tick）。
     */
    public static final double OVERHEAD_CLOUD_DRIFT_BLOCKS_PER_TICK = 0.004;

    /**
     * 每 tick 额外生成一根完整雨针所需经过的 tick 数。1 = 每 tick 一根；调大 → 雨更稀。
     */
    public static final int FALLING_NEEDLE_SPAWN_INTERVAL_TICKS = 2;

    /**
     * 雨针从出生到淡出的粒子寿命（tick）。必须大于云高 / 下落速度，保证能落到地面。
     */
    public static final int FALLING_NEEDLE_LIFETIME_TICKS = 24;

    /**
     * 雨针粒子四边形长度（方块）。调大 → 远处更像雨线；调小 → 更细更像闪星。
     */
    public static final float FALLING_NEEDLE_LENGTH_BLOCKS = 1.15f;

    /**
     * 雨针粒子横向宽度（方块）。调大 → 远处更醒目；调小 → 更纤细。
     */
    public static final float FALLING_NEEDLE_WIDTH_BLOCKS = 0.075f;

    /**
     * 下落速度（方块/tick）。调大 → 雨更急；调小 → 下落路径更容易看清。
     */
    public static final double FALLING_NEEDLE_SPEED_BLOCKS_PER_TICK = 0.85;

    /**
     * 雨针偏离竖直方向的水平速度幅度（方块/tick）。调大 → 更斜；调小 → 更直。
     */
    public static final double FALLING_NEEDLE_HORIZONTAL_JITTER = 0.025;

    /**
     * 每 tick 最多生成多少朵随机地面涟漪。随机落在圆形落区，不形成固定边界圈。
     */
    public static final int RANDOM_RIPPLES_PER_TICK = 3;

    /**
     * 兼容旧雨针实体 Renderer 的光带样式（实体路径已停用，保留防编译引用）。
     */
    public static final GlintstoneTrailStyle RAIN_DROP_TRAIL_STYLE = new GlintstoneTrailStyle(
            3.2, 0.038f, 0.007f, 0.0f, 0.0f, 12
    );

    public static final int RAIN_DROP_CORE_COLOR_ARGB = 0xFFF4EEFF;
    public static final int RAIN_DROP_GLOW_COLOR_ARGB = 0xFFB060FF;

    /**
     * 落地涟漪四边形边长下限（方块）。
     */
    public static final float RAIN_RIPPLE_QUAD_SIZE_MIN_BLOCKS = 0.55f;

    /**
     * 落地涟漪额外随机边长（方块）。
     */
    public static final float RAIN_RIPPLE_QUAD_SIZE_RANDOM_BLOCKS = 0.22f;

    /**
     * 落地涟漪寿命（tick）。
     */
    public static final int RAIN_RIPPLE_LIFETIME_TICKS = 11;

    /** 旧实体路径残留常量；粒子雨不再用最大行程截断。 */
    public static final double RAIN_DROP_MAXIMUM_TRAVEL_BLOCKS = 40.0;
    public static final int RAIN_DROP_MAXIMUM_LIFETIME_TICKS = 48;

    private FoundingRainFx() {
    }

    /**
     * 整场星雨的云里粒子寿命（tick）= 聚云 + 落雨 + 淡出。
     *
     * @return 整场寿命（tick）
     */
    public static int zoneLifetimeTicks() {
        return GATHER_TICKS + FoundingRainOfStarsSpell.RAIN_DURATION_TICKS + OVERHEAD_CLOUD_FADE_OUT_TICKS;
    }

    /**
     * 在云层里撒白色小星星。
     *
     * @param level        世界，不允许为 null
     * @param cloudCenter  云心世界坐标，不允许为 null
     * @param radiusBlocks 云水平半径
     */
    public static void spawnOverheadStars(Level level, Vec3 cloudCenter, double radiusBlocks) {
        double areaScale = (radiusBlocks * radiusBlocks) / 16.0;
        int starCount = Math.max(8, (int) Math.round(OVERHEAD_STAR_COUNT * areaScale));
        // 圆盘面积均匀采样白星
        for (int starIndex = 0; starIndex < starCount; starIndex++) {
            double angleRadians = level.random.nextDouble() * Math.PI * 2.0;
            // 开方让点在圆盘面积上均匀，而不是堆在圆心。
            double distanceFromCenter = radiusBlocks * Math.sqrt(level.random.nextDouble());
            double heightOffset = (level.random.nextDouble() * 2.0 - 1.0) * OVERHEAD_CLOUD_SHEET_THICKNESS_BLOCKS;
            Vec3 starPosition = cloudCenter.add(
                    Math.cos(angleRadians) * distanceFromCenter,
                    heightOffset,
                    Math.sin(angleRadians) * distanceFromCenter
            );
            spawnAccent(level, Accent.MOTE, starPosition, drift(level));
        }
    }

    /**
     * 从施法者手边的星云体内抽样，把光点射向云心。
     *
     * @param level             世界，不允许为 null
     * @param caster            施法者，不允许为 null
     * @param moteCountThisTick 本 tick 射出数量
     * @param gatheringCenter   云心汇聚点，不允许为 null
     */
    public static void starRiverAscent(
            Level level,
            LivingEntity caster,
            int moteCountThisTick,
            Vec3 gatheringCenter
    ) {
        GlintstoneFx.starRiverAscent(
                level,
                caster,
                moteCountThisTick,
                gatheringCenter,
                ASCENT_TARGET_SCATTER_RADIUS_BLOCKS,
                ASCENT_TARGET_HEIGHT_JITTER_BLOCKS
        );
    }

    /**
     * 在云盘内采样一根雨针：生成一颗有短线贴图、寿命足够长的独立粒子，不创建弹道实体。
     *
     * @param level        世界，不允许为 null
     * @param cloudCenter  云心世界坐标，不允许为 null
     * @param groundY      落区地面参考高度
     * @param radiusBlocks 落区半径
     */
    public static void spawnFallingRainNeedle(Level level, Vec3 cloudCenter, double groundY, double radiusBlocks) {
        double angleRadians = level.random.nextDouble() * Math.PI * 2.0;
        double distanceFromCenter = radiusBlocks * Math.sqrt(level.random.nextDouble());
        double needleX = cloudCenter.x + Math.cos(angleRadians) * distanceFromCenter;
        double needleZ = cloudCenter.z + Math.sin(angleRadians) * distanceFromCenter;
        // 粒子独立下落，地面高度只由落区脉冲与随机涟漪采样使用。
        double velocityY = -FALLING_NEEDLE_SPEED_BLOCKS_PER_TICK;

        // 速度让粒子真的从云层向下运动；Provider 会把它渲染成沿运动方向的短线。
        spawnDirected(
                level,
                ModParticles.FOUNDING_RAIN_NEEDLE.get(),
                needleX,
                cloudCenter.y - 0.2,
                needleZ,
                (level.random.nextDouble() - 0.5) * 2.0 * FALLING_NEEDLE_HORIZONTAL_JITTER,
                velocityY,
                (level.random.nextDouble() - 0.5) * 2.0 * FALLING_NEEDLE_HORIZONTAL_JITTER
        );
    }

    /**
     * 在落区圆盘内均匀随机刷少量贴地涟漪；每次采样位置都不同，所以不会拼成预警圆圈。
     *
     * @param level        世界，不允许为 null
     * @param groundCenter 落区圆心（地面点），不允许为 null
     * @param radiusBlocks 落区半径
     */
    public static void spawnRandomGroundRipples(Level level, Vec3 groundCenter, double radiusBlocks) {
        for (int rippleIndex = 0; rippleIndex < RANDOM_RIPPLES_PER_TICK; rippleIndex++) {
            double angleRadians = level.random.nextDouble() * Math.PI * 2.0;
            double radialDistance = radiusBlocks * Math.sqrt(level.random.nextDouble());
            double rippleX = groundCenter.x + Math.cos(angleRadians) * radialDistance;
            double rippleZ = groundCenter.z + Math.sin(angleRadians) * radialDistance;
            double surfaceY = FoundingRainTargeting.surfaceY(level, rippleX, groundCenter.y, rippleZ);
            spawnForced(level, ModParticles.STAR_RIVER_RIPPLE.get(), rippleX, surfaceY + 0.04, rippleZ, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    /**
     * 在命中点生成单次涟漪与飞沫；旧雨针实体回调仍可使用。
     *
     * @param level 世界，不允许为 null
     * @param x     世界 X
     * @param y     世界 Y（参考高度）
     * @param z     世界 Z
     */
    public static void spawnSparseGroundRipple(Level level, double x, double y, double z) {
        double surfaceY = FoundingRainTargeting.surfaceY(level, x, y, z);
        spawnForced(level, ModParticles.STAR_RIVER_RIPPLE.get(), x, surfaceY + 0.04, z, 1, 0.0, 0.0, 0.0, 0.0);
        spawnForced(level, ModParticles.STAR_RIVER_SPRAY.get(), x, surfaceY + 0.08, z, 1, 0.04, 0.08, 0.04, 0.06);
    }

    /**
     * 兼容旧雨针实体命中回调；实体路径已停用。
     *
     * @param level      世界，不允许为 null
     * @param impactX    命中 X
     * @param impactY    命中 Y
     * @param impactZ    命中 Z
     * @param hitGround  是否命中方块地面
     * @param blastRadius 爆炸半径（保留参数，当前视觉未用）
     */
    public static void spawnRainImpact(
            Level level,
            double impactX,
            double impactY,
            double impactZ,
            boolean hitGround,
            float blastRadius
    ) {
        if (hitGround) {
            spawnSparseGroundRipple(level, impactX, impactY, impactZ);
        } else {
            spawnForced(level, ModParticles.STAR_RIVER_SPRAY.get(), impactX, impactY + 0.08, impactZ, 1, 0.04, 0.08, 0.04, 0.06);
        }
    }

    private static void spawnDirected(
            Level level,
            ParticleOptions particle,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ
    ) {
        MagicManager.spawnParticles(
                level,
                particle,
                x,
                y,
                z,
                0,
                velocityX,
                velocityY,
                velocityZ,
                1.0,
                true
        );
    }

    private static void spawnForced(
            Level level,
            ParticleOptions particle,
            double x,
            double y,
            double z,
            int count,
            double xSpread,
            double ySpread,
            double zSpread,
            double speed
    ) {
        MagicManager.spawnParticles(
                level,
                particle,
                x,
                y,
                z,
                count,
                xSpread,
                ySpread,
                zSpread,
                speed,
                true
        );
    }

    private static Vec3 drift(Level level) {
        double speed = OVERHEAD_CLOUD_DRIFT_BLOCKS_PER_TICK;
        return new Vec3(
                (level.random.nextDouble() - 0.5) * 2.0 * speed,
                (level.random.nextDouble() - 0.5) * speed,
                (level.random.nextDouble() - 0.5) * 2.0 * speed
        );
    }

    private static void spawnAccent(Level level, Accent accent, Vec3 position, Vec3 velocity) {
        boolean hasDirectedVelocity = velocity.lengthSqr() > 1.0e-10;
        MagicManager.spawnParticles(
                level,
                new OverheadNebulaAccentOptions(accent),
                position.x,
                position.y,
                position.z,
                hasDirectedVelocity ? 0 : 1,
                hasDirectedVelocity ? velocity.x : 0.01,
                hasDirectedVelocity ? velocity.y : 0.01,
                hasDirectedVelocity ? velocity.z : 0.01,
                hasDirectedVelocity ? 1.0 : 0.0,
                true
        );
    }
}
