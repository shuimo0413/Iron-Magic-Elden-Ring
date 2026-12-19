package com.eldenring.spells.spell.cost;

import com.eldenring.spells.item.AzurStaffBalance;
import com.eldenring.spells.item.LusatStaffBalance;
import com.eldenring.spells.item.talisman.PrimalGlintstoneBladeEffect;
import com.eldenring.spells.registry.ModEffects;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 汇总法杖、护符、灵药等彼此独立的蓝耗倍率，并为铁魔法扣费入口提供统一结果。
 */
public final class SpellManaCostCalculator {
    private SpellManaCostCalculator() {
    }

    /**
     * 蓝秘密等“本段时间完全不耗蓝”的标记效果。
     * 不能靠倍率 0 实现：{@link SpellManaCostPolicy#apply} 在倍率 ≤0 时会退回原价。
     */
    public static boolean grantsFreeMana(LivingEntity entity) {
        return entity != null && entity.hasEffect(ModEffects.BLUE_SECRET.get());
    }

    public static double currentMultiplier(Player player) {
        return AzurStaffBalance.currentMultiplier(player)
                * LusatStaffBalance.currentMultiplier(player)
                * PrimalGlintstoneBladeEffect.currentManaCostMultiplier(player);
    }

    public static boolean chargesMana(Player player, CastSource source, AbstractSpell spell, MagicData data) {
        if (grantsFreeMana(player)) {
            return false;
        }
        return SpellManaCostPolicy.chargesMana(
                source.consumesMana(),
                data.getPlayerRecasts().hasRecastForSpell(spell.getSpellId()),
                player.isCreative(),
                ServerConfigs.CREATIVE_MANA_COST.get()
        );
    }

    public static double multiplier(Player player, MagicData data, AbstractSpell spell, boolean activeCast) {
        if (activeCast && data.isCasting() && spell.getSpellId().equals(data.getCastingSpellId())) {
            return ((CastManaCostData) data).eldenRingSpells$getManaCostMultiplier();
        }
        return currentMultiplier(player);
    }

    public static int manaCost(int originalCost, Player player, CastSource source, AbstractSpell spell,
                               MagicData data, boolean activeCast) {
        // 必须返回 0：仅把 chargesMana 置 false 时 Policy 仍会吐出 originalCost，铁魔法仍会按该值扣蓝。
        if (grantsFreeMana(player)) {
            return 0;
        }
        return SpellManaCostPolicy.apply(
                originalCost,
                multiplier(player, data, spell, activeCast),
                chargesMana(player, source, spell, data)
        );
    }
}
