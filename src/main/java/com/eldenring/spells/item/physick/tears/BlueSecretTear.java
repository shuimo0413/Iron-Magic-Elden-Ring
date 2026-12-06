package com.eldenring.spells.item.physick.tears;

import com.eldenring.spells.item.physick.BaseTearItem;
import com.eldenring.spells.registry.ModEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * 蓝秘密露滴：饮用后短时间内施法不消耗法力。
 * <p>
 * 自身只负责挂上 {@link ModEffects#BLUE_SECRET}；真正免蓝耗由
 * {@link com.eldenring.spells.spell.cost.SpellManaCostCalculator} 识别该效果后短路。
 */
public class BlueSecretTear extends BaseTearItem {
    /**
     * 不耗蓝持续时间（秒）。调大则免费施法窗口更长；本露滴自有常量，不与其它露滴共用。
     */
    public static final int EFFECT_DURATION_SECONDS = 15;

    
    public BlueSecretTear(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void applyOnDrink(LivingEntity drinker, Level level) {
        if (level.isClientSide) {
            return;
        }
        // 增加效果。
        drinker.addEffect(new MobEffectInstance(
                ModEffects.BLUE_SECRET,
                EFFECT_DURATION_SECONDS * 20, // 15 * 20才是1秒
                0,
                false,
                true,
                true
        ));
    }

    @Override
    public Component effectDescription() {
        return Component.translatable("tooltip.iss_elden_ring.blue_secret_tear");
    }
}
