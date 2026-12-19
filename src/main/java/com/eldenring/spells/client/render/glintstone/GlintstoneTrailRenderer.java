package com.eldenring.spells.client.render.glintstone;

import com.eldenring.spells.client.render.ShaderDepthProxy;
import com.eldenring.spells.entity.GlintstoneTrailStyle;
import com.eldenring.spells.entity.GlintstoneVisualStyle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * 辉石历史路径光轨绘制器。
 * <p>
 * 客户端实体逐 tick 保存真实世界坐标；本类把相邻历史点连接成始终朝向相机的
 * 自发光 ribbon，因此追踪转弯、抛射上扬与双螺旋都会留下实际曲线，而不是弹头后的直杆。
 * <p>
 * 只提交几何顶点，不沿路径生成粒子。一个 N 点轨迹每层仅 {@code (N-1)*4} 个顶点，
 * 内外两层仍远低于过去逐点生成并长期存活的粒子开销。
 */
public final class GlintstoneTrailRenderer {
    /** 相邻历史点距离小于此值时合并，避免最后插值点制造零长度四边形。 */
    private static final double MIN_RENDER_SEGMENT_LENGTH_BLOCKS = 0.025;
    private GlintstoneTrailRenderer() {
    }

    /**
     * 绘制“历史点 + 当前插值弹头”的完整曲线。
     *
     * @param poseStack 当前 EntityRenderer 的 PoseStack（原点已位于 renderOriginWorld）
     * @param renderOriginWorld 当前 PoseStack 原点对应的世界坐标
     * @param currentHeadWorld 当前帧插值后的弹头世界坐标
     * @param cameraWorld 相机世界坐标，用于计算 billboard ribbon 横向向量
     * @param historyWorldPositions 最旧 → 最新的客户端历史点
     */
    public static void renderHistoryRibbon(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 renderOriginWorld,
            Vec3 currentHeadWorld,
            Vec3 cameraWorld,
            List<Vec3> historyWorldPositions,
            GlintstoneTrailStyle trailStyle,
            GlintstoneVisualStyle visualStyle
    ) {
        renderHistoryRibbon(
                poseStack,
                bufferSource,
                renderOriginWorld,
                currentHeadWorld,
                cameraWorld,
                historyWorldPositions,
                trailStyle,
                visualStyle.glowColorArgb(),
                visualStyle.coreColorArgb()
        );
    }

    /**
     * 与 {@link #renderHistoryRibbon} 相同的曲线光带，颜色由调用方直接给 ARGB。
     * 创星雨雨点走白紫，不经过彗星头 {@code VisualStyle}。
     */
    public static void renderHistoryRibbon(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 renderOriginWorld,
            Vec3 currentHeadWorld,
            Vec3 cameraWorld,
            List<Vec3> historyWorldPositions,
            GlintstoneTrailStyle trailStyle,
            int glowColorArgb,
            int coreColorArgb
    ) {
        List<Vec3> renderPoints = smoothPolylineOnce(
                buildRenderPoints(historyWorldPositions, currentHeadWorld)
        );
        if (renderPoints.size() < 2) {
            return;
        }

        double[] cumulativeDistances = cumulativeDistances(renderPoints);
        double totalLengthBlocks = cumulativeDistances[cumulativeDistances.length - 1];
        if (totalLengthBlocks < MIN_RENDER_SEGMENT_LENGTH_BLOCKS) {
            return;
        }

        List<Vec3> sideDirections = buildStableSideDirections(renderPoints, cameraWorld);
        Matrix4f poseMatrix = poseStack.last().pose();

        if (trailStyle.extraOuterVeil()) {
            VertexConsumer veilConsumer = bufferSource.getBuffer(GlintstoneTrailRenderTypes.TRANSLUCENT);
            putRibbonLayer(
                    veilConsumer,
                    poseMatrix,
                    renderOriginWorld,
                    renderPoints,
                    sideDirections,
                    cumulativeDistances,
                    totalLengthBlocks,
                    trailStyle.tailHalfWidthBlocks() * GlintstoneTrailStyle.BEAM_EXTRA_VEIL_WIDTH_SCALE,
                    trailStyle.headHalfWidthBlocks() * GlintstoneTrailStyle.BEAM_EXTRA_VEIL_WIDTH_SCALE,
                    1.0f,
                    0.0f,
                    unpackRed(glowColorArgb),
                    unpackGreen(glowColorArgb),
                    unpackBlue(glowColorArgb),
                    (int) (unpackAlpha(glowColorArgb) * GlintstoneTrailStyle.BEAM_EXTRA_VEIL_ALPHA_SCALE)
            );
        }

        VertexConsumer translucentConsumer = bufferSource.getBuffer(GlintstoneTrailRenderTypes.TRANSLUCENT);
        // 外层：宽、淡、柔边。拖尾约定 V=1 旧尾、V=0 弹头。
        putRibbonLayer(
                translucentConsumer,
                poseMatrix,
                renderOriginWorld,
                renderPoints,
                sideDirections,
                cumulativeDistances,
                totalLengthBlocks,
                trailStyle.tailHalfWidthBlocks() * GlintstoneTrailStyle.BEAM_OUTER_WIDTH_SCALE,
                trailStyle.headHalfWidthBlocks() * GlintstoneTrailStyle.BEAM_OUTER_WIDTH_SCALE,
                1.0f,
                0.0f,
                unpackRed(glowColorArgb),
                unpackGreen(glowColorArgb),
                unpackBlue(glowColorArgb),
                (int) (unpackAlpha(glowColorArgb) * GlintstoneTrailStyle.BEAM_OUTER_ALPHA_SCALE)
        );

        RenderType coreRenderType = trailStyle.additiveCore()
                ? GlintstoneTrailRenderTypes.ADDITIVE_CORE
                : GlintstoneTrailRenderTypes.TRANSLUCENT;
        VertexConsumer coreConsumer = bufferSource.getBuffer(coreRenderType);
        putRibbonLayer(
                coreConsumer,
                poseMatrix,
                renderOriginWorld,
                renderPoints,
                sideDirections,
                cumulativeDistances,
                totalLengthBlocks,
                trailStyle.tailHalfWidthBlocks() * 0.62f,
                trailStyle.headHalfWidthBlocks() * 0.62f,
                1.0f,
                0.0f,
                unpackRed(coreColorArgb),
                unpackGreen(coreColorArgb),
                unpackBlue(coreColorArgb),
                255
        );

        // 叠一条更窄的冷白中心脊；它不改变外轮廓，只在高速飞行时提供“切开的晶体”高光。
        putRibbonLayer(
                coreConsumer,
                poseMatrix,
                renderOriginWorld,
                renderPoints,
                sideDirections,
                cumulativeDistances,
                totalLengthBlocks,
                trailStyle.tailHalfWidthBlocks() * 0.13f,
                trailStyle.headHalfWidthBlocks() * 0.18f,
                1.0f,
                0.0f,
                Math.min(255, unpackRed(coreColorArgb) + 38),
                Math.min(255, unpackGreen(coreColorArgb) + 34),
                Math.min(255, unpackBlue(coreColorArgb) + 20),
                185
        );

        // 第二道纤细亮线嵌在光带中心，形成宝石折射般的高光，不扩大外轮廓。
        putRibbonLayer(
                translucentConsumer,
                poseMatrix,
                renderOriginWorld,
                renderPoints,
                sideDirections,
                cumulativeDistances,
                totalLengthBlocks,
                trailStyle.tailHalfWidthBlocks() * 0.20f,
                trailStyle.headHalfWidthBlocks() * 0.24f,
                1.0f,
                0.0f,
                Math.min(255, unpackRed(coreColorArgb) + 24),
                Math.min(255, unpackGreen(coreColorArgb) + 18),
                Math.min(255, unpackBlue(coreColorArgb) + 8),
                190
        );

        // 外层几何的深度代理，必须在所有颜色层之后提交；alpha 裁切只留下贴图中心够实的一条带。
        VertexConsumer depthProxyConsumer = bufferSource.getBuffer(
                ShaderDepthProxy.depthOnly(GlintstoneCometModels.TRAIL_BEAM_TEXTURE)
        );
        putRibbonLayer(
                depthProxyConsumer,
                poseMatrix,
                renderOriginWorld,
                renderPoints,
                sideDirections,
                cumulativeDistances,
                totalLengthBlocks,
                trailStyle.tailHalfWidthBlocks() * GlintstoneTrailStyle.BEAM_OUTER_WIDTH_SCALE,
                trailStyle.headHalfWidthBlocks() * GlintstoneTrailStyle.BEAM_OUTER_WIDTH_SCALE,
                1.0f,
                0.0f,
                unpackRed(glowColorArgb),
                unpackGreen(glowColorArgb),
                unpackBlue(glowColorArgb),
                ShaderDepthProxy.PROXY_VERTEX_ALPHA
        );
    }

    /**
     * 在连续光轨外缘构造阶梯式晶体切面，并叠加少量方形与菱形碎晶。
     * <p>
     * 采样严格受顶点预算限制；不生成粒子，连续 ribbon 仍负责主体发光与深度表现。
     *
     * @param poseStack 当前弹道渲染姿态，不允许为 null
     * @param bufferSource 当前帧顶点缓冲，不允许为 null
     * @param renderOriginWorld 当前姿态原点对应的世界坐标，不允许为 null
     * @param currentHeadWorld 当前帧弹头世界坐标，不允许为 null
     * @param cameraWorld 当前相机世界坐标，不允许为 null
     * @param historyWorldPositions 最旧到最新的历史轨迹点，不允许为 null
     * @param trailStyle 当前辉石光轨宽度样式，不允许为 null
     * @param glowColorArgb 晶体主色
     * @param coreColorArgb 晶体交替色
     */
    public static void renderPixelTrailAccents(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 renderOriginWorld,
            Vec3 currentHeadWorld,
            Vec3 cameraWorld,
            List<Vec3> historyWorldPositions,
            GlintstoneTrailStyle trailStyle,
            int glowColorArgb,
            int coreColorArgb
    ) {
        List<Vec3> renderPoints = smoothPolylineOnce(
                buildRenderPoints(historyWorldPositions, currentHeadWorld)
        );
        if (renderPoints.size() < 2) {
            return;
        }

        double[] cumulativeDistances = cumulativeDistances(renderPoints);
        double totalLengthBlocks = cumulativeDistances[cumulativeDistances.length - 1];
        if (totalLengthBlocks < 0.12) {
            return;
        }

        List<Vec3> sideDirections = buildStableSideDirections(renderPoints, cameraWorld);
        VertexConsumer pixelConsumer = bufferSource.getBuffer(GlintstoneTrailRenderTypes.TRANSLUCENT);
        Matrix4f poseMatrix = poseStack.last().pose();
        float baseHalfWidth = Math.max(0.018f, trailStyle.headHalfWidthBlocks() * 0.34f);
        double cellSpacingBlocks = 0.19;
        int cellCount = Math.min(96, Math.max(2, (int) Math.ceil(totalLengthBlocks / cellSpacingBlocks)));

        // 每格由中心脊与交错侧翼构成，形成沿曲线推进的像素阶梯轮廓。
        for (int cellIndex = 0; cellIndex < cellCount; cellIndex++) {
            double startDistance = totalLengthBlocks * cellIndex / cellCount;
            double endDistance = totalLengthBlocks * (cellIndex + 1) / cellCount;
            double centerDistance = (startDistance + endDistance) * 0.5;
            int segmentIndex = findSegmentAtDistance(cumulativeDistances, centerDistance);
            Vec3 segmentStart = renderPoints.get(segmentIndex);
            Vec3 segmentEnd = renderPoints.get(segmentIndex + 1);
            double segmentLength = cumulativeDistances[segmentIndex + 1] - cumulativeDistances[segmentIndex];
            float segmentProgress = segmentLength <= 1.0e-8
                    ? 0.0f
                    : (float) ((centerDistance - cumulativeDistances[segmentIndex]) / segmentLength);
            Vec3 center = segmentStart.lerp(segmentEnd, Mth.clamp(segmentProgress, 0.0f, 1.0f))
                    .subtract(renderOriginWorld);
            Vec3 tangent = segmentEnd.subtract(segmentStart);
            if (tangent.lengthSqr() <= 1.0e-8) {
                continue;
            }
            tangent = tangent.normalize();
            Vec3 sideDirection = sideDirections.get(segmentIndex);
            float progress = (float) (centerDistance / totalLengthBlocks);
            float taper = Mth.lerp(progress, 0.58f, 1.0f);
            float halfLength = (float) Math.max(0.025, (endDistance - startDistance) * 0.48);
            float halfWidth = baseHalfWidth * taper * ((cellIndex % 4 == 0) ? 1.32f : 1.0f);
            Vec3 along = tangent.scale(halfLength);
            Vec3 side = sideDirection.scale(halfWidth);
            int color = (cellIndex % 3 == 1) ? coreColorArgb : glowColorArgb;
            float fade = Mth.clamp(progress * 1.25f, 0.16f, 0.92f);
            int alpha = Math.round(unpackAlpha(color) * fade);
            putPixelQuad(pixelConsumer, poseMatrix, center.subtract(along).subtract(side),
                    center.add(along).subtract(side), center.add(along).add(side), center.subtract(along).add(side),
                    unpackRed(color), unpackGreen(color), unpackBlue(color), alpha);

            // 交替侧翼切成亮暗面，保持有限色板而不增加额外绘制批次。
            Vec3 shardCenter = center.add(sideDirection.scale((cellIndex % 2 == 0 ? 1.0 : -1.0) * halfWidth * 1.45f));
            Vec3 diamondAlong = tangent.scale(halfLength * 0.52f);
            Vec3 diamondSide = sideDirection.scale(halfWidth * 0.72f);
            int facetColor = (cellIndex % 2 == 0) ? coreColorArgb : glowColorArgb;
            putPixelQuad(pixelConsumer, poseMatrix, shardCenter.subtract(diamondAlong),
                    shardCenter.subtract(diamondSide), shardCenter.add(diamondAlong), shardCenter.add(diamondSide),
                    unpackRed(facetColor), unpackGreen(facetColor), unpackBlue(facetColor), Math.round(alpha * 0.78f));
        }
    }

    /** 在累计距离数组中定位指定轨迹距离所属的线段。 */
    private static int findSegmentAtDistance(double[] cumulativeDistances, double distanceAlongTrail) {
        for (int segmentIndex = 0; segmentIndex < cumulativeDistances.length - 1; segmentIndex++) {
            if (distanceAlongTrail <= cumulativeDistances[segmentIndex + 1]) {
                return segmentIndex;
            }
        }
        return cumulativeDistances.length - 2;
    }

    /** 提交一个保持方形轮廓的自发光像素块。 */
    private static void putPixelQuad(
            VertexConsumer consumer,
            Matrix4f poseMatrix,
            Vec3 firstCorner,
            Vec3 secondCorner,
            Vec3 thirdCorner,
            Vec3 fourthCorner,
            int red,
            int green,
            int blue,
            int alpha
    ) {
        putPixelVertex(consumer, poseMatrix, firstCorner, red, green, blue, alpha);
        putPixelVertex(consumer, poseMatrix, secondCorner, red, green, blue, alpha);
        putPixelVertex(consumer, poseMatrix, thirdCorner, red, green, blue, alpha);
        putPixelVertex(consumer, poseMatrix, fourthCorner, red, green, blue, alpha);
    }

    /** 提交单个像素块顶点，使用整张光轨贴图的中心采样色。 */
    private static void putPixelVertex(
            VertexConsumer consumer,
            Matrix4f poseMatrix,
            Vec3 position,
            int red,
            int green,
            int blue,
            int alpha
    ) {
        consumer.vertex(poseMatrix, (float) position.x, (float) position.y, (float) position.z)
                .color(red, green, blue, alpha)
                .uv(0.5f, 0.5f)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0f, 1.0f, 0.0f)
                .endVertex();
    }

    /**
     * 沿历史曲线缠绕螺旋细丝。体积用几何线而不是粒子；{@link GlintstoneTrailStyle.HelixStyle#NONE} 时直接返回。
     *
     * @param animationTicks 实体年龄 + 插值，驱动细丝绕轴自旋
     */
    public static void renderHistoryHelixFilaments(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 renderOriginWorld,
            Vec3 currentHeadWorld,
            Vec3 cameraWorld,
            List<Vec3> historyWorldPositions,
            GlintstoneTrailStyle trailStyle,
            int primaryColorArgb,
            int alternateColorArgb,
            float animationTicks
    ) {
        GlintstoneTrailStyle.HelixStyle helixStyle = trailStyle.helixStyle();
        if (helixStyle == null || !helixStyle.enabled()) {
            return;
        }

        List<Vec3> renderPoints = smoothPolylineOnce(
                buildRenderPoints(historyWorldPositions, currentHeadWorld)
        );
        if (renderPoints.size() < 2) {
            return;
        }

        double[] cumulativeDistances = cumulativeDistances(renderPoints);
        double totalLengthBlocks = cumulativeDistances[cumulativeDistances.length - 1];
        if (totalLengthBlocks < MIN_RENDER_SEGMENT_LENGTH_BLOCKS) {
            return;
        }

        List<Vec3> sideDirections = buildStableSideDirections(renderPoints, cameraWorld);
        int filamentCount = helixStyle.filamentCount();
        float spinRadians = animationTicks * helixStyle.spinRadiansPerTick();
        for (int filamentIndex = 0; filamentIndex < filamentCount; filamentIndex++) {
            float phaseRadians = (float) (Math.PI * 2.0 * filamentIndex / filamentCount) + spinRadians;
            List<Vec3> filamentPath = offsetPointsIntoHelix(
                    renderPoints,
                    sideDirections,
                    cumulativeDistances,
                    totalLengthBlocks,
                    helixStyle,
                    phaseRadians
            );
            int filamentColor = (filamentIndex & 1) == 0 ? primaryColorArgb : alternateColorArgb;
            renderPolylineRibbonLayer(
                    poseStack,
                    bufferSource,
                    renderOriginWorld,
                    cameraWorld,
                    filamentPath,
                    helixStyle.halfWidthBlocks() * 0.72f,
                    helixStyle.halfWidthBlocks(),
                    filamentColor,
                    false,
                    1.0f,
                    0.0f
            );
        }
    }

    /**
     * 把路径点沿「切线旋转后的径向」偏成螺旋。侧向向量来自相机 billboard 标架，急弯处不会翻面。
     */
    private static List<Vec3> offsetPointsIntoHelix(
            List<Vec3> renderPoints,
            List<Vec3> sideDirections,
            double[] cumulativeDistances,
            double totalLengthBlocks,
            GlintstoneTrailStyle.HelixStyle helixStyle,
            float phaseRadians
    ) {
        List<Vec3> helixPoints = new ArrayList<>(renderPoints.size());
        for (int pointIndex = 0; pointIndex < renderPoints.size(); pointIndex++) {
            Vec3 tangent;
            if (pointIndex == 0) {
                tangent = renderPoints.get(1).subtract(renderPoints.get(0));
            } else if (pointIndex == renderPoints.size() - 1) {
                tangent = renderPoints.get(pointIndex).subtract(renderPoints.get(pointIndex - 1));
            } else {
                tangent = renderPoints.get(pointIndex + 1).subtract(renderPoints.get(pointIndex - 1));
            }
            tangent = tangent.lengthSqr() > 1.0e-8 ? tangent.normalize() : new Vec3(0.0, 0.0, 1.0);

            Vec3 radialAxis = sideDirections.get(pointIndex);
            Vec3 binormal = tangent.cross(radialAxis);
            if (binormal.lengthSqr() < 1.0e-8) {
                binormal = Math.abs(tangent.y) < 0.92 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
                binormal = tangent.cross(binormal);
            }
            binormal = binormal.normalize();

            float progress = (float) (cumulativeDistances[pointIndex] / totalLengthBlocks);
            float radiusBlocks = Mth.lerp(progress, helixStyle.tailRadiusBlocks(), helixStyle.headRadiusBlocks());
            float helixRadians = phaseRadians
                    + (float) (cumulativeDistances[pointIndex] * helixStyle.twistRadiansPerBlock());
            double cosineAngle = Math.cos(helixRadians);
            double sineAngle = Math.sin(helixRadians);
            helixPoints.add(
                    renderPoints.get(pointIndex)
                            .add(radialAxis.scale(radiusBlocks * cosineAngle))
                            .add(binormal.scale(radiusBlocks * sineAngle))
            );
        }
        return helixPoints;
    }

    /**
     * 绘制任意世界坐标折线的单层 billboard ribbon。
     * <p>
     * 给彗星亚兹勒这类「瞬时整段射线」用：调用方自己铺采样点，不必走历史缓冲。
     * {@code startHalfWidth} 对应折线首点，{@code endHalfWidth} 对应末点。
     * 默认 UV 与弹道拖尾相同（起点 V=1 淡尾），连续喷流请走带 {@code startTextureV} 的重载。
     *
     * @param applyChaikinSmooth true 时做一次 Chaikin 圆角，折线更柔
     */
    public static void renderPolylineRibbonLayer(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 renderOriginWorld,
            Vec3 cameraWorld,
            List<Vec3> worldPoints,
            float startHalfWidthBlocks,
            float endHalfWidthBlocks,
            int colorArgb,
            boolean applyChaikinSmooth
    ) {
        renderPolylineRibbonLayer(
                poseStack,
                bufferSource,
                renderOriginWorld,
                cameraWorld,
                worldPoints,
                startHalfWidthBlocks,
                endHalfWidthBlocks,
                colorArgb,
                applyChaikinSmooth,
                1.0f,
                0.0f
        );
    }

    /**
     * 与 {@link #renderPolylineRibbonLayer} 相同，但沿路径自定义 {@code trail_beam.png} 的 V。
     * <p>
     * 贴图 V=0 是亮头、V=1 是透明淡尾。连续喷流口必须靠近 0，否则侧面看起点会空一截。
     */
    public static void renderPolylineRibbonLayer(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 renderOriginWorld,
            Vec3 cameraWorld,
            List<Vec3> worldPoints,
            float startHalfWidthBlocks,
            float endHalfWidthBlocks,
            int colorArgb,
            boolean applyChaikinSmooth,
            float startTextureV,
            float endTextureV
    ) {
        if (worldPoints == null || worldPoints.size() < 2) {
            return;
        }
        List<Vec3> renderPoints = applyChaikinSmooth
                ? smoothPolylineOnce(new ArrayList<>(worldPoints))
                : new ArrayList<>(worldPoints);
        if (renderPoints.size() < 2) {
            return;
        }

        double[] cumulativeDistances = cumulativeDistances(renderPoints);
        double totalLengthBlocks = cumulativeDistances[cumulativeDistances.length - 1];
        if (totalLengthBlocks < MIN_RENDER_SEGMENT_LENGTH_BLOCKS) {
            return;
        }

        List<Vec3> sideDirections = buildStableSideDirections(renderPoints, cameraWorld);
        VertexConsumer consumer = bufferSource.getBuffer(GlintstoneTrailRenderTypes.TRANSLUCENT);
        Matrix4f poseMatrix = poseStack.last().pose();
        putRibbonLayer(
                consumer,
                poseMatrix,
                renderOriginWorld,
                renderPoints,
                sideDirections,
                cumulativeDistances,
                totalLengthBlocks,
                startHalfWidthBlocks,
                endHalfWidthBlocks,
                startTextureV,
                endTextureV,
                unpackRed(colorArgb),
                unpackGreen(colorArgb),
                unpackBlue(colorArgb),
                unpackAlpha(colorArgb)
        );
    }

    /**
     * 复制历史点并追加当前插值弹头；过近时用当前点替换末点，保证无接缝。
     */
    private static List<Vec3> buildRenderPoints(List<Vec3> historyWorldPositions, Vec3 currentHeadWorld) {
        List<Vec3> points = new ArrayList<>(historyWorldPositions.size() + 1);
        for (Vec3 historyPosition : historyWorldPositions) {
            if (points.isEmpty()
                    || points.get(points.size() - 1).distanceTo(historyPosition)
                    >= MIN_RENDER_SEGMENT_LENGTH_BLOCKS) {
                points.add(historyPosition);
            }
        }

        if (points.isEmpty()) {
            points.add(currentHeadWorld);
        } else if (points.get(points.size() - 1).distanceTo(currentHeadWorld)
                < MIN_RENDER_SEGMENT_LENGTH_BLOCKS) {
            points.set(points.size() - 1, currentHeadWorld);
        } else {
            points.add(currentHeadWorld);
        }
        return points;
    }

    /**
     * 对逐 tick 折线做一次 Chaikin 圆角：每段生成 25% / 75% 两点，保留首尾。
     * 该算法不会像高阶样条那样在急弯处越界，尤其适合 28°/tick 的双螺旋轨迹。
     */
    private static List<Vec3> smoothPolylineOnce(List<Vec3> sourcePoints) {
        if (sourcePoints.size() < 3) {
            return sourcePoints;
        }
        List<Vec3> smoothedPoints = new ArrayList<>(sourcePoints.size() * 2);
        smoothedPoints.add(sourcePoints.get(0));
        for (int pointIndex = 0; pointIndex < sourcePoints.size() - 1; pointIndex++) {
            Vec3 start = sourcePoints.get(pointIndex);
            Vec3 end = sourcePoints.get(pointIndex + 1);
            smoothedPoints.add(start.scale(0.75).add(end.scale(0.25)));
            smoothedPoints.add(start.scale(0.25).add(end.scale(0.75)));
        }
        smoothedPoints.add(sourcePoints.get(sourcePoints.size() - 1));
        return smoothedPoints;
    }

    private static double[] cumulativeDistances(List<Vec3> points) {
        double[] distances = new double[points.size()];
        for (int pointIndex = 1; pointIndex < points.size(); pointIndex++) {
            distances[pointIndex] = distances[pointIndex - 1]
                    + points.get(pointIndex - 1).distanceTo(points.get(pointIndex));
        }
        return distances;
    }

    /**
     * 每个路径点按“轨迹切线 × 视线”计算横向方向，并在相邻点间保持符号一致，
     * 防止急转弯时 ribbon 突然翻面。
     */
    // 妈的这个算法放到洛谷能有绿题水平（review）
    // 如果说光轨是一条纸带，那么这段代码决定纸带在每个位置往哪个方向展开
    private static List<Vec3> buildStableSideDirections(List<Vec3> points, Vec3 cameraWorld) {
        List<Vec3> sideDirections = new ArrayList<>(points.size());
        Vec3 previousSideDirection = null;

        for (int pointIndex = 0; pointIndex < points.size(); pointIndex++) {
            Vec3 tangent;
            if (pointIndex == 0) {
                tangent = points.get(1).subtract(points.get(0));
            } else if (pointIndex == points.size() - 1) {
                tangent = points.get(pointIndex).subtract(points.get(pointIndex - 1));
            } else {
                tangent = points.get(pointIndex + 1).subtract(points.get(pointIndex - 1));
            }
            tangent = tangent.lengthSqr() > 1.0e-8 ? tangent.normalize() : new Vec3(0.0, 0.0, 1.0);

            Vec3 towardCamera = cameraWorld.subtract(points.get(pointIndex));
            Vec3 sideDirection = tangent.cross(towardCamera);
            if (sideDirection.lengthSqr() < 1.0e-8) {
                Vec3 fallbackAxis = Math.abs(tangent.y) < 0.92
                        ? new Vec3(0.0, 1.0, 0.0)
                        : new Vec3(1.0, 0.0, 0.0);
                sideDirection = tangent.cross(fallbackAxis);
            }
            sideDirection = sideDirection.normalize();

            if (previousSideDirection != null && sideDirection.dot(previousSideDirection) < 0.0) {
                sideDirection = sideDirection.scale(-1.0);
            }
            sideDirections.add(sideDirection);
            previousSideDirection = sideDirection;
        }
        return sideDirections;
    }


    // ==========================================================

    private static void putRibbonLayer(
            VertexConsumer consumer,
            Matrix4f poseMatrix,
            Vec3 renderOriginWorld,
            List<Vec3> points,
            List<Vec3> sideDirections,
            double[] cumulativeDistances,
            double totalLengthBlocks,
            float tailHalfWidthBlocks,
            float headHalfWidthBlocks,
            float startTextureV,
            float endTextureV,
            int red,
            int green,
            int blue,
            int alpha
    ) {
        int clampedAlpha = Mth.clamp(alpha, 0, 255);
        for (int segmentIndex = 0; segmentIndex < points.size() - 1; segmentIndex++) {
            double startProgress = cumulativeDistances[segmentIndex] / totalLengthBlocks;
            double endProgress = cumulativeDistances[segmentIndex + 1] / totalLengthBlocks;
            float startWidth = Mth.lerp((float) startProgress, tailHalfWidthBlocks, headHalfWidthBlocks);
            float endWidth = Mth.lerp((float) endProgress, tailHalfWidthBlocks, headHalfWidthBlocks);

            Vec3 startCenter = points.get(segmentIndex).subtract(renderOriginWorld);
            Vec3 endCenter = points.get(segmentIndex + 1).subtract(renderOriginWorld);
            Vec3 startSide = sideDirections.get(segmentIndex).scale(startWidth);
            Vec3 endSide = sideDirections.get(segmentIndex + 1).scale(endWidth);

            Vec3 startLeft = startCenter.subtract(startSide);
            Vec3 startRight = startCenter.add(startSide);
            Vec3 endLeft = endCenter.subtract(endSide);
            Vec3 endRight = endCenter.add(endSide);

            // 拖尾：startV=1、endV=0。连续喷流应反过来，口部走亮头。
            float startV = Mth.lerp((float) startProgress, startTextureV, endTextureV);
            float endV = Mth.lerp((float) endProgress, startTextureV, endTextureV);
            putTexturedVertex(consumer, poseMatrix, startLeft, 0.0f, startV, red, green, blue, clampedAlpha);
            putTexturedVertex(consumer, poseMatrix, startRight, 1.0f, startV, red, green, blue, clampedAlpha);
            putTexturedVertex(consumer, poseMatrix, endRight, 1.0f, endV, red, green, blue, clampedAlpha);
            putTexturedVertex(consumer, poseMatrix, endLeft, 0.0f, endV, red, green, blue, clampedAlpha);
        }
    }

    private static void putTexturedVertex(
            VertexConsumer consumer,
            Matrix4f poseMatrix,
            Vec3 localPosition,
            float u,
            float v,
            int red,
            int green,
            int blue,
            int alpha
    ) {
        consumer.vertex(
                        poseMatrix,
                        (float) localPosition.x,
                        (float) localPosition.y,
                        (float) localPosition.z
                )
                .color(red, green, blue, alpha)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0f, 1.0f, 0.0f)
                .endVertex();
    }

    private static int unpackRed(int argb) {
        return (argb >> 16) & 0xFF;
    }

    private static int unpackGreen(int argb) {
        return (argb >> 8) & 0xFF;
    }

    private static int unpackBlue(int argb) {
        return argb & 0xFF;
    }

    private static int unpackAlpha(int argb) {
        return (argb >> 24) & 0xFF;
    }
}
