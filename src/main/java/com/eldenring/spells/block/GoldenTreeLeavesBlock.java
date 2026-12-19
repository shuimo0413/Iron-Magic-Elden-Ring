package com.eldenring.spells.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 黄金树树叶：保留原版腐烂 / 距离逻辑，但完全不挡光（大树冠多层叠叶也不会把底下压黑）。
 * <p>
 * Forge 1.20.1 的 {@link LeavesBlock} 没有 1.21 的 {@code MapCodec} / {@code codec()}，
 * 因此这里只覆盖透光相关方法。可燃性也不走 {@code FireBlock#setFlammable}（该方法在 1.20.1 仍是 private），
 * 改由本类重写 Forge 扩展点，数值对齐原版树叶 30/60。
 */
public class GoldenTreeLeavesBlock extends LeavesBlock {

    /** 被点燃几率；对齐原版树叶。调大 → 火更容易烧到本方块。 */
    private static final int FIRE_IGNITE_ODDS = 30;

    /** 燃烧几率；对齐原版树叶。调大 → 烧得更快。 */
    private static final int FIRE_BURN_ODDS = 60;

    public GoldenTreeLeavesBlock(Properties properties) {
        super(properties);
    }

    /** 天空光可穿过本方块向下传播。 */
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    /** 不消耗任何光照等级（原版树叶为 1）。 */
    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0;
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return FIRE_BURN_ODDS;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        return FIRE_IGNITE_ODDS;
    }
}
