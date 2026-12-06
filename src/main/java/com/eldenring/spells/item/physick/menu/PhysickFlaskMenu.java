package com.eldenring.spells.item.physick.menu;

import com.eldenring.spells.item.physick.BaseTearItem;
import com.eldenring.spells.item.physick.PhysickFlaskContents;
import com.eldenring.spells.item.physick.PhysickFlaskItem;
import com.eldenring.spells.registry.ModDataComponents;
import com.eldenring.spells.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 灵药圣杯瓶装填菜单：上方 2 个露滴槽 + 玩家背包。
 * <p>
 * 槽位变动会立刻写回手中圣杯瓶的 {@link ModDataComponents#PHYSICK_FLASK_CONTENTS}。
 */
public class PhysickFlaskMenu extends AbstractContainerMenu {
    /** 露滴槽数量。 */
    public static final int TEAR_SLOT_COUNT = 2;

    private final Player player;
    private final InteractionHand hand;
    private final Container tearContainer;
    private boolean suppressSync;

    public PhysickFlaskMenu(int containerId, Inventory playerInventory, InteractionHand hand) {
        super(ModMenus.PHYSICK_FLASK.get(), containerId);
        this.player = playerInventory.player;
        this.hand = hand;
        this.tearContainer = new SimpleContainer(TEAR_SLOT_COUNT) {
            @Override
            public void setChanged() {
                super.setChanged();
                writeContentsToFlask();
            }
        };

        loadContentsFromFlask();

        // 两个露滴槽：界面中央偏上
        this.addSlot(new TearSlot(tearContainer, 0, 71, 20));
        this.addSlot(new TearSlot(tearContainer, 1, 89, 20));

        // 玩家背包 3×9
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 51 + row * 18));
            }
        }
        // 快捷栏
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 109));
        }
    }

    public static PhysickFlaskMenu fromNetwork(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        return new PhysickFlaskMenu(containerId, playerInventory, buffer.readEnum(InteractionHand.class));
    }

    private ItemStack flaskStack() {
        return player.getItemInHand(hand);
    }

    private void loadContentsFromFlask() {
        suppressSync = true;
        try {
            ItemStack flask = flaskStack();
            PhysickFlaskContents contents = flask.getOrDefault(
                    ModDataComponents.PHYSICK_FLASK_CONTENTS,
                    PhysickFlaskContents.EMPTY
            );
            tearContainer.setItem(0, contents.firstTear().copy());
            tearContainer.setItem(1, contents.secondTear().copy());
        } finally {
            suppressSync = false;
        }
    }

    private void writeContentsToFlask() {
        if (suppressSync || player.level().isClientSide) {
            return;
        }
        ItemStack flask = flaskStack();
        if (!(flask.getItem() instanceof PhysickFlaskItem)) {
            return;
        }
        flask.set(
                ModDataComponents.PHYSICK_FLASK_CONTENTS.get(),
                PhysickFlaskContents.of(tearContainer.getItem(0), tearContainer.getItem(1))
        );
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player clickPlayer) {
        // 禁止拿起/交换正在打开的圣杯瓶本身，避免内容丢失或套娃
        if (slotId >= 0 && getSlot(slotId).getItem().getItem() instanceof PhysickFlaskItem) {
            return;
        }
        super.clicked(slotId, button, clickType, clickPlayer);
        writeContentsToFlask();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack empty = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return empty;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index < TEAR_SLOT_COUNT) {
            // 露滴槽 → 背包
            if (!this.moveItemStackTo(stack, TEAR_SLOT_COUNT, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            // 背包 → 露滴槽（仅露滴）
            if (!(stack.getItem() instanceof BaseTearItem) || !this.moveItemStackTo(stack, 0, TEAR_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        writeContentsToFlask();
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        ItemStack flask = flaskStack();
        return flask.getItem() instanceof PhysickFlaskItem && flask == player.getItemInHand(hand);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        writeContentsToFlask();
    }

    /**
     * 只接受露滴，且每槽最多 1 个。
     */
    private static final class TearSlot extends Slot {
        private TearSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof BaseTearItem;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return 1;
        }
    }
}
