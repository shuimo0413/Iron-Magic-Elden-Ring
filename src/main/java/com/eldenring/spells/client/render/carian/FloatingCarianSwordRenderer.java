package com.eldenring.spells.client.render.carian;

import com.eldenring.spells.client.render.ShaderDepthProxy;
import com.eldenring.spells.client.render.moonblade.AdulasMoonbladeTrail;
import com.eldenring.spells.entity.*;
import com.eldenring.spells.registry.ModItems;
import com.eldenring.spells.spell.curve.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/** 绘制独立魔剑。像素网格、刀光与沿刃粒子共用同一个局部变换，避免手臂和相机影响轨迹。 */
public final class FloatingCarianSwordRenderer<T extends Projectile> extends EntityRenderer<T> {
    /** 原像素图柄心高度（模型单位），调大使网格沿刃轴后移。 */
    private static final float HANDLE_Y = 0.156f;
    /** 生成物一单位对应的方块数；调大使刃和柄一起变宽。 */
    private static final float MODEL_SCALE_BLOCKS = 1.7f;
    /** 视锥检测余量（方块），覆盖贯刺最远端，避免锚点在镜头外时剑消失。 */
    private static final double CULL_MARGIN_BLOCKS = 8;
    /** 光轨采样的刃根高度（模型单位）。 */
    private static final float TRAIL_ROOT_HEIGHT = 0.25f;
    /** 光轨采样的刃尖高度（模型单位）。 */
    private static final float TRAIL_TIP_HEIGHT = 0.953f;
    /**
     * 两帧之间补采样的最大间隔（tick）。斩击峰速约 150°/tick，一帧可能转过 50° 以上；
     * 按剑姿曲线补点后扫面边缘仍是圆弧。调小 → 更圆但顶点更多。
     */
    private static final float TRAIL_SUBSAMPLE_STEP_TICKS = 0.1f;
    /** 两次采样相隔超过这么多 tick（卡顿 / 换刀 / 年龄同步跳变）就不补点，避免补出不存在的弧。 */
    private static final float TRAIL_BACKFILL_MAX_TICKS = 2f;
    private final ItemRenderer items;
    private final ItemStack sword;
    private final Style style;
    /** 每把剑上一次写入光轨的视觉年龄（tick），用于补两帧之间的剑姿。 */
    private final Map<Entity, Float> lastTrailSampleAgeByAnchor = new WeakHashMap<>();

    /** 各剑提供时间轴和光轨入口；刃长倍率越高，剑尖离剑柄越远。 */
    public enum Style {
        CARIAN_SLICER(CarianSlicerCastCurve.SLASH_DURATION_TICKS, CarianSlicerCastCurve.HIT_TICK, 1f,
                (anchor, sequence, root, tip, partialTick, bladeAgeTicks) ->
                        CarianSlicerTrail.recordBladePose(anchor, sequence, root, tip, bladeAgeTicks), true),
        CARIAN_GREATSWORD(CarianGreatswordCastCurve.SLASH_CYCLE_TICKS, CarianGreatswordCastCurve.HIT_TICK, 2.2f,
                (anchor, sequence, root, tip, partialTick, bladeAgeTicks) ->
                        CarianGreatswordTrail.recordBladePose(anchor, sequence, root, tip, bladeAgeTicks), true),
        ADULAS_MOONBLADE(AdulasMoonbladeCastCurve.SLASH_CYCLE_TICKS, AdulasMoonbladeCastCurve.HIT_TICK, 2.2f,
                (anchor, sequence, root, tip, partialTick, bladeAgeTicks) ->
                        AdulasMoonbladeTrail.recordBladePose(anchor, sequence, root, tip, bladeAgeTicks), true),
        CARIAN_PIERCER(CarianPiercerCastCurve.SLASH_DURATION_TICKS, CarianPiercerCastCurve.HIT_TICK, 2.2f,
                (anchor, sequence, root, tip, partialTick, bladeAgeTicks) ->
                        CarianPiercerTrail.recordBladePose(anchor, sequence, root, tip, partialTick), false);

        private final int cycleTicks;
        private final int hitTick;
        private final float lengthScale;
        private final TrailSampler trail;
        /** 是否在两帧之间按剑姿曲线补采样；贯刺走直线，不需要。 */
        private final boolean subsampleTrail;

        Style(int cycleTicks, int hitTick, float lengthScale, TrailSampler trail, boolean subsampleTrail) {
            this.cycleTicks = cycleTicks;
            this.hitTick = hitTick;
            this.lengthScale = lengthScale;
            this.trail = trail;
            this.subsampleTrail = subsampleTrail;
        }
    }

    /** 每个锚点有独立历史，同一施法者重新施法也不跨刀拉线。bladeAgeTicks = 剑的视觉年龄（整 tick + 帧内插值）。 */
    private interface TrailSampler {
        void record(Entity anchor, int sequence, Vec3 root, Vec3 tip, float partialTick, float bladeAgeTicks);
    }

    /** 仅缓存物品栈，资源重载后仍向物品渲染器取当前网格。 */
    public FloatingCarianSwordRenderer(EntityRendererProvider.Context context, Style style) {
        super(context);
        this.style = style;
        items = context.getItemRenderer();
        sword = new ItemStack(switch (style) {
            case CARIAN_SLICER -> ModItems.CARIAN_SLICER_SWORD.get();
            case CARIAN_GREATSWORD -> ModItems.CARIAN_GREATSWORD_SWORD.get();
            case CARIAN_PIERCER -> ModItems.CARIAN_PIERCER_SWORD.get();
            case ADULAS_MOONBLADE -> ModItems.ADULAS_MOONBLADE_SWORD.get();
        });
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }

    @Override
    public boolean shouldRender(T entity, Frustum frustum, double x, double y, double z) {
        return entity.shouldRender(x, y, z) && frustum.isVisible(entity.getBoundingBox().inflate(CULL_MARGIN_BLOCKS));
    }

    @Override
    public void render(T anchor, float entityYaw, float partialTick, PoseStack stack,
                       MultiBufferSource buffers, int light) {
        if (!(anchor.getOwner() instanceof LivingEntity owner) || !owner.isAlive()) return;
        int age;
        if (anchor instanceof CarianSlicerEntity blade) {
            age = blade.bladeAgeTicks();
        } else if (anchor instanceof CarianGreatswordEntity blade) {
            age = blade.bladeAgeTicks();
        } else if (anchor instanceof AdulasMoonbladeEntity blade) {
            age = blade.bladeAgeTicks();
        } else if (anchor instanceof CarianPiercerEntity blade) {
            age = blade.bladeAgeTicks();
        } else {
            age = anchor.tickCount;
        }
        if (style == Style.CARIAN_PIERCER && age >= style.cycleTicks) return;
        int sequence = age / style.cycleTicks;
        float tick = age % style.cycleTicks + partialTick;
        FloatingCarianSwordPose pose = poseAt(tick, sequence);
        if (pose.scale() < 0.01f) return;

        Vec3 origin = owner.getPosition(partialTick).add(0, owner.getBbHeight() * 0.5, 0);
        Matrix4f local = bladeMatrix(owner, pose, partialTick);
        Vec3 offset = origin.subtract(anchor.getPosition(partialTick));
        stack.pushPose();
        stack.translate(offset.x, offset.y, offset.z);
        // 1.20.1 PoseStack 用 mulPoseMatrix(Matrix4f)；1.21 才把矩阵重载并入 mulPose。
        stack.mulPoseMatrix(local);
        var model = items.getModel(sword, anchor.level(), owner, anchor.getId());
        var consumer = buffers.getBuffer(ShaderDepthProxy.solidEmissive(InventoryMenu.BLOCK_ATLAS));
        for (var pass : model.getRenderPasses(sword, true)) {
            items.renderModelLists(pass, sword, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, stack, consumer);
        }
        stack.popPose();
        if (pose.trailing()) {
            recordTrail(anchor, owner, origin, local, sequence, age + partialTick, partialTick);
        }
    }

    private FloatingCarianSwordPose poseAt(float tick, int sequence) {
        return switch (style) {
            case CARIAN_PIERCER -> FloatingCarianSwordPose.pierce(tick);
            case CARIAN_SLICER -> FloatingCarianSwordPose.slicer(tick, sequence);
            case CARIAN_GREATSWORD -> FloatingCarianSwordPose.greatsword(tick, sequence);
            case ADULAS_MOONBLADE -> FloatingCarianSwordPose.moonblade(tick, sequence);
        };
    }

    /** 施法者腰部为原点的剑模型变换；贯刺额外跟随准星俯仰。 */
    private Matrix4f bladeMatrix(LivingEntity owner, FloatingCarianSwordPose pose, float partialTick) {
        float yaw = Mth.rotLerp(partialTick, owner.yRotO, owner.getYRot());
        Matrix4f local = new Matrix4f().rotateY(-yaw * Mth.DEG_TO_RAD);
        if (style == Style.CARIAN_PIERCER) {
            // 绕眼高俯仰，剑尖始终向准星方向延伸；横扫则匹配水平扇形。
            float eyeOffset = owner.getEyeHeight() - owner.getBbHeight() * 0.5f;
            local.translate(0, eyeOffset, 0).rotateX(owner.getViewXRot(partialTick) * Mth.DEG_TO_RAD)
                    .translate(0, -eyeOffset, 0);
        }
        float size = MODEL_SCALE_BLOCKS * pose.scale();
        return local.translate(-pose.right(), pose.up(), pose.forward())
                .rotateY(-pose.yaw() * Mth.DEG_TO_RAD).rotateX((90f - pose.pitch()) * Mth.DEG_TO_RAD)
                .rotateY(pose.roll() * Mth.DEG_TO_RAD).scale(size, size * style.lengthScale, size)
                .translate(-0.5f, -HANDLE_Y, -0.5f);
    }

    /**
     * 写入本帧刃根 / 刃尖。上一帧到本帧之间先按剑姿曲线补点，快速斩击的光轨才是圆弧而不是折线。
     * 补点沿用本帧的施法者位置与朝向；0.1 tick 内的身体位移可以忽略。
     */
    private void recordTrail(T anchor, LivingEntity owner, Vec3 origin, Matrix4f local, int sequence,
                             float bladeAgeTicks, float partialTick) {
        if (style.subsampleTrail) {
            Float previousAgeTicks = lastTrailSampleAgeByAnchor.put(anchor, bladeAgeTicks);
            if (previousAgeTicks != null && bladeAgeTicks > previousAgeTicks
                    && bladeAgeTicks - previousAgeTicks <= TRAIL_BACKFILL_MAX_TICKS) {
                float gapTicks = bladeAgeTicks - previousAgeTicks;
                int stepCount = Mth.ceil(gapTicks / TRAIL_SUBSAMPLE_STEP_TICKS);
                for (int stepIndex = 1; stepIndex < stepCount; stepIndex++) {
                    float sampleAgeTicks = previousAgeTicks + gapTicks * stepIndex / stepCount;
                    int sampleSequence = Mth.floor(sampleAgeTicks / style.cycleTicks);
                    if (sampleSequence != sequence) continue;
                    FloatingCarianSwordPose samplePose =
                            poseAt(sampleAgeTicks - sampleSequence * style.cycleTicks, sampleSequence);
                    if (!samplePose.trailing()) continue;
                    Matrix4f sampleLocal = bladeMatrix(owner, samplePose, partialTick);
                    style.trail.record(anchor, sequence, bladePoint(origin, sampleLocal, TRAIL_ROOT_HEIGHT),
                            bladePoint(origin, sampleLocal, TRAIL_TIP_HEIGHT), partialTick, sampleAgeTicks);
                }
            }
        }
        style.trail.record(anchor, sequence, bladePoint(origin, local, TRAIL_ROOT_HEIGHT),
                bladePoint(origin, local, TRAIL_TIP_HEIGHT), partialTick, bladeAgeTicks);
    }

    /** 模型局部 Y 为刃轴，最后才加世界原点，远离出生点也不损失浮点精度。 */
    private static Vec3 bladePoint(Vec3 origin, Matrix4f local, float height) {
        Vector3f point = local.transformPosition(new Vector3f(0.5f, height, 0.5f));
        return origin.add(point.x, point.y, point.z);
    }
}
