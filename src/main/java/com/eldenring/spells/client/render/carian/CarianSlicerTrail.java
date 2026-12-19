package com.eldenring.spells.client.render.carian;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.client.render.glintstone.GlintstoneTrailRenderTypes;
import com.eldenring.spells.client.render.glintstone.GlintstoneTrailRenderer;
import com.eldenring.spells.entity.GlintstoneTrailStyle;
import com.eldenring.spells.spell.fx.CarianSlicerFx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * 卡利亚迅剑挥砍光轨：按悬浮剑姿记录刃根 / 刃尖世界坐标，画出剑扫过的月牙面，并沿路径刷粒子。
 * <p>
 * 采样发生在 悬浮剑渲染器（模型已经摆好斩击姿势）。
 * 画 ribbon 放在 {@code AFTER_ENTITIES}，用相机空间而不是玩家 PoseStack，避免身体旋转把轨迹拧歪。
 */
@Mod.EventBusSubscriber(modid = EldenRingSpellsMod.MOD_ID, value = Dist.CLIENT)
public final class CarianSlicerTrail {

    /**
     * 刃尖路径光带：短、头略宽、尾细，加法光芯。长度单位方块。
     */
    private static final GlintstoneTrailStyle TIP_TRAIL_STYLE = new GlintstoneTrailStyle(
            2.8,
            0.11f,
            0.018f,
            0.0f,
            0.0f,
            18,
            GlintstoneTrailStyle.HelixStyle.NONE,
            true,
            false
    );

    /** 光轨外辉。卡利亚宝蓝，略亮于魔法辉剑飞行尾。 */
    private static final int TRAIL_GLOW_COLOR_ARGB = 0xCC3A78F0;

    /** 光轨亮核。 */
    private static final int TRAIL_CORE_COLOR_ARGB = 0xF0E8FFFF;

    /** 刀光扫面（刃根→刃尖四边形）颜色。 */
    private static final int SWEEP_COLOR_ARGB = 0xBB5A90FF;

    /**
     * 相邻采样点刃尖位移超过此值（方块）视为换刀 / 传送，清空旧弧，避免穿过身体拉线。
     */
    private static final double SLASH_RESET_DISTANCE_BLOCKS = 2.6;

    /**
     * 停手后还继续画几 tick，让最后一刀的弧淡完。
     */
    private static final int TRAIL_LINGER_TICKS = 3;

    /**
     * 刀光扫面保留最近多少 tick 的刃位姿。渲染器按 0.1 tick 补采样，长度与帧率无关。
     * 调大 → 月牙拖得更长；斩击爆发段约 2～3 tick，3 tick 刚好在出刀瞬间铺满整道弧。
     */
    private static final float SWEEP_HISTORY_TICKS = 3.0f;

    /** 刃位姿条数上限，防止极高帧率下顶点过多。 */
    private static final int MAX_SWEEP_SAMPLE_COUNT = 96;

    private static final Map<UUID, BladeTrail> TRAILS_BY_ANCHOR = new HashMap<>();

    private CarianSlicerTrail() {
    }

    /**
     * 本帧剑已经在世界空间画完：记下刃根 / 刃尖，供下一 tick 刷星星、本帧画 ribbon。
     *
     * @param bladeAgeTicks 剑的视觉年龄（整 tick + 帧内插值），同一刀内必须递增
     */
    public static void recordBladePose(
            Entity anchor,
            int sequenceIndex,
            Vec3 bladeRootWorld,
            Vec3 bladeTipWorld,
            float bladeAgeTicks
    ) {
        Level level = anchor.level();
        if (!level.isClientSide) {
            return;
        }
        BladeTrail trail = TRAILS_BY_ANCHOR.computeIfAbsent(anchor.getUUID(), unused -> new BladeTrail());
        trail.record(sequenceIndex, bladeRootWorld, bladeTipWorld, level, bladeAgeTicks);
    }

    /**
     * 粒子放在客户端 tick 刷，避免在实体渲染中途往粒子引擎塞东西。
     */
    @SubscribeEvent
    public static void spawnPendingSlashParticles(TickEvent.ClientTickEvent event) {
        // 1.20.1 的 ClientTickEvent 每 tick 有 PRE / END 两次；等价 NeoForge Post 的是 END。
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            TRAILS_BY_ANCHOR.clear();
            return;
        }
        if (TRAILS_BY_ANCHOR.isEmpty()) {
            return;
        }
        pruneExpiredTrails(minecraft.level.getGameTime());
        for (BladeTrail trail : TRAILS_BY_ANCHOR.values()) {
            trail.spawnPendingParticles(minecraft.level);
        }
    }

    /**
     * 实体画完后再画光轨：相机相对世界，不跟玩家身体 PoseStack，弧不会拧。
     */
    @SubscribeEvent
    public static void renderSlashTrails(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            return;
        }
        if (TRAILS_BY_ANCHOR.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Vec3 cameraWorld = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
        poseStack.pushPose();
        poseStack.translate(-cameraWorld.x, -cameraWorld.y, -cameraWorld.z);
        for (BladeTrail trail : TRAILS_BY_ANCHOR.values()) {
            trail.render(poseStack, bufferSource, cameraWorld);
        }
        poseStack.popPose();
        bufferSource.endBatch();
    }

    private static void pruneExpiredTrails(long gameTimeTicks) {
        Iterator<Map.Entry<UUID, BladeTrail>> iterator = TRAILS_BY_ANCHOR.entrySet().iterator();
        while (iterator.hasNext()) {
            BladeTrail trail = iterator.next().getValue();
            if (gameTimeTicks - trail.lastRecordGameTimeTicks > TRAIL_LINGER_TICKS) {
                iterator.remove();
            }
        }
    }

    /**
     * 单个实体当前挥砍留下的刃位姿历史：刃尖 ribbon + 扫面 + 星星。
     */
    private static final class BladeTrail {

        private final ArrayDeque<BladeSample> bladeSamples = new ArrayDeque<>();
        private Vec3 lastTipWorld;
        private Vec3 lastTickTipWorld;
        private Vec3 pendingParticleRootWorld;
        private Vec3 pendingParticleTipWorld;
        private Vec3 pendingParticleTipTravel;
        private boolean hasPendingParticles;
        private long lastRecordGameTimeTicks = Long.MIN_VALUE;
        private long lastParticleGameTimeTicks = Long.MIN_VALUE;
        private int lastSlashSequenceIndex = Integer.MIN_VALUE;

        private void record(
                int sequenceIndex,
                Vec3 bladeRootWorld,
                Vec3 bladeTipWorld,
                Level level,
                float bladeAgeTicks
        ) {
            long gameTimeTicks = level.getGameTime();
            if (shouldResetForNewSlash(sequenceIndex, bladeTipWorld)) {
                bladeSamples.clear();
                lastTipWorld = null;
                lastTickTipWorld = null;
            } else if (!bladeSamples.isEmpty() && bladeAgeTicks <= bladeSamples.peekLast().ageTicks) {
                // 同一帧多次渲染（光影阴影 pass 等）或年龄同步回跳：不重复写点。
                return;
            }

            bladeSamples.addLast(new BladeSample(bladeRootWorld, bladeTipWorld, bladeAgeTicks));
            while (bladeSamples.size() > MAX_SWEEP_SAMPLE_COUNT
                    || bladeAgeTicks - bladeSamples.peekFirst().ageTicks > SWEEP_HISTORY_TICKS) {
                bladeSamples.removeFirst();
            }

            queueSlashParticles(bladeRootWorld, bladeTipWorld, gameTimeTicks);

            lastTipWorld = bladeTipWorld;
            lastRecordGameTimeTicks = gameTimeTicks;
        }

        private boolean shouldResetForNewSlash(int sequenceIndex, Vec3 bladeTipWorld) {
            boolean changed = sequenceIndex != lastSlashSequenceIndex;
            lastSlashSequenceIndex = sequenceIndex;
            if (changed) {
                return true;
            }
            return lastTipWorld != null
                    && lastTipWorld.distanceTo(bladeTipWorld) > SLASH_RESET_DISTANCE_BLOCKS;
        }

        private void queueSlashParticles(
                Vec3 bladeRootWorld,
                Vec3 bladeTipWorld,
                long gameTimeTicks
        ) {
            if (gameTimeTicks == lastParticleGameTimeTicks) {
                return;
            }
            pendingParticleTipTravel = lastTickTipWorld == null
                    ? Vec3.ZERO
                    : bladeTipWorld.subtract(lastTickTipWorld);
            pendingParticleRootWorld = bladeRootWorld;
            pendingParticleTipWorld = bladeTipWorld;
            hasPendingParticles = true;
            lastTickTipWorld = bladeTipWorld;
            lastParticleGameTimeTicks = gameTimeTicks;
        }

        private void spawnPendingParticles(Level level) {
            if (!hasPendingParticles || pendingParticleRootWorld == null || pendingParticleTipWorld == null) {
                return;
            }
            CarianSlicerFx.spawnAlongSlash(
                    level,
                    pendingParticleRootWorld,
                    pendingParticleTipWorld,
                    pendingParticleTipTravel == null ? Vec3.ZERO : pendingParticleTipTravel
            );
            hasPendingParticles = false;
        }

        private void render(
                PoseStack poseStack,
                MultiBufferSource bufferSource,
                Vec3 cameraWorld
        ) {
            if (bladeSamples.size() < 2) {
                return;
            }
            List<Vec3> tipHistory = new ArrayList<>(bladeSamples.size());
            for (BladeSample sample : bladeSamples) {
                tipHistory.add(sample.tipWorld);
            }
            Vec3 latestTip = tipHistory.get(tipHistory.size() - 1);
            // 历史点不含「当前头」重复：末点即最新采样；renderOrigin=ZERO 因 PoseStack 已 -camera。
            List<Vec3> tipHistoryWithoutHead = tipHistory.subList(0, tipHistory.size() - 1);
            GlintstoneTrailRenderer.renderHistoryRibbon(
                    poseStack,
                    bufferSource,
                    Vec3.ZERO,
                    latestTip,
                    cameraWorld,
                    tipHistoryWithoutHead,
                    TIP_TRAIL_STYLE,
                    TRAIL_GLOW_COLOR_ARGB,
                    TRAIL_CORE_COLOR_ARGB
            );
            renderSweepRibbon(poseStack, bufferSource);
        }

        /**
         * 相邻刃位姿连成四边形：刃根→刃尖扫过的月牙面。
         */
        private void renderSweepRibbon(PoseStack poseStack, MultiBufferSource bufferSource) {
            if (bladeSamples.size() < 2) {
                return;
            }
            VertexConsumer consumer = bufferSource.getBuffer(GlintstoneTrailRenderTypes.TRANSLUCENT);
            Matrix4f poseMatrix = poseStack.last().pose();
            int red = (SWEEP_COLOR_ARGB >> 16) & 0xFF;
            int green = (SWEEP_COLOR_ARGB >> 8) & 0xFF;
            int blue = SWEEP_COLOR_ARGB & 0xFF;
            int alpha = (SWEEP_COLOR_ARGB >>> 24) & 0xFF;
            BladeSample[] samples = bladeSamples.toArray(BladeSample[]::new);
            for (int sampleIndex = 0; sampleIndex < samples.length - 1; sampleIndex++) {
                BladeSample older = samples[sampleIndex];
                BladeSample newer = samples[sampleIndex + 1];
                float olderAlphaScale = (sampleIndex + 1f) / samples.length;
                float newerAlphaScale = (sampleIndex + 2f) / samples.length;
                putSweepVertex(consumer, poseMatrix, older.rootWorld, red, green, blue, (int) (alpha * olderAlphaScale * 0.55f));
                putSweepVertex(consumer, poseMatrix, older.tipWorld, red, green, blue, (int) (alpha * olderAlphaScale));
                putSweepVertex(consumer, poseMatrix, newer.tipWorld, red, green, blue, (int) (alpha * newerAlphaScale));
                putSweepVertex(consumer, poseMatrix, newer.rootWorld, red, green, blue, (int) (alpha * newerAlphaScale * 0.55f));
            }
        }

        private static void putSweepVertex(
                VertexConsumer consumer,
                Matrix4f poseMatrix,
                Vec3 worldPosition,
                int red,
                int green,
                int blue,
                int alpha
        ) {
            consumer.vertex(poseMatrix, (float) worldPosition.x, (float) worldPosition.y, (float) worldPosition.z)
                    .color(red, green, blue, Mth.clamp(alpha, 0, 255))
                    .uv(0.5f, 0.5f)
                    .overlayCoords(OverlayTexture.NO_OVERLAY)
                    .uv2(LightTexture.FULL_BRIGHT)
                    .normal(0.0f, 1.0f, 0.0f)
                    .endVertex();
        }
    }

    /**
     * 一个刃位姿：刃根 / 刃尖世界坐标与对应的剑视觉年龄（tick）。
     */
    private record BladeSample(Vec3 rootWorld, Vec3 tipWorld, float ageTicks) {
    }
}
