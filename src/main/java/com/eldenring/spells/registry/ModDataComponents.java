package com.eldenring.spells.registry;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.item.physick.PhysickFlaskContents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.UnaryOperator;

/**
 * 本模组物品 DataComponent 注册。
 */
public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, EldenRingSpellsMod.MOD_ID);

    // 仅用于手持渲染，不写入物品存档。
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> MOONLIT =
            register("moonlit", builder -> builder.networkSynchronized(ByteBufCodecs.BOOL));

    /**
     * 灵药圣杯瓶双槽露滴内容。
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PhysickFlaskContents>> PHYSICK_FLASK_CONTENTS =
            register("physick_flask_contents", builder -> builder
                    .persistent(PhysickFlaskContents.CODEC)
                    .networkSynchronized(PhysickFlaskContents.STREAM_CODEC)
                    .cacheEncoding());

    private ModDataComponents() {
    }

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(
            String name,
            UnaryOperator<DataComponentType.Builder<T>> operator
    ) {
        return DATA_COMPONENTS.register(name, () -> operator.apply(DataComponentType.builder()).build());
    }

    public static void register(IEventBus modEventBus) {
        DATA_COMPONENTS.register(modEventBus);
    }
}
