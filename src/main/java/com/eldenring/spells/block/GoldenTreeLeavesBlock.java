package com.eldenring.spells.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 黄金树树叶：保留原版腐烂 / 距离逻辑，但完全不挡光（大树冠多层叠叶也不会把底下压黑）。
 */
public class GoldenTreeLeavesBlock extends LeavesBlock {
    public static final MapCodec<GoldenTreeLeavesBlock> CODEC = simpleCodec(GoldenTreeLeavesBlock::new);

    public GoldenTreeLeavesBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends LeavesBlock> codec() {
        return CODEC;
    }

    /** 天空光可穿过本方块向下传播。 */
    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    /** 不消耗任何光照等级（原版树叶为 1）。 */
    @Override
    protected int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }
}
