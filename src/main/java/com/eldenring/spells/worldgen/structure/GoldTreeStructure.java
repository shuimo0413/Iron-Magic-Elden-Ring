package com.eldenring.spells.worldgen.structure;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.registry.ModStructures;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 黄金树：把已切好的格子模板按固定偏移铺进世界（Forge 1.20.1 版）。
 * <p>
 * 体量约 115×81×107，超过 jigsaw 中心距离上限，故不用 jigsaw。
 * 群系与间距由数据包 biome tag / structure_set 控制。
 * <p>
 * <b>必须把结构中心对准起点区块</b>：原版 {@code ChunkGenerator#createReferences}
 * 只向周围 ±8 区块传播结构引用（约 128 格）。半宽 57 / 半深 53，居中后安全落在半径内。
 * <p>
 * 选址取脚印外一圈噪声地面中位数贴地；落成后复用 {@link AcademyTerrainBlender}
 * （底面补实 + 外侧缓坡 + 高地可内推）。另挂 {@link GoldTreeBlendExtentPiece} 外扩包围盒。
 * <p>
 * 与 1.21.1 的差异：{@code MapCodec} → {@link Codec}；{@code ResourceLocation} 用构造器。
 * 当前世界生成 JSON（structure / structure_set）故意未放入资源包，留给下个版本再开。
 */
public class GoldTreeStructure extends Structure {

    public static final Codec<GoldTreeStructure> CODEC = simpleCodec(GoldTreeStructure::new);

    /**
     * 单片边长（方块），与 {@code 建筑/gold_tree/manifest.json} 的 {@code piece_size} 一致。
     * 调大 / 调小必须与 NBT 文件名网格同步，否则会错缝。
     */
    public static final int PIECE_SIZE_BLOCKS = 48;

    /**
     * 整棵树在 X / Y / Z 上的尺寸（方块），来自 manifest {@code size}。
     * 用于把结构原点算到「中心对准起点区块」。
     */
    public static final int STRUCTURE_SIZE_X = 115;
    public static final int STRUCTURE_SIZE_Y = 81;
    public static final int STRUCTURE_SIZE_Z = 107;

    /** X 方向格子数（0..2）。 */
    private static final int GRID_COUNT_X = 3;
    /** Y 方向格子数（0..1）。 */
    private static final int GRID_COUNT_Y = 2;
    /** Z 方向格子数（0..2）。 */
    private static final int GRID_COUNT_Z = 3;

    /**
     * 脚印采样点相对锚点地表，允许高出的最大值。
     * 调大 → 更易贴悬崖生成；调小 → 只在较平坦处出现。单位：方块。
     */
    private static final int MAX_SURROUNDING_ABOVE_ANCHOR_BLOCKS = 14;

    /**
     * 脚印采样点的最大高差（最高−最低）。
     * 调大 → 允许更起伏地形；调小 → 只要相对平缓的落点。单位：方块。
     */
    private static final int MAX_FOOTPRINT_RELIEF_BLOCKS = 22;

    /**
     * 锚点相对脚印内最低采样点，允许的悬空落差。
     * 调大 → 更易骑在谷上；调小 → 拒绝大片底部悬空。单位：方块。
     */
    private static final int MAX_ANCHOR_ABOVE_LOWEST_BLOCKS = 18;

    /**
     * 地形采样网格每边点数（含四角与中心）。调大 → 更严、更耗。
     */
    private static final int TERRAIN_SAMPLE_GRID = 5;

    /**
     * 模板自带地面顶面相对模板底的高度。
     * 重新导出后若树根相对底面变了，改这里，否则整体会高出 / 陷进地面。单位：方块。
     */
    public static final int TEMPLATE_GROUND_TOP_OFFSET_BLOCKS = 0;

    /**
     * 选地面高度时，环形采样点离脚印外缘的距离。调大 → 更看远处；调小 → 更看贴边。
     * 单位：方块。
     */
    private static final int GROUND_RING_OFFSET_BLOCKS = 10;

    /**
     * 环形采样点沿周长的间距。调小 → 更密更准但更耗。单位：方块。
     */
    private static final int GROUND_RING_STEP_BLOCKS = 16;

    /** 全部格子名（3×2×3=18），与 {@code structures/gold_tree/*.nbt} 对应。 */
    private static final String[] PIECE_NAMES = buildAllPieceNames();

    public GoldTreeStructure(Structure.StructureSettings settings) {
        super(settings);
    }

    private static String[] buildAllPieceNames() {
        List<String> names = new ArrayList<>(GRID_COUNT_X * GRID_COUNT_Y * GRID_COUNT_Z);
        for (int y = 0; y < GRID_COUNT_Y; y++) {
            for (int x = 0; x < GRID_COUNT_X; x++) {
                for (int z = 0; z < GRID_COUNT_Z; z++) {
                    names.add("x" + x + "_y" + y + "_z" + z);
                }
            }
        }
        return names.toArray(String[]::new);
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int anchorX = context.chunkPos().getMiddleBlockX();
        int anchorZ = context.chunkPos().getMiddleBlockZ();
        ChunkGenerator chunkGenerator = context.chunkGenerator();
        int surfaceY = chunkGenerator.getFirstOccupiedHeight(
                anchorX,
                anchorZ,
                Heightmap.Types.WORLD_SURFACE_WG,
                context.heightAccessor(),
                context.randomState()
        );
        BlockPos biomeSamplePos = new BlockPos(anchorX, surfaceY, anchorZ);

        if (!passesTerrainRelief(chunkGenerator, context, anchorX, anchorZ, surfaceY)) {
            return Optional.empty();
        }

        // 中心对准起点区块中心，保证整棵落在 ±8 区块引用半径内。
        int originX = anchorX - STRUCTURE_SIZE_X / 2;
        int originZ = anchorZ - STRUCTURE_SIZE_Z / 2;
        int groundY = chooseGroundY(chunkGenerator, context, originX, originZ);
        BlockPos structureOrigin = new BlockPos(
                originX,
                groundY - TEMPLATE_GROUND_TOP_OFFSET_BLOCKS,
                originZ
        );

        return Optional.of(new GenerationStub(biomeSamplePos, builder ->
                generatePieces(builder, context.structureTemplateManager(), structureOrigin)));
    }

    /**
     * 树根地面高度：取脚印外一圈自然地面（水底）高度的中位数，且不低于海平面。
     * 中位数让一半边缘略高、一半略低，缓坡削垫量最小。
     */
    private static int chooseGroundY(
            ChunkGenerator chunkGenerator,
            GenerationContext context,
            int originX,
            int originZ
    ) {
        int ringMinX = originX - GROUND_RING_OFFSET_BLOCKS;
        int ringMaxX = originX + STRUCTURE_SIZE_X - 1 + GROUND_RING_OFFSET_BLOCKS;
        int ringMinZ = originZ - GROUND_RING_OFFSET_BLOCKS;
        int ringMaxZ = originZ + STRUCTURE_SIZE_Z - 1 + GROUND_RING_OFFSET_BLOCKS;
        List<Integer> ringHeights = new ArrayList<>();
        for (int sampleX = ringMinX; sampleX <= ringMaxX; sampleX += GROUND_RING_STEP_BLOCKS) {
            ringHeights.add(sampleRingGround(chunkGenerator, context, sampleX, ringMinZ));
            ringHeights.add(sampleRingGround(chunkGenerator, context, sampleX, ringMaxZ));
        }
        for (int sampleZ = ringMinZ + GROUND_RING_STEP_BLOCKS; sampleZ < ringMaxZ; sampleZ += GROUND_RING_STEP_BLOCKS) {
            ringHeights.add(sampleRingGround(chunkGenerator, context, ringMinX, sampleZ));
            ringHeights.add(sampleRingGround(chunkGenerator, context, ringMaxX, sampleZ));
        }
        ringHeights.sort(Integer::compare);
        int medianHeight = ringHeights.get(ringHeights.size() / 2);
        return Math.max(medianHeight, chunkGenerator.getSeaLevel());
    }

    private static int sampleRingGround(
            ChunkGenerator chunkGenerator,
            GenerationContext context,
            int sampleX,
            int sampleZ
    ) {
        return AcademyTerrainSnapshot.sampleNaturalGroundY(
                chunkGenerator, context.randomState(), context.heightAccessor(), sampleX, sampleZ
        );
    }

    /**
     * 拒绝周围过高 / 脚印高差过大 / 谷地过深的落点。
     */
    private static boolean passesTerrainRelief(
            ChunkGenerator chunkGenerator,
            GenerationContext context,
            int anchorX,
            int anchorZ,
            int anchorSurfaceY
    ) {
        int originX = anchorX - STRUCTURE_SIZE_X / 2;
        int originZ = anchorZ - STRUCTURE_SIZE_Z / 2;
        int maxHeight = anchorSurfaceY;
        int minHeight = anchorSurfaceY;
        int lastIndex = TERRAIN_SAMPLE_GRID - 1;

        for (int gridX = 0; gridX <= lastIndex; gridX++) {
            for (int gridZ = 0; gridZ <= lastIndex; gridZ++) {
                int sampleX = originX + gridX * (STRUCTURE_SIZE_X - 1) / lastIndex;
                int sampleZ = originZ + gridZ * (STRUCTURE_SIZE_Z - 1) / lastIndex;
                int sampleY = chunkGenerator.getFirstOccupiedHeight(
                        sampleX,
                        sampleZ,
                        Heightmap.Types.WORLD_SURFACE_WG,
                        context.heightAccessor(),
                        context.randomState()
                );
                maxHeight = Math.max(maxHeight, sampleY);
                minHeight = Math.min(minHeight, sampleY);
            }
        }

        if (maxHeight - anchorSurfaceY > MAX_SURROUNDING_ABOVE_ANCHOR_BLOCKS) {
            return false;
        }
        if (maxHeight - minHeight > MAX_FOOTPRINT_RELIEF_BLOCKS) {
            return false;
        }
        if (anchorSurfaceY - minHeight > MAX_ANCHOR_ABOVE_LOWEST_BLOCKS) {
            return false;
        }
        return true;
    }

    private static void generatePieces(
            StructurePiecesBuilder builder,
            StructureTemplateManager templateManager,
            BlockPos structureOrigin
    ) {
        for (String pieceName : PIECE_NAMES) {
            int indexX = parseIndex(pieceName, 'x');
            int indexY = parseIndex(pieceName, 'y');
            int indexZ = parseIndex(pieceName, 'z');
            BlockPos pieceOrigin = structureOrigin.offset(
                    indexX * PIECE_SIZE_BLOCKS,
                    indexY * PIECE_SIZE_BLOCKS,
                    indexZ * PIECE_SIZE_BLOCKS
            );
            ResourceLocation templateId = new ResourceLocation(
                    EldenRingSpellsMod.MOD_ID,
                    "gold_tree/" + pieceName
            );
            builder.addPiece(new GoldTreePiece(templateManager, templateId, pieceOrigin));
        }

        // 外扩空片：让 StructureStart 包围盒盖住外侧缓坡带，邻接列所在区块也会 afterPlace
        int pad = AcademyTerrainBlender.blendExtentPaddingBlocks();
        BoundingBox footprint = new BoundingBox(
                structureOrigin.getX(),
                structureOrigin.getY(),
                structureOrigin.getZ(),
                structureOrigin.getX() + STRUCTURE_SIZE_X - 1,
                structureOrigin.getY() + STRUCTURE_SIZE_Y - 1,
                structureOrigin.getZ() + STRUCTURE_SIZE_Z - 1
        );
        builder.addPiece(new GoldTreeBlendExtentPiece(new BoundingBox(
                footprint.minX() - pad,
                footprint.minY(),
                footprint.minZ() - pad,
                footprint.maxX() + pad,
                footprint.maxY(),
                footprint.maxZ() + pad
        )));
    }

    /**
     * 从 {@code x2_y0_z1} 这类名字解析某一轴下标。
     */
    private static int parseIndex(String pieceName, char axis) {
        int axisIndex = pieceName.indexOf(axis);
        if (axisIndex < 0) {
            throw new IllegalArgumentException("黄金树格子名缺少轴 '" + axis + "': " + pieceName);
        }
        int valueStart = axisIndex + 1;
        int valueEnd = valueStart;
        while (valueEnd < pieceName.length() && Character.isDigit(pieceName.charAt(valueEnd))) {
            valueEnd++;
        }
        return Integer.parseInt(pieceName, valueStart, valueEnd, 10);
    }

    @Override
    public void afterPlace(
            WorldGenLevel level,
            StructureManager structureManager,
            ChunkGenerator chunkGenerator,
            RandomSource random,
            BoundingBox chunkBox,
            ChunkPos chunkPos,
            PiecesContainer pieces
    ) {
        // 必须用模板脚印，不能用含 BlendExtent 的总盒，否则内侧抬坡距离会算错
        BoundingBox footprint = templateFootprint(pieces);
        if (footprint != null) {
            AcademyTerrainSnapshot snapshot = new AcademyTerrainSnapshot(
                    chunkGenerator,
                    level.getLevel().getChunkSource().randomState(),
                    level
            );
            AcademyTemplateEdgeProfile edgeProfile = AcademyTemplateEdgeProfile.getOrCompute(
                    pieces, footprint, AcademyTerrainBlender.innerEncroachMaxBlocks()
            );
            AcademyTerrainBlender.blend(
                    level,
                    chunkBox,
                    footprint,
                    footprint.minY() + TEMPLATE_GROUND_TOP_OFFSET_BLOCKS,
                    snapshot,
                    edgeProfile
            );
        }
    }

    /**
     * 合并所有模板片包围盒，排除 {@link GoldTreeBlendExtentPiece} 外扩空片。
     */
    private static BoundingBox templateFootprint(PiecesContainer pieces) {
        BoundingBox footprint = null;
        for (var piece : pieces.pieces()) {
            if (piece instanceof GoldTreeBlendExtentPiece) {
                continue;
            }
            BoundingBox pieceBox = piece.getBoundingBox();
            if (footprint == null) {
                footprint = new BoundingBox(
                        pieceBox.minX(), pieceBox.minY(), pieceBox.minZ(),
                        pieceBox.maxX(), pieceBox.maxY(), pieceBox.maxZ()
                );
            } else {
                footprint.encapsulate(pieceBox);
            }
        }
        return footprint;
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.GOLD_TREE.get();
    }
}
