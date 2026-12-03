package com.eldenring.spells.client.render;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.client.render.glintstone.GlintstoneCometModels;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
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

    /**
     * 1.20.1 的 {@code TRANSLUCENT_TRANSPARENCY} 等是 {@link RenderStateShard} 的 protected 常量，
     * 跨包无法引用。这里按原版定义重建同语义实例：
     * 设置阶段开混合并 {@code blendFuncSeparate(源 alpha, 1-源 alpha, 1, 1-源 alpha)}，
     * 清除阶段关混合并恢复默认混合函数。混合语义与 1.21.1 分支完全一致。
     */
    private static final RenderStateShard.TransparencyStateShard TRANSLUCENT_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard(
                    "iss_elden_ring_comet_azur_translucent_transparency",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFuncSeparate(
                                GlStateManager.SourceFactor.SRC_ALPHA,
                                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                                GlStateManager.SourceFactor.ONE,
                                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
                        );
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    }
            );

    /** 加法混合：源颜色 × 源 alpha + 目标颜色 × 1，用于口部光晕与加色亮丝。 */
    private static final RenderStateShard.TransparencyStateShard LIGHTNING_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard(
                    "iss_elden_ring_comet_azur_lightning_transparency",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(
                                GlStateManager.SourceFactor.SRC_ALPHA,
                                GlStateManager.DestFactor.ONE
                        );
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    }
            );

    /** 只写颜色、不写深度：半透明叠层才不会把后面的细丝裁掉。 */
    private static final RenderStateShard.WriteMaskStateShard COLOR_WRITE =
            new RenderStateShard.WriteMaskStateShard(true, false);

    /** 参与世界深度测试，禁止写深度；绝不用穿墙的 NO_DEPTH_TEST。 */
    private static final RenderStateShard.DepthTestStateShard LEQUAL_DEPTH_TEST =
            new RenderStateShard.DepthTestStateShard("<=", 515);

    /** 关背面剔除：管壁与圆球从内侧看也要可见。 */
    private static final RenderStateShard.CullStateShard NO_CULL =
            new RenderStateShard.CullStateShard(false);

    /** 采样 lightmap（顶点光写 FULL_BRIGHT）。 */
    private static final RenderStateShard.LightmapStateShard LIGHTMAP =
            new RenderStateShard.LightmapStateShard(true);

    /** 采样 overlay（顶点写 NO_OVERLAY）。 */
    private static final RenderStateShard.OverlayStateShard OVERLAY =
            new RenderStateShard.OverlayStateShard(true);

    /** 自发光实体着色器，等效 1.21.1 的 {@code RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER}。 */
    private static final RenderStateShard.ShaderStateShard ENTITY_TRANSLUCENT_EMISSIVE_SHADER =
            new RenderStateShard.ShaderStateShard(GameRenderer::getRendertypeEntityTranslucentEmissiveShader);

    /** 暗芯吸光层贴图：压黑绿、空隙透明。 */
    public static final ResourceLocation DARK_TEXTURE = new ResourceLocation(
            EldenRingSpellsMod.MOD_ID, "textures/particle/comet_azur_jet_dark.png");

    /** 暗焰滚动壳贴图：中段蓝绿流纹。 */
    public static final ResourceLocation FLOW_TEXTURE = new ResourceLocation(
            EldenRingSpellsMod.MOD_ID, "textures/particle/comet_azur_jet_flow.png");

    /** 加色亮丝贴图：只含连续脊，散点已清零。 */
    public static final ResourceLocation EMISSION_TEXTURE = new ResourceLocation(
            EldenRingSpellsMod.MOD_ID, "textures/particle/comet_azur_jet_emission.png");

    /** 暗芯 / 暗焰壳：标准半透明。 */
    public static final RenderType DARK_VEIL = create(
            "iss_elden_ring_comet_azur_dark_veil",
            DARK_TEXTURE,
            TRANSLUCENT_TRANSPARENCY
    );

    /** 滚动星云壳：标准半透明。 */
    public static final RenderType FLOW_SHELL = create(
            "iss_elden_ring_comet_azur_flow_shell",
            FLOW_TEXTURE,
            TRANSLUCENT_TRANSPARENCY
    );

    /** 加色亮丝壳与螺旋丝。 */
    public static final RenderType EMISSION = create(
            "iss_elden_ring_comet_azur_emission",
            EMISSION_TEXTURE,
            LIGHTNING_TRANSPARENCY
    );

    /** 两端光晕与碎星：加法，复用柔边彗星光斑。 */
    public static final RenderType ORIGIN_GLOW = create(
            "iss_elden_ring_comet_azur_origin_glow",
            GlintstoneCometModels.COMET_GLOW_TEXTURE,
            LIGHTNING_TRANSPARENCY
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
                .setShaderState(ENTITY_TRANSLUCENT_EMISSIVE_SHADER)
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(transparency)
                // 所有颜色层仍参与世界深度测试；仅禁止写深度，绝不使用穿墙的 NO_DEPTH_TEST。
                .setDepthTestState(LEQUAL_DEPTH_TEST)
                .setCullState(NO_CULL)
                .setLightmapState(LIGHTMAP)
                .setOverlayState(OVERLAY)
                .setWriteMaskState(COLOR_WRITE)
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
