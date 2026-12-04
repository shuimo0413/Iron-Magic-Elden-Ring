package com.eldenring.spells.registry;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.block.TerraMagicaGeneratorBlock;
import com.eldenring.spells.world.GlintstoneColor;
import com.eldenring.spells.world.GoldenTreeGrowers;

import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

/**
 * 方块注册：每色一套辉石水晶簇 / 水晶块，外加魔法之境生成器。
 * <p>
 * 逻辑类不按颜色复制；颜色数据在 {@link GlintstoneColor}。
 * 墙上水晶只保留最大簇一档（无小/中/大芽）。不生长、无建材、无矿石。
 */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(EldenRingSpellsMod.MOD_ID);

    /** 按颜色索引的一整套方块句柄，供世界生成与创造栏遍历。 */
    public static final Map<GlintstoneColor, ColorSet> BY_COLOR = new EnumMap<>(GlintstoneColor.class);

    static {
        for (GlintstoneColor color : GlintstoneColor.values()) {
            BY_COLOR.put(color, ColorSet.register(color));
        }
    }

    /**
     * 魔法之境生成器：水平半径 64 格内刷魔法光带的纯视觉方块（覆盖并集，叠放不增密）。
     * 亮度 7 只是让方块本身带点微光；活塞推不动，保证覆盖源坐标不会悄悄迁移。
     */
    public static final DeferredBlock<TerraMagicaGeneratorBlock> TERRA_MAGICA_GENERATOR = BLOCKS.registerBlock(
            "terra_magica_generator",
            TerraMagicaGeneratorBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 7)
                    .requiresCorrectToolForDrops()
                    .pushReaction(PushReaction.BLOCK)
    );

    /**
     * 黄金树树叶：原版 {@link LeavesBlock} 腐烂逻辑；贴图自带金色，不做生物群系染色。
     */
    public static final DeferredBlock<LeavesBlock> GOLDEN_TREE_LEAVES = BLOCKS.registerBlock(
            "golden_tree_leaves",
            LeavesBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(0.2F)
                    .randomTicks()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .pushReaction(PushReaction.DESTROY)
                    .isRedstoneConductor((state, level, pos) -> false)
    );

    /**
     * 黄金原木：与橡木原木同类（{@link RotatedPillarBlock}，三轴放置、斧头可去皮的基础行为），
     * 硬度 / 抗性 / 音效与原版橡木原木一致（2.0 / 2.0）。
     */
    public static final DeferredBlock<RotatedPillarBlock> GOLDEN_LOG = BLOCKS.registerBlock(
            "golden_log",
            RotatedPillarBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()
    );

    /**
     * 小黄金树树苗：行为同原版树苗（骨粉 / 随机刻长成树），树形见 {@link GoldenTreeGrowers}。
     */
    public static final DeferredBlock<SaplingBlock> GOLDEN_SAPLING = BLOCKS.registerBlock(
            "golden_sapling",
            props -> new SaplingBlock(GoldenTreeGrowers.GOLDEN, props),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(PushReaction.DESTROY)
    );

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }

    /**
     * 单色辉石矿物套装。字段均为 Deferred，注册完成后 {@link DeferredBlock#get()} 可用。
     */
    public static final class ColorSet {
        public final GlintstoneColor color;
        public final DeferredBlock<Block> crystalBlock;
        public final DeferredBlock<AmethystClusterBlock> cluster;

        private ColorSet(
                GlintstoneColor color,
                DeferredBlock<Block> crystalBlock,
                DeferredBlock<AmethystClusterBlock> cluster
        ) {
            this.color = color;
            this.crystalBlock = crystalBlock;
            this.cluster = cluster;
        }

        private static ColorSet register(GlintstoneColor color) {
            String prefix = color.idPrefix();
            MapColor mapColor = color.mapColor();

            DeferredBlock<Block> crystalBlock = BLOCKS.registerBlock(
                    prefix + "_glintstone_block",
                    AmethystBlock::new,
                    BlockBehaviour.Properties.of()
                            .mapColor(mapColor)
                            .strength(1.5F)
                            .sound(SoundType.AMETHYST)
                            .requiresCorrectToolForDrops()
            );

            // 高度 7 / 半宽 3 像素：对标原版紫水晶完整簇
            DeferredBlock<AmethystClusterBlock> cluster = registerCluster(
                    prefix + "_glintstone_cluster", mapColor, 7.0F, 3.0F, 5);

            return new ColorSet(color, crystalBlock, cluster);
        }

        private static DeferredBlock<AmethystClusterBlock> registerCluster(
                String id,
                MapColor mapColor,
                float height,
                float xzOffset,
                int lightLevel
        ) {
            return BLOCKS.registerBlock(
                    id,
                    props -> new AmethystClusterBlock(height, xzOffset, props),
                    BlockBehaviour.Properties.of()
                            .mapColor(mapColor)
                            .forceSolidOn()
                            .noOcclusion()
                            .sound(SoundType.AMETHYST_CLUSTER)
                            .strength(1.5F)
                            .lightLevel(state -> lightLevel)
                            .pushReaction(PushReaction.DESTROY)
            );
        }
    }
}
