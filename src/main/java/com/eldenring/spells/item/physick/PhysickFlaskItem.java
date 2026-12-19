package com.eldenring.spells.item.physick;

import com.eldenring.spells.item.physick.menu.PhysickFlaskMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 灵药圣杯瓶：最多装填两颗露滴。
 * <ul>
 *   <li>潜行 + 右键：打开装填界面</li>
 *   <li>普通右键：饮用，依次触发两槽露滴的 {@link BaseTearItem#applyOnDrink}，然后清空内容</li>
 * </ul>
 * <p>
 * Forge 1.20.1：双槽内容走 {@link PhysickFlaskContents} 的 ItemStack NBT，
 * 开菜单用 {@link NetworkHooks#openScreen}。
 */
public class PhysickFlaskItem extends Item {
    /** 饮用动画时长（tick）；与原版药水一致。 */
    private static final int DRINK_DURATION_TICKS = 32;

    public PhysickFlaskItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack flaskStack = player.getItemInHand(hand);

        // Shift + 右键：打开装填菜单
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                NetworkHooks.openScreen(
                        serverPlayer,
                        new SimpleMenuProvider(
                                (containerId, inventory, menuPlayer) ->
                                        new PhysickFlaskMenu(containerId, inventory, hand),
                                Component.translatable("container.iss_elden_ring.physick_flask")
                        ),
                        buffer -> buffer.writeEnum(hand)
                );
            }
            return InteractionResultHolder.sidedSuccess(flaskStack, level.isClientSide());
        }

        PhysickFlaskContents contents = PhysickFlaskContents.read(flaskStack);
        if (contents.isEmpty()) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message.iss_elden_ring.physick_flask.empty")
                                .withStyle(ChatFormatting.RED),
                        true
                );
            }
            return InteractionResultHolder.fail(flaskStack);
        }

        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        PhysickFlaskContents contents = PhysickFlaskContents.read(stack);

        if (!level.isClientSide) {
            applyTearIfPresent(contents.firstTear(), livingEntity, level);
            applyTearIfPresent(contents.secondTear(), livingEntity, level);
            PhysickFlaskContents.write(stack, PhysickFlaskContents.EMPTY);
        }

        livingEntity.gameEvent(GameEvent.DRINK);
        return stack;
    }

    private static void applyTearIfPresent(ItemStack tearStack, LivingEntity drinker, Level level) {
        if (tearStack.isEmpty()) {
            return;
        }
        if (tearStack.getItem() instanceof BaseTearItem tearItem) {
            tearItem.applyOnDrink(drinker, level);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return DRINK_DURATION_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltipComponents,
            TooltipFlag isAdvanced
    ) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        tooltipComponents.add(Component.translatable("tooltip.iss_elden_ring.physick_flask.hint")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltipComponents.add(Component.empty());

        PhysickFlaskContents contents = PhysickFlaskContents.read(stack);
        appendSlotTooltip(tooltipComponents, 1, contents.firstTear());
        appendSlotTooltip(tooltipComponents, 2, contents.secondTear());
    }

    private static void appendSlotTooltip(List<Component> tooltip, int slotNumber, ItemStack tearStack) {
        if (tearStack.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.iss_elden_ring.physick_flask.slot_empty", slotNumber)
                    .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        tooltip.add(Component.translatable(
                "tooltip.iss_elden_ring.physick_flask.slot",
                slotNumber,
                tearStack.getHoverName()
        ).withStyle(ChatFormatting.AQUA));
        if (tearStack.getItem() instanceof BaseTearItem tearItem) {
            tooltip.add(Component.literal("  ")
                    .append(tearItem.effectDescription().copy().withStyle(ChatFormatting.BLUE)));
        }
    }
}
