package com.eldenring.spells.client.render.glintstone;

import com.eldenring.spells.client.render.ProjectileOrientation;
import com.eldenring.spells.client.render.ShaderDepthProxy;
import com.eldenring.spells.entity.GlintstoneVisualStyle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * 可复用的辉石「彗星头」绘制器：立体晶核 + 朝向相机的青色光晕。
 * <p>
 * 其它辉石弹道只需 bake {@link GlintstoneCometModels#COMET_HEAD_LAYER}（或帚星刺簇层），
 * 再调用 {@link #render(Entity, float, PoseStack, MultiBufferSource, ModelPart, EntityRenderDispatcher, GlintstoneVisualStyle)}。
 */
public final class GlintstoneCometHeadDrawer {
    /**
     * 弹头亮度完成缓入所需时间，单位：tick；调大可让出射闪光更柔和但持续更久，调小则更快恢复完整亮度。
     */
    private static final float LAUNCH_BRIGHTNESS_RAMP_TICKS = 4.5f;

    /**
     * 出射瞬间保留的最低亮度比例；调低会减弱首帧强光，调高则让弹头更早显形。
     */
    private static final float LAUNCH_MINIMUM_BRIGHTNESS_FACTOR = 0.18f;

    private GlintstoneCometHeadDrawer() {
    }

    public static void render(
            Entity entity,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            ModelPart cometBodyRoot,
            EntityRenderDispatcher entityRenderDispatcher,
            GlintstoneVisualStyle visualStyle
    ) {
        float brightnessFactor = launchBrightnessFactor(entity, partialTicks);
        renderCrystalBody(entity, partialTicks, poseStack, bufferSource, cometBodyRoot, visualStyle, brightnessFactor);
        renderCameraFacingGlow(entity, partialTicks, poseStack, bufferSource, entityRenderDispatcher, visualStyle, brightnessFactor);
        renderFlightAlignedGlow(entity, partialTicks, poseStack, bufferSource, visualStyle, brightnessFactor);
    }

    /**
     * 按显式方向绘制彗星头。旋飞魔砾的单颗切向速度与中心实体速度不同，必须用本入口，
     * 否则晶核会朝中心轴、光轨却朝切线，视觉上就会“彗星歪了”。
     */
    public static void renderAlongDirection(
            Entity entity,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            ModelPart cometBodyRoot,
            EntityRenderDispatcher entityRenderDispatcher,
            GlintstoneVisualStyle visualStyle,
            Vec3 flightDirectionWorld
    ) {
        float brightnessFactor = launchBrightnessFactor(entity, partialTicks);
        renderCrystalBodyAlongDirection(
                poseStack,
                bufferSource,
                cometBodyRoot,
                visualStyle,
                flightDirectionWorld,
                entity.tickCount + partialTicks,
                brightnessFactor
        );
        renderCameraFacingGlow(entity, partialTicks, poseStack, bufferSource, entityRenderDispatcher, visualStyle, brightnessFactor);
        renderFlightAlignedGlowAlongDirection(
                poseStack,
                bufferSource,
                visualStyle,
                flightDirectionWorld,
                entity.tickCount + partialTicks,
                brightnessFactor
        );
    }

    /**
     * 沿速度方向画立体晶核（尖端朝前）。
     */
    private static void renderCrystalBody(
            Entity entity,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            ModelPart cometBodyRoot,
            GlintstoneVisualStyle visualStyle,
            float brightnessFactor
    ) {
        poseStack.pushPose();
        ProjectileOrientation.alignPoseToDeltaMovement(poseStack, entity, partialTicks);
        applyBodyScaleAndSpin(poseStack, visualStyle, entity.tickCount + partialTicks);
        renderCrystalMesh(poseStack, bufferSource, cometBodyRoot, visualStyle, brightnessFactor);
        poseStack.popPose();
    }

    /**
     * 沿传入世界方向画立体晶核；与连续光轨共用同一方向计算。
     */
    private static void renderCrystalBodyAlongDirection(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            ModelPart cometBodyRoot,
            GlintstoneVisualStyle visualStyle,
            Vec3 flightDirectionWorld,
            float animationTicks,
            float brightnessFactor
    ) {
        poseStack.pushPose();
        ProjectileOrientation.alignPoseToDirection(poseStack, flightDirectionWorld);
        applyBodyScaleAndSpin(poseStack, visualStyle, animationTicks);
        renderCrystalMesh(poseStack, bufferSource, cometBodyRoot, visualStyle, brightnessFactor);
        poseStack.popPose();
    }

    /**
     * 径向 / 轴向缩放；帚星再绕飞行轴慢转，让侧面也能看见刺。
     */
    private static void applyBodyScaleAndSpin(PoseStack poseStack, GlintstoneVisualStyle visualStyle, float animationTicks) {
        poseStack.scale(
                visualStyle.bodyScaleRadial(),
                visualStyle.bodyScaleRadial(),
                visualStyle.bodyScaleAlongFlight()
        );
        if (visualStyle.clusterSpinDegreesPerTick() != 0.0f) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(animationTicks * visualStyle.clusterSpinDegreesPerTick()));
        }
    }

    private static void renderCrystalMesh(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            ModelPart cometBodyRoot,
            GlintstoneVisualStyle visualStyle,
            float brightnessFactor
    ) {
        VertexConsumer bodyConsumer = bufferSource.getBuffer(
                ShaderDepthProxy.solidEmissive(visualStyle.bodyTexture())
        );
        if (visualStyle.usesSpikedCrystalCluster()) {
            renderPartWithArgb(
                    cometBodyRoot.getChild(GlintstoneCometModels.SPIKED_CLUSTER_CORE_PART),
                    poseStack, bodyConsumer, scaleColorAlpha(visualStyle.coreColorArgb(), brightnessFactor)
            );
            renderPartWithArgb(
                    cometBodyRoot.getChild(GlintstoneCometModels.SPIKED_CLUSTER_SPIKES_PART),
                    poseStack, bodyConsumer, scaleColorAlpha(visualStyle.spikeColorArgb(), brightnessFactor)
            );
            return;
        }
        renderPartWithArgb(cometBodyRoot, poseStack, bodyConsumer, scaleColorAlpha(visualStyle.coreColorArgb(), brightnessFactor));
    }

    /**
     * 相机朝向的柔光晕：内层亮核 + 外层更大的自发光晕。
     * 沿飞行拉伸时略缩小球形光晕，避免把拉长残影重新吃成圆斑。
     */
    private static void renderCameraFacingGlow(
            Entity entity,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            EntityRenderDispatcher entityRenderDispatcher,
            GlintstoneVisualStyle visualStyle,
            float brightnessFactor
    ) {
        float age = entity.tickCount + partialTicks;
        float alongStretch = Math.max(1.0f, visualStyle.glowAlongFlightScale());
        float sphericalScale = alongStretch > 1.05f
                ? visualStyle.glowScale() * 0.82f
                : visualStyle.glowScale();
        float pulseScale = sphericalScale + Mth.sin(age * 0.34f) * visualStyle.glowPulseAmplitude();

        int glowColor = visualStyle.glowColorArgb();
        int red = (glowColor >> 16) & 0xFF;
        int green = (glowColor >> 8) & 0xFF;
        int blue = glowColor & 0xFF;
        int alpha = Math.round(((glowColor >> 24) & 0xFF) * brightnessFactor);

        renderGlowShell(
                poseStack,
                bufferSource,
                entityRenderDispatcher,
                visualStyle,
                pulseScale * 1.72f,
                age * visualStyle.glowSpinDegreesPerTick() * 0.48f,
                red, green, blue,
                (int) (alpha * 0.44f)
        );
        renderGlowShell(
                poseStack,
                bufferSource,
                entityRenderDispatcher,
                visualStyle,
                pulseScale,
                age * visualStyle.glowSpinDegreesPerTick(),
                red, green, blue,
                alpha
        );

        // 细小的中心辉光把弹头从“有颜色的贴图”提升为有能量密度的晶核。
        // 该层只占主光晕约 60%，避免普通魔砾在白天场景中糊成一团。
        renderGlowShell(
                poseStack,
                bufferSource,
                entityRenderDispatcher,
                visualStyle,
                pulseScale * 0.58f + Mth.sin(age * 0.72f) * 0.025f,
                -age * visualStyle.glowSpinDegreesPerTick() * 1.65f,
                Math.min(255, red + 24),
                Math.min(255, green + 22),
                Math.min(255, blue + 12),
                Math.min(255, Math.round(alpha * 1.18f))
        );

        // 内层光晕的深度代理：只留贴图中心够实的一团，光影下弹头不会只剩一粒晶核。
        poseStack.pushPose();
        poseStack.scale(pulseScale, pulseScale, pulseScale);
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        ShaderDepthProxy.putBillboard(
                bufferSource.getBuffer(ShaderDepthProxy.depthOnly(visualStyle.glowTexture())),
                poseStack.last().pose(),
                brightnessFactor
        );
        poseStack.popPose();
    }

    /**
     * 沿速度拉长的残影光斑：两张含飞行轴的交叉面片，避免所有弹头都是圆光球。
     */
    private static void renderFlightAlignedGlow(
            Entity entity,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            GlintstoneVisualStyle visualStyle,
            float brightnessFactor
    ) {
        if (visualStyle.glowAlongFlightScale() <= 1.05f) {
            return;
        }
        poseStack.pushPose();
        ProjectileOrientation.alignPoseToDeltaMovement(poseStack, entity, partialTicks);
        renderFlightAlignedGlowQuads(poseStack, bufferSource, visualStyle, entity.tickCount + partialTicks, brightnessFactor);
        poseStack.popPose();
    }

    private static void renderFlightAlignedGlowAlongDirection(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            GlintstoneVisualStyle visualStyle,
            Vec3 flightDirectionWorld,
            float animationTicks,
            float brightnessFactor
    ) {
        if (visualStyle.glowAlongFlightScale() <= 1.05f) {
            return;
        }
        poseStack.pushPose();
        ProjectileOrientation.alignPoseToDirection(poseStack, flightDirectionWorld);
        renderFlightAlignedGlowQuads(poseStack, bufferSource, visualStyle, animationTicks, brightnessFactor);
        poseStack.popPose();
    }

    private static void renderFlightAlignedGlowQuads(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            GlintstoneVisualStyle visualStyle,
            float animationTicks,
            float brightnessFactor
    ) {
        float pulse = visualStyle.glowScale()
                + Mth.sin(animationTicks * 0.34f) * visualStyle.glowPulseAmplitude() * 0.45f;
        poseStack.scale(
                pulse * 0.62f,
                pulse * 0.62f,
                pulse * visualStyle.glowAlongFlightScale()
        );

        int glowColor = visualStyle.glowColorArgb();
        int red = (glowColor >> 16) & 0xFF;
        int green = (glowColor >> 8) & 0xFF;
        int blue = glowColor & 0xFF;
        int alpha = Math.round(((glowColor >> 24) & 0xFF) * 0.78f * brightnessFactor);

        VertexConsumer glowConsumer = bufferSource.getBuffer(
                RenderType.entityTranslucentEmissive(visualStyle.glowTexture())
        );
        putGlowQuad(glowConsumer, poseStack.last().pose(), red, green, blue, alpha, 0.0f);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0f));
        putGlowQuad(glowConsumer, poseStack.last().pose(), red, green, blue, (int) (alpha * 0.75f), 0.0f);
        // 第三张窄面片强化飞行方向上的“切面高光”，比继续放大球形光晕更有晶体感。
        poseStack.scale(0.42f, 0.42f, 1.0f);
        poseStack.mulPose(Axis.ZP.rotationDegrees(35.0f));
        putGlowQuad(glowConsumer, poseStack.last().pose(),
                Math.min(255, red + 18), Math.min(255, green + 18), Math.min(255, blue + 18),
                (int) (alpha * 0.54f), 0.002f);
    }

    /**
     * 绘制一层相机朝向的自发光晕壳（交叉双四边形）。
     */
    private static void renderGlowShell(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            EntityRenderDispatcher entityRenderDispatcher,
            GlintstoneVisualStyle visualStyle,
            float scale,
            float spinDegrees,
            int red,
            int green,
            int blue,
            int alpha
    ) {
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees(spinDegrees));

        VertexConsumer glowConsumer = bufferSource.getBuffer(
                RenderType.entityTranslucentEmissive(visualStyle.glowTexture())
        );

        Matrix4f poseMatrix = poseStack.last().pose();
        putGlowQuad(glowConsumer, poseMatrix, red, green, blue, alpha, 0.0f);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0f));
        Matrix4f crossedPoseMatrix = poseStack.last().pose();
        putGlowQuad(glowConsumer, crossedPoseMatrix, red, green, blue, (int) (alpha * 0.72f), 0.0f);

        poseStack.popPose();
    }

    /**
     * 用 ARGB 颜色画一段模型部件。
     * <p>
     * 1.20.1 的 {@code ModelPart} 只有 4 参（无颜色）与 8 参（0–1 的 RGBA）两个 {@code render} 重载，
     * 1.21 才有的「单 int ARGB」5 参重载不存在，所以在这里把 ARGB 拆成四个分量再调用。
     */
    private static void renderPartWithArgb(
            ModelPart modelPart,
            PoseStack poseStack,
            VertexConsumer consumer,
            int colorArgb
    ) {
        float alpha = ((colorArgb >> 24) & 0xFF) / 255.0f;
        float red = ((colorArgb >> 16) & 0xFF) / 255.0f;
        float green = ((colorArgb >> 8) & 0xFF) / 255.0f;
        float blue = (colorArgb & 0xFF) / 255.0f;
        modelPart.render(
                poseStack,
                consumer,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY,
                red,
                green,
                blue,
                alpha
        );
    }

    /**
     * 计算弹头刚生成时的亮度缓入系数，避免满亮度晶核与叠加光晕在出射首帧形成过曝闪光。
     *
     * @param entity 正在绘制的弹道实体，不允许为 null
     * @param partialTicks 当前帧插值进度，范围为 0 到 1
     * @return 0 到 1 之间的亮度系数
     */
    private static float launchBrightnessFactor(Entity entity, float partialTicks) {
        float ageTicks = entity.tickCount + partialTicks;
        float rampProgress = Mth.clamp(ageTicks / LAUNCH_BRIGHTNESS_RAMP_TICKS, 0.0f, 1.0f);
        float smoothRampProgress = rampProgress * rampProgress * (3.0f - 2.0f * rampProgress);
        return Mth.lerp(smoothRampProgress, LAUNCH_MINIMUM_BRIGHTNESS_FACTOR, 1.0f);
    }

    /**
     * 只缩放颜色的 alpha 通道，保留晶核与刺簇原本的 RGB 色彩。
     */
    private static int scaleColorAlpha(int colorArgb, float brightnessFactor) {
        int alpha = (colorArgb >>> 24) & 0xFF;
        int scaledAlpha = Math.round(alpha * brightnessFactor);
        return (colorArgb & 0x00FFFFFF) | (scaledAlpha << 24);
    }

    private static void putGlowQuad(
            VertexConsumer consumer,
            Matrix4f poseMatrix,
            int red,
            int green,
            int blue,
            int alpha,
            float zOffset
    ) {
        consumer.vertex(poseMatrix, -1.0f, -1.0f, zOffset)
                .color(red, green, blue, alpha)
                .uv(0.0f, 1.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0f, 1.0f, 0.0f)
                .endVertex();
        consumer.vertex(poseMatrix, 1.0f, -1.0f, zOffset)
                .color(red, green, blue, alpha)
                .uv(1.0f, 1.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0f, 1.0f, 0.0f)
                .endVertex();
        consumer.vertex(poseMatrix, 1.0f, 1.0f, zOffset)
                .color(red, green, blue, alpha)
                .uv(1.0f, 0.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0f, 1.0f, 0.0f)
                .endVertex();
        consumer.vertex(poseMatrix, -1.0f, 1.0f, zOffset)
                .color(red, green, blue, alpha)
                .uv(0.0f, 0.0f)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0.0f, 1.0f, 0.0f)
                .endVertex();
    }
}
