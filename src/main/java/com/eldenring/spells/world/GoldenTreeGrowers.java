package com.eldenring.spells.world;

import com.eldenring.spells.EldenRingSpellsMod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

/**
 * 小黄金树的生长器：树苗长成树时使用 datapack 里的 configured_feature。
 * <p>
 * 树形（笔直主干 + 顶部不规则散开的树冠，树叶离原木不超过 5 格，不会腐烂）写在
 * {@code data/iss_elden_ring/worldgen/configured_feature/golden_tree.json}，
 * 这里只负责把树苗和该 feature 绑起来。该树不进任何生物群系（没有 placed_feature / biome_modifier），
 * 只能由树苗生长得到。
 */
public final class GoldenTreeGrowers {
    /** 小黄金树的 configured_feature 键；与 JSON 文件名严格一致。 */
    public static final ResourceKey<ConfiguredFeature<?, ?>> GOLDEN_TREE = ResourceKey.create(
            Registries.CONFIGURED_FEATURE,
            ResourceLocation.fromNamespaceAndPath(EldenRingSpellsMod.MOD_ID, "golden_tree"));

    /** 仅普通 1x1 树苗树形；没有 2x2 巨树、没有开花变种。 */
    public static final TreeGrower GOLDEN = new TreeGrower(
            "golden",
            Optional.empty(),
            Optional.of(GOLDEN_TREE),
            Optional.empty());

    private GoldenTreeGrowers() {
    }
}
