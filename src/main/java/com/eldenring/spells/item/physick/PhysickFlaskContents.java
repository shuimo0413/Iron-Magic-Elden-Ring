package com.eldenring.spells.item.physick;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/**
 * 灵药圣杯瓶双槽内容。每槽最多 1 颗露滴；空槽用 {@link ItemStack#EMPTY}。
 */
public record PhysickFlaskContents(ItemStack firstTear, ItemStack secondTear) {
    public static final PhysickFlaskContents EMPTY = new PhysickFlaskContents(ItemStack.EMPTY, ItemStack.EMPTY);

    public static final Codec<PhysickFlaskContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.optionalFieldOf("first_tear", ItemStack.EMPTY).forGetter(PhysickFlaskContents::firstTear),
            ItemStack.OPTIONAL_CODEC.optionalFieldOf("second_tear", ItemStack.EMPTY).forGetter(PhysickFlaskContents::secondTear)
    ).apply(instance, PhysickFlaskContents::of));

    public static final StreamCodec<RegistryFriendlyByteBuf, PhysickFlaskContents> STREAM_CODEC =
            StreamCodec.composite(
                    ItemStack.OPTIONAL_STREAM_CODEC, PhysickFlaskContents::firstTear,
                    ItemStack.OPTIONAL_STREAM_CODEC, PhysickFlaskContents::secondTear,
                    PhysickFlaskContents::of
            );

    /**
     * 规范化：复制并强制每槽数量为 0 或 1。
     */
    public static PhysickFlaskContents of(ItemStack firstTear, ItemStack secondTear) {
        return new PhysickFlaskContents(copySlot(firstTear), copySlot(secondTear));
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
        return stack.copyWithCount(1);
    }
}
