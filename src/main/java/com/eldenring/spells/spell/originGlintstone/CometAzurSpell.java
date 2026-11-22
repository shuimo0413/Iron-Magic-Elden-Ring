package com.eldenring.spells.spell.originGlintstone;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.particle.cometazur.CometAzurFx;
import com.eldenring.spells.registry.ModSchools;
import com.eldenring.spells.registry.ModSounds;
import com.eldenring.spells.spell.base.EldenRingAbstractSpell;
import com.eldenring.spells.spell.data.CometAzurCastData;
import com.eldenring.spells.spell.helper.CometAzurCasting;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * 彗星亚兹勒（Comet Azur）。
 * <p>
 * {@link CastType#CONTINUOUS}：按住施法键维持喷流；松开立刻取消（客户端发 CancelCast）。
 * 施法键含卷轴/法杖右键、魔法书施法键（默认 V，跟玩家改键）、快捷施法。
 * 魔法书点按起手时键会先弹起，不能把「没按住」立刻当成松手，否则蓄力一闪就停。
 * 铁魔法本体的 CONTINUOUS 默认会一直喷到时间/蓝耗尽，所以本类额外监听松手。
 * 地面与空中均可起手；整段吟唱可按潜行速度移动、跳跃和转向。
 * 前 {@link #STARTUP_DURATION_TICKS} tick 蓄力，随后喷流实时跟随施法者位置与视线。
 * <p>
 * 女仆 + 万法皆通：对方会周期性把 CastData 盖成索敌数据；本咒在 tick / onCast 里重绑
 * （对齐铁魔法 Fire Breath），否则喷流 2 tick 不 refresh 就会自毁。星之酒狐走 ASCM 无此问题。
 */
public class CometAzurSpell extends EldenRingAbstractSpell {

    public static final int SPELL_MAX_LEVEL = 3;
    public static final double SPELL_COOLDOWN_SECONDS = 3.0;

    public static int SPELL_BASE_MANA_COST = 30;
    public static int SPELL_MANA_COST_PER_LEVEL = 5;
    public static float SPELL_BASE_SPELL_POWER = 5;
    public static float SPELL_SPELL_POWER_PER_LEVEL = 1;
    public static int SPELL_CAST_TIME_TICKS = 400;

    /** 蓄力漩涡时长（tick）。40 = 2 秒。 */
    public static int STARTUP_DURATION_TICKS = 40;
    /** 喷流最大射程（方块）。 */
    public static double JET_BEAM_MAX_RANGE_BLOCKS = 60.0;
    /** 喷流伤害圆柱半径（方块）。 */
    public static float JET_BEAM_DAMAGE_RADIUS_BLOCKS = 1.28f;
    /** 喷流伤害结算间隔（tick）。 */
    public static int JET_BEAM_DAMAGE_INTERVAL_TICKS = 4;
    /** 每次喷流结算伤害 = 法强 × 本系数。 */
    public static float JET_BEAM_DAMAGE_PER_SPELL_POWER = 1.0f;

    private final ResourceLocation spellResourceLocation =
            ResourceLocation.fromNamespaceAndPath(EldenRingSpellsMod.MOD_ID, "comet_azur");

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.LEGENDARY)
            .setSchoolResource(ModSchools.GLINTSTONE_RESOURCE)
            .setMaxLevel(SPELL_MAX_LEVEL)
            .setCooldownSeconds(SPELL_COOLDOWN_SECONDS)
            .build();

    public CometAzurSpell() {
        this.baseManaCost = SPELL_BASE_MANA_COST;
        this.manaCostPerLevel = SPELL_MANA_COST_PER_LEVEL;
        this.baseSpellPower = Math.round(SPELL_BASE_SPELL_POWER);
        this.spellPowerPerLevel = Math.round(SPELL_SPELL_POWER_PER_LEVEL);
        this.castTime = SPELL_CAST_TIME_TICKS;
    }

    /**
     * 喷流 tick 间隔短于原版受伤无敌帧，必须把 i-frame 清零。
     * 伤害类型走默认辉石魔法（{@code is_magic}），不再强制 {@code bypasses_armor}。
     */
    @Override
    public SpellDamageSource getDamageSource(Entity projectile, Entity attacker) {
        return super.getDamageSource(projectile, attacker).setIFrames(0);
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable(
                        "ui.irons_spellbooks.damage",
                        getDamageText(spellLevel, caster)
                )
        );
    }

    private String getDamageText(int spellLevel, LivingEntity caster) {
        return String.format("%.1f", getDamage(spellLevel, caster));
    }

    public float getDamage(int spellLevel, LivingEntity caster) {
        return damageFromTableAttack(SPELL_BASE_SPELL_POWER, SPELL_SPELL_POWER_PER_LEVEL, spellLevel, caster, JET_BEAM_DAMAGE_PER_SPELL_POWER);
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.CONTINUOUS;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return spellResourceLocation;
    }

    /**
     * 前两秒蓄力用起手音；喷流真正打出时在 {@link #onServerCastTick} 里另播飞弹射出音。
     */
    @Override
    public Optional<SoundEvent> getCastStartSound() {
        return Optional.of(ModSounds.SPELL_CAST_START.get());
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.empty();
    }

    /**
     * 显式接铁魔法持续喷发姿势（{@code continuous_thrust}），供 YSM / 女仆 {@code iss:*} 通道识别。
     * 与 {@link AbstractSpell} 对 CONTINUOUS 的默认值相同，写出来避免以后被误改成 none。
     */
    @Override
    public AnimationHolder getCastStartAnimation() {
        return SpellAnimations.ANIMATION_CONTINUOUS_CAST;
    }

    @Override
    public void onServerPreCast(
            Level level,
            int spellLevel,
            LivingEntity entity,
            @Nullable MagicData playerMagicData
    ) {
        if (!level.isClientSide && playerMagicData != null) {
            CometAzurCastData castData = new CometAzurCastData(
                    CometAzurFx.vortexCenterInFrontOf(entity),
                    CometAzurFx.jetMouthInFrontOf(entity),
                    entity.getYRot(),
                    entity.getXRot()
            );
            playerMagicData.setAdditionalCastData(castData);
            CometAzurFx.spawnStartupVortex(level, entity);
        }
        super.onServerPreCast(level, spellLevel, entity, playerMagicData);
    }

    @Override
    public void onServerCastTick(
            Level level,
            int spellLevel,
            LivingEntity entity,
            @Nullable MagicData playerMagicData
    ) {
        if (level.isClientSide || playerMagicData == null) {
            return;
        }
        int elapsedCastTicks = playerMagicData.getCastDuration() - playerMagicData.getCastDurationRemaining();
        CometAzurCastData castData = CometAzurCasting.ensureCastData(
                level,
                entity,
                playerMagicData,
                elapsedCastTicks
        );
        maintainJetWhileCasting(level, spellLevel, entity, castData, elapsedCastTicks);
    }

    /**
     * CONTINUOUS 约每 10 tick 进这里（玩家扣蓝；女仆则是万法皆通在盖掉 CastData 之后调用）。
     * 必须像 Fire Breath 一样在 {@code onCast} 里重绑 / 保活喷流，否则盖掉后下一 tick 喷流会饿死。
     */
    @Override
    public void onCast(
            Level level,
            int spellLevel,
            LivingEntity entity,
            CastSource castSource,
            MagicData playerMagicData
    ) {
        if (!level.isClientSide && playerMagicData != null) {
            int elapsedCastTicks = playerMagicData.getCastDuration() - playerMagicData.getCastDurationRemaining();
            CometAzurCastData castData = CometAzurCasting.ensureCastData(
                    level,
                    entity,
                    playerMagicData,
                    elapsedCastTicks
            );
            maintainJetWhileCasting(level, spellLevel, entity, castData, elapsedCastTicks);
        }
        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
    }

    /**
     * 蓄力结束后保活喷流：更新瞄准、首帧冲击波、实体 refresh、周围粒子。
     */
    private void maintainJetWhileCasting(
            Level level,
            int spellLevel,
            LivingEntity entity,
            CometAzurCastData castData,
            int elapsedCastTicks
    ) {
        CometAzurCasting.updateCastState(entity, castData);
        if (elapsedCastTicks < STARTUP_DURATION_TICKS) {
            return;
        }
        if (castData.tryMarkChargeShockwaveSpawned()) {
            CometAzurFx.spawnChargeShockwave(level, castData);
            ModSounds.playProjectileLaunch(level, entity);
        }
        CometAzurCasting.ensureJetEntity(level, entity, castData, getDamage(spellLevel, entity), spellLevel);
        int jetElapsedTicks = elapsedCastTicks - STARTUP_DURATION_TICKS;
        if (jetElapsedTicks % CometAzurFx.JET_SURROUND_SPAWN_INTERVAL_TICKS == 0) {
            CometAzurFx.spawnJetSurround(level, castData);
        }
    }

    /**
     * 松手 / 没蓝 / 时间到：立刻拆掉喷流实体。铁魔法随后会 {@code reset()} 再拆一次也安全。
     */
    @Override
    public void onServerCastComplete(
            Level level,
            int spellLevel,
            LivingEntity entity,
            MagicData playerMagicData,
            boolean cancelled
    ) {
        if (playerMagicData.getAdditionalCastData() instanceof CometAzurCastData castData) {
            CometAzurCasting.discardJet(castData);
        } else {
            CometAzurCasting.discardJet(CometAzurCasting.findOwnedJet(level, entity));
        }
        super.onServerCastComplete(level, spellLevel, entity, playerMagicData, cancelled);
    }
}
