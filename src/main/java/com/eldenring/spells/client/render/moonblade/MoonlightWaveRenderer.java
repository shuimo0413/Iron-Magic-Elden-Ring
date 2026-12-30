package com.eldenring.spells.client.render.moonblade;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.client.render.ShaderDepthProxy;
import com.eldenring.spells.entity.MoonlightWaveProjectile;
import com.eldenring.spells.spell.combat.GlintstoneArcCombat;
import com.eldenring.spells.spell.combat.GlintstoneArcCombat.ArcBasis;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** 按冰雾采样的同一圆弧铺开渐变刃纹。交叉两片，平视也能看清刃线。 */
public final class MoonlightWaveRenderer extends EntityRenderer<MoonlightWaveProjectile> {
    private static final ResourceLocation WAVE = ResourceLocation.fromNamespaceAndPath(
            EldenRingSpellsMod.MOD_ID, "textures/entity/moonlight_wave.png");
    private static final int SEGMENTS = 32;

    public MoonlightWaveRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override public ResourceLocation getTextureLocation(MoonlightWaveProjectile wave) { return WAVE; }

    @Override
    public void render(MoonlightWaveProjectile wave, float yaw, float partialTicks, PoseStack poses,
                       MultiBufferSource buffers, int light) {
        var basis = ArcBasis.fromFlightDirection(wave.resolveFlightDirection());
        var radius = GlintstoneArcCombat.crescentOuterRadius(wave.currentHalfWidthBlocks(partialTicks));
        var halfAngle = Math.toRadians(GlintstoneArcCombat.CRESCENT_HALF_ANGLE_DEGREES);
        var buffer = buffers.getBuffer(ShaderDepthProxy.solidEmissive(WAVE));
        Matrix4f matrix = poses.last().pose();
        Vec3 previous = Vec3.ZERO;
        for (int i = 0; i <= SEGMENTS; i++) {
            float u = (float) i / SEGMENTS;
            double angle = (2 * u - 1) * halfAngle;
            Vec3 point = basis.forward().scale(radius * (Math.cos(angle) - 1))
                    .add(basis.right().scale(radius * Math.sin(angle)));
            if (i > 0) {
                strip(matrix, buffer, previous, point, basis.up().scale(0.58), u);
                strip(matrix, buffer, previous, point, basis.forward().scale(0.95), u);
            }
            previous = point;
        }
    }

    private static void strip(Matrix4f pose, VertexConsumer out, Vec3 a, Vec3 b, Vec3 span, float u) {
        float from = u - 1f / SEGMENTS;
        vertex(pose, out, a.add(span), from, 0);
        vertex(pose, out, a.subtract(span), from, 1);
        vertex(pose, out, b.subtract(span), u, 1);
        vertex(pose, out, b.add(span), u, 0);
    }

    private static void vertex(Matrix4f pose, VertexConsumer out, Vec3 point, float u, float v) {
        out.addVertex(pose, (float) point.x, (float) point.y, (float) point.z)
                .setColor(0xFFFFFFFF).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }
}
