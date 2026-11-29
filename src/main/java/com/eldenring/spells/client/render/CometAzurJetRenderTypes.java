package com.eldenring.spells.client.render;

import com.eldenring.spells.client.render.glintstone.GlintstoneCometModels;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

/**
 * 彗星亚兹勒喷流网格：动态星云壳 + 两端光核。
 * <p>
 * 不用辉石拖尾那种朝相机的扁带，否则侧面一定是十字/薄片。
 * 不写深度，半透明叠层才不会把后面的细丝裁掉。
 */
public final class CometAzurJetRenderTypes {

    /** 低密度星云壳：标准半透明，在白天天空上保留深邃冰蓝底色。 */
    public static final RenderType CYLINDER = create(
            "iss_elden_ring_comet_azur_cylinder",
            GlintstoneCometModels.TRAIL_BEAM_TEXTURE,
            RenderStateShard.TRANSLUCENT_TRANSPARENCY
    );

    /** 两端光晕与细碎星尘：加法，复用柔边彗星光斑。 */
    public static final RenderType ORIGIN_GLOW = create(
            "iss_elden_ring_comet_azur_origin_glow",
            GlintstoneCometModels.COMET_GLOW_TEXTURE,
            RenderStateShard.LIGHTNING_TRANSPARENCY
    );

    /** 亮芯管：加法，圆柱中心一条更亮的细管。 */
    public static final RenderType CORE = create(
            "iss_elden_ring_comet_azur_core",
            GlintstoneCometModels.TRAIL_BEAM_TEXTURE,
            RenderStateShard.LIGHTNING_TRANSPARENCY
    );

    private CometAzurJetRenderTypes() {
    }

    private static RenderType create(
            String name,
            net.minecraft.resources.ResourceLocation texture,
            RenderStateShard.TransparencyStateShard transparency
    ) {
        RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(transparency)
                // 所有颜色层仍参与世界深度测试；仅禁止写深度，绝不使用穿墙的 NO_DEPTH_TEST。
                .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
                .setCullState(RenderStateShard.NO_CULL)
                .setLightmapState(RenderStateShard.LIGHTMAP)
                .setOverlayState(RenderStateShard.OVERLAY)
                .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                .createCompositeState(false);
        return RenderType.create(
                name,
                DefaultVertexFormat.NEW_ENTITY,
                VertexFormat.Mode.QUADS,
                24576,
                false,
                true,
                state
        );
    }
}
