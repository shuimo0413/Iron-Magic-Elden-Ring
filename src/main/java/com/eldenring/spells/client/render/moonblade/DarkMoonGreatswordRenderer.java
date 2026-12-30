package com.eldenring.spells.client.render.moonblade;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.client.render.ShaderDepthProxy;
import com.eldenring.spells.registry.ModDataComponents;
import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** BB 模型的剑尖超出原版坐标范围，剑刃和护手也有非 22.5° 步进的旋转。重载资源时一次性烘焙。 */
public final class DarkMoonGreatswordRenderer extends BlockEntityWithoutLevelRenderer implements IClientItemExtensions {
    private static final ResourceLocation MODEL = id("meshes/dark_moon_greatsword.json");
    private static final ResourceLocation TEXTURE = id("textures/item/dark_moon_greatsword.png");
    private static final ResourceLocation MIST = id("textures/particle/frost_mist.png");
    private static final ResourceLocation GLOW = id("textures/entity/glintstone/comet_glow.png");
    private static final ResourceLocation STAR = id("textures/particle/frost_star.png");
    private static List<Vertex> mesh = List.of();

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(EldenRingSpellsMod.MOD_ID, path);
    }

    public DarkMoonGreatswordRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return this; }

    private record Cube(float[] start, float[] end, float[] pivot, float angle, Map<String, float[]> uv) {}
    private record Vertex(Vector3f pos, Vector3f normal, float u, float v) {}

    public static void bake(ResourceManager resources) {
        List<Vertex> vertices = new ArrayList<>();
        try (var reader = resources.openAsReader(MODEL)) {
            for (Cube cube : new Gson().fromJson(reader, Cube[].class)) {
                float angle = cube.angle * Mth.DEG_TO_RAD;
                var pivot = new Vector3f(cube.pivot);
                for (Direction side : Direction.values()) {
                    var normal = side.step().rotateZ(angle);
                    var face = FaceInfo.fromFacing(side);
                    var uv = cube.uv.get(side.getName());
                    for (int i = 0; i < 4; i++) {
                        var corner = face.getVertexInfo(i);
                        var pos = new Vector3f(
                                corner.xFace == FaceInfo.Constants.MIN_X ? cube.start[0] : cube.end[0],
                                corner.yFace == FaceInfo.Constants.MIN_Y ? cube.start[1] : cube.end[1],
                                corner.zFace == FaceInfo.Constants.MIN_Z ? cube.start[2] : cube.end[2]);
                        pos.sub(pivot).rotateZ(angle).add(pivot);
                        vertices.add(new Vertex(pos, normal, uv[i < 2 ? 0 : 2] / 64f, uv[i == 0 || i == 3 ? 1 : 3] / 128f));
                    }
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        mesh = List.copyOf(vertices);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poses, MultiBufferSource buffers,
                             int light, int overlay) {
        boolean held = context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        boolean lit = held && stack.has(ModDataComponents.MOONLIT);
        poses.pushPose();
        poses.scale(1f / 16, 1f / 16, 1f / 16);
        var pose = poses.last();
        var type = lit ? ShaderDepthProxy.solidEmissive(TEXTURE) : RenderType.entityCutoutNoCull(TEXTURE);
        var out = ItemRenderer.getFoilBufferDirect(buffers, type, false, stack.hasFoil());
        for (Vertex vertex : mesh) {
            var p = vertex.pos;
            var n = vertex.normal;
            out.addVertex(pose.pose(), p.x, p.y, p.z).setColor(lit ? 0xFFE4F6FF : 0xFFFFFFFF)
                    .setUv(vertex.u, vertex.v).setOverlay(overlay).setLight(lit ? LightTexture.FULL_BRIGHT : light)
                    .setNormal(pose, n.x, n.y, n.z);
        }
        var client = Minecraft.getInstance();
        if (lit && client.level != null) {
            float time = (client.level.getGameTime() % 24000) + client.getTimer().getGameTimeDeltaPartialTick(false);
            aura(pose.pose(), buffers, time);
        }
        poses.popPose();
    }

    // 在剑的局部空间绘制交叉光晕和沿刃升腾的雾，第一、第三人称及横扫中都跟随握点。
    private static void aura(Matrix4f pose, MultiBufferSource buffers, float time) {
        var glow = buffers.getBuffer(RenderType.entityTranslucentEmissive(GLOW));
        float pulse = 1 + 0.09f * Mth.sin(time * 0.17f);
        sprite(glow, pose, 8, 14, 8, 8 * pulse, 24, 0, 0xA069A6FF);
        sprite(glow, pose, 8, 14, 8, 5 * pulse, 24, Mth.HALF_PI, 0xA0579EFF);
        sprite(glow, pose, 8, -4, 8, 10, 10, 0, 0x7774AAFF);
        for (int side = -1; side <= 1; side += 2) {
            sprite(glow, pose, 8 + side * 2.13f, 10, 8.46f, 2.4f * pulse, 18, 0, 0xABA8E7FF);
            sprite(glow, pose, 8 + side * 2.13f, 10, 7.54f, 2.4f * pulse, 18, 0, 0xABA8E7FF);
        }
        var mist = buffers.getBuffer(RenderType.entityTranslucentEmissive(MIST));
        for (int i = 0; i < 24; i++) {
            float life = (time / 38f + i * 0.618f) % 1;
            float angle = i * 2.4f + life * 1.6f;
            float r = 2.4f + life * 2.1f;
            float y = -6 + (i * 13 % 34) + life * 7;
            int alpha = (int) (205 * Mth.sin(life * Mth.PI));
            sprite(mist, pose, 8 + r * Mth.cos(angle), y, 8 + r * 0.6f * Mth.sin(angle),
                    2.6f + 2 * life, 4 + 3 * life, angle, alpha << 24 | 0xBDEBFF);
        }
        var stars = buffers.getBuffer(RenderType.entityTranslucentEmissive(STAR));
        for (int i = 0; i < 16; i++) {
            float life = (time / 26f + i * 0.37f) % 1;
            float size = Mth.sin(life * Mth.PI) * 0.77f;
            sprite(stars, pose, 8 + (i % 2 == 0 ? 1 : -1) * (2.25f + life), -4 + i * 2.2f + life * 5,
                    8 + Mth.sin(i * 4.2f), size, size, i * 1.7f, 0xEAEDFFFF);
        }
    }

    private static void sprite(VertexConsumer out, Matrix4f pose, float x, float y, float z,
                               float width, float height, float angle, int color) {
        float dx = width * Mth.cos(angle), dz = width * Mth.sin(angle);
        point(out, pose, x - dx, y + height, z - dz, 0, 0, color);
        point(out, pose, x - dx, y - height, z - dz, 0, 1, color);
        point(out, pose, x + dx, y - height, z + dz, 1, 1, color);
        point(out, pose, x + dx, y + height, z + dz, 1, 0, color);
    }

    private static void point(VertexConsumer out, Matrix4f pose, float x, float y, float z, float u, float v, int color) {
        out.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }
}
