package com.eldenring.spells.client.render.carian;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.registry.ModItems;
import com.eldenring.spells.spell.blueGlintstone.CarianGrandeurSpell;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonConfiguration;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractFadeModifier;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import dev.kosmx.playerAnim.core.util.Ease;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.config.ClientConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** 直接播放铁魔法双手下劈关键帧，在最高点暂停。每名玩家的动画层独立计时。 */
@EventBusSubscriber(modid = EldenRingSpellsMod.MOD_ID, value = Dist.CLIENT)
public final class CarianGrandeurAnimation extends KeyframeAnimationPlayer {
    private final AbstractClientPlayer wielder;
    private int heldTicks;
    private boolean released;

    private CarianGrandeurAnimation(KeyframeAnimation animation, AbstractClientPlayer wielder) {
        super(animation);
        this.wielder = wielder;
        boolean arms = ClientConfigs.SHOW_FIRST_PERSON_ARMS.get();
        boolean items = ClientConfigs.SHOW_FIRST_PERSON_ITEMS.get();
        if (arms || items) {
            setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
            setFirstPersonConfiguration(new FirstPersonConfiguration(arms, arms, items, items));
        }
    }

    @SuppressWarnings("unchecked")
    private static ModifierLayer<IAnimation> layer(AbstractClientPlayer player) {
        return (ModifierLayer<IAnimation>) PlayerAnimationAccess.getPlayerAssociatedData(player)
                .get(SpellAnimations.ANIMATION_RESOURCE);
    }

    /** 使用原版同步的使用物品状态，旁观者也会看见蓄力。 */
    @SubscribeEvent
    public static void raiseSword(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof AbstractClientPlayer player
                && player.getUseItem().is(ModItems.CARIAN_KNIGHTS_SWORD.get())) {
            start(player, false);
        }
    }

    /** 极短点按可能没有同步出使用状态，仍由施法包补播完整动作。 */
    public static void release(LivingEntity caster) {
        if (caster instanceof AbstractClientPlayer player) start(player, true);
    }

    private static void start(AbstractClientPlayer player, boolean release) {
        var layer = layer(player);
        if (layer == null) return;
        if (layer.getAnimation() instanceof CarianGrandeurAnimation current && current.isActive()) {
            current.released |= release;
            return;
        }
        var id = SpellAnimations.OVERHEAD_MELEE_SWING_ANIMATION.getForPlayer().orElseThrow();
        if (!(PlayerAnimationRegistry.getAnimation(id) instanceof KeyframeAnimation frames)) return;
        var animation = new CarianGrandeurAnimation(frames, player);
        animation.released = release;
        layer.replaceAnimationWithFade(AbstractFadeModifier.standardFadeIn(2, Ease.INOUTSINE), animation, true);
    }

    @Override
    public void tick() {
        if (!wielder.isAlive() || !wielder.getMainHandItem().is(ModItems.CARIAN_KNIGHTS_SWORD.get())) {
            stop();
            return;
        }
        if (!released && wielder.getUseItem().is(ModItems.CARIAN_KNIGHTS_SWORD.get())) {
            heldTicks = wielder.getTicksUsingItem();
            if (getCurrentTick() >= CarianGrandeurSpell.HOLD_TICK) return;
        }
        super.tick();
    }

    /** 渲染器只收到物品栈。按手中实例找回本次动画，避免其他玩家的同款剑一起发光。 */
    static CarianGrandeurAnimation active(ItemStack stack, boolean firstPerson) {
        var client = Minecraft.getInstance();
        if (client.level == null) return null;
        for (var player : client.level.players()) {
            if (firstPerson ? player != client.player : player.getMainHandItem() != stack) continue;
            var layer = layer(player);
            if (layer != null && layer.getAnimation() instanceof CarianGrandeurAnimation current && current.isActive()) {
                return current;
            }
        }
        return null;
    }

    int stage() {
        return CarianGrandeurSpell.stats.stage(heldTicks);
    }
}
