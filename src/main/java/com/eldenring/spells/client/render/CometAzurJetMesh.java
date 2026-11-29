package com.eldenring.spells.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import com.eldenring.spells.particle.cometazur.CometAzurFx;

/**
 * 彗星亚兹勒喷流几何：口部 UV 圆球 + 行波星云壳与细碎星尘。
 * <p>
 * 顶点都在喷流口局部坐标里（PoseStack 原点已是实体/喷流口）。
 * 圆管半径沿程插值；贴图 U 只采样 {@code trail_beam} 中间亮带，避免绕一圈出现暗缝。
 */
public final class CometAzurJetMesh {

    /**
     * {@code trail_beam.png} 水平亮核大约在 U=0.5。绕圆周只扫这一小段，管壁才均匀发亮。
     */
    private static final float CYLINDER_TEXTURE_U_MIN = 0.40f;
    private static final float CYLINDER_TEXTURE_U_MAX = 0.60f;

    /** 环/边上限（无单位）；调大增加轮廓平滑度与顶点开销。 */
    private static final int MAX_RING_COUNT = 32;
    private static final int MAX_SIDE_COUNT = 16;
    /** 相对半径扰动（无单位）；调大使轮廓更起伏，过大会使层间相交。 */
    private static final float SHELL_RADIUS_WAVE_SCALE = 0.085f;
    /** 行波速度（弧度/tick）；调大使沿程明暗流纹向远端移动更快。 */
    private static final float FLOW_PHASE_RADIANS_PER_TICK = 0.16f;
    /** 每束网格闪星数（颗）；固定预算，不追加粒子，调大增加星空密度。 */
    private static final int FLOW_STAR_COUNT = 24;
    /** 闪星半径（方块）；调大使星尘更显眼。 */
    private static final float FLOW_STAR_RADIUS_BLOCKS = 0.045f;

    private CometAzurJetMesh() {
    }

    /**
     * 画一层动态星云壳：基础半径口→尖插值，叠加行波与旋转密度，并在末端渐隐。
     */
    public static void renderCylinderLayer(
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
            boolean depthProxy
    ) {
        int sideCount = Mth.clamp(CometAzurFx.JET_BEAM_CYLINDER_SIDE_COUNT, 6, MAX_SIDE_COUNT);
        int ringCount = Mth.clamp(CometAzurFx.JET_BEAM_CYLINDER_RING_COUNT, 3, MAX_RING_COUNT);
        Matrix4f poseMatrix = poseStack.last().pose();
        int red = unpackRed(colorArgb);
        int green = unpackGreen(colorArgb);
        int blue = unpackBlue(colorArgb);
        int alpha = unpackAlpha(colorArgb);
        float mouthTextureV = CometAzurFx.JET_BEAM_TEXTURE_MOUTH_V;
        float tipTextureV = CometAzurFx.JET_BEAM_TEXTURE_TIP_V;

        for (int ringIndex = 0; ringIndex < ringCount - 1; ringIndex++) {
            float startProgress = ringIndex / (float) (ringCount - 1);
            float endProgress = (ringIndex + 1) / (float) (ringCount - 1);
            float startRadiusBlocks = shellRadius(startProgress, mouthRadiusBlocks, tipRadiusBlocks, animationTicks, layerPhaseRadians);
            float endRadiusBlocks = shellRadius(endProgress, mouthRadiusBlocks, tipRadiusBlocks, animationTicks, layerPhaseRadians);
            float startAlongBlocks = beamLengthBlocks * startProgress;
            float endAlongBlocks = beamLengthBlocks * endProgress;
            float startV = Mth.lerp(startProgress, mouthTextureV, tipTextureV);
            float endV = Mth.lerp(endProgress, mouthTextureV, tipTextureV);
            Vec3 startCenter = forwardAxis.scale(startAlongBlocks);
            Vec3 endCenter = forwardAxis.scale(endAlongBlocks);
            // 代理保持原 alpha 阈值；只在颜色层上做首尾渐隐与流动明暗。
            int startAlpha = depthProxy ? alpha : shellAlpha(alpha, startProgress, animationTicks, layerPhaseRadians);
            int endAlpha = depthProxy ? alpha : shellAlpha(alpha, endProgress, animationTicks, layerPhaseRadians);

            for (int sideIndex = 0; sideIndex < sideCount; sideIndex++) {
                float startAngleRadians = (float) (Math.PI * 2.0 * sideIndex / sideCount);
                float endAngleRadians = (float) (Math.PI * 2.0 * (sideIndex + 1) / sideCount);
                float startU = Mth.lerp(sideIndex / (float) sideCount, CYLINDER_TEXTURE_U_MIN, CYLINDER_TEXTURE_U_MAX);
                float endU = Mth.lerp((sideIndex + 1) / (float) sideCount, CYLINDER_TEXTURE_U_MIN, CYLINDER_TEXTURE_U_MAX);

                // 圆周密度也随轴向相位旋转，打散均匀管壁；两端共用函数保证接缝连续。
                float startDensityA = angularDensity(startAngleRadians, startProgress, animationTicks, layerPhaseRadians);
                float startDensityB = angularDensity(endAngleRadians, startProgress, animationTicks, layerPhaseRadians);
                float endDensityA = angularDensity(startAngleRadians, endProgress, animationTicks, layerPhaseRadians);
                float endDensityB = angularDensity(endAngleRadians, endProgress, animationTicks, layerPhaseRadians);
                Vec3 startA = ringPoint(startCenter, rightAxis, upAxis, startRadiusBlocks * (0.94f + 0.09f * startDensityA), startAngleRadians);
                Vec3 startB = ringPoint(startCenter, rightAxis, upAxis, startRadiusBlocks * (0.94f + 0.09f * startDensityB), endAngleRadians);
                Vec3 endA = ringPoint(endCenter, rightAxis, upAxis, endRadiusBlocks * (0.94f + 0.09f * endDensityA), startAngleRadians);
                Vec3 endB = ringPoint(endCenter, rightAxis, upAxis, endRadiusBlocks * (0.94f + 0.09f * endDensityB), endAngleRadians);

                putVertex(consumer, poseMatrix, startA, startU, startV, red, green, blue, depthProxy ? startAlpha : (int) (startAlpha * startDensityA));
                putVertex(consumer, poseMatrix, startB, endU, startV, red, green, blue, depthProxy ? startAlpha : (int) (startAlpha * startDensityB));
                putVertex(consumer, poseMatrix, endB, endU, endV, red, green, blue, depthProxy ? endAlpha : (int) (endAlpha * endDensityB));
                putVertex(consumer, poseMatrix, endA, startU, endV, red, green, blue, depthProxy ? endAlpha : (int) (endAlpha * endDensityA));
            }
        }
    }

    /**
     * 口部 UV 圆球。极轴沿喷流朝向，赤道正好对上圆管第一圈。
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
            float startV = Mth.lerp(stackIndex / (float) stackCount, 0.08f, 0.45f);
            float endV = Mth.lerp((stackIndex + 1) / (float) stackCount, 0.08f, 0.45f);

            for (int sliceIndex = 0; sliceIndex < sliceCount; sliceIndex++) {
                float startTheta = (float) (Math.PI * 2.0 * sliceIndex / sliceCount);
                float endTheta = (float) (Math.PI * 2.0 * (sliceIndex + 1) / sliceCount);
                float startU = Mth.lerp(sliceIndex / (float) sliceCount, CYLINDER_TEXTURE_U_MIN, CYLINDER_TEXTURE_U_MAX);
                float endU = Mth.lerp((sliceIndex + 1) / (float) sliceCount, CYLINDER_TEXTURE_U_MIN, CYLINDER_TEXTURE_U_MAX);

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

    /**
     * 口部相机朝向光晕。圆球网格负责体积，这一层用圆形光斑把轮廓收成球。
     */
    public static void renderOriginGlowBillboard(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            org.joml.Quaternionf cameraOrientation,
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

    /** 螺旋状密度（无单位，0.38~1）；低密度扇区使内部光纹露出而不是封闭圆管。 */
    private static float angularDensity(float angleRadians, float progress, float animationTicks, float phaseRadians) {
        return 0.69f + 0.31f * Mth.sin(angleRadians * 3.0f + progress * 18.0f
                - animationTicks * 0.11f + phaseRadians);
    }

    /** 独立层相位的双行波半径，尾端收束在同步长度内。 */
    private static float shellRadius(float progress, float mouthRadius, float tipRadius,
                                     float animationTicks, float phaseRadians) {
        float wave = Mth.sin(progress * 22.0f - animationTicks * FLOW_PHASE_RADIANS_PER_TICK + phaseRadians)
                + 0.45f * Mth.sin(progress * 39.0f + animationTicks * 0.09f + phaseRadians * 1.7f);
        float taper = Mth.lerp(Mth.clamp((progress - 0.92f) / 0.08f, 0.0f, 1.0f), 1.0f, 0.32f);
        return Mth.lerp(progress, mouthRadius, tipRadius) * (1.0f + SHELL_RADIUS_WAVE_SCALE * wave) * taper;
    }

    /** 起点接入、末段渐隐，明暗行波只改变视觉，不触碰法术时序。 */
    private static int shellAlpha(int alpha, float progress, float animationTicks, float phaseRadians) {
        float flow = 0.76f + 0.24f * Mth.sin(progress * 30.0f
                - animationTicks * FLOW_PHASE_RADIANS_PER_TICK + phaseRadians);
        float entrance = Mth.lerp(Mth.clamp(progress * 12.0f, 0.0f, 1.0f), 0.65f, 1.0f);
        float exit = Mth.clamp((1.0f - progress) / 0.16f, 0.0f, 1.0f);
        return (int) (alpha * flow * entrance * exit);
    }

    /** 固定预算的随流闪星，首尾渐隐隐藏循环跳变；复用柔光贴图，不追加粒子。 */
    public static void renderFlowStars(PoseStack poseStack, MultiBufferSource bufferSource,
                                       org.joml.Quaternionf cameraOrientation, Vec3 forwardAxis,
                                       Vec3 rightAxis, Vec3 upAxis, float beamLengthBlocks,
                                       float radiusBlocks, float animationTicks) {
        for (int starIndex = 0; starIndex < FLOW_STAR_COUNT; starIndex++) {
            float seedUnit = (starIndex * 0.61803398875f) % 1.0f;
            float progress = (seedUnit + animationTicks * 0.36f / Math.max(1.0f, beamLengthBlocks)) % 1.0f;
            float envelope = Mth.sin(progress * Mth.PI);
            float angleRadians = starIndex * 2.399963f + animationTicks * 0.025f;
            float orbitRadius = radiusBlocks * (0.22f + 0.68f * ((starIndex * 0.381966f) % 1.0f));
            Vec3 center = forwardAxis.scale(beamLengthBlocks * progress)
                    .add(rightAxis.scale(orbitRadius * Mth.cos(angleRadians)))
                    .add(upAxis.scale(orbitRadius * Mth.sin(angleRadians)));
            float twinkle = 0.35f + 0.65f * (float) Math.pow(0.5f
                    + 0.5f * Mth.sin(animationTicks * 0.28f + starIndex * 1.73f), 3.0);
            int alpha = (int) (235.0f * envelope * twinkle);
            int color = (alpha << 24) | (starIndex % 7 == 0 ? 0xCEB9FF : 0xB2EEFF);
            // 端点余量同时约束星芒轴向投影，避免光点越过同步束长。
            float radius = FLOW_STAR_RADIUS_BLOCKS * (0.75f + seedUnit) * envelope;
            radius = Math.min(radius, beamLengthBlocks * Math.min(progress, 1.0f - progress) / 3.0f);
            poseStack.pushPose();
            poseStack.translate(center.x, center.y, center.z);
            renderOriginGlowBillboard(poseStack, bufferSource, cameraOrientation, radius, color);
            if (starIndex % 6 == 0) {
                poseStack.pushPose();
                poseStack.mulPose(cameraOrientation);
                poseStack.scale(radius * 2.4f, radius * 0.30f, radius);
                VertexConsumer consumer = bufferSource.getBuffer(CometAzurJetRenderTypes.ORIGIN_GLOW);
                putLocalQuad(consumer, poseStack.last().pose(), unpackRed(color), unpackGreen(color), unpackBlue(color), alpha);
                poseStack.scale(0.125f, 8.0f, 1.0f);
                putLocalQuad(consumer, poseStack.last().pose(), unpackRed(color), unpackGreen(color), unpackBlue(color), alpha);
                poseStack.popPose();
            }
            poseStack.popPose();
        }
    }

    private static Vec3 ringPoint(
            Vec3 center,
            Vec3 rightAxis,
            Vec3 upAxis,
            float radiusBlocks,
            float angleRadians
    ) {
        double cosineAngle = Math.cos(angleRadians);
        double sineAngle = Math.sin(angleRadians);
        return center
                .add(rightAxis.scale(radiusBlocks * cosineAngle))
                .add(upAxis.scale(radiusBlocks * sineAngle));
    }

    /**
     * {@code phi=0} 朝喷流前方，{@code phi=π/2} 在口部赤道（圆管接口）。
     */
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

    private static void putLocalQuad(
            VertexConsumer consumer,
            Matrix4f poseMatrix,
            int red,
            int green,
            int blue,
            int alpha
    ) {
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
        return Mth.clamp((argb >> 24) & 0xFF, 0, 255);
    }
}
