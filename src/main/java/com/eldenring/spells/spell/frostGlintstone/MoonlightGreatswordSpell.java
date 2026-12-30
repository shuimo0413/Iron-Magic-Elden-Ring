package com.eldenring.spells.spell.frostGlintstone;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.registry.ModEffects;
import com.eldenring.spells.registry.ModItems;
import com.eldenring.spells.registry.ModParticles;
import com.eldenring.spells.registry.ModSchools;
import com.eldenring.spells.registry.ModSounds;
import com.eldenring.spells.spell.base.EldenRingAbstractSpell;
import com.eldenring.spells.spell.cyanGlintstone.GlintstoneIcecragSpell;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.config.SpellConfigManager;
import io.redspace.ironsspellbooks.api.config.SpellConfigParameter;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/** 暗月大剑固有战技。只有点亮剑身消耗法力，剑气由武器独立计时。 */
public final class MoonlightGreatswordSpell extends EldenRingAbstractSpell {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(
            EldenRingSpellsMod.MOD_ID, "moonlight_greatsword");
    public static final int DURATION = 20 * 30;
    public static final int FREEZE_PERCENT = 30;

    private final DefaultConfig config = new DefaultConfig()
            .setSchoolResource(ModSchools.GLINTSTONE_RESOURCE)
            .setMinRarity(SpellRarity.LEGENDARY).setMaxLevel(1)
            .setAllowCrafting(false).setCooldownSeconds(40).build();

    public MoonlightGreatswordSpell() {
        applyBookStats(50, 0, 10, 0, 0);
    }

    @Override public ResourceLocation getSpellResource() { return ID; }
    @Override public CastType getCastType() { return CastType.INSTANT; }
    @Override public DefaultConfig getDefaultConfig() { return config; }
    @Override public boolean allowLooting() { return false; }
    @Override public boolean allowCrafting() { return false; }
    @Override public boolean canBeCraftedBy(Player player) { return false; }

    // 瞬发附魔成功时播辉石蓄力音，剑气出手音由武器单独播放。
    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(ModSounds.SPELL_CAST_START.get());
    }

    @Override
    public float getEntityPowerMultiplier(@Nullable LivingEntity caster) {
        float scale = SpellConfigManager.getSpellConfigValue(this, SpellConfigParameter.POWER_MULTIPLIER).floatValue();
        if (caster == null) return scale;
        return (float) (scale * caster.getAttributeValue(AttributeRegistry.SPELL_POWER)
                * GlintstoneIcecragSpell.combinedGlintstoneAndIceSchoolPower(caster));
    }

    @Override
    public float getSpellPower(int level, @Nullable Entity source) {
        return baseSpellPower * getEntityPowerMultiplier(source instanceof LivingEntity living ? living : null);
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int level, LivingEntity caster) {
        return List.of(Component.translatable("ui.iss_elden_ring.moonlight_duration", DURATION / 20),
                Component.translatable("ui.iss_elden_ring.moonlight_wave", Utils.stringTruncation(getSpellPower(level, caster), 1)),
                Component.translatable("ui.iss_elden_ring.moonlight_freeze", FREEZE_PERCENT));
    }

    @Override
    public boolean checkPreCastConditions(Level level, int tier, LivingEntity caster, MagicData data) {
        return caster.getMainHandItem().is(ModItems.DARK_MOON_GREATSWORD.get())
                && !caster.hasEffect(ModEffects.MOONLIGHT_GREATSWORD);
    }

    @Override
    public void onCast(Level level, int tier, LivingEntity caster, CastSource source, MagicData data) {
        if (source != CastSource.SWORD || !checkPreCastConditions(level, tier, caster, data)) return;
        if (level instanceof ServerLevel server && caster.addEffect(new MobEffectInstance(
                ModEffects.MOONLIGHT_GREATSWORD, DURATION, 0, false, false, true))) {
            server.sendParticles(ModParticles.FROST_SPARKLE.get(), caster.getX(), caster.getY(0.65),
                    caster.getZ(), 24, 0.5, 0.6, 0.5, 0.045);
            super.onCast(level, tier, caster, source, data);
        }
    }
}
