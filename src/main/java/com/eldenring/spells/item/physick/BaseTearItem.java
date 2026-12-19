package com.eldenring.spells.item.physick;

import net.minecraft.ChatFormatting;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 艾尔登法环露滴物品基类。
 * <p>
 * 装入 {@link PhysickFlaskItem} 后由瓶子饮用时回调 {@link #applyOnDrink}；
 * 露滴本身仍可单独饮用（便于测试）。
 */
public abstract class BaseTearItem extends Item {
    /** 饮用动画时长（tick）；与原版药水一致。 */
    private static final int DRINK_DURATION_TICKS = 32;

    public BaseTearItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    /**
     * 圣杯瓶（或露滴自身）被喝下时回调；实现方只写服务端逻辑，调用方保证可重复调用。
     */
    public abstract void applyOnDrink(LivingEntity drinker, Level level);

    /** Tooltip / 混药预览用的效果说明。 */
    public abstract Component effectDescription();

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        Player player = livingEntity instanceof Player livingPlayer ? livingPlayer : null;
        if (player instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);
        }

        applyOnDrink(livingEntity, level);

        if (player != null && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        livingEntity.gameEvent(GameEvent.DRINK);
        return stack;
    }

    /**
     * 饮用所需 tick 数。1.20.1 只有单参签名。
     */
    @Override
    public int getUseDuration(ItemStack stack) {
        return DRINK_DURATION_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    /**
     * 1.20.1 悬浮提示签名是 {@code (ItemStack, Level, List, TooltipFlag)}。
     */
    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltipComponents,
            TooltipFlag isAdvanced
    ) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        tooltipComponents.add(Component.empty());
        tooltipComponents.add(effectDescription().copy().withStyle(ChatFormatting.BLUE));
    }
}
