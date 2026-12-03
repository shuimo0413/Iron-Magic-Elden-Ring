package com.eldenring.spells.client.render;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.client.render.glintstone.GlintstoneCometModels;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * 彗星亚兹勒喷流分层渲染类型：破碎内层流纹 / 青绿体积 / 破碎暗边 / 加色亮丝。
 * <p>
 * 主体、内层和暗边走普通透明，亮丝和光斑走加法；不靠 bloom 填补主轴轮廓，
 * 也不设白热芯 / 均匀实管——最亮由贴图本色封顶到苍青 {@code #82C0C8}。
 * 颜色层参与世界深度测试但不写深度；内层另交只写深度的代理。
 */
public final class CometAzurJetRenderTypes {

    /** 暗芯吸光层贴图：压黑绿、空隙透明。 */
    public static final ResourceLocation DARK_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            EldenRingSpellsMod.MOD_ID, "textures/particle/comet_azur_jet_dark.png");

    /** 暗焰滚动壳贴图：中段蓝绿流纹。 */
    public static final ResourceLocation FLOW_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            EldenRingSpellsMod.MOD_ID, "textures/particle/comet_azur_jet_flow.png");

    /** 加色亮丝贴图：只含连续脊，散点已清零。 */
    public static final ResourceLocation EMISSION_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            EldenRingSpellsMod.MOD_ID, "textures/particle/comet_azur_jet_emission.png");

    /** 暗芯 / 暗焰壳：标准半透明。 */
    public static final RenderType DARK_VEIL = create(
            "iss_elden_ring_comet_azur_dark_veil",
            DARK_TEXTURE,
            RenderStateShard.TRANSLUCENT_TRANSPARENCY
    );

    /** 滚动星云壳：标准半透明。 */
    public static final RenderType FLOW_SHELL = create(
            "iss_elden_ring_comet_azur_flow_shell",
            FLOW_TEXTURE,
            RenderStateShard.TRANSLUCENT_TRANSPARENCY
    );

    /** 加色亮丝壳与螺旋丝。 */
    public static final RenderType EMISSION = create(
            "iss_elden_ring_comet_azur_emission",
            EMISSION_TEXTURE,
            RenderStateShard.LIGHTNING_TRANSPARENCY
    );

    /** 两端光晕与碎星：加法，复用柔边彗星光斑。 */
    public static final RenderType ORIGIN_GLOW = create(
            "iss_elden_ring_comet_azur_origin_glow",
            GlintstoneCometModels.COMET_GLOW_TEXTURE,
            RenderStateShard.LIGHTNING_TRANSPARENCY
    );

    /**
     * 仅供深度代理使用的光轨贴图（只写深度、不写颜色）。禁止再拿它画可见层：
     * 其中央是纯白均匀亮带，乘任何顶点色都会读成一根光滑实管。
     */
    public static final ResourceLocation INNER_TEXTURE = GlintstoneCometModels.TRAIL_BEAM_TEXTURE;

    private CometAzurJetRenderTypes() {
    }

    private static RenderType create(
            String name,
            ResourceLocation texture,
            RenderStateShard.TransparencyStateShard transparency
    ) {
        RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(transparency)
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
