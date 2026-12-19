package com.eldenring.spells.spell.cyanGlintstone;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.entity.MagicShieldEntity;
import com.eldenring.spells.registry.ModAttachments;
import com.eldenring.spells.registry.ModEffects;
import com.eldenring.spells.registry.ModSchools;
import com.eldenring.spells.spell.base.EldenRingAbstractSpell;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.config.SpellConfigManager;
import io.redspace.ironsspellbooks.api.config.SpellConfigParameter;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 有限吸收护盾；重施刷新容量与时间，不叠加、不按法强无限成长。
 * <p>
 * 同级刷新，高级覆盖，低级无法覆盖已有更高等级护盾。
 */
public final class MagicShieldSpell extends EldenRingAbstractSpell {

    /** 各等级持续时间，单位 tick；调大则护盾更耐「拖」而非「打」。 */
    public static final int[] DURATION_TICKS = {400, 500, 600, 700, 800};

    /** 各等级吸收池，单位：护甲/抗性减伤后、金色吸收心之前的伤害点数。 */
    public static final float[] CAPACITY = {5, 6, 7, 8, 9};

    /** 各等级蓝耗基数；实际还会乘铁魔法 mana multiplier。 */
    public static final int[] MANA_COST = {25, 28, 31, 34, 37};

    /** 相对 1 级的每级蓝耗增量，供法术书字段回写。 */
    public static final int MANA_COST_PER_LEVEL = 3;

    private final DefaultConfig config = new DefaultConfig()
            .setMinRarity(SpellRarity.RARE)
            .setSchoolResource(ModSchools.GLINTSTONE_RESOURCE)
            .setMaxLevel(5)
            .setCooldownSeconds(25)
            .build();

    /**
     * 把任意法术等级夹到 1～5。
     *
     * @param level 原始等级，可为任意整数
     * @return 合法档位
     */
    public static int tier(int level) {
        return Math.max(1, Math.min(5, level));
    }

    /**
     * @param level 法术等级
     * @return 该档吸收容量
     */
    public static float capacity(int level) {
        return CAPACITY[tier(level) - 1];
    }

    /**
     * @param level 法术等级
     * @return 该档持续时间（tick）
     */
    public static int duration(int level) {
        return DURATION_TICKS[tier(level) - 1];
    }

    public MagicShieldSpell() {
        baseManaCost = MANA_COST[0];
        manaCostPerLevel = MANA_COST_PER_LEVEL;
        baseSpellPower = 0;
        spellPowerPerLevel = 0;
        castTime = 0;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return config;
    }

    @Override
    public int getManaCost(int level) {
        return (int) (MANA_COST[tier(level) - 1]
                * SpellConfigManager.getSpellConfigValue(this, SpellConfigParameter.MANA_MULTIPLIER));
    }

    /** 避免通用随机卷轴池绕过本模组奖励箱的品质分层。 */
    @Override
    public boolean allowLooting() {
        return false;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return new ResourceLocation(EldenRingSpellsMod.MOD_ID, "magic_shield");
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int level, LivingEntity caster) {
        return List.of(
                Component.translatable("ui.iss_elden_ring.magic_shield_capacity", capacity(level)),
                Component.translatable("ui.iss_elden_ring.magic_shield_duration", duration(level) / 20)
        );
    }

    @Override
    public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity caster, MagicData data) {
        if (!caster.hasEffect(ModEffects.MAGIC_SHIELD.get())) {
            return true;
        }
        MagicShieldEntity shield = ModAttachments.getMagicShield(caster).entity;
        return shield == null || shield.isRemoved() || shield.level() != level
                || shield.spellLevel() <= tier(spellLevel);
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (!level.isClientSide) {
            if (!checkPreCastConditions(level, spellLevel, caster, data)) {
                return;
            }
            var state = ModAttachments.getMagicShield(caster);
            MagicShieldEntity shield = state.entity;
            if (shield == null || shield.isRemoved() || shield.level() != level) {
                shield = new MagicShieldEntity(level, caster);
                // 其它模组若拒绝生成实体，则不要挂上虚假保护。
                if (!level.addFreshEntity(shield)) {
                    super.onCast(level, spellLevel, caster, source, data);
                    return;
                }
                state.entity = shield;
            }
            caster.removeEffect(ModEffects.MAGIC_SHIELD.get());
            if (caster.addEffect(new MobEffectInstance(
                    ModEffects.MAGIC_SHIELD.get(),
                    duration(spellLevel),
                    tier(spellLevel) - 1,
                    false,
                    false,
                    true))) {
                shield.refresh(spellLevel);
            } else {
                shield.discard();
                state.entity = null;
            }
        }
        super.onCast(level, spellLevel, caster, source, data);
    }
}
