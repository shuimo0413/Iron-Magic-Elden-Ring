package com.eldenring.spells.event;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.registry.ModAttachments;
import com.eldenring.spells.registry.ModEffects;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 魔力护盾：在护甲结算后吸收伤害，并在状态失效时清理实体引用。
 * <p>
 * Forge 1.20.1 用 {@link LivingDamageEvent}（护甲后）对齐 Neo 的 {@code LivingDamageEvent.Pre}；
 * 清理走 {@link LivingEvent.LivingTickEvent}（无 {@code EntityTickEvent}）。
 */
@Mod.EventBusSubscriber(modid = EldenRingSpellsMod.MOD_ID)
public final class MagicShieldEvents {

    private MagicShieldEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void absorb(LivingDamageEvent event) {
        LivingEntity owner = event.getEntity();
        if (owner.level().isClientSide || !owner.hasEffect(ModEffects.MAGIC_SHIELD.get())
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || event.getSource().is(DamageTypeTags.BYPASSES_EFFECTS)) {
            return;
        }
        var shield = ModAttachments.getMagicShield(owner).entity;
        if (shield == null || shield.isRemoved() || shield.level() != owner.level()) {
            return;
        }
        // LivingDamageEvent：护甲 / 抗性已结算，金色吸收心尚未扣。
        float before = event.getAmount();
        float after = shield.hit(before, resolveSourcePosition(event.getSource()));
        event.setAmount(after);
        // hurt() 在 actuallyHurt 之前写入无敌帧；完全挡住时清掉，避免连击被 iframe 吞掉不扣容量。
        if (after <= 0.0F && before > 0.0F) {
            owner.invulnerableTime = 0;
        }
    }

    /**
     * 死亡、退出/重进、跨维度、牛奶清除后，临时引用与状态不残留。
     */
    @SubscribeEvent
    public static void cleanup(LivingEvent.LivingTickEvent event) {
        LivingEntity owner = event.getEntity();
        if (owner.level().isClientSide) {
            return;
        }
        boolean hasEffect = owner.hasEffect(ModEffects.MAGIC_SHIELD.get());
        var state = ModAttachments.getMagicShield(owner);
        var shield = state.entity;
        if (!hasEffect && shield == null) {
            return;
        }
        if (shield == null || shield.isRemoved() || shield.level() != owner.level()
                || !owner.isAlive() || !hasEffect) {
            if (shield != null) {
                shield.discard();
            }
            state.entity = null;
            owner.removeEffect(ModEffects.MAGIC_SHIELD.get());
        }
    }

    /**
     * 从伤害源尽量还原命中方向用的世界坐标。
     * <p>
     * 1.20.1 的 {@link DamageSource} 没有 Neo 那套 {@code getSourcePosition()}，
     * 依次尝试直接实体 / 责任实体位置。
     */
    private static Vec3 resolveSourcePosition(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (direct != null) {
            return direct.position();
        }
        Entity causing = source.getEntity();
        if (causing != null) {
            return causing.position();
        }
        return null;
    }
}
