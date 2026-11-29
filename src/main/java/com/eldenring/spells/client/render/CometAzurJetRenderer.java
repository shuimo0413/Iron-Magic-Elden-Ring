package com.eldenring.spells.client.render;

import com.eldenring.spells.client.render.glintstone.GlintstoneCometModels;
import com.eldenring.spells.client.render.glintstone.GlintstoneTrailRenderer;
import com.eldenring.spells.entity.CometAzurJetEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import com.eldenring.spells.particle.cometazur.CometAzurFx;

/**
 * 彗星亚兹勒星河喷流。
 * <p>
 * 主体为低亮度冰蓝外雾、青湖色星云与窄亮芯，远端具有独立彗星光核。
 * 行波壳与反向湍流细丝提供层次，固定预算闪星补足细碎星尘，不增加粒子发射量。
 */
public class CometAzurJetRenderer extends EntityRenderer<CometAzurJetEntity> {

    /** 各层 ARGB（alpha 为 0~255）；调高 alpha 增加厚度，过高会重新读成不透明圆管。 */
    private static final int VEIL_COLOR_ARGB = 0x70213F6A;
    private static final int NEBULA_COLOR_ARGB = 0x80327395;
    private static final int RIVER_COLOR_ARGB = 0x8542A7B5;
    private static final int CORE_COLOR_ARGB = 0xB087DCEB;
    private static final int FILAMENT_COLOR_ARGB = 0xC575D9E6;
    private static final int VIOLET_FILAMENT_COLOR_ARGB = 0x95AE9BDD;
    /** 远端光核半径（方块）；调大增强前端存在感，短束另外按长度收缩防止越过墙面。 */
    private static final float COMET_HEAD_RADIUS_BLOCKS = 0.56f;
    /** 主体宽度倍率（无单位）；调大让喷流更粗，不影响伤害半径。 */
    private static final float BODY_RADIUS_SCALE = 1.18f;
    /** 细丝条数/采样数上限（无单位）；调大增加湍流细节及顶点开销。 */
    private static final int MAX_FILAMENT_COUNT = 6;
    private static final int MAX_FILAMENT_SAMPLE_COUNT = 48;

    public CometAzurJetRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.0f;
    }

    @Override
    public void render(
            CometAzurJetEntity entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        Vec3 mouthWorld = new Vec3(
                Mth.lerp(partialTicks, entity.xo, entity.getX()),
                Mth.lerp(partialTicks, entity.yo, entity.getY()),
                Mth.lerp(partialTicks, entity.zo, entity.getZ())
        );
        float yawDegrees = entity.syncedYawDegrees();
        float pitchDegrees = entity.syncedPitchDegrees();
        Vec3 forwardAxis = Vec3.directionFromRotation(pitchDegrees, yawDegrees);
        float beamLengthBlocks = Math.max(0.001f, entity.beamLengthBlocks());
        float animationTicks = entity.tickCount + partialTicks;
        Vec3 cameraWorld = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();

        Vec3 worldUp = new Vec3(0.0, 1.0, 0.0);
        Vec3 rightAxis = forwardAxis.cross(worldUp);
        if (rightAxis.lengthSqr() < 1.0e-8) {
            rightAxis = new Vec3(1.0, 0.0, 0.0);
        } else {
            rightAxis = rightAxis.normalize();
        }
        Vec3 upAxis = rightAxis.cross(forwardAxis).normalize();

        float mouthRadius = CometAzurFx.JET_BEAM_MOUTH_RADIUS_BLOCKS * BODY_RADIUS_SCALE;
        float tipRadius = CometAzurFx.JET_BEAM_TIP_RADIUS_BLOCKS * BODY_RADIUS_SCALE;

        VertexConsumer cylinderConsumer = bufferSource.getBuffer(CometAzurJetRenderTypes.CYLINDER);
        // 口部仅保留小而柔和的连接球，真正的彗星头在同步束长的远端。
        // 近墙短束按实际同步长度收缩口部，不能用最小显示长度把视觉延长到墙后。
        CometAzurJetMesh.renderOriginSphere(poseStack, cylinderConsumer, forwardAxis, rightAxis, upAxis,
                Math.min(CometAzurFx.JET_BEAM_ORIGIN_SPHERE_RADIUS_BLOCKS * 0.72f, beamLengthBlocks * 0.25f), NEBULA_COLOR_ARGB);
        renderCylinderShell(poseStack, cylinderConsumer, forwardAxis, rightAxis, upAxis, beamLengthBlocks,
                mouthRadius * 1.46f, tipRadius * 1.46f, VEIL_COLOR_ARGB, animationTicks, 2.2f, false);
        renderCylinderShell(poseStack, cylinderConsumer, forwardAxis, rightAxis, upAxis, beamLengthBlocks,
                mouthRadius * 1.15f, tipRadius * 1.15f, NEBULA_COLOR_ARGB, animationTicks, 4.1f, false);
        renderCylinderShell(poseStack, cylinderConsumer, forwardAxis, rightAxis, upAxis, beamLengthBlocks,
                mouthRadius * 0.82f, tipRadius * 0.82f, RIVER_COLOR_ARGB, animationTicks, 0.7f, false);

        VertexConsumer coreConsumer = bufferSource.getBuffer(CometAzurJetRenderTypes.CORE);
        renderCylinderShell(poseStack, coreConsumer, forwardAxis, rightAxis, upAxis, beamLengthBlocks,
                mouthRadius * 0.30f, tipRadius * 0.30f, CORE_COLOR_ARGB, animationTicks, 1.4f, false);
        CometAzurJetMesh.renderOriginGlowBillboard(poseStack, bufferSource,
                this.entityRenderDispatcher.cameraOrientation(), Math.min(mouthRadius * 0.95f, beamLengthBlocks * 0.25f), CORE_COLOR_ARGB);

        renderRotatingFilaments(poseStack, bufferSource, mouthWorld, cameraWorld, forwardAxis,
                rightAxis, upAxis, beamLengthBlocks, animationTicks);
        CometAzurJetMesh.renderFlowStars(poseStack, bufferSource,
                this.entityRenderDispatcher.cameraOrientation(), forwardAxis, rightAxis, upAxis,
                beamLengthBlocks, tipRadius, animationTicks);

        // 最大光晕半边长为 1.9r，前移余量为 2.8r（大于对角线投影）：任意视角的方片/球都不超出轴向端点。
        float headRadius = Math.min(COMET_HEAD_RADIUS_BLOCKS, beamLengthBlocks / 6.0f);
        Vec3 headCenter = forwardAxis.scale(Math.max(0.0f, beamLengthBlocks - headRadius * 2.8f));
        poseStack.pushPose();
        poseStack.translate(headCenter.x, headCenter.y, headCenter.z);
        CometAzurJetMesh.renderOriginSphere(poseStack,
                bufferSource.getBuffer(CometAzurJetRenderTypes.CORE), forwardAxis, rightAxis, upAxis,
                headRadius, 0xD598E6F5);
        CometAzurJetMesh.renderOriginSphere(poseStack,
                bufferSource.getBuffer(CometAzurJetRenderTypes.CORE), forwardAxis, rightAxis, upAxis,
                headRadius * 0.48f, 0xF0D4F5FF);
        CometAzurJetMesh.renderOriginGlowBillboard(poseStack, bufferSource,
                this.entityRenderDispatcher.cameraOrientation(), headRadius * 1.9f, 0x90609FCC);
        CometAzurJetMesh.renderOriginGlowBillboard(poseStack, bufferSource,
                this.entityRenderDispatcher.cameraOrientation(), headRadius * 0.95f, 0xD0C8F2FF);
        poseStack.popPose();

        // 只让窄亮芯与远端内核写代理深度，避免整根星云外壳在光影里成为实心遮挡管。
        // 动态半径/相位与颜色亮芯完全一致；代理仍在所有颜色层之后提交。
        VertexConsumer depthProxyConsumer = bufferSource.getBuffer(
                ShaderDepthProxy.depthOnly(GlintstoneCometModels.TRAIL_BEAM_TEXTURE));
        renderCylinderShell(poseStack, depthProxyConsumer, forwardAxis, rightAxis, upAxis, beamLengthBlocks,
                mouthRadius * 0.30f, tipRadius * 0.30f, ShaderDepthProxy.proxyColor(CORE_COLOR_ARGB),
                animationTicks, 1.4f, true);
        poseStack.pushPose();
        poseStack.translate(headCenter.x, headCenter.y, headCenter.z);
        CometAzurJetMesh.renderOriginSphere(poseStack, depthProxyConsumer, forwardAxis, rightAxis, upAxis,
                headRadius * 0.48f, ShaderDepthProxy.proxyColor(0xF0D4F5FF));
        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    /** 同一动态网格提交给颜色层或窄芯深度代理，保持两者空间相位一致。 */
    private static void renderCylinderShell(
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
        CometAzurJetMesh.renderCylinderLayer(
                poseStack,
                consumer,
                forwardAxis,
                rightAxis,
                upAxis,
                beamLengthBlocks,
                mouthRadiusBlocks,
                tipRadiusBlocks,
                colorArgb,
                animationTicks,
                layerPhaseRadians,
                depthProxy
        );
    }

    /**
     * 绕圆柱旋转的星河细丝。仍用曲线 ribbon，这是「转着的线」而不是柱体截面。
     */
    private static void renderRotatingFilaments(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 mouthWorld,
            Vec3 cameraWorld,
            Vec3 forwardAxis,
            Vec3 rightAxis,
            Vec3 upAxis,
            float beamLengthBlocks,
            float animationTicks
    ) {
        float mouthTextureV = CometAzurFx.JET_BEAM_TEXTURE_MOUTH_V;
        float tipTextureV = CometAzurFx.JET_BEAM_TEXTURE_TIP_V;
        int filamentCount = Mth.clamp(CometAzurFx.JET_BEAM_FILAMENT_COUNT, 1, MAX_FILAMENT_COUNT);
        for (int filamentIndex = 0; filamentIndex < filamentCount; filamentIndex++) {
            float phaseRadians = (float) (Math.PI * 2.0 * filamentIndex / filamentCount);
            List<Vec3> filamentPath = buildHelixFilament(
                    mouthWorld,
                    forwardAxis,
                    rightAxis,
                    upAxis,
                    beamLengthBlocks,
                    animationTicks,
                    phaseRadians
            );
            // 每五条只有一条淡紫丝，青湖色仍是主调。
            int filamentColor = filamentIndex % 5 == 4 ? VIOLET_FILAMENT_COLOR_ARGB : FILAMENT_COLOR_ARGB;
            GlintstoneTrailRenderer.renderPolylineRibbonLayer(
                    poseStack,
                    bufferSource,
                    mouthWorld,
                    cameraWorld,
                    filamentPath,
                    CometAzurFx.JET_BEAM_FILAMENT_HALF_WIDTH_BLOCKS,
                    CometAzurFx.JET_BEAM_FILAMENT_HALF_WIDTH_BLOCKS * 0.72f,
                    filamentColor,
                    false,
                    mouthTextureV,
                    tipTextureV
            );
        }

        for (int filamentIndex = 0; filamentIndex < Math.max(2, filamentCount / 2); filamentIndex++) {
            float phaseRadians = (float) (Math.PI * 2.0 * filamentIndex / Math.max(2, filamentCount / 2))
                    + 0.55f;
            List<Vec3> innerFilamentPath = buildHelixFilament(
                    mouthWorld,
                    forwardAxis,
                    rightAxis,
                    upAxis,
                    beamLengthBlocks,
                    animationTicks,
                    phaseRadians,
                    CometAzurFx.JET_BEAM_FILAMENT_RADIUS_BLOCKS * 0.55f,
                    -CometAzurFx.JET_BEAM_FILAMENT_TWIST_RADIANS_PER_BLOCK * 0.85f,
                    -CometAzurFx.JET_BEAM_FILAMENT_SPIN_RADIANS_PER_TICK
            );
            GlintstoneTrailRenderer.renderPolylineRibbonLayer(
                    poseStack,
                    bufferSource,
                    mouthWorld,
                    cameraWorld,
                    innerFilamentPath,
                    CometAzurFx.JET_BEAM_FILAMENT_HALF_WIDTH_BLOCKS * 0.70f,
                    CometAzurFx.JET_BEAM_FILAMENT_HALF_WIDTH_BLOCKS * 0.50f,
                    CORE_COLOR_ARGB,
                    false,
                    mouthTextureV,
                    tipTextureV
            );
        }
    }

    /**
     * 实体碰撞箱只有喷流口那么大；旁观者看整根柱子时口可能在视锥外。
     */
    @Override
    public boolean shouldRender(
            CometAzurJetEntity entity,
            Frustum frustum,
            double cameraX,
            double cameraY,
            double cameraZ
    ) {
        Vec3 mouthWorld = entity.position();
        Vec3 tipWorld = mouthWorld.add(
                Vec3.directionFromRotation(entity.syncedPitchDegrees(), entity.syncedYawDegrees())
                        .scale(Math.max(0.001f, entity.beamLengthBlocks()))
        );
        float inflateBlocks = CometAzurFx.JET_FIELD_EULER_RING_RADIUS_BLOCKS
                + CometAzurFx.JET_FIELD_GLOW_QUAD_SIZE_BLOCKS
                + 0.75f;
        AABB beamBox = new AABB(mouthWorld, tipWorld).inflate(inflateBlocks);
        return frustum.isVisible(beamBox);
    }

    /** 用既有视觉参数生成外侧湍流细丝；内部反向流复用下方显式参数重载。 */
    private static List<Vec3> buildHelixFilament(
            Vec3 mouthWorld,
            Vec3 forwardAxis,
            Vec3 rightAxis,
            Vec3 upAxis,
            float beamLengthBlocks,
            float animationTicks,
            float phaseRadians
    ) {
        return buildHelixFilament(
                mouthWorld,
                forwardAxis,
                rightAxis,
                upAxis,
                beamLengthBlocks,
                animationTicks,
                phaseRadians,
                CometAzurFx.JET_BEAM_FILAMENT_RADIUS_BLOCKS,
                CometAzurFx.JET_BEAM_FILAMENT_TWIST_RADIANS_PER_BLOCK,
                CometAzurFx.JET_BEAM_FILAMENT_SPIN_RADIANS_PER_TICK
        );
    }

    /**
     * 绕喷流轴的螺旋细丝：只负责星河曲线，不表示光束截面。
     */
    private static List<Vec3> buildHelixFilament(
            Vec3 mouthWorld,
            Vec3 forwardAxis,
            Vec3 rightAxis,
            Vec3 upAxis,
            float beamLengthBlocks,
            float animationTicks,
            float phaseRadians,
            float radiusBlocks,
            float twistRadiansPerBlock,
            float spinRadiansPerTick
    ) {
        int sampleCount = Mth.clamp(CometAzurFx.JET_BEAM_SAMPLE_COUNT, 4, MAX_FILAMENT_SAMPLE_COUNT);
        List<Vec3> points = new ArrayList<>(sampleCount);
        float spinRadians = animationTicks * spinRadiansPerTick;
        float wavePhaseRadians = animationTicks * CometAzurFx.JET_BEAM_RIVER_WAVE_PHASE_RADIANS_PER_TICK;
        float waveAmplitudeBlocks = CometAzurFx.JET_BEAM_RIVER_WAVE_AMPLITUDE_BLOCKS;
        float waveFrequencyPerBlock = CometAzurFx.JET_BEAM_RIVER_WAVE_FREQUENCY_PER_BLOCK;
        for (int sampleIndex = 0; sampleIndex < sampleCount; sampleIndex++) {
            float progress = sampleIndex / (float) (sampleCount - 1);
            // 沿程留出丝带宽度和波动余量，收束在端点前，避免穿过命中墙面。
            float endMarginBlocks = Math.min(0.28f, beamLengthBlocks * 0.2f);
            float alongBlocks = (beamLengthBlocks - endMarginBlocks) * progress;
            float helixRadians = phaseRadians + spinRadians + alongBlocks * twistRadiansPerBlock;
            float localRadiusBlocks = radiusBlocks * Mth.lerp(
                    progress,
                    CometAzurFx.JET_BEAM_FILAMENT_MOUTH_RADIUS_SCALE,
                    CometAzurFx.JET_BEAM_FILAMENT_TIP_RADIUS_SCALE
            );
            // 两组行波沿流向传播，局部半径随之起伏，打散规则电缆式螺旋。
            localRadiusBlocks *= 1.0f + 0.20f * Mth.sin(alongBlocks * 0.73f - animationTicks * 0.19f + phaseRadians);
            // 端点附近缩回轴心，细丝不会绕到远端核心外形成开口圆环。
            localRadiusBlocks *= Mth.lerp(Mth.clamp((progress - 0.82f) / 0.18f, 0.0f, 1.0f), 1.0f, 0.15f);
            float riverWaveRightBlocks = waveAmplitudeBlocks
                    * (float) Math.sin(alongBlocks * waveFrequencyPerBlock + wavePhaseRadians);
            float riverWaveUpBlocks = waveAmplitudeBlocks * 0.65f
                    * (float) Math.cos(alongBlocks * waveFrequencyPerBlock * 0.83f + wavePhaseRadians + phaseRadians);
            double cosineAngle = Math.cos(helixRadians);
            double sineAngle = Math.sin(helixRadians);
            points.add(
                    mouthWorld
                            .add(forwardAxis.scale(alongBlocks))
                            .add(rightAxis.scale(localRadiusBlocks * cosineAngle + riverWaveRightBlocks))
                            .add(upAxis.scale(localRadiusBlocks * sineAngle + riverWaveUpBlocks))
            );
        }
        return points;
    }

    @Override
    public ResourceLocation getTextureLocation(CometAzurJetEntity entity) {
        return GlintstoneCometModels.TRAIL_BEAM_TEXTURE;
    }
}
