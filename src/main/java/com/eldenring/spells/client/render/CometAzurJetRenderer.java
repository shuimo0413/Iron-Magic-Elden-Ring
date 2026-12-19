package com.eldenring.spells.client.render;

import com.eldenring.spells.client.render.glintstone.GlintstoneTrailRenderer;
import com.eldenring.spells.entity.CometAzurJetEntity;
import com.eldenring.spells.particle.cometazur.CometAzurFx;
import com.mojang.blaze3d.vertex.PoseStack;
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

/**
 * 彗星亚兹勒喷流：按彗星喷流 skill 分层——破碎内层流纹、青绿曲面洪流、破碎暗边与远端彗星头。
 * <p>
 * 原作是「裹在星河奔流中的极大彗星」：粗而撕裂的深蓝绿洪流，亮度只出现在亮丝脊、
 * 彗星头与局部闪星上，禁止连续白热中轴，也禁止任何光滑均匀的实心中心管。
 * 最亮封顶辉石苍青 {@code #82C0C8}；中轴是带暗斑与亮脊的内层流纹，叠完仍有明暗起伏。
 * 慢脉冲只乘亮丝 / 光晕 alpha，主体半径与暗层不接脉冲。玩法半径不变，只改视觉。
 */
public class CometAzurJetRenderer extends EntityRenderer<CometAzurJetEntity> {

    /** 彩色壳贴图用中性白顶点（ARGB），避免重复染色压暗；暗边只保留从属对比。 */
    private static final int DARK_VEIL_COLOR_ARGB = 0x42FFFFFF;
    private static final int FLOW_SHELL_COLOR_ARGB = 0xE0FFFFFF;
    private static final int EMISSION_SHELL_COLOR_ARGB = 0xAAFFFFFF;

    /**
     * 内层流纹颜色（ARGB）。RGB 一律中性白：颜色全部来自带暗斑/亮脊的流纹贴图本色
     * （最亮 #82C0C8 级），顶点不再染色。alpha 调高会让内层盖住主体暗斑、读成实管。
     */
    private static final int INNER_FLOW_COLOR_ARGB = 0x88FFFFFF;
    /** 内层加色亮丝颜色（ARGB，中性白乘贴图）；调高会让中轴发亮，先降它而不是加粗。 */
    private static final int INNER_EMISSION_COLOR_ARGB = 0x70FFFFFF;
    /** 内层暗斑开洞阈值（0~1）；越高洞越多、中轴越破碎，低于 0.2 中轴会重新连成管。 */
    private static final float INNER_HARD_VOID_THRESHOLD = 0.34f;

    /** 螺旋亮丝颜色（ARGB，RGB 封顶 #82C0C8）；细曲线，不是第二根柱。 */
    private static final int INNER_FILAMENT_COLOR_ARGB = 0x9082C0C8;
    private static final int FILAMENT_COLOR_ARGB = 0xD882C0C8;
    private static final int FILAMENT_ALT_COLOR_ARGB = 0xB01D81A9;
    private static final int HEAD_OUTER_COLOR_ARGB = 0xE0FFFFFF;
    private static final int HEAD_INNER_COLOR_ARGB = 0xC882C0C8;
    private static final int HEAD_GLOW_COLOR_ARGB = 0x7A82C0C8;
    private static final int HEAD_CORE_GLOW_COLOR_ARGB = 0x6882C0C8;

    /** 慢辉光脉冲角速度（弧度 / tick，约 18 tick 一周期量级偏慢）；只乘亮丝/光晕 alpha。 */
    private static final float GLOW_PULSE_RADIANS_PER_TICK = 0.35f;
    /** 慢辉光脉冲振幅（无单位）；0.08 = alpha 在 92%~100% 间呼吸，调大易整束闪烁。 */
    private static final float GLOW_PULSE_AMPLITUDE = 0.08f;

    /** 远端彗星头半径（方块）；短束缩小且退离墙面，调大增加端部亮团。 */
    private static final float COMET_HEAD_RADIUS_BLOCKS = 0.60f;

    /** 内层流纹口/尾半径（方块）；约主体 0.6 倍，调大中轴更实、过大会吞掉主体暗斑层次。 */
    private static final float INNER_MOUTH_RADIUS_BLOCKS = 0.23f;
    private static final float INNER_TIP_RADIUS_BLOCKS = 0.54f;

    /** 主体口/尾半径（方块）；粗是彗星洪流不是激光笔，调大压迫感强但会糊住周围粒子。 */
    private static final float BODY_MOUTH_RADIUS_BLOCKS = 0.38f;
    private static final float BODY_TIP_RADIUS_BLOCKS = 0.88f;

    /** 螺旋丝固定预算（条/采样点），不随束长增长。 */
    private static final int MAX_FILAMENT_COUNT = 7;
    private static final int MAX_FILAMENT_SAMPLE_COUNT = 52;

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
        float travel = entity.travelBlocks(partialTicks);
        float front = Math.min(travel, entity.beamLengthBlocks());
        float tail = Math.max(0.0f, travel - entity.trailLengthBlocks());
        float beamLengthBlocks = front - tail;
        // 相邻波头错开流纹和星尘相位，避免同一截贴图沿轴机械重复。
        float animationTicks = entity.tickCount + partialTicks + (entity.getId() & 31) * 1.73f;
        Vec3 cameraWorld = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();

        Vec3 worldUp = new Vec3(0.0, 1.0, 0.0);
        Vec3 rightAxis = forwardAxis.cross(worldUp);
        if (rightAxis.lengthSqr() < 1.0e-8) {
            rightAxis = new Vec3(1.0, 0.0, 0.0);
        } else {
            rightAxis = rightAxis.normalize();
        }
        Vec3 upAxis = rightAxis.cross(forwardAxis).normalize();

        // 真正零长不画假束；所有半径随实际短束缩小，口部不画向后的球/光斑。
        if (beamLengthBlocks <= 0.001f) {
            super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
            return;
        }
        Vec3 displacement = forwardAxis.scale(tail);
        poseStack.pushPose();
        poseStack.translate(displacement.x, displacement.y, displacement.z);
        mouthWorld = mouthWorld.add(displacement);
        float shortBeamScale = Math.min(1.0f, beamLengthBlocks / 0.8f);
        float mouthRadius = BODY_MOUTH_RADIUS_BLOCKS * shortBeamScale;
        float tipRadius = BODY_TIP_RADIUS_BLOCKS * shortBeamScale;
        float innerMouthRadius = INNER_MOUTH_RADIUS_BLOCKS * shortBeamScale;
        float innerTipRadius = INNER_TIP_RADIUS_BLOCKS * shortBeamScale;
        float scroll = CometAzurJetMesh.flowScrollCyclesPerTick();
        // 慢脉冲只调制辉光层 alpha（92%~100%），主体/暗层/半径一律不接，避免整束呼吸胀缩。
        float glowPulseScale = 1.0f - GLOW_PULSE_AMPLITUDE
                + GLOW_PULSE_AMPLITUDE * (0.5f + 0.5f * Mth.sin(animationTicks * GLOW_PULSE_RADIANS_PER_TICK));
        int emissionShellColor = scaleAlpha(EMISSION_SHELL_COLOR_ARGB, glowPulseScale);
        int innerEmissionColor = scaleAlpha(INNER_EMISSION_COLOR_ARGB, glowPulseScale);

        // 1. 低透明度破碎外暗边；移除暗芯和正交暗平片，避免十字截面遮盖亮度。
        CometAzurJetMesh.renderScrollingCylinder(poseStack,
                bufferSource.getBuffer(CometAzurJetRenderTypes.DARK_VEIL),
                forwardAxis, rightAxis, upAxis, beamLengthBlocks,
                mouthRadius * 1.12f, tipRadius * 1.08f, DARK_VEIL_COLOR_ARGB, animationTicks, 2.3f,
                scroll, CometAzurJetMesh.darkRadiusWaveScale(), 0.64f, false);

        // 2. 普通透明青绿体积，彩色贴图乘白顶点；与加色脊分离。
        CometAzurJetMesh.renderScrollingCylinder(poseStack,
                bufferSource.getBuffer(CometAzurJetRenderTypes.FLOW_SHELL),
                forwardAxis, rightAxis, upAxis, beamLengthBlocks,
                mouthRadius, tipRadius, FLOW_SHELL_COLOR_ARGB, animationTicks, 3.7f,
                scroll, CometAzurJetMesh.darkRadiusWaveScale() * 0.65f, 0.0f, false);

        // 3. 加色亮丝壳在体积内部独立发亮，只保留连续亮脊；alpha 吃慢辉光脉冲。
        CometAzurJetMesh.renderScrollingCylinder(poseStack,
                bufferSource.getBuffer(CometAzurJetRenderTypes.EMISSION),
                forwardAxis, rightAxis, upAxis, beamLengthBlocks,
                mouthRadius * 0.82f, tipRadius * 0.82f, emissionShellColor, animationTicks, 5.1f,
                scroll, CometAzurJetMesh.emissionRadiusWaveScale(), 0.12f, false);

        // 4. 内层流纹（替代旧白芯/均匀苍青管）：采样带暗斑与亮脊的流纹贴图，破碎、有明暗，
        //    绝不使用 trail_beam 的纯白均匀亮带——它乘任何颜色都会读成一根光滑实管。
        //    普通透明走暗斑贴图 + 加色亮丝各一层，相位与主体错开，读成体内另一股逆旋的星河。
        CometAzurJetMesh.renderScrollingCylinder(poseStack,
                bufferSource.getBuffer(CometAzurJetRenderTypes.FLOW_SHELL),
                forwardAxis, rightAxis, upAxis, beamLengthBlocks,
                innerMouthRadius, innerTipRadius, INNER_FLOW_COLOR_ARGB, animationTicks, 7.3f,
                scroll * 1.15f, CometAzurJetMesh.darkRadiusWaveScale() * 0.8f, INNER_HARD_VOID_THRESHOLD, false);
        CometAzurJetMesh.renderScrollingCylinder(poseStack,
                bufferSource.getBuffer(CometAzurJetRenderTypes.EMISSION),
                forwardAxis, rightAxis, upAxis, beamLengthBlocks,
                innerMouthRadius * 0.78f, innerTipRadius * 0.78f, innerEmissionColor, animationTicks, 9.1f,
                scroll * 1.15f, CometAzurJetMesh.emissionRadiusWaveScale(), 0.30f, false);

        // ---- 5. 螺旋亮丝（曲线 ribbon，不是柱截面）----
        renderRotatingFilaments(poseStack, bufferSource, mouthWorld, cameraWorld,
                forwardAxis, rightAxis, upAxis, beamLengthBlocks, animationTicks);

        // ---- 6. 碎星尘 ----
        CometAzurJetMesh.renderFlowStars(
                poseStack, bufferSource, this.entityRenderDispatcher.cameraOrientation(),
                forwardAxis, rightAxis, upAxis, beamLengthBlocks, tipRadius * 0.85f, animationTicks
        );

        // ---- 7. 远端彗星头（钳在同步束长内；内核封顶苍青，光斑 alpha 吃慢脉冲）----
        float impactFade = Mth.clamp(1.0f - (travel - front) / entity.spacingBlocks(), 0.0f, 1.0f);
        float headRadius = Math.min(COMET_HEAD_RADIUS_BLOCKS, beamLengthBlocks / 6.0f) * impactFade;
        Vec3 headCenter = forwardAxis.scale(Math.max(0.0f, beamLengthBlocks - headRadius * 2.3f));
        poseStack.pushPose();
        poseStack.translate(headCenter.x, headCenter.y, headCenter.z);
        CometAzurJetMesh.renderOriginSphere(poseStack,
                bufferSource.getBuffer(CometAzurJetRenderTypes.EMISSION), forwardAxis, rightAxis, upAxis,
                headRadius, HEAD_OUTER_COLOR_ARGB);
        CometAzurJetMesh.renderOriginSphere(poseStack,
                bufferSource.getBuffer(CometAzurJetRenderTypes.EMISSION), forwardAxis, rightAxis, upAxis,
                headRadius * 0.46f, HEAD_INNER_COLOR_ARGB);
        CometAzurJetMesh.renderOriginGlowBillboard(poseStack, bufferSource,
                this.entityRenderDispatcher.cameraOrientation(), headRadius * 1.85f,
                scaleAlpha(HEAD_GLOW_COLOR_ARGB, glowPulseScale));
        CometAzurJetMesh.renderOriginGlowBillboard(poseStack, bufferSource,
                this.entityRenderDispatcher.cameraOrientation(), headRadius * 0.92f,
                scaleAlpha(HEAD_CORE_GLOW_COLOR_ARGB, glowPulseScale));
        poseStack.popPose();

        // ---- 8. 内层深度代理：只写深度、不写颜色（光影下让喷流能挡后方），外壳不当实心管 ----
        // 类型切换后重新获取 consumer；避免继续写入被 fallback flush 的旧 consumer。
        CometAzurJetMesh.renderContinuousInnerVolume(poseStack,
                bufferSource.getBuffer(ShaderDepthProxy.depthOnly(CometAzurJetRenderTypes.INNER_TEXTURE)),
                forwardAxis, rightAxis, upAxis, beamLengthBlocks, innerMouthRadius, innerTipRadius,
                0xFFFFFFFF, animationTicks, true);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
    }

    /**
     * 绕轴旋转的细光丝，复用普通透明光轨；反向内丝提供对冲湍流。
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
                    mouthWorld, forwardAxis, rightAxis, upAxis, beamLengthBlocks, animationTicks, phaseRadians
            );
            int filamentColor = filamentIndex % 3 == 2 ? FILAMENT_ALT_COLOR_ARGB : FILAMENT_COLOR_ARGB;
            GlintstoneTrailRenderer.renderPolylineRibbonLayer(
                    poseStack,
                    bufferSource,
                    mouthWorld,
                    cameraWorld,
                    filamentPath,
                    CometAzurFx.JET_BEAM_FILAMENT_HALF_WIDTH_BLOCKS * Math.min(1.0f, beamLengthBlocks / 0.8f) * 1.05f,
                    CometAzurFx.JET_BEAM_FILAMENT_HALF_WIDTH_BLOCKS * Math.min(1.0f, beamLengthBlocks / 0.8f) * 0.68f,
                    filamentColor,
                    false,
                    mouthTextureV,
                    tipTextureV
            );
        }

        int innerCount = Math.max(2, filamentCount / 2);
        for (int filamentIndex = 0; filamentIndex < innerCount; filamentIndex++) {
            float phaseRadians = (float) (Math.PI * 2.0 * filamentIndex / innerCount) + 0.62f;
            List<Vec3> innerFilamentPath = buildHelixFilament(
                    mouthWorld, forwardAxis, rightAxis, upAxis, beamLengthBlocks, animationTicks, phaseRadians,
                    CometAzurFx.JET_BEAM_FILAMENT_RADIUS_BLOCKS * 0.48f,
                    -CometAzurFx.JET_BEAM_FILAMENT_TWIST_RADIANS_PER_BLOCK * 0.90f,
                    -CometAzurFx.JET_BEAM_FILAMENT_SPIN_RADIANS_PER_TICK * 1.15f
            );
            GlintstoneTrailRenderer.renderPolylineRibbonLayer(
                    poseStack,
                    bufferSource,
                    mouthWorld,
                    cameraWorld,
                    innerFilamentPath,
                    CometAzurFx.JET_BEAM_FILAMENT_HALF_WIDTH_BLOCKS * Math.min(1.0f, beamLengthBlocks / 0.8f) * 0.62f,
                    CometAzurFx.JET_BEAM_FILAMENT_HALF_WIDTH_BLOCKS * Math.min(1.0f, beamLengthBlocks / 0.8f) * 0.42f,
                    INNER_FILAMENT_COLOR_ARGB,
                    false,
                    mouthTextureV,
                    tipTextureV
            );
        }
    }

    /** 按比例缩放 ARGB 的 alpha 通道（RGB 不动）；供慢辉光脉冲调制亮层，禁止拿去乘主体/暗层。 */
    private static int scaleAlpha(int colorArgb, float alphaScale) {
        int scaledAlpha = Mth.clamp((int) (((colorArgb >> 24) & 0xFF) * alphaScale), 0, 255);
        return (scaledAlpha << 24) | (colorArgb & 0x00FFFFFF);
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
                mouthWorld, forwardAxis, rightAxis, upAxis, beamLengthBlocks, animationTicks, phaseRadians,
                CometAzurFx.JET_BEAM_FILAMENT_RADIUS_BLOCKS,
                CometAzurFx.JET_BEAM_FILAMENT_TWIST_RADIANS_PER_BLOCK,
                CometAzurFx.JET_BEAM_FILAMENT_SPIN_RADIANS_PER_TICK
        );
    }

    /**
     * 绕喷流轴的螺旋细丝：只负责亮丝曲线，不表示光束截面。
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
        int sampleCount = Mth.clamp(Mth.ceil(beamLengthBlocks * 1.4f), 4, MAX_FILAMENT_SAMPLE_COUNT);
        List<Vec3> points = new ArrayList<>(sampleCount);
        float spinRadians = -animationTicks * spinRadiansPerTick;
        float shortBeamScale = Math.min(1.0f, beamLengthBlocks / 0.8f);
        float wavePhaseRadians = animationTicks * CometAzurFx.JET_BEAM_RIVER_WAVE_PHASE_RADIANS_PER_TICK;
        float waveAmplitudeBlocks = CometAzurFx.JET_BEAM_RIVER_WAVE_AMPLITUDE_BLOCKS * shortBeamScale;
        float waveFrequencyPerBlock = CometAzurFx.JET_BEAM_RIVER_WAVE_FREQUENCY_PER_BLOCK;
        for (int sampleIndex = 0; sampleIndex < sampleCount; sampleIndex++) {
            float progress = sampleIndex / (float) (sampleCount - 1);
            float endMarginBlocks = Math.min(0.28f, beamLengthBlocks * 0.2f);
            // 丝带法向可能含轴向分量；首尾都留出半宽余量，避免口/墙面漏光。
            float startMarginBlocks = Math.min(0.14f, beamLengthBlocks * 0.18f);
            float alongBlocks = startMarginBlocks
                    + (beamLengthBlocks - startMarginBlocks - endMarginBlocks) * progress;
            float helixRadians = phaseRadians + spinRadians + alongBlocks * twistRadiansPerBlock;
            float localRadiusBlocks = radiusBlocks * shortBeamScale * Mth.lerp(
                    progress,
                    CometAzurFx.JET_BEAM_FILAMENT_MOUTH_RADIUS_SCALE,
                    CometAzurFx.JET_BEAM_FILAMENT_TIP_RADIUS_SCALE
            );
            localRadiusBlocks *= 1.0f + 0.22f * Mth.sin(alongBlocks * 0.73f - animationTicks * 0.21f + phaseRadians);
            localRadiusBlocks *= Mth.lerp(Mth.clamp((progress - 0.82f) / 0.18f, 0.0f, 1.0f), 1.0f, 0.12f);
            float riverWaveRightBlocks = waveAmplitudeBlocks
                    * (float) Math.sin(alongBlocks * waveFrequencyPerBlock - wavePhaseRadians);
            float riverWaveUpBlocks = waveAmplitudeBlocks * 0.65f
                    * (float) Math.cos(alongBlocks * waveFrequencyPerBlock * 0.83f - wavePhaseRadians + phaseRadians);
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
        return CometAzurJetRenderTypes.FLOW_TEXTURE;
    }
}
