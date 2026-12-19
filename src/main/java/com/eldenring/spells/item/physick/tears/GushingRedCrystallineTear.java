package com.eldenring.spells.item.physick.tears;

import com.eldenring.spells.item.physick.BaseTearItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * 涌血结晶露滴占位：效果尚未实现，先保证工程可编译。
 * 未注册到 {@link com.eldenring.spells.registry.ModItems}。
 */
public class GushingRedCrystallineTear extends BaseTearItem {

    /**
     * 效果持续时间（秒）。
     */
    public static final int EFFECT_DURATION_SECONDS = 30;

    public GushingRedCrystallineTear(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void applyOnDrink(LivingEntity drinker, Level level) {
        // TODO: 接入涌血结晶露滴效果
    }

    @Override
    public Component effectDescription() {
        return Component.translatable("tooltip.iss_elden_ring.gushing_red_crystalline_tear");
    }
}
