package com.eldenring.spells.item;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.entity.MoonlightWaveProjectile;
import com.eldenring.spells.registry.ModAttachments;
import com.eldenring.spells.registry.ModDataComponents;
import com.eldenring.spells.registry.ModEffects;
import com.eldenring.spells.registry.ModSounds;
import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.spell.frostGlintstone.MoonlightGreatswordSpell;
import com.eldenring.spells.spell.helper.FrostHelper;
import com.eldenring.spells.spell.helper.GlintstoneCastHelper;
import io.redspace.ironsspellbooks.api.item.weapons.MagicSwordItem;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.network.debug.PlayPlayerAnimationPacket;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

@EventBusSubscriber(modid = EldenRingSpellsMod.MOD_ID)
public final class DarkMoonGreatswordItem extends MagicSwordItem {
    private static final int WINDUP_TICKS = 10; // 炽焰斩击横扫命中帧
    private static final int SWING_COOLDOWN = 20;

    public DarkMoonGreatswordItem() {
        super(Tiers.NETHERITE, new Properties().rarity(Rarity.EPIC).fireResistant()
                        .attributes(SwordItem.createAttributes(Tiers.NETHERITE, 5, -2.9f)),
                SpellDataRegistryHolder.of(new SpellDataRegistryHolder(ModSpells.MOONLIGHT_GREATSWORD, 1)));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(stack);
        if (player instanceof ServerPlayer server) {
            var spell = ModSpells.MOONLIGHT_GREATSWORD.get();
            if (server.getCooldowns().isOnCooldown(this) || MagicData.getPlayerMagicData(server).isCasting()
                    || !spell.isEnabled()) return InteractionResultHolder.fail(stack);
            if (!server.hasEffect(ModEffects.MOONLIGHT_GREATSWORD)) {
                if (!spell.attemptInitiateCast(ItemStack.EMPTY, spell.getLevelFor(1, server), level, server,
                        CastSource.SWORD, true, SpellSelectionManager.MAINHAND)) {
                    return InteractionResultHolder.fail(stack);
                }
            } else {
                server.getCooldowns().addCooldown(this, SWING_COOLDOWN);
                server.setData(ModAttachments.MOONLIGHT_SWING, new Swing(stack, server.tickCount + WINDUP_TICKS));
                SpellAnimations.ONE_HANDED_HORIZONTAL_SWING_ANIMATION.getForPlayer().ifPresent(animation ->
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(server,
                                new PlayPlayerAnimationPacket(server.getUUID(), animation)));
            }
        }
        return InteractionResultHolder.consume(stack);
    }

    // 记录实际出手的剑。点按即可，换手、收剑或失去附魔时取消尚未出手的剑气。
    public record Swing(ItemStack sword, int releaseTick) {}

    @SubscribeEvent
    public static void releaseWave(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.hasData(ModAttachments.MOONLIGHT_SWING)) return;
        Swing swing = player.getData(ModAttachments.MOONLIGHT_SWING);
        if (!player.isAlive() || player.isSpectator() || player.getMainHandItem() != swing.sword()
                || !player.hasEffect(ModEffects.MOONLIGHT_GREATSWORD) || MagicData.getPlayerMagicData(player).isCasting()) {
            player.removeData(ModAttachments.MOONLIGHT_SWING);
            return;
        }
        if (player.tickCount < swing.releaseTick()) return;
        player.removeData(ModAttachments.MOONLIGHT_SWING);
        float damage = ModSpells.MOONLIGHT_GREATSWORD.get().getSpellPower(1, player);
        GlintstoneCastHelper.spawnAlongLook(player.level(), player, MoonlightWaveProjectile::new,
                0.8, 0, 0, damage, player.getLookAngle(), false);
        ModSounds.playProjectileLaunch(player.level(), player);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide && attacker.getMainHandItem() == stack
                && attacker.hasEffect(ModEffects.MOONLIGHT_GREATSWORD) && target.isAlive()
                && target.canFreeze() && !attacker.isAlliedTo(target)
                && attacker.getRandom().nextInt(100) < MoonlightGreatswordSpell.FREEZE_PERCENT) {
            // 铁魔法的 CHILLED 在下一 tick 检测完全冻结并生成冰牢。
            FrostHelper.applyFrost(target, 2);
            target.addEffect(new MobEffectInstance(MobEffectRegistry.CHILLED, 20), attacker);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
        super.inventoryTick(stack, level, owner, slot, selected);
        if (level.isClientSide) return;
        // 旁观客户端拿不到其他玩家的完整效果列表，只同步手中剑的发光状态。
        boolean lit = owner instanceof LivingEntity living && living.getMainHandItem() == stack
                && living.hasEffect(ModEffects.MOONLIGHT_GREATSWORD);
        if (lit != stack.has(ModDataComponents.MOONLIT)) {
            if (lit) stack.set(ModDataComponents.MOONLIT, true);
            else stack.remove(ModDataComponents.MOONLIT);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flags) {
        super.appendHoverText(stack, context, lines, flags);
        lines.add(Component.translatable("item.iss_elden_ring.dark_moon_greatsword.use").withStyle(ChatFormatting.AQUA));
        lines.add(Component.translatable("ui.iss_elden_ring.moonlight_freeze",
                MoonlightGreatswordSpell.FREEZE_PERCENT).withStyle(ChatFormatting.GRAY));
    }
}
