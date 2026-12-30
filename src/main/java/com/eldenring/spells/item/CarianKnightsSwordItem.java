package com.eldenring.spells.item;

import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.spell.blueGlintstone.CarianGrandeurSpell;
import com.eldenring.spells.spell.fx.CarianGrandeurFx;
import io.redspace.ironsspellbooks.api.item.weapons.MagicSwordItem;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.List;

/** 主手按住举剑，松手时按服务端实际使用 tick 数发动固有战技。 */
public final class CarianKnightsSwordItem extends MagicSwordItem {
    private static final int USE_TICKS = 72000;

    public CarianKnightsSwordItem() {
        super(Tiers.DIAMOND, new Properties().rarity(Rarity.EPIC)
                        .attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3, -2.4f)),
                SpellDataRegistryHolder.of(new SpellDataRegistryHolder(ModSpells.CARIAN_GRANDEUR, 1)));
    }

    @Override public int getUseDuration(ItemStack stack, LivingEntity user) { return USE_TICKS; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(stack);
        var spell = ModSpells.CARIAN_GRANDEUR.get();
        if (level.isClientSide && (ClientMagicData.isCasting() || !spell.isEnabled()
                || (!player.isCreative() && ClientMagicData.getCooldowns().isOnCooldown(spell)))) {
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer server) {
            MagicData data = MagicData.getPlayerMagicData(server);
            if (!spell.isEnabled() || data.isCasting()) return InteractionResultHolder.fail(stack);
            var result = spell.canBeCastedBy(spell.getLevelFor(1, server), CastSource.SWORD, data, server);
            if (!result.isSuccess()) {
                if (result.message != null) server.displayClientMessage(result.message, true);
                return InteractionResultHolder.fail(stack);
            }
            CarianGrandeurFx.charge(server.serverLevel(), server, 0);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel server)) return;
        int elapsed = USE_TICKS - remaining;
        int interval = CarianGrandeurSpell.stats.stageTicks();
        if (elapsed == interval || elapsed == 2 * interval) {
            CarianGrandeurFx.charge(server, user, elapsed / interval);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int remaining) {
        if (!(user instanceof ServerPlayer player) || player.getMainHandItem() != stack || !player.isAlive()) return;
        var spell = ModSpells.CARIAN_GRANDEUR.get();
        var data = MagicData.getPlayerMagicData(player);
        if (data.isCasting() || !spell.isEnabled()) return;
        var strike = new CarianGrandeurSpell.Strike(stack, Math.max(0, USE_TICKS - remaining));
        data.setAdditionalCastData(strike);
        if (!spell.attemptInitiateCast(ItemStack.EMPTY, spell.getLevelFor(1, player), level, player,
                CastSource.SWORD, true, SpellSelectionManager.MAINHAND) && data.getAdditionalCastData() == strike) {
            data.resetAdditionalCastData();
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flags) {
        super.appendHoverText(stack, context, lines, flags);
        lines.add(Component.translatable("item.iss_elden_ring.carian_knights_sword.use").withStyle(ChatFormatting.AQUA));
    }
}
