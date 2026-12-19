package com.eldenring.spells.spell.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 创星雨选点辅助：决定「星雨罩住哪一块地」以及「云层该悬在多高」。
 * <p>
 * {@code FoundingRainOfStarsSpell} 只负责铁魔法生命周期；射线、落地、顶棚这类几何计算都放在这里。
 */
public final class FoundingRainTargeting {

    /**
     * 视线打空（指向天空 / 超出射程）时，从远端点向下找地面的最大距离（方块）。
     * 调大 → 抬头施法也能落到远处的地上；调小 → 找不到地面就直接放弃下探。
     */
    private static final double GROUND_SEARCH_DEPTH_BLOCKS = 32.0;

    /** 视线命中墙面 / 天花板时，沿命中面外法线退出的距离（方块），避免下探射线起点就卡在方块里。 */
    private static final double HIT_SURFACE_BACKOFF_BLOCKS = 0.6;

    /** 云层与顶棚之间至少留的空隙（方块），避免雨针出生在方块里。 */
    private static final double CEILING_CLEARANCE_BLOCKS = 0.6;

    /** 云层离地的最低高度（方块）。矮洞穴里也要给雨针一点下落距离。 */
    private static final double MINIMUM_CLOUD_HEIGHT_BLOCKS = 2.5;

    /** 地表扫描时，从参考高度往上多看几格（方块）；用于坡地上参考点陷进地里的情况。 */
    private static final int SURFACE_SCAN_UPWARD_BLOCKS = 2;

    /** 地表扫描最多向下看几格（方块）。 */
    private static final int SURFACE_SCAN_DOWNWARD_BLOCKS = 7;

    private FoundingRainTargeting() {
    }

    /**
     * 选出星雨落区的中心（地面点）。
     * <ul>
     *   <li>有准星锁定目标：以目标脚下为中心</li>
     *   <li>否则取视线与方块的交点；视线打空则取射程远端；再向下落到地面</li>
     * </ul>
     * 任何情况下都会返回一个点，所以施法不会因为「没瞄准」而失败。
     *
     * @param level              世界，不允许为 null
     * @param caster             施法者，不允许为 null
     * @param lockedTarget       准星锁定的存活目标，可为 null
     * @param maximumRangeBlocks 无锁定时沿视线的最远取点距离（方块）
     * @return 落区地面中心点
     */
    public static Vec3 resolveZoneGroundCenter(
            Level level,
            LivingEntity caster,
            @Nullable LivingEntity lockedTarget,
            double maximumRangeBlocks
    ) {
        if (lockedTarget != null) {
            return new Vec3(lockedTarget.getX(), surfaceY(level, lockedTarget.getX(), lockedTarget.getY(), lockedTarget.getZ()), lockedTarget.getZ());
        }

        Vec3 eyePosition = caster.getEyePosition();
        Vec3 farPoint = eyePosition.add(caster.getLookAngle().scale(maximumRangeBlocks));
        BlockHitResult sightHit = level.clip(new ClipContext(
                eyePosition, farPoint, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster
        ));

        Vec3 searchStart;
        // 打空用远端点；命中墙/天花板/地面时沿法线退出再下探
        if (sightHit.getType() == HitResult.Type.MISS) {
            searchStart = farPoint;
        } else {
            // 贴着墙面 / 天花板 / 地面命中时，沿法线退出一点再向下找落脚处。
            Direction hitFace = sightHit.getDirection();
            searchStart = sightHit.getLocation().add(
                    hitFace.getStepX() * HIT_SURFACE_BACKOFF_BLOCKS,
                    hitFace.getStepY() * HIT_SURFACE_BACKOFF_BLOCKS,
                    hitFace.getStepZ() * HIT_SURFACE_BACKOFF_BLOCKS
            );
        }

        BlockHitResult groundHit = level.clip(new ClipContext(
                searchStart,
                searchStart.subtract(0.0, GROUND_SEARCH_DEPTH_BLOCKS, 0.0),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                caster
        ));
        if (groundHit.getType() != HitResult.Type.MISS) {
            return groundHit.getLocation();
        }
        // 下面是万丈深渊 / 虚空：落在施法者脚下同一水平面，至少保证有个能看见的落区。
        return new Vec3(searchStart.x, caster.getY(), searchStart.z);
    }

    /**
     * 云层高度：默认悬在地面上方 {@code desiredHeightBlocks}，头顶有顶棚就压低到顶棚下方。
     *
     * @param level               世界，不允许为 null
     * @param caster              施法者（射线上下文），不允许为 null
     * @param groundCenter        落区地面圆心，不允许为 null
     * @param desiredHeightBlocks 期望云高（方块）
     * @return 云层相对地面的高度（方块），不低于 {@link #MINIMUM_CLOUD_HEIGHT_BLOCKS}
     */
    public static double resolveCloudHeightAboveGround(
            Level level,
            LivingEntity caster,
            Vec3 groundCenter,
            double desiredHeightBlocks
    ) {
        Vec3 probeStart = groundCenter.add(0.0, 0.5, 0.0);
        BlockHitResult ceilingHit = level.clip(new ClipContext(
                probeStart,
                probeStart.add(0.0, desiredHeightBlocks, 0.0),
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                caster
        ));
        if (ceilingHit.getType() == HitResult.Type.MISS) {
            return desiredHeightBlocks;
        }
        double clearHeight = ceilingHit.getLocation().y - groundCenter.y - CEILING_CLEARANCE_BLOCKS;
        return Mth.clamp(clearHeight, MINIMUM_CLOUD_HEIGHT_BLOCKS, desiredHeightBlocks);
    }

    /**
     * 在 (x, z) 这一列上，从参考高度附近往下找第一块有碰撞体积的方块，返回其顶面 Y。
     * 找不到时原样返回参考高度，调用方不需要判空。
     *
     * @param level      世界，不允许为 null
     * @param x          世界 X
     * @param referenceY 大致的地面高度（方块）
     * @param z          世界 Z
     * @return 地表顶面 Y，或找不到时的参考高度
     */
    public static double surfaceY(Level level, double x, double referenceY, double z) {
        BlockPos.MutableBlockPos probePosition = new BlockPos.MutableBlockPos();
        int scanStartY = Mth.floor(referenceY) + SURFACE_SCAN_UPWARD_BLOCKS;
        int scanEndY = scanStartY - SURFACE_SCAN_UPWARD_BLOCKS - SURFACE_SCAN_DOWNWARD_BLOCKS;
        // 从上往下扫碰撞体积，取第一块顶面
        for (int scanY = scanStartY; scanY >= scanEndY; scanY--) {
            probePosition.set(Mth.floor(x), scanY, Mth.floor(z));
            VoxelShape collisionShape = level.getBlockState(probePosition).getCollisionShape(level, probePosition);
            if (!collisionShape.isEmpty()) {
                return scanY + collisionShape.max(Direction.Axis.Y);
            }
        }
        return referenceY;
    }
}
