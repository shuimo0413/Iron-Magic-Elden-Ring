package com.eldenring.spells.client.render.carian;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.spell.blueGlintstone.CarianGrandeurSpell;
import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.UncheckedIOException;

/** 共用一张 64×64 UV 图。魔力刃在武器局部坐标展开，跟随双手下劈。 */
public final class CarianKnightsSwordRenderer extends BlockEntityWithoutLevelRenderer implements IClientItemExtensions {
    private static final ResourceLocation MODEL = id("meshes/carian_knights_sword.json");
    private static final ResourceLocation TEXTURE = id("textures/item/carian_knights_sword.png");
    private static Mesh mesh;

    private record Mesh(float[][][] steel, float[][][] magic) {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(EldenRingSpellsMod.MOD_ID, path);
    }

    public CarianKnightsSwordRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return this; }

    /** 每面四顶点，预计算法线和归一化 UV，避免逐帧计算。 */
    public static void bake(ResourceManager resources) {
        try (var reader = resources.openAsReader(MODEL)) {
            mesh = new Gson().fromJson(reader, Mesh.class);
            for (var section : new float[][][][]{mesh.steel, mesh.magic}) {
                for (var face : section) {
                    var corner = new Vector3f(face[0]);
                    var normal = new Vector3f(face[1]).sub(corner).cross(new Vector3f(face[3]).sub(corner)).normalize();
                    for (int i = 0; i < 4; i++) {
                        var p = face[i];
                        face[i] = new float[]{p[0], p[1], p[2], p[3] / 64, p[4] / 64, normal.x, normal.y, normal.z};
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poses,
                             MultiBufferSource buffers, int light, int overlay) {
        if (mesh == null) return;
        poses.pushPose();
        poses.translate(0.5, 0.5, 0.5);
        poses.scale(1f / 16, 1f / 16, 1f / 16);
        var metal = ItemRenderer.getFoilBufferDirect(buffers, RenderType.entityCutoutNoCull(TEXTURE), false, stack.hasFoil());
        draw(mesh.steel, poses.last(), metal, light, overlay, 255);
        boolean held = context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        var animation = held ? CarianGrandeurAnimation.active(stack, context.firstPerson()) : null;
        if (animation != null) {
            var stats = CarianGrandeurSpell.stats;
            float scale = (float) stats.scale(animation.stage());
            float growth = Math.min(1, (animation.getCurrentTick() + 1) / 8f);
            float length = (float) (stats.reach() * scale * 16 - 9);
            poses.translate(0, 3, 0);
            poses.scale(scale * growth, (20 + (length - 20) * growth) / 20, scale * growth);
            var magic = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
            draw(mesh.magic, poses.last(), magic, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 220);
            poses.scale(1.18f, 1.015f, 1.18f);
            draw(mesh.magic, poses.last(), magic, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 55);
        }
        poses.popPose();
    }

    private static void draw(float[][][] faces, PoseStack.Pose pose, VertexConsumer out, int light, int overlay, int alpha) {
        for (var face : faces) {
            for (var p : face) {
                out.addVertex(pose.pose(), p[0], p[1], p[2]).setColor(255, 255, 255, alpha)
                        .setUv(p[3], p[4]).setOverlay(overlay).setLight(light).setNormal(pose, p[5], p[6], p[7]);
            }
        }
    }
}
