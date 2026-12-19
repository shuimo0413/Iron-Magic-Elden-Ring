package com.eldenring.spells.spell.originGlintstone;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.entity.FoundingRainOfStarsEntity;
import com.eldenring.spells.particle.foundingrain.FoundingRainFx;
import com.eldenring.spells.particle.glintstone.GlintstoneFx;
import com.eldenring.spells.registry.ModSchools;
import com.eldenring.spells.registry.ModSounds;
import com.eldenring.spells.spell.base.EldenRingAbstractSpell;
import com.eldenring.spells.spell.helper.FoundingRainTargeting;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * 创星雨（Founding Rain of Stars）：原初辉石咒。
 * <p>
 * 在准星所指（或锁定目标脚下）的地面划出圆形落区，手边星云抽出光点升上高空汇成云层；
 * 约 1 秒预警后，云内持续刷下落粒子，并对落区圆柱内敌人按间隔结算范围伤害。
 * <p>
 * 雨针<strong>不</strong>用弹道实体（密集生成会卡），视觉走服务端强制粒子，伤害走云层脉冲。
 * 玩法数字默认值在本类，由 {@code EldenRingServerConfig} 的 {@code founding_rain_of_stars} 段覆盖；
 * 视觉节拍在 {@link FoundingRainFx}；选点在 {@link FoundingRainTargeting}；脉冲结算在 {@code FoundingRainCombat}。
 */
public class FoundingRainOfStarsSpell extends EldenRingAbstractSpell {

    public static final int SPELL_MAX_LEVEL = 3;

    /** 冷却（秒）。一场星雨约 5 秒，冷却略长于它，避免叠出两片落区。 */
    public static final double SPELL_COOLDOWN_SECONDS = 10.0;

    public static int SPELL_BASE_MANA_COST = 55;
    public static int SPELL_MANA_COST_PER_LEVEL = 10;
    public static float SPELL_BASE_SPELL_POWER = 6;
    public static float SPELL_SPELL_POWER_PER_LEVEL = 1;
    public static int SPELL_CAST_TIME_TICKS = 0;

    /**
     * 每次落区脉冲伤害 = 法强 × 本系数。
     * 站桩约每 8 tick 吃一次、落雨 80 tick ≈ 10 次，总伤 ≈ 法强 × 8；调大 → 更疼，调小 → 更像压制。
     */
    public static float SPELL_DAMAGE_PER_SPELL_POWER = 0.8f;

    /**
     * 落雨阶段每个服务端 tick 刷出的下落粒子针数。
     * 调大 → 雨更密、更吃粒子；调小 → 更疏。
     */
    public static int RAIN_PARTICLES_PER_TICK = 4;

    /**
     * 落区伤害结算间隔（tick）。必须 ≥ 原版受伤无敌窗口前半段（约 10），否则红闪一次叠两下。
     * 调大 → 跳数更疏、总伤更低；调小 → 更密但要同步 {@link #getDamageSource} 的 i-frame。
     */
    public static int RAIN_ZONE_DAMAGE_INTERVAL_TICKS = 8;

    /**
     * 落雨阶段时长（tick）。80 = 4 秒；不含前面约 1 秒的聚云预警。
     */
    public static int RAIN_DURATION_TICKS = 80;

    /** 落区半径（方块）。调大 → 覆盖更广；调小 → 更集中打单体。 */
    public static double ZONE_RADIUS_BLOCKS = 4.5;

    /** 准星锁敌射线距离（方块）。 */
    public static final int TARGET_LOCK_RANGE_BLOCKS = 72;

    /** 未锁到目标时沿视线取落区的最远距离（方块）。 */
    public static final double FALLBACK_AIM_DISTANCE_BLOCKS = 40.0;

    /** 注册 ID：{@code iss_elden_ring:founding_rain_of_stars}。 */
    private final ResourceLocation spellResourceLocation =
            new ResourceLocation(EldenRingSpellsMod.MOD_ID, "founding_rain_of_stars");

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.LEGENDARY)
            .setSchoolResource(ModSchools.GLINTSTONE_RESOURCE)
            .setMaxLevel(SPELL_MAX_LEVEL)
            .setCooldownSeconds(SPELL_COOLDOWN_SECONDS)
            .build();

    public FoundingRainOfStarsSpell() {
        this.manaCostPerLevel = SPELL_MANA_COST_PER_LEVEL;
        this.baseSpellPower = Math.round(SPELL_BASE_SPELL_POWER);
        this.spellPowerPerLevel = Math.round(SPELL_SPELL_POWER_PER_LEVEL);
        this.castTime = SPELL_CAST_TIME_TICKS;
        this.baseManaCost = SPELL_BASE_MANA_COST;
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable(
                        "ui.irons_spellbooks.damage",
                        Utils.stringTruncation(getDamageAmountPerPulse(spellLevel, caster), 2)
                ),
                Component.translatable(
                        "ui.irons_spellbooks.radius",
                        Utils.stringTruncation(ZONE_RADIUS_BLOCKS, 1)
                )
        );
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    /**
     * 尝试准星锁敌；锁不到也允许施法（改落在准星落点），失败不发红字。
     */
    @Override
    public boolean checkPreCastConditions(
            Level level,
            int spellLevel,
            LivingEntity caster,
            MagicData playerMagicData
    ) {
        Utils.preCastTargetHelper(
                level,
                caster,
                playerMagicData,
                this,
                TARGET_LOCK_RANGE_BLOCKS,
                0.35f,
                false
        );
        return true;
    }

    @Override
    public ResourceLocation getSpellResource() {
        return spellResourceLocation;
    }

    /**
     * 落区脉冲与结算间隔对齐 i-frame，避免红闪一次叠两下。
     */
    @Override
    public SpellDamageSource getDamageSource(Entity projectile, Entity attacker) {
        return super.getDamageSource(projectile, attacker)
                .setIFrames(RAIN_ZONE_DAMAGE_INTERVAL_TICKS);
    }

    /** 出手瞬间没有飞弹，不套射出音；整场只保留 {@link ModSounds#playCastStart}。 */
    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.empty();
    }

    /**
     * 出手：定落区、起手边星云、播起手音、挂时序实体。
     * 光点升空、云淡入、粒子雨与脉冲伤害都由时序实体推进。
     */
    @Override
    public void onCast(
            Level level,
            int spellLevel,
            LivingEntity castingEntity,
            CastSource castSource,
            MagicData playerMagicData
    ) {
        if (!level.isClientSide) {
            LivingEntity lockedTarget = null;
            if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData targetCastData
                    && level instanceof ServerLevel serverLevel) {
                LivingEntity candidate = targetCastData.getTarget(serverLevel);
                if (candidate != null && candidate.isAlive()) {
                    lockedTarget = candidate;
                }
            }
            castFoundingRain(level, spellLevel, castingEntity, lockedTarget);
        }
        super.onCast(level, spellLevel, castingEntity, castSource, playerMagicData);
    }

    /**
     * @param level          世界，不允许为 null
     * @param spellLevel     法术等级
     * @param castingEntity  施法者，不允许为 null
     * @param lockedTarget   准星锁定的存活目标，可为 null；有目标时落区以其脚下为中心
     */
    private void castFoundingRain(
            Level level,
            int spellLevel,
            LivingEntity castingEntity,
            @Nullable LivingEntity lockedTarget
    ) {
        Vec3 groundCenter = FoundingRainTargeting.resolveZoneGroundCenter(
                level, castingEntity, lockedTarget, FALLBACK_AIM_DISTANCE_BLOCKS
        );
        double cloudHeightBlocks = FoundingRainTargeting.resolveCloudHeightAboveGround(
                level, castingEntity, groundCenter, FoundingRainFx.CLOUD_HEIGHT_ABOVE_GROUND_BLOCKS
        );

        GlintstoneFx.starRiver(level, castingEntity, FoundingRainFx.CAST_NEBULA_INTENSITY, true);
        ModSounds.playCastStart(level, castingEntity);

        level.addFreshEntity(new FoundingRainOfStarsEntity(
                level,
                castingEntity,
                getDamageAmountPerPulse(spellLevel, castingEntity),
                groundCenter,
                cloudHeightBlocks,
                ZONE_RADIUS_BLOCKS
        ));
    }

    /**
     * 每次落区脉冲的伤害 = 铁魔法法术强度 × {@link #SPELL_DAMAGE_PER_SPELL_POWER}。
     *
     * @param spellLevel     法术等级
     * @param castingEntity  施法者，不允许为 null
     * @return 单次脉冲伤害
     */
    private float getDamageAmountPerPulse(int spellLevel, LivingEntity castingEntity) {
        return damageFromTableAttack(
                SPELL_BASE_SPELL_POWER,
                SPELL_SPELL_POWER_PER_LEVEL,
                spellLevel,
                castingEntity,
                SPELL_DAMAGE_PER_SPELL_POWER
        );
    }
}
