package com.eldenring.spells.registry;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.worldgen.structure.AcademyBlendExtentPiece;
import com.eldenring.spells.worldgen.structure.AcademyPiece;
import com.eldenring.spells.worldgen.structure.AcademyStructure;
import com.eldenring.spells.worldgen.structure.GoldTreeBlendExtentPiece;
import com.eldenring.spells.worldgen.structure.GoldTreePiece;
import com.eldenring.spells.worldgen.structure.GoldTreeStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 自定义结构类型与结构片段类型注册（Forge 1.20.1 版）。
 * <p>
 * 结构本身的 biomes / spacing 仍走数据包 JSON；这里只注册
 * {@code "type": "iss_elden_ring:academy"} / {@code gold_tree} 所需的 {@link StructureType}，
 * 以及存档反序列化各 Piece 所需的 {@link StructurePieceType}。
 * <p>
 * 黄金树的 structure / structure_set JSON 故意未放入资源包（下个版本再说），
 * 但类型仍注册，以便模板 NBT 与代码路径先就位。
 * <p>
 * 与 1.21.1 的差异：NeoForge {@code DeferredHolder} → Forge {@link RegistryObject}。
 */
public final class ModStructures {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, EldenRingSpellsMod.MOD_ID);

    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, EldenRingSpellsMod.MOD_ID);

    /**
     * 黄金树：固定格子模板结构（非 jigsaw）。
     */
    public static final RegistryObject<StructureType<GoldTreeStructure>> GOLD_TREE =
            STRUCTURE_TYPES.register("gold_tree", () -> () -> GoldTreeStructure.CODEC);

    /**
     * 黄金树单片模板片段；世界存档读写依赖此类型名。
     */
    public static final RegistryObject<StructurePieceType> GOLD_TREE_PIECE =
            STRUCTURE_PIECES.register(
                    "gold_tree",
                    () -> (StructurePieceType.StructureTemplateType) GoldTreePiece::new
            );

    /**
     * 黄金树缓坡外扩空片段：扩大 StructureStart 包围盒，让贴边外侧列所在区块也会 afterPlace。
     */
    public static final RegistryObject<StructurePieceType> GOLD_TREE_BLEND_EXTENT =
            STRUCTURE_PIECES.register(
                    "gold_tree_blend_extent",
                    () -> (StructurePieceType.ContextlessType) GoldTreeBlendExtentPiece::new
            );

    /**
     * 雷亚卢卡利亚学院：固定格子模板结构（非 jigsaw）。
     */
    public static final RegistryObject<StructureType<AcademyStructure>> ACADEMY =
            STRUCTURE_TYPES.register("academy", () -> () -> AcademyStructure.CODEC);

    /**
     * 学院单片模板片段；世界存档读写依赖此类型名。
     */
    public static final RegistryObject<StructurePieceType> ACADEMY_PIECE =
            STRUCTURE_PIECES.register(
                    "academy",
                    () -> (StructurePieceType.StructureTemplateType) AcademyPiece::new
            );

    /**
     * 缓坡外扩空片段：扩大 StructureStart 包围盒，让贴边外侧列所在区块也会 afterPlace。
     */
    public static final RegistryObject<StructurePieceType> ACADEMY_BLEND_EXTENT =
            STRUCTURE_PIECES.register(
                    "academy_blend_extent",
                    () -> (StructurePieceType.ContextlessType) AcademyBlendExtentPiece::new
            );

    private ModStructures() {
    }

    public static void register(IEventBus modEventBus) {
        STRUCTURE_TYPES.register(modEventBus);
        STRUCTURE_PIECES.register(modEventBus);
    }
}
