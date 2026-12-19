package com.eldenring.spells.client.render;

import com.eldenring.spells.particle.cometazur.CometAzurFx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * 彗星亚兹勒喷流几何：苍青内层体积 + 青绿曲面洪流 + 加色亮丝；旧透明片仅保留兼容工具。
 * <p>
 * 对齐彗星喷流 skill：没有白热芯，中轴是半径约主体一半的苍青内层体积；
 * 体积靠深度错位与局部厚度；暗层开洞、亮层抬连续脊；UV 沿流向滚动，
 * 纹峰以固定方块/tick 速度从喷口走向远端。顶点都在喷流口局部坐标（PoseStack 原点已是实体口）。
 */
public final class CometAzurJetMesh {

    /** 环/边上限（无单位）；调大更圆滑，顶点开销上升。 */
    private static final int MAX_RING_COUNT = 36;
    private static final int MAX_SIDE_COUNT = 16;

    /**
     * 暗层相对半径扰动（无单位）。配合贴图空隙读成羽毛状撕裂边而不是光滑圆管（对齐原作洪流轮廓）。
     * 调大 → 轮廓更撕扯；过大会让层间穿插、侧面显碎。
     */
    private static final float DARK_RADIUS_WAVE_SCALE = 0.24f;

    /**
     * 亮层相对半径扰动（无单位）。小于暗层，让亮脊贴在暗边内侧起伏，不抢轮廓。
     */
    private static final float EMISSION_RADIUS_WAVE_SCALE = 0.14f;

    /** 流向滚动速度（贴图周期 / tick）；调大 → 喷流冲得更急。 */
    private static final float FLOW_SCROLL_CYCLES_PER_TICK = 0.085f;

    /** 圆周密度旋转速度（弧度 / tick）；调大 → 暗洞/亮脊绕轴转得更快。 */
    private static final float ANGULAR_SPIN_RADIANS_PER_TICK = 0.09f;

    /** 错层片径向错位（方块）；调大 → 斜视视差更强。 */
    private static final float SHEET_DEPTH_OFFSET_BLOCKS = 0.055f;

    /** 固定预算闪星数（颗）；不追加粒子发射。 */
    private static final int FLOW_STAR_COUNT = 28;

    /** 闪星半径（方块）；调大更显眼。 */
    private static final float FLOW_STAR_RADIUS_BLOCKS = 0.048f;

    private CometAzurJetMesh() {
    }

    /** 体积壳口部淡入长度（方块）；调大口部更虚、更像从身前涌出，调小会重新露出圆环切口。 */
    private static final float MOUTH_FADE_IN_BLOCKS = 2.5f;

    /** 行波速度（方块/tick）和波长（方块）；束长变化不会改变向外传播速度。 */
    private static final float FLOW_SPEED_BLOCKS_PER_TICK = 0.42f;
    private static final float FLOW_WAVELENGTH_BLOCKS = 6.0f;

    /** 内层体积 U 半宽（纹理坐标）；只采光轨中央亮带，避免透明侧边造成纵向断缝。 */
    private static final float INNER_TEXTURE_HALF_U = 0.025f;

    /** 内层体积尾端淡出最大长度（方块）；增大更柔和但降低末端存在感。 */
    private static final float INNER_END_FALLOFF_BLOCKS = 0.55f;

    /**
     * 只用于深度代理（{@code depthProxy = true}，只写深度、不写颜色）。
     * 可见的内层改由 {@link #renderScrollingCylinder} 采流纹贴图绘制，禁止再用本方法画颜色层：
     * 它采样的光轨中央是纯白均匀亮带，画出来就是一根光滑实管加平整封盖。
     * 固定 36 环/16 边；代理也不写不可见淡出区。
     */
    public static void renderContinuousInnerVolume(
            PoseStack poseStack, VertexConsumer consumer, Vec3 forwardAxis, Vec3 rightAxis, Vec3 upAxis,
            float beamLengthBlocks, float mouthRadiusBlocks, float tipRadiusBlocks,
            int colorArgb, float animationTicks, boolean depthProxy
    ) {
        Matrix4f poseMatrix = poseStack.last().pose();
        int baseAlpha = unpackAlpha(colorArgb);
        if (depthProxy) baseAlpha = baseAlpha * ShaderDepthProxy.PROXY_VERTEX_ALPHA / 255;
        float entranceBlocks = Math.min(0.10f, beamLengthBlocks * 0.12f);
        float exitBlocks = Math.min(INNER_END_FALLOFF_BLOCKS, beamLengthBlocks * 0.22f);
        for (int ringIndex = 0; ringIndex < MAX_RING_COUNT - 1; ringIndex++) {
            float startAlong = innerAlong(ringIndex, beamLengthBlocks, entranceBlocks, exitBlocks);
            float endAlong = innerAlong(ringIndex + 1, beamLengthBlocks, entranceBlocks, exitBlocks);
            float startPhase = flowPhase(startAlong, animationTicks);
            float endPhase = flowPhase(endAlong, animationTicks);
            float startRadius = Mth.lerp(startAlong / beamLengthBlocks, mouthRadiusBlocks, tipRadiusBlocks)
                    * (1.0f + 0.035f * Mth.sin(startPhase));
            float endRadius = Mth.lerp(endAlong / beamLengthBlocks, mouthRadiusBlocks, tipRadiusBlocks)
                    * (1.0f + 0.035f * Mth.sin(endPhase));
            int startAlpha = innerAlpha(baseAlpha, startAlong, beamLengthBlocks, entranceBlocks, exitBlocks, startPhase);
            int endAlpha = innerAlpha(baseAlpha, endAlong, beamLengthBlocks, entranceBlocks, exitBlocks, endPhase);
            // V 只在亮头范围内流动，绝不整图重复经过透明淡尾。
            float startV = 0.06f + 0.12f * (0.5f + 0.5f * Mth.sin(startPhase));
            float endV = 0.06f + 0.12f * (0.5f + 0.5f * Mth.sin(endPhase));
            for (int sideIndex = 0; sideIndex < MAX_SIDE_COUNT; sideIndex++) {
                float startAngle = Mth.TWO_PI * sideIndex / MAX_SIDE_COUNT;
                float endAngle = Mth.TWO_PI * (sideIndex + 1) / MAX_SIDE_COUNT;
                float startU = 0.5f + INNER_TEXTURE_HALF_U * Mth.cos(startAngle);
                float endU = 0.5f + INNER_TEXTURE_HALF_U * Mth.cos(endAngle);
                Vec3 startCenter = forwardAxis.scale(startAlong);
                Vec3 endCenter = forwardAxis.scale(endAlong);
                putVertex(consumer, poseMatrix, ringPoint(startCenter, rightAxis, upAxis, startRadius, startAngle),
                        startU, startV, unpackRed(colorArgb), unpackGreen(colorArgb), unpackBlue(colorArgb), startAlpha);
                putVertex(consumer, poseMatrix, ringPoint(startCenter, rightAxis, upAxis, startRadius, endAngle),
                        endU, startV, unpackRed(colorArgb), unpackGreen(colorArgb), unpackBlue(colorArgb), startAlpha);
                putVertex(consumer, poseMatrix, ringPoint(endCenter, rightAxis, upAxis, endRadius, endAngle),
                        endU, endV, unpackRed(colorArgb), unpackGreen(colorArgb), unpackBlue(colorArgb), endAlpha);
                putVertex(consumer, poseMatrix, ringPoint(endCenter, rightAxis, upAxis, endRadius, startAngle),
                        startU, endV, unpackRed(colorArgb), unpackGreen(colorArgb), unpackBlue(colorArgb), endAlpha);
            }
        }
        // 两个苍青封盖消除沿轴观察的空心圈；仍处于真实束长内部，代理同样提交。
        for (int capIndex = 0; capIndex < 2; capIndex++) {
            float alongBlocks = capIndex == 0 ? entranceBlocks : beamLengthBlocks - exitBlocks;
            float phaseRadians = flowPhase(alongBlocks, animationTicks);
            float radiusBlocks = Mth.lerp(alongBlocks / beamLengthBlocks, mouthRadiusBlocks, tipRadiusBlocks)
                    * (1.0f + 0.035f * Mth.sin(phaseRadians));
            int alpha = innerAlpha(baseAlpha, alongBlocks, beamLengthBlocks, entranceBlocks, exitBlocks, phaseRadians);
            float textureV = 0.06f + 0.12f * (0.5f + 0.5f * Mth.sin(phaseRadians));
            Vec3 center = forwardAxis.scale(alongBlocks);
            for (int sideIndex = 0; sideIndex < MAX_SIDE_COUNT; sideIndex++) {
                Vec3 edgeStart = ringPoint(center, rightAxis, upAxis, radiusBlocks, Mth.TWO_PI * sideIndex / MAX_SIDE_COUNT);
                Vec3 edgeEnd = ringPoint(center, rightAxis, upAxis, radiusBlocks, Mth.TWO_PI * (sideIndex + 1) / MAX_SIDE_COUNT);
                // 退化四边形组成圆盘；面剔除关闭，正背两侧都保留轴向亮度。
                putVertex(consumer, poseMatrix, center, 0.5f, textureV, unpackRed(colorArgb), unpackGreen(colorArgb), unpackBlue(colorArgb), alpha);
                putVertex(consumer, poseMatrix, edgeStart, 0.5f, textureV, unpackRed(colorArgb), unpackGreen(colorArgb), unpackBlue(colorArgb), alpha);
                putVertex(consumer, poseMatrix, edgeEnd, 0.5f, textureV, unpackRed(colorArgb), unpackGreen(colorArgb), unpackBlue(colorArgb), alpha);
                putVertex(consumer, poseMatrix, center, 0.5f, textureV, unpackRed(colorArgb), unpackGreen(colorArgb), unpackBlue(colorArgb), alpha);
            }
        }
    }

    /** 专用端部环位置（方块）；长束也保留短距离淡出，而非拉长至整束的固定比例。 */
    private static float innerAlong(int ringIndex, float lengthBlocks, float entranceBlocks, float exitBlocks) {
        if (ringIndex == 0) return 0.0f;
        if (ringIndex == MAX_RING_COUNT - 1) return lengthBlocks;
        if (ringIndex == MAX_RING_COUNT - 2) return lengthBlocks - exitBlocks * 0.5f;
        return Mth.lerp((ringIndex - 1) / (float) (MAX_RING_COUNT - 4), entranceBlocks, lengthBlocks - exitBlocks);
    }

    /** 口/尾共用平滑透明包络；代理 alpha 随可见层下降，不恢复为不透明。 */
    private static int innerAlpha(int alpha, float alongBlocks, float lengthBlocks,
                                 float entranceBlocks, float exitBlocks, float phaseRadians) {
        return (int) (alpha * smoothUnit(alongBlocks / entranceBlocks)
                * smoothUnit((lengthBlocks - alongBlocks) / exitBlocks)
                * (0.94f + 0.06f * Mth.sin(phaseRadians)));
    }

    /** 0~1 平滑过渡（无单位），用于短距离端部淡出。 */
    private static float smoothUnit(float value) {
        float clampedValue = Mth.clamp(value, 0.0f, 1.0f);
        return clampedValue * clampedValue * (3.0f - 2.0f * clampedValue);
    }

    /** 世界空间向外行波（弧度），波峰以固定方块/tick 速度离开施法口。 */
    private static float flowPhase(float alongBlocks, float animationTicks) {
        return (alongBlocks - animationTicks * FLOW_SPEED_BLOCKS_PER_TICK) / FLOW_WAVELENGTH_BLOCKS * Mth.TWO_PI;
    }

    /**
     * 滚动圆管层。{@code hardVoidThreshold} 越高洞越多（暗焰）；亮层用更低阈值保留连续脊。
     *
     * @param scrollCyclesPerTick 本层 V 向滚动速度（贴图周期 / tick）
     * @param radiusWaveScale     相对半径行波振幅（无单位）
     * @param hardVoidThreshold   角向密度低于此值则整扇透明（0~1）
     * @param depthProxy          true 时不做渐隐/开洞，只写代理几何
     */
    public static void renderScrollingCylinder(
            PoseStack poseStack,
            VertexConsumer consumer,
            Vec3 forwardAxis,
            Vec3 rightAxis,
            Vec3 upAxis,
            float beamLengthBlocks,
            float mouthRadiusBlocks,
            float tipRadiusBlocks,
            int colorArgb,
            float animationTicks,
            float layerPhaseRadians,
            float scrollCyclesPerTick,
            float radiusWaveScale,
            float hardVoidThreshold,
            boolean depthProxy
    ) {
        int sideCount = Mth.clamp(CometAzurFx.JET_BEAM_CYLINDER_SIDE_COUNT, 6, MAX_SIDE_COUNT);
        // 同屏会并存多股，按可见长度分配环数，短尾不占满整束预算。
        int ringCount = Mth.clamp(Mth.ceil(beamLengthBlocks * 0.9f), 5, MAX_RING_COUNT);
        Matrix4f poseMatrix = poseStack.last().pose();
        int red = unpackRed(colorArgb);
        int green = unpackGreen(colorArgb);
        int blue = unpackBlue(colorArgb);
        int alpha = unpackAlpha(colorArgb);
        float scrollV = animationTicks * FLOW_SPEED_BLOCKS_PER_TICK / FLOW_WAVELENGTH_BLOCKS;

        for (int ringIndex = 0; ringIndex < ringCount - 1; ringIndex++) {
            float startProgress = ringIndex / (float) (ringCount - 1);
            float endProgress = (ringIndex + 1) / (float) (ringCount - 1);
            float startRadius = shellRadius(startProgress, mouthRadiusBlocks, tipRadiusBlocks,
                    animationTicks, layerPhaseRadians, radiusWaveScale, beamLengthBlocks);
            float endRadius = shellRadius(endProgress, mouthRadiusBlocks, tipRadiusBlocks,
                    animationTicks, layerPhaseRadians, radiusWaveScale, beamLengthBlocks);
            float startAlong = beamLengthBlocks * startProgress;
            float endAlong = beamLengthBlocks * endProgress;
            // 世界空间每 6 方块一个周期，减时间项让纹峰从口向远端流动。
            float startV = startAlong / FLOW_WAVELENGTH_BLOCKS - scrollV;
            float endV = endAlong / FLOW_WAVELENGTH_BLOCKS - scrollV;
            Vec3 startCenter = forwardAxis.scale(startAlong);
            Vec3 endCenter = forwardAxis.scale(endAlong);
            int startAlpha = depthProxy ? alpha : shellAlpha(alpha, startProgress, beamLengthBlocks, animationTicks, layerPhaseRadians);
            int endAlpha = depthProxy ? alpha : shellAlpha(alpha, endProgress, beamLengthBlocks, animationTicks, layerPhaseRadians);

            for (int sideIndex = 0; sideIndex < sideCount; sideIndex++) {
                float startAngle = (float) (Math.PI * 2.0 * sideIndex / sideCount);
                float endAngle = (float) (Math.PI * 2.0 * (sideIndex + 1) / sideCount);
                float startU = sideIndex / (float) sideCount;
                float endU = (sideIndex + 1) / (float) sideCount;

                float startDensityA = angularDensity(startAngle, startAlong, animationTicks, layerPhaseRadians);
                float startDensityB = angularDensity(endAngle, startAlong, animationTicks, layerPhaseRadians);
                float endDensityA = angularDensity(startAngle, endAlong, animationTicks, layerPhaseRadians);
                float endDensityB = angularDensity(endAngle, endAlong, animationTicks, layerPhaseRadians);

                if (!depthProxy
                        && startDensityA < hardVoidThreshold
                        && startDensityB < hardVoidThreshold
                        && endDensityA < hardVoidThreshold
                        && endDensityB < hardVoidThreshold) {
                    continue;
                }

                float startRadiusA = startRadius * radiusScaleFromDensity(startDensityA, hardVoidThreshold);
                float startRadiusB = startRadius * radiusScaleFromDensity(startDensityB, hardVoidThreshold);
                float endRadiusA = endRadius * radiusScaleFromDensity(endDensityA, hardVoidThreshold);
                float endRadiusB = endRadius * radiusScaleFromDensity(endDensityB, hardVoidThreshold);

                Vec3 startA = ringPoint(startCenter, rightAxis, upAxis, startRadiusA, startAngle);
                Vec3 startB = ringPoint(startCenter, rightAxis, upAxis, startRadiusB, endAngle);
                Vec3 endA = ringPoint(endCenter, rightAxis, upAxis, endRadiusA, startAngle);
                Vec3 endB = ringPoint(endCenter, rightAxis, upAxis, endRadiusB, endAngle);

                putVertex(consumer, poseMatrix, startA, startU, startV, red, green, blue,
                        depthProxy ? startAlpha : densityAlpha(startAlpha, startDensityA, hardVoidThreshold));
                putVertex(consumer, poseMatrix, startB, endU, startV, red, green, blue,
                        depthProxy ? startAlpha : densityAlpha(startAlpha, startDensityB, hardVoidThreshold));
                putVertex(consumer, poseMatrix, endB, endU, endV, red, green, blue,
                        depthProxy ? endAlpha : densityAlpha(endAlpha, endDensityB, hardVoidThreshold));
                putVertex(consumer, poseMatrix, endA, startU, endV, red, green, blue,
                        depthProxy ? endAlpha : densityAlpha(endAlpha, endDensityA, hardVoidThreshold));
            }
        }
    }

    /**
     * 沿喷流轴的错层透明片：两片正交，径向微错位，斜视时提供体积视差。
     * 对应 skill 的 sheet 层；亮层应画在暗层外侧（更大 halfWidth）。
     */
    public static void renderDepthSheets(
            PoseStack poseStack,
            VertexConsumer consumer,
            Vec3 forwardAxis,
            Vec3 rightAxis,
            Vec3 upAxis,
            float beamLengthBlocks,
            float halfWidthBlocks,
            int colorArgb,
            float animationTicks,
            float layerPhaseRadians,
            float scrollCyclesPerTick
    ) {
        Matrix4f poseMatrix = poseStack.last().pose();
        int red = unpackRed(colorArgb);
        int green = unpackGreen(colorArgb);
        int blue = unpackBlue(colorArgb);
        int alpha = unpackAlpha(colorArgb);
        float scrollV = animationTicks * FLOW_SPEED_BLOCKS_PER_TICK / FLOW_WAVELENGTH_BLOCKS;
        int segmentCount = Mth.clamp(CometAzurFx.JET_BEAM_CYLINDER_RING_COUNT, 3, MAX_RING_COUNT);

        for (int sheetIndex = 0; sheetIndex < 2; sheetIndex++) {
            Vec3 lateralAxis = sheetIndex == 0 ? rightAxis : upAxis;
            Vec3 depthAxis = sheetIndex == 0 ? upAxis : rightAxis;
            float depthSign = sheetIndex == 0 ? 1.0f : -1.0f;
            float depthBlocks = SHEET_DEPTH_OFFSET_BLOCKS * depthSign
                    * (1.0f + 0.35f * Mth.sin(animationTicks * 0.07f + layerPhaseRadians + sheetIndex));

            for (int segmentIndex = 0; segmentIndex < segmentCount - 1; segmentIndex++) {
                float startProgress = segmentIndex / (float) (segmentCount - 1);
                float endProgress = (segmentIndex + 1) / (float) (segmentCount - 1);
                float startAlong = beamLengthBlocks * startProgress;
                float endAlong = beamLengthBlocks * endProgress;
                float startWidth = halfWidthBlocks * sheetWidthScale(startProgress, animationTicks, layerPhaseRadians);
                float endWidth = halfWidthBlocks * sheetWidthScale(endProgress, animationTicks, layerPhaseRadians);
                float startV = startAlong / FLOW_WAVELENGTH_BLOCKS - scrollV + layerPhaseRadians * 0.08f;
                float endV = endAlong / FLOW_WAVELENGTH_BLOCKS - scrollV + layerPhaseRadians * 0.08f;
                int startAlpha = sheetAlpha(alpha, startProgress, animationTicks, layerPhaseRadians);
                int endAlpha = sheetAlpha(alpha, endProgress, animationTicks, layerPhaseRadians);

                Vec3 startCenter = forwardAxis.scale(startAlong).add(depthAxis.scale(depthBlocks));
                Vec3 endCenter = forwardAxis.scale(endAlong).add(depthAxis.scale(depthBlocks));
                Vec3 startLeft = startCenter.add(lateralAxis.scale(-startWidth));
                Vec3 startRight = startCenter.add(lateralAxis.scale(startWidth));
                Vec3 endLeft = endCenter.add(lateralAxis.scale(-endWidth));
                Vec3 endRight = endCenter.add(lateralAxis.scale(endWidth));

                putVertex(consumer, poseMatrix, startLeft, 0.0f, startV, red, green, blue, startAlpha);
                putVertex(consumer, poseMatrix, startRight, 1.0f, startV, red, green, blue, startAlpha);
                putVertex(consumer, poseMatrix, endRight, 1.0f, endV, red, green, blue, endAlpha);
                putVertex(consumer, poseMatrix, endLeft, 0.0f, endV, red, green, blue, endAlpha);
            }
        }
    }

    /**
     * 口部 UV 圆球。极轴沿喷流朝向，赤道对齐圆管第一圈。
     */
    public static void renderOriginSphere(
            PoseStack poseStack,
            VertexConsumer consumer,
            Vec3 forwardAxis,
            Vec3 rightAxis,
            Vec3 upAxis,
            float radiusBlocks,
            int colorArgb
    ) {
        int stackCount = Mth.clamp(CometAzurFx.JET_BEAM_SPHERE_STACK_COUNT, 4, 10);
        int sliceCount = Mth.clamp(CometAzurFx.JET_BEAM_SPHERE_SLICE_COUNT, 6, 16);
        Matrix4f poseMatrix = poseStack.last().pose();
        int red = unpackRed(colorArgb);
        int green = unpackGreen(colorArgb);
        int blue = unpackBlue(colorArgb);
        int alpha = unpackAlpha(colorArgb);

        for (int stackIndex = 0; stackIndex < stackCount; stackIndex++) {
            float startPhi = (float) (Math.PI * stackIndex / stackCount);
            float endPhi = (float) (Math.PI * (stackIndex + 1) / stackCount);
            float startV = stackIndex / (float) stackCount;
            float endV = (stackIndex + 1) / (float) stackCount;

            for (int sliceIndex = 0; sliceIndex < sliceCount; sliceIndex++) {
                float startTheta = (float) (Math.PI * 2.0 * sliceIndex / sliceCount);
                float endTheta = (float) (Math.PI * 2.0 * (sliceIndex + 1) / sliceCount);
                float startU = sliceIndex / (float) sliceCount;
                float endU = (sliceIndex + 1) / (float) sliceCount;

                Vec3 southWest = spherePoint(forwardAxis, rightAxis, upAxis, radiusBlocks, startPhi, startTheta);
                Vec3 southEast = spherePoint(forwardAxis, rightAxis, upAxis, radiusBlocks, startPhi, endTheta);
                Vec3 northEast = spherePoint(forwardAxis, rightAxis, upAxis, radiusBlocks, endPhi, endTheta);
                Vec3 northWest = spherePoint(forwardAxis, rightAxis, upAxis, radiusBlocks, endPhi, startTheta);

                putVertex(consumer, poseMatrix, southWest, startU, startV, red, green, blue, alpha);
                putVertex(consumer, poseMatrix, southEast, endU, startV, red, green, blue, alpha);
                putVertex(consumer, poseMatrix, northEast, endU, endV, red, green, blue, alpha);
                putVertex(consumer, poseMatrix, northWest, startU, endV, red, green, blue, alpha);
            }
        }
    }

    /** 相机朝向柔光斑，把网格球轮廓收圆。 */
    public static void renderOriginGlowBillboard(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Quaternionf cameraOrientation,
            float radiusBlocks,
            int colorArgb
    ) {
        poseStack.pushPose();
        poseStack.mulPose(cameraOrientation);
        poseStack.scale(radiusBlocks, radiusBlocks, radiusBlocks);
        VertexConsumer consumer = bufferSource.getBuffer(CometAzurJetRenderTypes.ORIGIN_GLOW);
        Matrix4f poseMatrix = poseStack.last().pose();
        int red = unpackRed(colorArgb);
        int green = unpackGreen(colorArgb);
        int blue = unpackBlue(colorArgb);
        int alpha = unpackAlpha(colorArgb);
        putLocalQuad(consumer, poseMatrix, red, green, blue, alpha);
        poseStack.popPose();
    }

    /**
     * 固定预算随流闪星。首尾渐隐隐藏循环跳变；复用柔光贴图，不追加粒子。
     */
    public static void renderFlowStars(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Quaternionf cameraOrientation,
            Vec3 forwardAxis,
            Vec3 rightAxis,
            Vec3 upAxis,
            float beamLengthBlocks,
            float radiusBlocks,
            float animationTicks
    ) {
        int starCount = Mth.clamp(Mth.ceil(beamLengthBlocks * 0.8f), 1, FLOW_STAR_COUNT);
        for (int starIndex = 0; starIndex < starCount; starIndex++) {
            float seedUnit = (starIndex * 0.61803398875f) % 1.0f;
            float progress = (seedUnit + animationTicks * 0.42f / Math.max(1.0f, beamLengthBlocks)) % 1.0f;
            float envelope = Mth.sin(progress * Mth.PI);
            float angleRadians = starIndex * 2.399963f + animationTicks * 0.03f;
            float orbitRadius = radiusBlocks * (0.38f + 1.14f * ((starIndex * 0.381966f) % 1.0f));
            Vec3 center = forwardAxis.scale(beamLengthBlocks * progress)
                    .add(rightAxis.scale(orbitRadius * Mth.cos(angleRadians)))
                    .add(upAxis.scale(orbitRadius * Mth.sin(angleRadians)));
            // 闪星亮灭包络跟随其沿程行波相位（随流向外走），不与全局慢脉冲同相，避免整束星星一起眨眼。
            float twinkle = 0.30f + 0.70f * (float) Math.pow(0.5f
                    + 0.5f * Mth.sin(flowPhase(beamLengthBlocks * progress, animationTicks) + starIndex * 1.73f), 3.0);
            int alpha = (int) (240.0f * envelope * twinkle);
            // 多数走 GLOW 青白，少量 CYAN 点缀，避免洗成纯白塑料。
            int color = (alpha << 24) | (starIndex % 5 == 0 ? 0x1D81A9 : 0x82C0C8);
            float radius = FLOW_STAR_RADIUS_BLOCKS * (0.70f + seedUnit) * envelope;
            radius = Math.min(radius, beamLengthBlocks * Math.min(progress, 1.0f - progress) / 3.0f);
            poseStack.pushPose();
            poseStack.translate(center.x, center.y, center.z);
            renderOriginGlowBillboard(poseStack, bufferSource, cameraOrientation, radius, color);
            if (starIndex % 5 == 0) {
                poseStack.pushPose();
                poseStack.mulPose(cameraOrientation);
                poseStack.scale(radius * 2.6f, radius * 0.28f, radius);
                VertexConsumer consumer = bufferSource.getBuffer(CometAzurJetRenderTypes.ORIGIN_GLOW);
                putLocalQuad(consumer, poseStack.last().pose(),
                        unpackRed(color), unpackGreen(color), unpackBlue(color), alpha);
                poseStack.scale(0.12f, 8.5f, 1.0f);
                putLocalQuad(consumer, poseStack.last().pose(),
                        unpackRed(color), unpackGreen(color), unpackBlue(color), alpha);
                poseStack.popPose();
            }
            poseStack.popPose();
        }
    }

    /** 暗层 / 亮层默认扰动振幅，供 Renderer 选用。 */
    public static float darkRadiusWaveScale() {
        return DARK_RADIUS_WAVE_SCALE;
    }

    public static float emissionRadiusWaveScale() {
        return EMISSION_RADIUS_WAVE_SCALE;
    }

    public static float flowScrollCyclesPerTick() {
        return FLOW_SCROLL_CYCLES_PER_TICK;
    }

    /**
     * 角向密度 0.15~1。硬阈值以下开洞；高密度扇区更实。
     * 三瓣主结构 + 细纹，避免均匀管壁。
     */
    private static float angularDensity(float angleRadians, float alongBlocks, float animationTicks, float phaseRadians) {
        float spin = animationTicks * ANGULAR_SPIN_RADIANS_PER_TICK;
        float primary = 0.5f + 0.5f * Mth.sin(angleRadians * 3.0f + flowPhase(alongBlocks, animationTicks) - spin + phaseRadians);
        float secondary = 0.5f + 0.5f * Mth.sin(angleRadians * 7.0f + flowPhase(alongBlocks, animationTicks) * 1.7f + spin * 1.4f + phaseRadians * 1.6f);
        return Mth.clamp(0.15f + 0.55f * primary + 0.30f * secondary, 0.0f, 1.0f);
    }

    private static float radiusScaleFromDensity(float density, float hardVoidThreshold) {
        if (density < hardVoidThreshold) {
            return 0.72f + 0.18f * (density / Math.max(0.001f, hardVoidThreshold));
        }
        return 0.88f + 0.16f * density;
    }

    private static int densityAlpha(int alpha, float density, float hardVoidThreshold) {
        // 阈值两侧必须连续：旧写法在阈值处从 0.12 跳到 0.55，角向密度逐帧越界时会整扇闪烁/跳变。
        // 阈值以下线性压暗到 0（仍保留整扇全低才剔除的硬开洞），以上平滑抬到满亮脊。
        if (density < hardVoidThreshold) {
            return (int) (alpha * 0.45f * (density / Math.max(0.001f, hardVoidThreshold)));
        }
        float lifted = 0.45f + 0.55f * ((density - hardVoidThreshold) / Math.max(0.001f, 1.0f - hardVoidThreshold));
        return (int) (alpha * lifted);
    }

    private static float shellRadius(
            float progress,
            float mouthRadius,
            float tipRadius,
            float animationTicks,
            float phaseRadians,
            float radiusWaveScale, float beamLengthBlocks
    ) {
        float wave = Mth.sin(flowPhase(progress * beamLengthBlocks, animationTicks) + phaseRadians)
                + 0.40f * Mth.sin(flowPhase(progress * beamLengthBlocks, animationTicks) * 1.7f + phaseRadians * 1.7f);
        float taper = Mth.lerp(Mth.clamp((progress - 0.90f) / 0.10f, 0.0f, 1.0f), 1.0f, 0.28f);
        return Mth.lerp(progress, mouthRadius, tipRadius) * (1.0f + radiusWaveScale * wave) * taper;
    }

    private static int shellAlpha(int alpha, float progress, float beamLengthBlocks, float animationTicks, float phaseRadians) {
        float flow = 0.72f + 0.28f * Mth.sin(flowPhase(progress * beamLengthBlocks, animationTicks) + phaseRadians);
        // 口部从 0 平滑淡入，消除喷口处露出的平整圆环切口；短束按比例缩短淡入段。
        float mouthFadeBlocks = Math.min(MOUTH_FADE_IN_BLOCKS, beamLengthBlocks * 0.35f);
        float entrance = smoothUnit(progress * beamLengthBlocks / Math.max(0.001f, mouthFadeBlocks));
        float exit = Mth.clamp((1.0f - progress) / 0.14f, 0.0f, 1.0f);
        return (int) (alpha * flow * entrance * exit);
    }

    private static float sheetWidthScale(float progress, float animationTicks, float phaseRadians) {
        float breath = 1.0f + 0.12f * Mth.sin(progress * 18.0f - animationTicks * 0.14f + phaseRadians);
        float tip = Mth.lerp(Mth.clamp((progress - 0.86f) / 0.14f, 0.0f, 1.0f), 1.0f, 0.35f);
        return breath * tip;
    }

    private static int sheetAlpha(int alpha, float progress, float animationTicks, float phaseRadians) {
        float pulse = 0.70f + 0.30f * Mth.sin(progress * 22.0f - animationTicks * 0.18f + phaseRadians);
        float entrance = Mth.lerp(Mth.clamp(progress * 8.0f, 0.0f, 1.0f), 0.40f, 1.0f);
        float exit = Mth.clamp((1.0f - progress) / 0.18f, 0.0f, 1.0f);
        return (int) (alpha * pulse * entrance * exit);
    }

    private static Vec3 ringPoint(Vec3 center, Vec3 rightAxis, Vec3 upAxis, float radiusBlocks, float angleRadians) {
        double cosineAngle = Math.cos(angleRadians);
        double sineAngle = Math.sin(angleRadians);
        return center
                .add(rightAxis.scale(radiusBlocks * cosineAngle))
                .add(upAxis.scale(radiusBlocks * sineAngle));
    }

    private static Vec3 spherePoint(
            Vec3 forwardAxis,
            Vec3 rightAxis,
            Vec3 upAxis,
            float radiusBlocks,
            float phiRadians,
            float thetaRadians
    ) {
        double sinPhi = Math.sin(phiRadians);
        double cosPhi = Math.cos(phiRadians);
        double cosTheta = Math.cos(thetaRadians);
        double sinTheta = Math.sin(thetaRadians);
        return forwardAxis.scale(radiusBlocks * cosPhi)
                .add(rightAxis.scale(radiusBlocks * sinPhi * cosTheta))
                .add(upAxis.scale(radiusBlocks * sinPhi * sinTheta));
    }

    private static void putLocalQuad(VertexConsumer consumer, Matrix4f poseMatrix, int red, int green, int blue, int alpha) {
        putVertex(consumer, poseMatrix, new Vec3(-1.0, -1.0, 0.0), 0.0f, 1.0f, red, green, blue, alpha);
        putVertex(consumer, poseMatrix, new Vec3(1.0, -1.0, 0.0), 1.0f, 1.0f, red, green, blue, alpha);
        putVertex(consumer, poseMatrix, new Vec3(1.0, 1.0, 0.0), 1.0f, 0.0f, red, green, blue, alpha);
        putVertex(consumer, poseMatrix, new Vec3(-1.0, 1.0, 0.0), 0.0f, 0.0f, red, green, blue, alpha);
    }

    private static void putVertex(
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
        consumer.vertex(poseMatrix, (float) localPosition.x, (float) localPosition.y, (float) localPosition.z)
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
        return Mth.clamp((argb >> 24) & 0xFF, 0, 255);
    }
}
