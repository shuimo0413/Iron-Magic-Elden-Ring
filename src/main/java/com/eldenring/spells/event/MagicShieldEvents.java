package com.eldenring.spells.event;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.registry.ModAttachments;
import com.eldenring.spells.registry.ModEffects;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.minecraft.world.entity.LivingEntity;

@EventBusSubscriber(modid = EldenRingSpellsMod.MOD_ID)
public final class MagicShieldEvents {
    private MagicShieldEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void absorb(LivingDamageEvent.Pre event) {
        LivingEntity owner = event.getEntity();
        if (owner.level().isClientSide || !owner.hasEffect(ModEffects.MAGIC_SHIELD)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || event.getSource().is(DamageTypeTags.BYPASSES_EFFECTS)) {
            return;
        }
        var shield = owner.getData(ModAttachments.MAGIC_SHIELD).entity;
        if (shield == null || shield.isRemoved() || shield.level() != owner.level()) {
            return;
        }
        // Pre 时点：护甲 / 抗性已结算，金色吸收心尚未扣；容量按这份「实际将受到」的伤害累计。
        float before = event.getNewDamage();
        float after = shield.hit(before, event.getSource().getSourcePosition());
        event.setNewDamage(after);
        // hurt() 在 actuallyHurt 之前就写入了无敌帧；完全挡住时清掉，避免连击被 iframe 吞掉不扣容量。
        if (after <= 0.0F && before > 0.0F) {
            owner.invulnerableTime = 0;
        }
    }

    /** 死亡、退出/重进、跨维度、牛奶清除后，临时引用与状态不残留。 */
    @SubscribeEvent
    public static void cleanup(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity owner) || owner.level().isClientSide
                || (!owner.hasData(ModAttachments.MAGIC_SHIELD) && !owner.hasEffect(ModEffects.MAGIC_SHIELD))) return;
        var state = owner.getData(ModAttachments.MAGIC_SHIELD);
        var shield = state.entity;
        if (shield == null || shield.isRemoved() || shield.level() != owner.level()
                || !owner.isAlive() || !owner.hasEffect(ModEffects.MAGIC_SHIELD)) {
            if (shield != null) shield.discard();
            state.entity = null;
            owner.removeEffect(ModEffects.MAGIC_SHIELD);
        }
    }
}
