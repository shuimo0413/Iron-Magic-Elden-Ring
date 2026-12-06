package com.eldenring.spells.item.physick.tears;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.item.physick.BaseTearItem;
import com.eldenring.spells.registry.ModEffects;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * 带圣刺破露滴：饮用后短时间内圣魔法伤害提高。
 * <p>
 * 本露滴的玩法常量全部写在本类；{@link ModEffects#HOLY_PIERCING} 只负责注册并引用这里的数值。
 */
public class HolyPiercingTear extends BaseTearItem {
    /**
     * 效果持续时间（秒）。调大则圣伤加成窗口更长。
     */
    public static final int EFFECT_DURATION_SECONDS = 30;

    /**
     * 圣学派法术强度乘数加成。0.30 = +30%（{@code ADD_MULTIPLIED_TOTAL}）。
     * 调大则圣伤更高；只影响圣学派，不影响全局 {@code SPELL_POWER}。
     */
    public static final double HOLY_SPELL_POWER_BONUS_MULTIPLIED_TOTAL = 0.30D;

    /**
     * 属性修饰符固定 id（不是效果注册 id）。
     * 同 id 的修饰符会替换而非相加，避免重复喝下叠多层。
     */
    public static final ResourceLocation HOLY_SPELL_POWER_MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(EldenRingSpellsMod.MOD_ID, "mobeffect_holy_piercing");

    public HolyPiercingTear(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void applyOnDrink(LivingEntity drinker, Level level) {
        if (level.isClientSide) {
            return;
        }
        drinker.addEffect(new MobEffectInstance(
                ModEffects.HOLY_PIERCING,
                EFFECT_DURATION_SECONDS * 20,
                0,
                false,
                true,
                true
        ));
    }

    @Override
    public Component effectDescription() {
        return Component.translatable("tooltip.iss_elden_ring.holy_piercing_tear");
    }
}
