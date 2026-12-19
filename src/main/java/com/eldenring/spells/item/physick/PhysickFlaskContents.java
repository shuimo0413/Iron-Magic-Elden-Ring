package com.eldenring.spells.item.physick;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * 灵药圣杯瓶双槽内容。每槽最多 1 颗露滴；空槽用 {@link ItemStack#EMPTY}。
 * <p>
 * Forge 1.20.1 没有 DataComponents，内容写在 {@link ItemStack} 的 NBT 里
 *（根键 {@link #NBT_ROOT_KEY}）。对外仍提供 {@link #read}/{@link #write}，
 * 让瓶子 / 菜单代码接近 NeoForge 分支。
 */
public record PhysickFlaskContents(ItemStack firstTear, ItemStack secondTear) {
    public static final PhysickFlaskContents EMPTY = new PhysickFlaskContents(ItemStack.EMPTY, ItemStack.EMPTY);

    /**
     * 写入 ItemStack 自定义 NBT 的根键（本模组私有，避免与其它模组撞名）。
     */
    public static final String NBT_ROOT_KEY = "iss_elden_ring_physick";

    private static final String KEY_FIRST_TEAR = "first_tear";
    private static final String KEY_SECOND_TEAR = "second_tear";

    /**
     * 规范化：复制并强制每槽数量为 0 或 1。
     */
    public static PhysickFlaskContents of(ItemStack firstTear, ItemStack secondTear) {
        return new PhysickFlaskContents(copySlot(firstTear), copySlot(secondTear));
    }

    /**
     * 从圣杯瓶 ItemStack 的 NBT 读取双槽内容；无标签时返回 {@link #EMPTY}。
     *
     * @param flaskStack 圣杯瓶堆叠，可为任意物品（非瓶子时也安全返回 EMPTY）
     * @return 规范化后的双槽内容，永不为 null
     */
    public static PhysickFlaskContents read(ItemStack flaskStack) {
        if (flaskStack == null || flaskStack.isEmpty() || !flaskStack.hasTag()) {
            return EMPTY;
        }
        CompoundTag root = flaskStack.getTagElement(NBT_ROOT_KEY);
        if (root == null) {
            return EMPTY;
        }
        return of(readSlot(root, KEY_FIRST_TEAR), readSlot(root, KEY_SECOND_TEAR));
    }

    /**
     * 把双槽内容写回圣杯瓶 NBT；若内容为空则删掉根键，避免空 tag 残留。
     *
     * @param flaskStack 目标圣杯瓶堆叠
     * @param contents   要写入的内容；null 视为清空
     */
    public static void write(ItemStack flaskStack, PhysickFlaskContents contents) {
        if (flaskStack == null || flaskStack.isEmpty()) {
            return;
        }
        PhysickFlaskContents normalized = contents == null ? EMPTY : of(contents.firstTear(), contents.secondTear());
        if (normalized.isEmpty()) {
            CompoundTag tag = flaskStack.getTag();
            if (tag != null) {
                tag.remove(NBT_ROOT_KEY);
                if (tag.isEmpty()) {
                    flaskStack.setTag(null);
                }
            }
            return;
        }
        CompoundTag root = new CompoundTag();
        writeSlot(root, KEY_FIRST_TEAR, normalized.firstTear());
        writeSlot(root, KEY_SECOND_TEAR, normalized.secondTear());
        flaskStack.getOrCreateTag().put(NBT_ROOT_KEY, root);
    }

    public boolean isEmpty() {
        return firstTear.isEmpty() && secondTear.isEmpty();
    }

    public ItemStack slot(int index) {
        return index == 0 ? firstTear : secondTear;
    }

    public PhysickFlaskContents withSlot(int index, ItemStack stack) {
        if (index == 0) {
            return of(stack, secondTear);
        }
        return of(firstTear, stack);
    }

    private static ItemStack copySlot(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        // 1.20.1 没有 copyWithCount；copy 后强制数量 1
        ItemStack copy = stack.copy();
        copy.setCount(1);
        return copy;
    }

    private static ItemStack readSlot(CompoundTag root, String key) {
        if (!root.contains(key)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = ItemStack.of(root.getCompound(key));
        return stack.isEmpty() ? ItemStack.EMPTY : copySlot(stack);
    }

    private static void writeSlot(CompoundTag root, String key, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        root.put(key, stack.save(new CompoundTag()));
    }
}
