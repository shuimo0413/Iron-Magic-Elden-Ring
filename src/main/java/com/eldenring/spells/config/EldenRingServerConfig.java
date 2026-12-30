package com.eldenring.spells.config;

import com.eldenring.spells.entity.academy.AcademyScholarBalance;
import com.eldenring.spells.item.AzurStaffBalance;
import com.eldenring.spells.item.LusatStaffBalance;
import com.eldenring.spells.item.talisman.PrimalGlintstoneBladeEffect;
import com.eldenring.spells.particle.cometazur.CometAzurFx;
import com.eldenring.spells.spell.cyanGlintstone.*;
import com.eldenring.spells.spell.frostGlintstone.AdulasMoonbladeSpell;
import com.eldenring.spells.spell.blueGlintstone.CarianGrandeurSpell;
import com.eldenring.spells.spell.blueGlintstone.CarianGreatswordSpell;
import com.eldenring.spells.spell.blueGlintstone.CarianPiercerSpell;
import com.eldenring.spells.spell.blueGlintstone.CarianPhalanxSpell;
import com.eldenring.spells.spell.blueGlintstone.CarianSlicerSpell;
import com.eldenring.spells.spell.purpleGlintstone.CollapsingStarsSpell;
import com.eldenring.spells.spell.originGlintstone.CometAzurSpell;
import com.eldenring.spells.spell.originGlintstone.FoundingRainOfStarsSpell;
import com.eldenring.spells.spell.blueGlintstone.GlintbladePhalanxSpell;
import com.eldenring.spells.spell.purpleGlintstone.GravityBallSpell;
import com.eldenring.spells.spell.blueGlintstone.LorettaGreatbowSpell;
import com.eldenring.spells.spell.blueGlintstone.GreatbladePhalanxSpell;
import com.eldenring.spells.spell.blueGlintstone.MagicGlintbladeSpell;
import com.eldenring.spells.spell.purpleGlintstone.MeteoriteSpell;
import com.eldenring.spells.spell.purpleGlintstone.AstelMeteoriteSpell;
import com.eldenring.spells.spell.purpleGlintstone.RockSlingSpell;
import com.eldenring.spells.spell.originGlintstone.StarsOfRuinSpell;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 玩法数值（伤害系数、弹速、范围、蓝耗基数、吟唱 tick 等）。
 * <p>
 * 文件位置：
 * <ul>
 *   <li>全局默认：{@code config/iss_elden_ring-server.toml}</li>
 *   <li>单世界覆盖：{@code saves/&lt;世界&gt;/serverconfig/iss_elden_ring-server.toml}</li>
 * </ul>
 * 进世界时加载并同步到客户端。整合包改平衡优先改这份 toml。
 * <p>
 * 颜色、握点、彗星头缩放、挥砍滚转、粒子密度、出生前移、追踪延迟、索敌锥角不进这里。
 * 冷却 / 最大等级 / 法术开关走铁魔法 JSON。
 */
public final class EldenRingServerConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue[] MAGIC_SHIELD_DURATION = new ModConfigSpec.IntValue[5];
    public static final ModConfigSpec.DoubleValue[] MAGIC_SHIELD_CAPACITY = new ModConfigSpec.DoubleValue[5];
    public static final ModConfigSpec.IntValue[] MAGIC_SHIELD_MANA = new ModConfigSpec.IntValue[5];

    // Book defaults are fixed at item registration; changing these requires a restart.
    public static final int STAR_CODEX_BASE_SLOTS = 10;
    public static final int ORIGIN_CODEX_BASE_SLOTS = 12;
    public static final double STAR_CODEX_GLINTSTONE_POWER_BONUS = 0.10D;
    public static final double STAR_CODEX_MAX_MANA_BONUS = 200.0D;
    public static final double ORIGIN_CODEX_GLINTSTONE_POWER_BONUS = 0.25D;
    public static final double ORIGIN_CODEX_MAX_MANA_BONUS = 300.0D;
    public static final ModConfigSpec.DoubleValue AZUR_CAST_TIME_REDUCTION;
    public static final ModConfigSpec.DoubleValue AZUR_MANA_COST_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue LUSAT_MANA_COST_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue PRIMAL_GLINTSTONE_BLADE_MAX_HEALTH_REDUCTION;
    public static final ModConfigSpec.DoubleValue PRIMAL_GLINTSTONE_BLADE_MANA_COST_REDUCTION;
    public static final ModConfigSpec.DoubleValue PRIMAL_GLINTSTONE_BLADE_SPELL_POWER_BONUS;
    public static final ModConfigSpec.DoubleValue ACADEMY_SCHOLAR_MAX_HEALTH;
    public static final ModConfigSpec.DoubleValue ACADEMY_SCHOLAR_MOVEMENT_SPEED;
    public static final ModConfigSpec.DoubleValue ACADEMY_SCHOLAR_FOLLOW_RANGE_BLOCKS;
    public static final ModConfigSpec.IntValue ACADEMY_SCHOLAR_ATTACK_INTERVAL_MIN_TICKS;
    public static final ModConfigSpec.IntValue ACADEMY_SCHOLAR_ATTACK_INTERVAL_MAX_TICKS;
    public static final HomingValues GLINTSTONE_PEBBLE;
    public static final HomingValues SWIFT_GLINTSTONE_SHARD;
    public static final HomingValues GREAT_GLINTSTONE_SHARD;
    public static final HomingValues GLINTSTONE_ICECRAG;
    public static final ModConfigSpec.IntValue GLINTSTONE_ICECRAG_FROST_SECONDS;
    public static final HomingValues GLINTSTONE_COMET;
    public static final HomingValues COMET;
    public static final HomingValues LORETTA_GREATBOW;
    public static final VolleyValues GLINTSTONE_STARS;
    public static final VolleyValues STAR_SHOWER;
    public static final VolleyValues STARS_OF_RUIN;
    public static final SpiralValues SPIRAL_SHARD;
    public static final FoundingRainValues FOUNDING_RAIN_OF_STARS;
    public static final StarlightValues STARLIGHT;
    public static final TerraMagicaValues TERRA_MAGICA;
    public static final CometAzurValues COMET_AZUR;
    public static final GavelValues GAVEL_OF_HAIMA;
    public static final CannonValues CANNON_OF_HAIMA;
    public static final CarianSlicerValues CARIAN_SLICER;
    public static final CarianSlicerValues CARIAN_GREATSWORD;
    /** 伟哉卡利亚：每段按相同时间和增量提升，距离与半宽单位为格。 */
    public static final int GRANDEUR_MANA = 35, GRANDEUR_STAGE_TICKS = 16, GRANDEUR_DAMAGE = 12;
    public static final double GRANDEUR_REACH = 4, GRANDEUR_HALF_WIDTH = 0.8, GRANDEUR_GROWTH = 0.5;
    private static final ModConfigSpec.IntValue grandeurMana, grandeurStageTicks, grandeurDamage;
    private static final ModConfigSpec.DoubleValue grandeurReach, grandeurHalfWidth, grandeurGrowth;
    public static final CarianSlicerValues CARIAN_PIERCER;
    public static final AdulasMoonbladeValues ADULAS_MOONBLADE;
    public static final MagicGlintbladeValues MAGIC_GLINTBLADE;
    public static final GlintbladePhalanxValues GLINTBLADE_PHALANX;
    public static final GlintbladePhalanxValues CARIAN_PHALANX;
    public static final GlintbladePhalanxValues GREATBLADE_PHALANX;
    public static final CrystalBarrageValues CRYSTAL_BARRAGE;
    public static final CrystalBurstValues CRYSTAL_BURST;
    public static final GlintstoneArcValues GLINTSTONE_ARC;
    public static final GravityBallValues GRAVITY_BALL;
    public static final CollapsingStarsValues COLLAPSING_STARS;
    public static final RockSlingValues ROCK_SLING;
    public static final MeteoriteValues METEORITE;
    public static final AstelMeteoriteValues METEORITE_OF_ASTEL;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("magic_shield").push("tiers");
        // 键按法术等级命名：初始稀有度已是稀有，等级不再一一对应普通～传说品质。
        String[] shieldTiers = {"level1", "level2", "level3", "level4", "level5"};
        int[] shieldMana = {25, 28, 31, 34, 37};
        for (int i = 0; i < shieldTiers.length; i++) {
            builder.push(shieldTiers[i]);
            MAGIC_SHIELD_DURATION[i] = builder.comment("Shield lifetime in ticks; recasting refreshes rather than stacks.")
                    .defineInRange("durationTicks", 400 + i * 100, 20, 72000);
            MAGIC_SHIELD_CAPACITY[i] = builder.comment(
                            "Shared absorb pool in damage points after armor/resistance, before absorption hearts. "
                                    + "Breaks when that much damage has been received in total.")
                    .defineInRange("capacity", 5.0D + i, 1.0D, 1000.0D);
            MAGIC_SHIELD_MANA[i] = builder.defineInRange("manaCost", shieldMana[i], 0, 10000);
            builder.pop();
        }
        builder.pop();
        builder.pop();
        builder.comment(
                "Iron's Spells 'n Spellbooks: Elden Ring 玩法数值。进世界后由服务端同步。",
                "冷却 / 最大等级 / 启用 / 蓝耗倍率 / 法强倍率请改铁魔法 JSON：",
                "  config/irons_spellbooks_spell_config/iss_elden_ring/<法术id>.json",
                "指令：/ironsSpellbooks generate_file iss_elden_ring:glintstone_pebble full",
                "颜色、粒子密度、彗星头缩放、握点、动画 tick、出生前移、索敌锥角写死在 Java，不进这份文件。"
        );

        GLINTSTONE_PEBBLE = HomingValues.create(builder, "glintstone_pebble", new HomingSeed(
                GlintstonePebbleSpell.SPELL_BASE_MANA_COST,
                GlintstonePebbleSpell.SPELL_MANA_COST_PER_LEVEL,
                GlintstonePebbleSpell.SPELL_BASE_SPELL_POWER,
                GlintstonePebbleSpell.SPELL_SPELL_POWER_PER_LEVEL,
                GlintstonePebbleSpell.SPELL_CAST_TIME_TICKS,
                GlintstonePebbleSpell.PROJECTILE_FLIGHT_SPEED,
                GlintstonePebbleSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                GlintstonePebbleSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                GlintstonePebbleSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                null,
                GlintstonePebbleSpell.PROJECTILE_MAX_RANGE_BLOCKS
        ));
        SWIFT_GLINTSTONE_SHARD = HomingValues.create(builder, "swift_glintstone_shard", new HomingSeed(
                SwiftGlintstoneShardSpell.SPELL_BASE_MANA_COST,
                SwiftGlintstoneShardSpell.SPELL_MANA_COST_PER_LEVEL,
                SwiftGlintstoneShardSpell.SPELL_BASE_SPELL_POWER,
                SwiftGlintstoneShardSpell.SPELL_SPELL_POWER_PER_LEVEL,
                SwiftGlintstoneShardSpell.SPELL_CAST_TIME_TICKS,
                SwiftGlintstoneShardSpell.PROJECTILE_FLIGHT_SPEED,
                SwiftGlintstoneShardSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                SwiftGlintstoneShardSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                SwiftGlintstoneShardSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                null,
                SwiftGlintstoneShardSpell.PROJECTILE_MAX_RANGE_BLOCKS
        ));
        GREAT_GLINTSTONE_SHARD = HomingValues.create(builder, "great_glintstone_shard", new HomingSeed(
                GreatGlintstoneShardSpell.SPELL_BASE_MANA_COST,
                GreatGlintstoneShardSpell.SPELL_MANA_COST_PER_LEVEL,
                GreatGlintstoneShardSpell.SPELL_BASE_SPELL_POWER,
                GreatGlintstoneShardSpell.SPELL_SPELL_POWER_PER_LEVEL,
                GreatGlintstoneShardSpell.SPELL_CAST_TIME_TICKS,
                GreatGlintstoneShardSpell.PROJECTILE_FLIGHT_SPEED,
                GreatGlintstoneShardSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                GreatGlintstoneShardSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                GreatGlintstoneShardSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                GreatGlintstoneShardSpell.EXPLOSION_RADIUS_BLOCKS,
                GreatGlintstoneShardSpell.PROJECTILE_MAX_RANGE_BLOCKS
        ));
        GLINTSTONE_ICECRAG = HomingValues.create(builder, "glintstone_icecrag", new HomingSeed(
                GlintstoneIcecragSpell.SPELL_BASE_MANA_COST,
                GlintstoneIcecragSpell.SPELL_MANA_COST_PER_LEVEL,
                GlintstoneIcecragSpell.SPELL_BASE_SPELL_POWER,
                GlintstoneIcecragSpell.SPELL_SPELL_POWER_PER_LEVEL,
                GlintstoneIcecragSpell.SPELL_CAST_TIME_TICKS,
                GlintstoneIcecragSpell.PROJECTILE_FLIGHT_SPEED,
                GlintstoneIcecragSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                GlintstoneIcecragSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                GlintstoneIcecragSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                GlintstoneIcecragSpell.EXPLOSION_RADIUS_BLOCKS,
                GlintstoneIcecragSpell.PROJECTILE_MAX_RANGE_BLOCKS
        ));
        builder.push("glintstone_icecrag_crowd_control");
        GLINTSTONE_ICECRAG_FROST_SECONDS = ConfigSpecHelper.integer(
                builder,
                "frost_seconds",
                "命中后原版完全冻结（结霜 + 冻伤扣血）持续秒数。连续命中只刷新不叠加；0 = 不结霜。不会冻进冰牢。",
                GlintstoneIcecragSpell.SPELL_FROST_SECONDS,
                0,
                60
        );
        builder.pop();
        GLINTSTONE_COMET = HomingValues.create(builder, "glintstone_comet", new HomingSeed(
                GlintstoneCometSpell.SPELL_BASE_MANA_COST,
                GlintstoneCometSpell.SPELL_MANA_COST_PER_LEVEL,
                GlintstoneCometSpell.SPELL_BASE_SPELL_POWER,
                GlintstoneCometSpell.SPELL_SPELL_POWER_PER_LEVEL,
                GlintstoneCometSpell.SPELL_CAST_TIME_TICKS,
                GlintstoneCometSpell.PROJECTILE_FLIGHT_SPEED,
                GlintstoneCometSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                GlintstoneCometSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                GlintstoneCometSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                GlintstoneCometSpell.EXPLOSION_RADIUS_BLOCKS,
                GlintstoneCometSpell.PROJECTILE_MAX_RANGE_BLOCKS
        ));
        COMET = HomingValues.create(builder, "comet", new HomingSeed(
                CometSpell.SPELL_BASE_MANA_COST,
                CometSpell.SPELL_MANA_COST_PER_LEVEL,
                CometSpell.SPELL_BASE_SPELL_POWER,
                CometSpell.SPELL_SPELL_POWER_PER_LEVEL,
                CometSpell.SPELL_CAST_TIME_TICKS,
                CometSpell.PROJECTILE_FLIGHT_SPEED,
                CometSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                CometSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                CometSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                CometSpell.EXPLOSION_RADIUS_BLOCKS,
                CometSpell.PROJECTILE_MAX_RANGE_BLOCKS
        ));
        LORETTA_GREATBOW = HomingValues.create(builder, "loretta_greatbow", new HomingSeed(
                LorettaGreatbowSpell.SPELL_BASE_MANA_COST,
                LorettaGreatbowSpell.SPELL_MANA_COST_PER_LEVEL,
                LorettaGreatbowSpell.SPELL_BASE_SPELL_POWER,
                LorettaGreatbowSpell.SPELL_SPELL_POWER_PER_LEVEL,
                LorettaGreatbowSpell.SPELL_CAST_TIME_TICKS,
                LorettaGreatbowSpell.PROJECTILE_FLIGHT_SPEED,
                LorettaGreatbowSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                LorettaGreatbowSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                LorettaGreatbowSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                LorettaGreatbowSpell.EXPLOSION_RADIUS_BLOCKS,
                LorettaGreatbowSpell.PROJECTILE_MAX_RANGE_BLOCKS
        ));

        GLINTSTONE_STARS = VolleyValues.create(builder, "glintstone_stars", new VolleySeed(
                GlintstoneStarsSpell.SPELL_BASE_MANA_COST,
                GlintstoneStarsSpell.SPELL_MANA_COST_PER_LEVEL,
                GlintstoneStarsSpell.SPELL_BASE_SPELL_POWER,
                GlintstoneStarsSpell.SPELL_SPELL_POWER_PER_LEVEL,
                GlintstoneStarsSpell.SPELL_CAST_TIME_TICKS,
                GlintstoneStarsSpell.PROJECTILE_FLIGHT_SPEED,
                GlintstoneStarsSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                GlintstoneStarsSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                GlintstoneStarsSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                GlintstoneStarsSpell.PROJECTILE_COUNT,
                GlintstoneStarsSpell.PROJECTILE_SPAWN_STAGGER_TICKS,
                GlintstoneStarsSpell.PROJECTILE_MAX_RANGE_BLOCKS
        ));
        STAR_SHOWER = VolleyValues.create(builder, "star_shower", new VolleySeed(
                StarShowerSpell.SPELL_BASE_MANA_COST,
                StarShowerSpell.SPELL_MANA_COST_PER_LEVEL,
                StarShowerSpell.SPELL_BASE_SPELL_POWER,
                StarShowerSpell.SPELL_SPELL_POWER_PER_LEVEL,
                StarShowerSpell.SPELL_CAST_TIME_TICKS,
                StarShowerSpell.PROJECTILE_FLIGHT_SPEED,
                StarShowerSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                StarShowerSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                StarShowerSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                StarShowerSpell.PROJECTILE_COUNT,
                StarShowerSpell.PROJECTILE_SPAWN_STAGGER_TICKS,
                StarShowerSpell.PROJECTILE_MAX_RANGE_BLOCKS
        ));
        STARS_OF_RUIN = VolleyValues.create(builder, "stars_of_ruin", new VolleySeed(
                StarsOfRuinSpell.SPELL_BASE_MANA_COST,
                StarsOfRuinSpell.SPELL_MANA_COST_PER_LEVEL,
                StarsOfRuinSpell.SPELL_BASE_SPELL_POWER,
                StarsOfRuinSpell.SPELL_SPELL_POWER_PER_LEVEL,
                StarsOfRuinSpell.SPELL_CAST_TIME_TICKS,
                StarsOfRuinSpell.PROJECTILE_FLIGHT_SPEED,
                StarsOfRuinSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                StarsOfRuinSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                StarsOfRuinSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                StarsOfRuinSpell.PROJECTILE_COUNT,
                StarsOfRuinSpell.PROJECTILE_SPAWN_STAGGER_TICKS,
                StarsOfRuinSpell.PROJECTILE_MAX_RANGE_BLOCKS
        ));

        SPIRAL_SHARD = SpiralValues.create(builder);
        FOUNDING_RAIN_OF_STARS = FoundingRainValues.create(builder);
        STARLIGHT = StarlightValues.create(builder);
        TERRA_MAGICA = TerraMagicaValues.create(builder);
        COMET_AZUR = CometAzurValues.create(builder);
        GAVEL_OF_HAIMA = GavelValues.create(builder);
        CANNON_OF_HAIMA = CannonValues.create(builder);
        CARIAN_SLICER = CarianSlicerValues.create(
                builder,
                "carian_slicer",
                carianSlicerSlashSeed(),
                CarianSlicerValues::applySlicer
        );
        builder.push("carian_grandeur");
        grandeurMana = builder.defineInRange("manaCost", GRANDEUR_MANA, 0, 10000);
        grandeurStageTicks = builder.defineInRange("ticksPerStage", GRANDEUR_STAGE_TICKS, 12, 200);
        grandeurDamage = builder.defineInRange("baseDamage", GRANDEUR_DAMAGE, 1, 10000);
        grandeurReach = builder.defineInRange("baseReachBlocks", GRANDEUR_REACH, 2.0, 12.0);
        grandeurHalfWidth = builder.defineInRange("baseHalfWidthBlocks", GRANDEUR_HALF_WIDTH, 0.1, 4.0);
        grandeurGrowth = builder.comment("每段相对基础伤害、长度和半宽的增幅，0.5 表示每段增加 50%。")
                .defineInRange("growthPerStage", GRANDEUR_GROWTH, 0.05, 1.0);
        builder.pop();
        CARIAN_GREATSWORD = CarianSlicerValues.create(
                builder,
                "carian_greatsword",
                carianGreatswordSlashSeed(),
                CarianSlicerValues::applyGreatsword
        );
        CARIAN_PIERCER = CarianSlicerValues.create(
                builder,
                "carian_piercer",
                carianPiercerSlashSeed(),
                CarianSlicerValues::applyPiercer
        );
        ADULAS_MOONBLADE = AdulasMoonbladeValues.create(builder);
        MAGIC_GLINTBLADE = MagicGlintbladeValues.create(builder);
        GLINTBLADE_PHALANX = GlintbladePhalanxValues.create(
                builder,
                "glintblade_phalanx",
                "半圆上的辉剑数量。辉剑圆阵默认 5。",
                phalanxSeedFromGlintblade(),
                GlintbladePhalanxValues::applyGlintblade
        );
        CARIAN_PHALANX = GlintbladePhalanxValues.create(
                builder,
                "carian_phalanx",
                "半圆上的辉剑数量。卡利亚圆阵默认 9。",
                phalanxSeedFromCarian(),
                GlintbladePhalanxValues::applyCarian
        );
        GREATBLADE_PHALANX = GlintbladePhalanxValues.create(
                builder,
                "greatblade_phalanx",
                "半圆上的大剑数量。巨剑阵默认 3。",
                phalanxSeedFromGreatblade(),
                GlintbladePhalanxValues::applyGreatblade
        );
        CRYSTAL_BARRAGE = CrystalBarrageValues.create(builder);
        CRYSTAL_BURST = CrystalBurstValues.create(builder);
        GLINTSTONE_ARC = GlintstoneArcValues.create(builder);
        GRAVITY_BALL = GravityBallValues.create(builder);
        COLLAPSING_STARS = CollapsingStarsValues.create(builder);
        ROCK_SLING = RockSlingValues.create(builder);
        METEORITE = MeteoriteValues.create(builder);
        METEORITE_OF_ASTEL = AstelMeteoriteValues.create(builder);

        builder.push("equipment").push("azur_staff");
        AZUR_CAST_TIME_REDUCTION = builder
                .comment("Main-hand casting-speed bonus for all spell schools. Refreshed on config reload.")
                .defineInRange("castTimeReduction", AzurStaffBalance.DEFAULT_CAST_TIME_REDUCTION, 0.0D, 1.0D);
        AZUR_MANA_COST_MULTIPLIER = builder
                .comment("All-school mana multiplier while held in the main hand; retained for an active cast.")
                .defineInRange("manaCostMultiplier", AzurStaffBalance.DEFAULT_MANA_COST_MULTIPLIER, 1.0D, 10.0D);
        builder.pop(2);

        builder.push("equipment").push("lusat_staff");
        LUSAT_MANA_COST_MULTIPLIER = builder
                .comment("All-school mana multiplier while held in the main hand; retained for an active cast.")
                .defineInRange("manaCostMultiplier", LusatStaffBalance.DEFAULT_MANA_COST_MULTIPLIER, 1.0D, 10.0D);
        builder.pop(2);

        builder.push("equipment").push("primal_glintstone_blade");
        PRIMAL_GLINTSTONE_BLADE_MAX_HEALTH_REDUCTION = builder
                .comment("Maximum-health reduction while equipped. 0.15 means 15 percent.")
                .defineInRange("maxHealthReduction", 0.15D, 0.0D, 0.95D);
        PRIMAL_GLINTSTONE_BLADE_MANA_COST_REDUCTION = builder
                .comment("All-school mana-cost reduction while equipped. 0.25 means 25 percent.")
                .defineInRange("manaCostReduction", 0.25D, 0.0D, 0.95D);
        PRIMAL_GLINTSTONE_BLADE_SPELL_POWER_BONUS = builder
                .comment("All-school spell-power bonus while equipped. 0.07 means 7 percent.")
                .defineInRange("spellPowerBonus", 0.07D, 0.0D, 10.0D);
        builder.pop(2);

        builder.push("mobs").push("academy_scholar");
        ACADEMY_SCHOLAR_MAX_HEALTH = builder
                .comment("Max health of academy scholars. Applied when a scholar first spawns.")
                .defineInRange("maxHealth", AcademyScholarBalance.DEFAULT_MAX_HEALTH, 1.0D, 1024.0D);
        ACADEMY_SCHOLAR_MOVEMENT_SPEED = builder
                .comment("Base movement speed attribute (zombie is 0.23). Applied when a scholar first spawns.")
                .defineInRange("movementSpeed", AcademyScholarBalance.DEFAULT_MOVEMENT_SPEED, 0.0D, 1.0D);
        ACADEMY_SCHOLAR_FOLLOW_RANGE_BLOCKS = builder
                .comment("Target detection range in blocks. Applied when a scholar first spawns.")
                .defineInRange("followRangeBlocks", AcademyScholarBalance.DEFAULT_FOLLOW_RANGE_BLOCKS, 1.0D, 128.0D);
        ACADEMY_SCHOLAR_ATTACK_INTERVAL_MIN_TICKS = builder
                .comment("Ticks between casts when the target is close. Applied when a scholar is loaded or spawned.")
                .defineInRange("attackIntervalMinTicks", AcademyScholarBalance.DEFAULT_ATTACK_INTERVAL_MIN_TICKS, 1, 1200);
        ACADEMY_SCHOLAR_ATTACK_INTERVAL_MAX_TICKS = builder
                .comment("Ticks between casts at the edge of casting range. Values below the minimum use the minimum.")
                .defineInRange("attackIntervalMaxTicks", AcademyScholarBalance.DEFAULT_ATTACK_INTERVAL_MAX_TICKS, 1, 1200);
        builder.pop(2);

        SPEC = builder.build();
    }

    private EldenRingServerConfig() {
    }

    /**
     * 为 true 时 {@link #read} 返回 Spec 默认值而不是 toml 当前值。
     * 仅在 {@link #applySpellDefaults()} 执行期间置位；配置卸载后底层数据已清空，不能再调 {@code get()}。
     */
    private static boolean readSpecDefaults;

    /**
     * 读取一个配置项：平时是 toml 当前值，{@link #applySpellDefaults()} 期间是 Spec 默认值。
     */
    private static <T> T read(ModConfigSpec.ConfigValue<T> configValue) {
        return readSpecDefaults ? configValue.getDefault() : configValue.get();
    }

    /**
     * 把 toml 写回各 Spell 运行时字段。视觉 / 动画常量保持 Java 默认。
     */
    public static void apply() {
        AzurStaffBalance.configure(read(AZUR_CAST_TIME_REDUCTION), read(AZUR_MANA_COST_MULTIPLIER));
        LusatStaffBalance.configure(read(LUSAT_MANA_COST_MULTIPLIER));
        PrimalGlintstoneBladeEffect.configure(
                read(PRIMAL_GLINTSTONE_BLADE_MAX_HEALTH_REDUCTION),
                read(PRIMAL_GLINTSTONE_BLADE_MANA_COST_REDUCTION),
                read(PRIMAL_GLINTSTONE_BLADE_SPELL_POWER_BONUS)
        );
        AcademyScholarBalance.configure(
                read(ACADEMY_SCHOLAR_MAX_HEALTH),
                read(ACADEMY_SCHOLAR_MOVEMENT_SPEED),
                read(ACADEMY_SCHOLAR_FOLLOW_RANGE_BLOCKS),
                read(ACADEMY_SCHOLAR_ATTACK_INTERVAL_MIN_TICKS),
                read(ACADEMY_SCHOLAR_ATTACK_INTERVAL_MAX_TICKS)
        );
        applySpellFields();
    }

    /**
     * 配置卸载（退出世界 / 断开服务器）时把 Spell 运行时字段恢复为 Spec 默认值，
     * 避免上一个世界的 toml 数值残留到下一次加载之前。
     * 法杖与护符由各自的 reset 方法处理，这里不碰。
     */
    public static void applySpellDefaults() {
        readSpecDefaults = true;
        try {
            applySpellFields();
        } finally {
            readSpecDefaults = false;
        }
    }

    private static void applySpellFields() {
        for (int i = 0; i < 5; i++) {
            MagicShieldSpell.DURATION_TICKS[i] = read(MAGIC_SHIELD_DURATION[i]);
            MagicShieldSpell.CAPACITY[i] = read(MAGIC_SHIELD_CAPACITY[i]).floatValue();
            MagicShieldSpell.MANA_COST[i] = read(MAGIC_SHIELD_MANA[i]);
        }
        applyHoming(GLINTSTONE_PEBBLE, (mana, manaPer, power, powerPer, castTime, speed, range, turn, damage, explosion, maxRange) -> {
            GlintstonePebbleSpell.SPELL_BASE_MANA_COST = mana;
            GlintstonePebbleSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            GlintstonePebbleSpell.SPELL_BASE_SPELL_POWER = power;
            GlintstonePebbleSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            GlintstonePebbleSpell.SPELL_CAST_TIME_TICKS = castTime;
            GlintstonePebbleSpell.PROJECTILE_FLIGHT_SPEED = speed;
            GlintstonePebbleSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            GlintstonePebbleSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            GlintstonePebbleSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
            GlintstonePebbleSpell.SPELL_DAMAGE_PER_SPELL_POWER = damage;
        });
        applyHoming(SWIFT_GLINTSTONE_SHARD, (mana, manaPer, power, powerPer, castTime, speed, range, turn, damage, explosion, maxRange) -> {
            SwiftGlintstoneShardSpell.SPELL_BASE_MANA_COST = mana;
            SwiftGlintstoneShardSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            SwiftGlintstoneShardSpell.SPELL_BASE_SPELL_POWER = power;
            SwiftGlintstoneShardSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            SwiftGlintstoneShardSpell.SPELL_CAST_TIME_TICKS = castTime;
            SwiftGlintstoneShardSpell.PROJECTILE_FLIGHT_SPEED = speed;
            SwiftGlintstoneShardSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            SwiftGlintstoneShardSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            SwiftGlintstoneShardSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
            SwiftGlintstoneShardSpell.SPELL_DAMAGE_PER_SPELL_POWER = damage;
        });
        applyHoming(GREAT_GLINTSTONE_SHARD, (mana, manaPer, power, powerPer, castTime, speed, range, turn, damage, explosion, maxRange) -> {
            GreatGlintstoneShardSpell.SPELL_BASE_MANA_COST = mana;
            GreatGlintstoneShardSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            GreatGlintstoneShardSpell.SPELL_BASE_SPELL_POWER = power;
            GreatGlintstoneShardSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            GreatGlintstoneShardSpell.SPELL_CAST_TIME_TICKS = castTime;
            GreatGlintstoneShardSpell.PROJECTILE_FLIGHT_SPEED = speed;
            GreatGlintstoneShardSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            GreatGlintstoneShardSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            GreatGlintstoneShardSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
            GreatGlintstoneShardSpell.SPELL_DAMAGE_PER_SPELL_POWER = damage;
            if (explosion != null) {
                GreatGlintstoneShardSpell.EXPLOSION_RADIUS_BLOCKS = explosion;
            }
        });
        applyHoming(GLINTSTONE_ICECRAG, (mana, manaPer, power, powerPer, castTime, speed, range, turn, damage, explosion, maxRange) -> {
            GlintstoneIcecragSpell.SPELL_BASE_MANA_COST = mana;
            GlintstoneIcecragSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            GlintstoneIcecragSpell.SPELL_BASE_SPELL_POWER = power;
            GlintstoneIcecragSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            GlintstoneIcecragSpell.SPELL_CAST_TIME_TICKS = castTime;
            GlintstoneIcecragSpell.PROJECTILE_FLIGHT_SPEED = speed;
            GlintstoneIcecragSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            GlintstoneIcecragSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            GlintstoneIcecragSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
            GlintstoneIcecragSpell.SPELL_DAMAGE_PER_SPELL_POWER = damage;
            if (explosion != null) {
                GlintstoneIcecragSpell.EXPLOSION_RADIUS_BLOCKS = explosion;
            }
        });
        GlintstoneIcecragSpell.SPELL_FROST_SECONDS = read(GLINTSTONE_ICECRAG_FROST_SECONDS);
        applyHoming(GLINTSTONE_COMET, (mana, manaPer, power, powerPer, castTime, speed, range, turn, damage, explosion, maxRange) -> {
            GlintstoneCometSpell.SPELL_BASE_MANA_COST = mana;
            GlintstoneCometSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            GlintstoneCometSpell.SPELL_BASE_SPELL_POWER = power;
            GlintstoneCometSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            GlintstoneCometSpell.SPELL_CAST_TIME_TICKS = castTime;
            GlintstoneCometSpell.PROJECTILE_FLIGHT_SPEED = speed;
            GlintstoneCometSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            GlintstoneCometSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            GlintstoneCometSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
            GlintstoneCometSpell.SPELL_DAMAGE_PER_SPELL_POWER = damage;
            if (explosion != null) {
                GlintstoneCometSpell.EXPLOSION_RADIUS_BLOCKS = explosion;
            }
        });
        applyHoming(COMET, (mana, manaPer, power, powerPer, castTime, speed, range, turn, damage, explosion, maxRange) -> {
            CometSpell.SPELL_BASE_MANA_COST = mana;
            CometSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            CometSpell.SPELL_BASE_SPELL_POWER = power;
            CometSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            CometSpell.SPELL_CAST_TIME_TICKS = castTime;
            CometSpell.PROJECTILE_FLIGHT_SPEED = speed;
            CometSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            CometSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            CometSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
            CometSpell.SPELL_DAMAGE_PER_SPELL_POWER = damage;
            if (explosion != null) {
                CometSpell.EXPLOSION_RADIUS_BLOCKS = explosion;
            }
        });
        applyHoming(LORETTA_GREATBOW, (mana, manaPer, power, powerPer, castTime, speed, range, turn, damage, explosion, maxRange) -> {
            LorettaGreatbowSpell.SPELL_BASE_MANA_COST = mana;
            LorettaGreatbowSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            LorettaGreatbowSpell.SPELL_BASE_SPELL_POWER = power;
            LorettaGreatbowSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            LorettaGreatbowSpell.SPELL_CAST_TIME_TICKS = castTime;
            LorettaGreatbowSpell.PROJECTILE_FLIGHT_SPEED = speed;
            LorettaGreatbowSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            LorettaGreatbowSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            LorettaGreatbowSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
            LorettaGreatbowSpell.SPELL_DAMAGE_PER_SPELL_POWER = damage;
            if (explosion != null) {
                LorettaGreatbowSpell.EXPLOSION_RADIUS_BLOCKS = explosion;
            }
        });

        applyVolley(GLINTSTONE_STARS, (mana, manaPer, power, powerPer, castTime, speed, range, turn, damage, count, stagger, maxRange) -> {
            GlintstoneStarsSpell.SPELL_BASE_MANA_COST = mana;
            GlintstoneStarsSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            GlintstoneStarsSpell.SPELL_BASE_SPELL_POWER = power;
            GlintstoneStarsSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            GlintstoneStarsSpell.SPELL_CAST_TIME_TICKS = castTime;
            GlintstoneStarsSpell.PROJECTILE_FLIGHT_SPEED = speed;
            GlintstoneStarsSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            GlintstoneStarsSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            GlintstoneStarsSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
            GlintstoneStarsSpell.SPELL_DAMAGE_PER_SPELL_POWER = damage;
            GlintstoneStarsSpell.PROJECTILE_COUNT = count;
            GlintstoneStarsSpell.PROJECTILE_SPAWN_STAGGER_TICKS = stagger;
        });
        applyVolley(STAR_SHOWER, (mana, manaPer, power, powerPer, castTime, speed, range, turn, damage, count, stagger, maxRange) -> {
            StarShowerSpell.SPELL_BASE_MANA_COST = mana;
            StarShowerSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            StarShowerSpell.SPELL_BASE_SPELL_POWER = power;
            StarShowerSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            StarShowerSpell.SPELL_CAST_TIME_TICKS = castTime;
            StarShowerSpell.PROJECTILE_FLIGHT_SPEED = speed;
            StarShowerSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            StarShowerSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            StarShowerSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
            StarShowerSpell.SPELL_DAMAGE_PER_SPELL_POWER = damage;
            StarShowerSpell.PROJECTILE_COUNT = count;
            StarShowerSpell.PROJECTILE_SPAWN_STAGGER_TICKS = stagger;
        });
        applyVolley(STARS_OF_RUIN, (mana, manaPer, power, powerPer, castTime, speed, range, turn, damage, count, stagger, maxRange) -> {
            StarsOfRuinSpell.SPELL_BASE_MANA_COST = mana;
            StarsOfRuinSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            StarsOfRuinSpell.SPELL_BASE_SPELL_POWER = power;
            StarsOfRuinSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            StarsOfRuinSpell.SPELL_CAST_TIME_TICKS = castTime;
            StarsOfRuinSpell.PROJECTILE_FLIGHT_SPEED = speed;
            StarsOfRuinSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            StarsOfRuinSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            StarsOfRuinSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
            StarsOfRuinSpell.SPELL_DAMAGE_PER_SPELL_POWER = damage;
            StarsOfRuinSpell.PROJECTILE_COUNT = count;
            StarsOfRuinSpell.PROJECTILE_SPAWN_STAGGER_TICKS = stagger;
        });

        SPIRAL_SHARD.apply();
        FOUNDING_RAIN_OF_STARS.apply();
        STARLIGHT.apply();
        TERRA_MAGICA.apply();
        COMET_AZUR.apply();
        GAVEL_OF_HAIMA.apply();
        CANNON_OF_HAIMA.apply();
        CARIAN_SLICER.apply();
        CARIAN_GREATSWORD.apply();
        CarianGrandeurSpell.stats = new CarianGrandeurSpell.Stats(
                read(grandeurMana), read(grandeurStageTicks), read(grandeurDamage),
                read(grandeurReach), read(grandeurHalfWidth), read(grandeurGrowth));
        CARIAN_PIERCER.apply();
        ADULAS_MOONBLADE.apply();
        MAGIC_GLINTBLADE.apply();
        GLINTBLADE_PHALANX.apply();
        CARIAN_PHALANX.apply();
        GREATBLADE_PHALANX.apply();
        CRYSTAL_BARRAGE.apply();
        CRYSTAL_BURST.apply();
        GLINTSTONE_ARC.apply();
        GRAVITY_BALL.apply();
        COLLAPSING_STARS.apply();
        ROCK_SLING.apply();
        METEORITE.apply();
        METEORITE_OF_ASTEL.apply();
    }

    private static void applyHoming(HomingValues values, HomingTarget target) {
        target.accept(
                read(values.baseManaCost),
                read(values.manaCostPerLevel),
                read(values.baseSpellPower).floatValue(),
                read(values.spellPowerPerLevel).floatValue(),
                read(values.castTimeTicks),
                read(values.projectileFlightSpeed).floatValue(),
                read(values.projectileTrackingRangeBlocks),
                read(values.projectileMaxTurnAngleDegreesPerTick).floatValue(),
                read(values.spellDamagePerSpellPower).floatValue(),
                values.explosionRadiusBlocks == null ? null : read(values.explosionRadiusBlocks).floatValue(),
                read(values.projectileMaxRangeBlocks)
        );
    }

    private static void applyVolley(VolleyValues values, VolleyTarget target) {
        target.accept(
                read(values.baseManaCost),
                read(values.manaCostPerLevel),
                read(values.baseSpellPower).floatValue(),
                read(values.spellPowerPerLevel).floatValue(),
                read(values.castTimeTicks),
                read(values.projectileFlightSpeed).floatValue(),
                read(values.projectileTrackingRangeBlocks),
                read(values.projectileMaxTurnAngleDegreesPerTick).floatValue(),
                read(values.spellDamagePerSpellPower).floatValue(),
                read(values.projectileCount),
                read(values.projectileSpawnStaggerTicks),
                read(values.projectileMaxRangeBlocks)
        );
    }

    private record HomingSeed(
            int baseMana,
            int manaPerLevel,
            float basePower,
            float powerPerLevel,
            int castTime,
            float flightSpeed,
            double trackingRange,
            float turnAngle,
            float damage,
            Float explosionRadius,
            double maxRangeBlocks
    ) {
    }

    private record VolleySeed(
            int baseMana,
            int manaPerLevel,
            float basePower,
            float powerPerLevel,
            int castTime,
            float flightSpeed,
            double trackingRange,
            float turnAngle,
            float damage,
            int projectileCount,
            int staggerTicks,
            double maxRangeBlocks
    ) {
    }

    @FunctionalInterface
    private interface HomingTarget {
        void accept(
                int mana,
                int manaPer,
                float power,
                float powerPer,
                int castTime,
                float speed,
                double range,
                float turn,
                float damage,
                Float explosion,
                double maxRange
        );
    }

    @FunctionalInterface
    private interface VolleyTarget {
        void accept(
                int mana,
                int manaPer,
                float power,
                float powerPer,
                int castTime,
                float speed,
                double range,
                float turn,
                float damage,
                int count,
                int stagger,
                double maxRange
        );
    }

    /**
     * 单发限角追踪弹（魔砾族 / 彗星族）共用键。
     */
    public static final class HomingValues {
        public final ModConfigSpec.IntValue baseManaCost;
        public final ModConfigSpec.IntValue manaCostPerLevel;
        public final ModConfigSpec.DoubleValue baseSpellPower;
        public final ModConfigSpec.DoubleValue spellPowerPerLevel;
        public final ModConfigSpec.IntValue castTimeTicks;
        public final ModConfigSpec.DoubleValue projectileFlightSpeed;
        public final ModConfigSpec.DoubleValue projectileTrackingRangeBlocks;
        public final ModConfigSpec.DoubleValue projectileMaxTurnAngleDegreesPerTick;
        public final ModConfigSpec.DoubleValue spellDamagePerSpellPower;
        public final ModConfigSpec.DoubleValue explosionRadiusBlocks;
        public final ModConfigSpec.DoubleValue projectileMaxRangeBlocks;

        private HomingValues(
                SpellBookKeys book,
                HomingFlightKeys flight,
                ModConfigSpec.DoubleValue explosionRadiusBlocks
        ) {
            this.baseManaCost = book.baseManaCost;
            this.manaCostPerLevel = book.manaCostPerLevel;
            this.baseSpellPower = book.baseSpellPower;
            this.spellPowerPerLevel = book.spellPowerPerLevel;
            this.castTimeTicks = book.castTimeTicks;
            this.projectileFlightSpeed = flight.speed;
            this.projectileTrackingRangeBlocks = flight.range;
            this.projectileMaxTurnAngleDegreesPerTick = flight.turn;
            this.spellDamagePerSpellPower = flight.damage;
            this.explosionRadiusBlocks = explosionRadiusBlocks;
            this.projectileMaxRangeBlocks = flight.maxRange;
        }

        static HomingValues create(ModConfigSpec.Builder builder, String section, HomingSeed seed) {
            builder.push(section);
            SpellBookKeys book = SpellBookKeys.define(
                    builder, seed.baseMana, seed.manaPerLevel, seed.basePower, seed.powerPerLevel, seed.castTime
            );
            HomingFlightKeys flight = HomingFlightKeys.define(builder, seed, true);
            ModConfigSpec.DoubleValue explosion = null;
            if (seed.explosionRadius != null) {
                explosion = ConfigSpecHelper.floating(
                        builder,
                        "explosion_radius_blocks",
                        "命中爆炸半径（方块）。调大 → 清群更强。",
                        seed.explosionRadius,
                        0.0,
                        16.0
                );
            }
            builder.pop();
            return new HomingValues(book, flight, explosion);
        }
    }

    public static final class VolleyValues {
        public final ModConfigSpec.IntValue baseManaCost;
        public final ModConfigSpec.IntValue manaCostPerLevel;
        public final ModConfigSpec.DoubleValue baseSpellPower;
        public final ModConfigSpec.DoubleValue spellPowerPerLevel;
        public final ModConfigSpec.IntValue castTimeTicks;
        public final ModConfigSpec.DoubleValue projectileFlightSpeed;
        public final ModConfigSpec.DoubleValue projectileTrackingRangeBlocks;
        public final ModConfigSpec.DoubleValue projectileMaxTurnAngleDegreesPerTick;
        public final ModConfigSpec.DoubleValue spellDamagePerSpellPower;
        public final ModConfigSpec.IntValue projectileCount;
        public final ModConfigSpec.IntValue projectileSpawnStaggerTicks;
        public final ModConfigSpec.DoubleValue projectileMaxRangeBlocks;

        private VolleyValues(
                SpellBookKeys book,
                HomingFlightKeys flight,
                ModConfigSpec.IntValue projectileCount,
                ModConfigSpec.IntValue projectileSpawnStaggerTicks
        ) {
            this.baseManaCost = book.baseManaCost;
            this.manaCostPerLevel = book.manaCostPerLevel;
            this.baseSpellPower = book.baseSpellPower;
            this.spellPowerPerLevel = book.spellPowerPerLevel;
            this.castTimeTicks = book.castTimeTicks;
            this.projectileFlightSpeed = flight.speed;
            this.projectileTrackingRangeBlocks = flight.range;
            this.projectileMaxTurnAngleDegreesPerTick = flight.turn;
            this.spellDamagePerSpellPower = flight.damage;
            this.projectileCount = projectileCount;
            this.projectileSpawnStaggerTicks = projectileSpawnStaggerTicks;
            this.projectileMaxRangeBlocks = flight.maxRange;
        }

        static VolleyValues create(ModConfigSpec.Builder builder, String section, VolleySeed seed) {
            builder.push(section);
            SpellBookKeys book = SpellBookKeys.define(
                    builder, seed.baseMana, seed.manaPerLevel, seed.basePower, seed.powerPerLevel, seed.castTime
            );
            HomingFlightKeys flight = HomingFlightKeys.define(builder, new HomingSeed(
                    seed.baseMana, seed.manaPerLevel, seed.basePower, seed.powerPerLevel, seed.castTime,
                    seed.flightSpeed, seed.trackingRange, seed.turnAngle, seed.damage, null, seed.maxRangeBlocks
            ), true);
            ModConfigSpec.IntValue count = ConfigSpecHelper.integer(
                    builder, "projectile_count", "单次施法弹数。", seed.projectileCount, 1, 32
            );
            ModConfigSpec.IntValue stagger = ConfigSpecHelper.integer(
                    builder, "projectile_spawn_stagger_ticks", "相邻两发间隔（tick）。调大更疏。", seed.staggerTicks, 0, 40
            );
            builder.pop();
            return new VolleyValues(book, flight, count, stagger);
        }
    }

    private record SpellBookKeys(
            ModConfigSpec.IntValue baseManaCost,
            ModConfigSpec.IntValue manaCostPerLevel,
            ModConfigSpec.DoubleValue baseSpellPower,
            ModConfigSpec.DoubleValue spellPowerPerLevel,
            ModConfigSpec.IntValue castTimeTicks
    ) {
        static SpellBookKeys define(
                ModConfigSpec.Builder builder,
                int baseMana,
                int manaPer,
                float basePower,
                float powerPer,
                int castTime
        ) {
            return new SpellBookKeys(
                    ConfigSpecHelper.integer(builder, "base_mana_cost", "1 级基础蓝耗。铁魔法还会再乘 JSON 里的 manaMultiplier。", baseMana, 0, 10_000),
                    ConfigSpecHelper.integer(builder, "mana_cost_per_level", "每升 1 级额外蓝耗。", manaPer, 0, 10_000),
                    ConfigSpecHelper.floating(builder, "base_spell_power", "1 级攻击力/法强（表值，可小数）；伤害系数 1.0 时即最终伤害。", basePower, 0.0, 10_000.0),
                    ConfigSpecHelper.floating(builder, "spell_power_per_level", "每级额外攻击力（可 0.5 / 1.5）。", powerPer, 0.0, 10_000.0),
                    ConfigSpecHelper.integer(builder, "cast_time_ticks", "吟唱时长（tick）。0=瞬时；CONTINUOUS 则是最长按住时间。", castTime, 0, 20_000)
            );
        }
    }

    /**
     * 追踪弹道共用飞行键。{@code maxRange} 按实际飞行路径长度计，悬停 / 凝结阶段不计。
     */
    private record HomingFlightKeys(
            ModConfigSpec.DoubleValue speed,
            ModConfigSpec.DoubleValue range,
            ModConfigSpec.DoubleValue turn,
            ModConfigSpec.DoubleValue damage,
            ModConfigSpec.DoubleValue maxRange
    ) {
        static HomingFlightKeys define(ModConfigSpec.Builder builder, HomingSeed seed, boolean includeDamage) {
            return new HomingFlightKeys(
                    ConfigSpecHelper.floating(builder, "projectile_flight_speed", "弹道速度（方块/tick）。越大越难躲。", seed.flightSpeed, 0.05, 8.0),
                    ConfigSpecHelper.floating(builder, "projectile_tracking_range_blocks", "追踪索敌半径（方块）。", seed.trackingRange, 1.0, 128.0),
                    ConfigSpecHelper.floating(builder, "projectile_max_turn_angle_degrees_per_tick", "每 tick 最大转向（度）。越小越像法环轻追踪。", seed.turnAngle, 0.0, 180.0),
                    includeDamage
                            ? ConfigSpecHelper.floating(builder, "spell_damage_per_spell_power", "最终伤害 = 法术强度 × 本系数。", seed.damage, 0.0, 20.0)
                            : null,
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_max_range_blocks",
                            "最大射程（方块，按飞行路径长度，悬停阶段不计）。飞满后直接消失（无伤害、无爆炸）。"
                                    + "铁魔法弹道从生成起最多活 300 tick，须满足：射程 ≤ (300 − 发射前 tick) × 弹速，否则会被提前删除。",
                            seed.maxRangeBlocks,
                            1.0,
                            512.0
                    )
            );
        }
    }

    public static final class SpiralValues {
        private final SpellBookKeys book;
        private final HomingFlightKeys flight;
        private final ModConfigSpec.IntValue maxEntityHits;

        private SpiralValues(SpellBookKeys book, HomingFlightKeys flight, ModConfigSpec.IntValue maxEntityHits) {
            this.book = book;
            this.flight = flight;
            this.maxEntityHits = maxEntityHits;
        }

        static SpiralValues create(ModConfigSpec.Builder builder) {
            builder.push("spiral_shard");
            SpellBookKeys book = SpellBookKeys.define(
                    builder,
                    SpiralShardSpell.SPELL_BASE_MANA_COST,
                    SpiralShardSpell.SPELL_MANA_COST_PER_LEVEL,
                    SpiralShardSpell.SPELL_BASE_SPELL_POWER,
                    SpiralShardSpell.SPELL_SPELL_POWER_PER_LEVEL,
                    SpiralShardSpell.SPELL_CAST_TIME_TICKS
            );
            HomingFlightKeys flight = HomingFlightKeys.define(builder, new HomingSeed(
                    SpiralShardSpell.SPELL_BASE_MANA_COST,
                    SpiralShardSpell.SPELL_MANA_COST_PER_LEVEL,
                    SpiralShardSpell.SPELL_BASE_SPELL_POWER,
                    SpiralShardSpell.SPELL_SPELL_POWER_PER_LEVEL,
                    SpiralShardSpell.SPELL_CAST_TIME_TICKS,
                    SpiralShardSpell.PROJECTILE_FLIGHT_SPEED,
                    SpiralShardSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                    SpiralShardSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                    SpiralShardSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                    null,
                    SpiralShardSpell.PROJECTILE_MAX_RANGE_BLOCKS
            ), true);
            SpiralValues values = new SpiralValues(
                    book,
                    flight,
                    ConfigSpecHelper.integer(builder, "max_entity_hits", "最多穿透命中次数。", SpiralShardSpell.PROJECTILE_MAX_ENTITY_HITS, 1, 64)
            );
            builder.pop();
            return values;
        }

        void apply() {
            SpiralShardSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            SpiralShardSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            SpiralShardSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            SpiralShardSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            SpiralShardSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            SpiralShardSpell.PROJECTILE_FLIGHT_SPEED = read(flight.speed).floatValue();
            SpiralShardSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = read(flight.range);
            SpiralShardSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = read(flight.turn).floatValue();
            SpiralShardSpell.PROJECTILE_MAX_RANGE_BLOCKS = read(flight.maxRange);
            SpiralShardSpell.SPELL_DAMAGE_PER_SPELL_POWER = read(flight.damage).floatValue();
            SpiralShardSpell.PROJECTILE_MAX_ENTITY_HITS = read(maxEntityHits);
        }
    }

    public static final class FoundingRainValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.IntValue rainParticlesPerTick;
        private final ModConfigSpec.IntValue rainZoneDamageIntervalTicks;
        private final ModConfigSpec.IntValue rainDurationTicks;
        private final ModConfigSpec.DoubleValue zoneRadiusBlocks;

        private FoundingRainValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.IntValue rainParticlesPerTick,
                ModConfigSpec.IntValue rainZoneDamageIntervalTicks,
                ModConfigSpec.IntValue rainDurationTicks,
                ModConfigSpec.DoubleValue zoneRadiusBlocks
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.rainParticlesPerTick = rainParticlesPerTick;
            this.rainZoneDamageIntervalTicks = rainZoneDamageIntervalTicks;
            this.rainDurationTicks = rainDurationTicks;
            this.zoneRadiusBlocks = zoneRadiusBlocks;
        }

        static FoundingRainValues create(ModConfigSpec.Builder builder) {
            builder.push("founding_rain_of_stars");
            FoundingRainValues values = new FoundingRainValues(
                    SpellBookKeys.define(
                            builder,
                            FoundingRainOfStarsSpell.SPELL_BASE_MANA_COST,
                            FoundingRainOfStarsSpell.SPELL_MANA_COST_PER_LEVEL,
                            FoundingRainOfStarsSpell.SPELL_BASE_SPELL_POWER,
                            FoundingRainOfStarsSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            FoundingRainOfStarsSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(builder, "spell_damage_per_spell_power", "每次落区脉冲伤害 = 法强 × 本系数。", FoundingRainOfStarsSpell.SPELL_DAMAGE_PER_SPELL_POWER, 0.0, 20.0),
                    ConfigSpecHelper.integer(builder, "rain_particles_per_tick", "每个服务端 tick 刷出的下落粒子针数（不用实体）。", FoundingRainOfStarsSpell.RAIN_PARTICLES_PER_TICK, 0, 64),
                    ConfigSpecHelper.integer(builder, "rain_zone_damage_interval_ticks", "落区伤害结算间隔（tick）。", FoundingRainOfStarsSpell.RAIN_ZONE_DAMAGE_INTERVAL_TICKS, 1, 200),
                    ConfigSpecHelper.integer(builder, "rain_duration_ticks", "落雨阶段时长（tick），不含约 1 秒的聚云预警。", FoundingRainOfStarsSpell.RAIN_DURATION_TICKS, 1, 1200),
                    ConfigSpecHelper.floating(builder, "zone_radius_blocks", "落区半径（方块）。", FoundingRainOfStarsSpell.ZONE_RADIUS_BLOCKS, 0.5, 32.0)
            );
            builder.pop();
            return values;
        }

        void apply() {
            FoundingRainOfStarsSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            FoundingRainOfStarsSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            FoundingRainOfStarsSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            FoundingRainOfStarsSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            FoundingRainOfStarsSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            FoundingRainOfStarsSpell.SPELL_DAMAGE_PER_SPELL_POWER = read(damagePerSpellPower).floatValue();
            FoundingRainOfStarsSpell.RAIN_PARTICLES_PER_TICK = read(rainParticlesPerTick);
            FoundingRainOfStarsSpell.RAIN_ZONE_DAMAGE_INTERVAL_TICKS = read(rainZoneDamageIntervalTicks);
            FoundingRainOfStarsSpell.RAIN_DURATION_TICKS = read(rainDurationTicks);
            FoundingRainOfStarsSpell.ZONE_RADIUS_BLOCKS = read(zoneRadiusBlocks);
        }
    }

    /**
     * 星光玩法键：蓝耗 / 法强 / 持续 / 光源亮度。
     */
    public static final class StarlightValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.IntValue starDurationTicks;
        private final ModConfigSpec.IntValue lightLevel;

        private StarlightValues(
                SpellBookKeys book,
                ModConfigSpec.IntValue starDurationTicks,
                ModConfigSpec.IntValue lightLevel
        ) {
            this.book = book;
            this.starDurationTicks = starDurationTicks;
            this.lightLevel = lightLevel;
        }

        static StarlightValues create(ModConfigSpec.Builder builder) {
            builder.push("starlight");
            StarlightValues values = new StarlightValues(
                    SpellBookKeys.define(
                            builder,
                            StarlightSpell.SPELL_BASE_MANA_COST,
                            StarlightSpell.SPELL_MANA_COST_PER_LEVEL,
                            StarlightSpell.SPELL_BASE_SPELL_POWER,
                            StarlightSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            StarlightSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.integer(
                            builder,
                            "star_duration_ticks",
                            "星星持续（tick）。2400=120 秒。",
                            StarlightSpell.STAR_DURATION_TICKS,
                            20,
                            72_000
                    ),
                    ConfigSpecHelper.integer(
                            builder,
                            "light_level",
                            "中心光源亮度（0–15）。14=原版火把。",
                            StarlightSpell.LIGHT_LEVEL,
                            0,
                            15
                    )
            );
            builder.pop();
            return values;
        }

        void apply() {
            StarlightSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            StarlightSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            StarlightSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            StarlightSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            StarlightSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            StarlightSpell.STAR_DURATION_TICKS = read(starDurationTicks);
            StarlightSpell.LIGHT_LEVEL = read(lightLevel);
        }
    }

    public static final class TerraMagicaValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue zoneRadiusBlocks;
        private final ModConfigSpec.IntValue zoneBaseDurationTicks;
        private final ModConfigSpec.IntValue zoneDurationTicksPerLevel;
        private final ModConfigSpec.DoubleValue spellPowerBonusMultipliedTotal;

        private TerraMagicaValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue zoneRadiusBlocks,
                ModConfigSpec.IntValue zoneBaseDurationTicks,
                ModConfigSpec.IntValue zoneDurationTicksPerLevel,
                ModConfigSpec.DoubleValue spellPowerBonusMultipliedTotal
        ) {
            this.book = book;
            this.zoneRadiusBlocks = zoneRadiusBlocks;
            this.zoneBaseDurationTicks = zoneBaseDurationTicks;
            this.zoneDurationTicksPerLevel = zoneDurationTicksPerLevel;
            this.spellPowerBonusMultipliedTotal = spellPowerBonusMultipliedTotal;
        }

        static TerraMagicaValues create(ModConfigSpec.Builder builder) {
            builder.push("terra_magica");
            TerraMagicaValues values = new TerraMagicaValues(
                    SpellBookKeys.define(
                            builder,
                            TerraMagicaSpell.SPELL_BASE_MANA_COST,
                            TerraMagicaSpell.SPELL_MANA_COST_PER_LEVEL,
                            TerraMagicaSpell.SPELL_BASE_SPELL_POWER,
                            TerraMagicaSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            TerraMagicaSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(builder, "zone_radius_blocks", "法阵半径（方块）。", TerraMagicaSpell.ZONE_RADIUS_BLOCKS, 0.5, 32.0),
                    ConfigSpecHelper.integer(builder, "zone_base_duration_ticks", "1 级法阵持续（tick）。600=30 秒。", TerraMagicaSpell.ZONE_BASE_DURATION_TICKS, 20, 20_000),
                    ConfigSpecHelper.integer(builder, "zone_duration_ticks_per_level", "每级额外持续（tick）。", TerraMagicaSpell.ZONE_DURATION_TICKS_PER_LEVEL, 0, 2000),
                    ConfigSpecHelper.floating(builder, "spell_power_bonus_multiplied_total", "站内全局法术强度乘数加成（0.30= +30%）。", TerraMagicaSpell.SPELL_POWER_BONUS_MULTIPLIED_TOTAL, 0.0, 5.0)
            );
            builder.pop();
            return values;
        }

        void apply() {
            TerraMagicaSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            TerraMagicaSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            TerraMagicaSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            TerraMagicaSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            TerraMagicaSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            TerraMagicaSpell.ZONE_RADIUS_BLOCKS = read(zoneRadiusBlocks).floatValue();
            TerraMagicaSpell.ZONE_BASE_DURATION_TICKS = read(zoneBaseDurationTicks);
            TerraMagicaSpell.ZONE_DURATION_TICKS_PER_LEVEL = read(zoneDurationTicksPerLevel);
            TerraMagicaSpell.SPELL_POWER_BONUS_MULTIPLIED_TOTAL = read(spellPowerBonusMultipliedTotal);
        }
    }

    public static final class CometAzurValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.IntValue startupDurationTicks;
        private final ModConfigSpec.DoubleValue jetSpeedBlocksPerTick;
        private final ModConfigSpec.DoubleValue jetBeamMaxRangeBlocks;
        private final ModConfigSpec.DoubleValue jetBeamDamageRadiusBlocks;
        private final ModConfigSpec.IntValue jetBeamDamageIntervalTicks;
        private final ModConfigSpec.DoubleValue jetBeamDamagePerSpellPower;

        private CometAzurValues(
                SpellBookKeys book,
                ModConfigSpec.IntValue startupDurationTicks,
                ModConfigSpec.DoubleValue jetSpeedBlocksPerTick,
                ModConfigSpec.DoubleValue jetBeamMaxRangeBlocks,
                ModConfigSpec.DoubleValue jetBeamDamageRadiusBlocks,
                ModConfigSpec.IntValue jetBeamDamageIntervalTicks,
                ModConfigSpec.DoubleValue jetBeamDamagePerSpellPower
        ) {
            this.book = book;
            this.startupDurationTicks = startupDurationTicks;
            this.jetSpeedBlocksPerTick = jetSpeedBlocksPerTick;
            this.jetBeamMaxRangeBlocks = jetBeamMaxRangeBlocks;
            this.jetBeamDamageRadiusBlocks = jetBeamDamageRadiusBlocks;
            this.jetBeamDamageIntervalTicks = jetBeamDamageIntervalTicks;
            this.jetBeamDamagePerSpellPower = jetBeamDamagePerSpellPower;
        }

        static CometAzurValues create(ModConfigSpec.Builder builder) {
            builder.push("comet_azur");
            CometAzurValues values = new CometAzurValues(
                    SpellBookKeys.define(
                            builder,
                            CometAzurSpell.SPELL_BASE_MANA_COST,
                            CometAzurSpell.SPELL_MANA_COST_PER_LEVEL,
                            CometAzurSpell.SPELL_BASE_SPELL_POWER,
                            CometAzurSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            CometAzurSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.integer(builder, "startup_duration_ticks", "蓄力漩涡时长（tick）。40=2 秒。", CometAzurSpell.STARTUP_DURATION_TICKS, 0, 200),
                    ConfigSpecHelper.floating(builder, "jet_speed_blocks_per_tick", "每股前锋速度（方块/tick），越大越快抵达。", 3.0, 1.0, 12.0),
                    ConfigSpecHelper.floating(builder, "jet_beam_max_range_blocks", "喷流最大射程（方块）。", CometAzurSpell.JET_BEAM_MAX_RANGE_BLOCKS, 4.0, 128.0),
                    ConfigSpecHelper.floating(builder, "jet_beam_damage_radius_blocks", "喷流伤害圆柱半径（方块）。", CometAzurSpell.JET_BEAM_DAMAGE_RADIUS_BLOCKS, 0.1, 8.0),
                    ConfigSpecHelper.integer(builder, "jet_beam_damage_interval_ticks", "相邻两股喷流的发射间隔（tick），越小越密集。", CometAzurSpell.JET_BEAM_DAMAGE_INTERVAL_TICKS, 1, 40),
                    ConfigSpecHelper.floating(builder, "jet_beam_damage_per_spell_power", "每次喷流结算伤害 = 法强 × 本系数。", CometAzurSpell.JET_BEAM_DAMAGE_PER_SPELL_POWER, 0.0, 20.0)
            );
            builder.pop();
            return values;
        }

        void apply() {
            CometAzurSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            CometAzurSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            CometAzurSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            CometAzurSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            CometAzurSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            CometAzurSpell.STARTUP_DURATION_TICKS = read(startupDurationTicks);
            CometAzurSpell.JET_SPEED_BLOCKS_PER_TICK = read(jetSpeedBlocksPerTick).floatValue();
            CometAzurSpell.JET_BEAM_MAX_RANGE_BLOCKS = read(jetBeamMaxRangeBlocks);
            CometAzurSpell.JET_BEAM_DAMAGE_RADIUS_BLOCKS = read(jetBeamDamageRadiusBlocks).floatValue();
            CometAzurSpell.JET_BEAM_DAMAGE_INTERVAL_TICKS = read(jetBeamDamageIntervalTicks);
            CometAzurSpell.JET_BEAM_DAMAGE_PER_SPELL_POWER = read(jetBeamDamagePerSpellPower).floatValue();
            CometAzurFx.JET_PARTICLE_MAX_ALONG_BLOCKS = (float) CometAzurSpell.JET_BEAM_MAX_RANGE_BLOCKS;
        }
    }

    public static final class GavelValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue directHitDamage;
        private final ModConfigSpec.DoubleValue shockwaveDamage;
        private final ModConfigSpec.DoubleValue directHitRadius;
        private final ModConfigSpec.DoubleValue shockwaveRadius;
        private final ModConfigSpec.DoubleValue directHitKnockback;
        private final ModConfigSpec.DoubleValue shockwaveKnockback;

        private GavelValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue directHitDamage,
                ModConfigSpec.DoubleValue shockwaveDamage,
                ModConfigSpec.DoubleValue directHitRadius,
                ModConfigSpec.DoubleValue shockwaveRadius,
                ModConfigSpec.DoubleValue directHitKnockback,
                ModConfigSpec.DoubleValue shockwaveKnockback
        ) {
            this.book = book;
            this.directHitDamage = directHitDamage;
            this.shockwaveDamage = shockwaveDamage;
            this.directHitRadius = directHitRadius;
            this.shockwaveRadius = shockwaveRadius;
            this.directHitKnockback = directHitKnockback;
            this.shockwaveKnockback = shockwaveKnockback;
        }

        static GavelValues create(ModConfigSpec.Builder builder) {
            builder.push("gavel_of_haima");
            GavelValues values = new GavelValues(
                    SpellBookKeys.define(
                            builder,
                            GavelOfHaimaSpell.SPELL_BASE_MANA_COST,
                            GavelOfHaimaSpell.SPELL_MANA_COST_PER_LEVEL,
                            GavelOfHaimaSpell.SPELL_BASE_SPELL_POWER,
                            GavelOfHaimaSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            GavelOfHaimaSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(builder, "direct_hit_damage_per_spell_power", "锤头直击伤害 = 法强 × 本系数。", GavelOfHaimaSpell.DIRECT_HIT_DAMAGE_PER_SPELL_POWER, 0.0, 20.0),
                    ConfigSpecHelper.floating(builder, "shockwave_damage_per_spell_power", "冲击波伤害 = 法强 × 本系数。", GavelOfHaimaSpell.SHOCKWAVE_DAMAGE_PER_SPELL_POWER, 0.0, 20.0),
                    ConfigSpecHelper.floating(builder, "direct_hit_radius_blocks", "直击判定半径（方块）。", GavelOfHaimaSpell.DIRECT_HIT_RADIUS_BLOCKS, 0.1, 16.0),
                    ConfigSpecHelper.floating(builder, "shockwave_radius_blocks", "冲击波半径（方块）。", GavelOfHaimaSpell.SHOCKWAVE_RADIUS_BLOCKS, 0.1, 32.0),
                    ConfigSpecHelper.floating(builder, "direct_hit_knockback_strength", "直击击退强度。", GavelOfHaimaSpell.DIRECT_HIT_KNOCKBACK_STRENGTH, 0.0, 8.0),
                    ConfigSpecHelper.floating(builder, "shockwave_knockback_strength", "冲击波击退强度。", GavelOfHaimaSpell.SHOCKWAVE_KNOCKBACK_STRENGTH, 0.0, 8.0)
            );
            builder.pop();
            return values;
        }

        void apply() {
            GavelOfHaimaSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            GavelOfHaimaSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            GavelOfHaimaSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            GavelOfHaimaSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            GavelOfHaimaSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            GavelOfHaimaSpell.DIRECT_HIT_DAMAGE_PER_SPELL_POWER = read(directHitDamage).floatValue();
            GavelOfHaimaSpell.SHOCKWAVE_DAMAGE_PER_SPELL_POWER = read(shockwaveDamage).floatValue();
            GavelOfHaimaSpell.DIRECT_HIT_RADIUS_BLOCKS = read(directHitRadius).floatValue();
            GavelOfHaimaSpell.SHOCKWAVE_RADIUS_BLOCKS = read(shockwaveRadius).floatValue();
            GavelOfHaimaSpell.DIRECT_HIT_KNOCKBACK_STRENGTH = read(directHitKnockback);
            GavelOfHaimaSpell.SHOCKWAVE_KNOCKBACK_STRENGTH = read(shockwaveKnockback);
        }
    }

    /**
     * 海摩炮弹玩法键：蓝耗 / 法强 / 蓄力 tick / 弹速 / 爆炸半径 / 伤害系数 / 击退。
     */
    public static final class CannonValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.DoubleValue explosionRadius;
        private final ModConfigSpec.DoubleValue flightSpeed;
        private final ModConfigSpec.DoubleValue knockback;

        private CannonValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.DoubleValue explosionRadius,
                ModConfigSpec.DoubleValue flightSpeed,
                ModConfigSpec.DoubleValue knockback
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.explosionRadius = explosionRadius;
            this.flightSpeed = flightSpeed;
            this.knockback = knockback;
        }

        static CannonValues create(ModConfigSpec.Builder builder) {
            builder.push("cannon_of_haima");
            CannonValues values = new CannonValues(
                    SpellBookKeys.define(
                            builder,
                            CannonOfHaimaSpell.SPELL_BASE_MANA_COST,
                            CannonOfHaimaSpell.SPELL_MANA_COST_PER_LEVEL,
                            CannonOfHaimaSpell.SPELL_BASE_SPELL_POWER,
                            CannonOfHaimaSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            CannonOfHaimaSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(builder, "damage_per_spell_power", "爆炸伤害 = 法强 × 本系数。", CannonOfHaimaSpell.DAMAGE_PER_SPELL_POWER, 0.0, 20.0),
                    ConfigSpecHelper.floating(builder, "explosion_radius_blocks", "爆炸半径（方块）。落地或碰敌立刻结算。", CannonOfHaimaSpell.EXPLOSION_RADIUS_BLOCKS, 0.5, 32.0),
                    ConfigSpecHelper.floating(builder, "projectile_flight_speed", "出手初速（方块/tick）。越大抛物线越平、射得越远。", CannonOfHaimaSpell.PROJECTILE_FLIGHT_SPEED, 0.05, 8.0),
                    ConfigSpecHelper.floating(builder, "explosion_knockback_strength", "爆炸击退强度。", CannonOfHaimaSpell.EXPLOSION_KNOCKBACK_STRENGTH, 0.0, 8.0)
            );
            builder.pop();
            return values;
        }

        void apply() {
            CannonOfHaimaSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            CannonOfHaimaSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            CannonOfHaimaSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            CannonOfHaimaSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            CannonOfHaimaSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            CannonOfHaimaSpell.DAMAGE_PER_SPELL_POWER = read(damagePerSpellPower).floatValue();
            CannonOfHaimaSpell.EXPLOSION_RADIUS_BLOCKS = read(explosionRadius).floatValue();
            CannonOfHaimaSpell.PROJECTILE_FLIGHT_SPEED = read(flightSpeed).floatValue();
            CannonOfHaimaSpell.EXPLOSION_KNOCKBACK_STRENGTH = read(knockback);
        }
    }

    public static final class CarianSlicerValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.DoubleValue slashRadiusBlocks;
        private final ModConfigSpec.DoubleValue slashHalfAngleDegrees;
        private final ModConfigSpec.DoubleValue slashKnockbackStrength;
        private final SlashApplyTarget applyTarget;

        private CarianSlicerValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.DoubleValue slashRadiusBlocks,
                ModConfigSpec.DoubleValue slashHalfAngleDegrees,
                ModConfigSpec.DoubleValue slashKnockbackStrength,
                SlashApplyTarget applyTarget
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.slashRadiusBlocks = slashRadiusBlocks;
            this.slashHalfAngleDegrees = slashHalfAngleDegrees;
            this.slashKnockbackStrength = slashKnockbackStrength;
            this.applyTarget = applyTarget;
        }

        static CarianSlicerValues create(
                ModConfigSpec.Builder builder,
                String section,
                SlashSeed seed,
                SlashApplyTarget applyTarget
        ) {
            builder.push(section);
            CarianSlicerValues values = new CarianSlicerValues(
                    SpellBookKeys.define(
                            builder,
                            seed.baseManaCost,
                            seed.manaCostPerLevel,
                            seed.baseSpellPower,
                            seed.spellPowerPerLevel,
                            seed.castTimeTicks
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "damage_per_spell_power",
                            "每刀伤害 = 法强 × 本系数。连斩频率高，调大要小心。",
                            seed.damagePerSpellPower,
                            0.0,
                            20.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "slash_radius_blocks",
                            "扇形攻击半径（方块）。调大 → 更远也能砍到。",
                            seed.slashRadiusBlocks,
                            0.5,
                            16.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "slash_half_angle_degrees",
                            "扇形半角（度）。相对视线左右各半角；调大 → 侧面更容易命中。",
                            seed.slashHalfAngleDegrees,
                            5.0,
                            180.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "slash_knockback_strength",
                            "命中击退强度。调大 → 被砍的怪往后弹得更开。",
                            seed.slashKnockbackStrength,
                            0.0,
                            8.0
                    ),
                    applyTarget
            );
            builder.pop();
            return values;
        }

        void apply() {
            applyTarget.accept(
                    read(book.baseManaCost),
                    read(book.manaCostPerLevel),
                    read(book.baseSpellPower).floatValue(),
                    read(book.spellPowerPerLevel).floatValue(),
                    read(book.castTimeTicks),
                    read(damagePerSpellPower).floatValue(),
                    read(slashRadiusBlocks).floatValue(),
                    read(slashHalfAngleDegrees).floatValue(),
                    read(slashKnockbackStrength)
            );
        }

        static void applySlicer(
                int baseManaCost,
                int manaCostPerLevel,
                float baseSpellPower,
                float spellPowerPerLevel,
                int castTimeTicks,
                float damagePerSpellPower,
                float slashRadiusBlocks,
                float slashHalfAngleDegrees,
                double slashKnockbackStrength
        ) {
            CarianSlicerSpell.SPELL_BASE_MANA_COST = baseManaCost;
            CarianSlicerSpell.SPELL_MANA_COST_PER_LEVEL = manaCostPerLevel;
            CarianSlicerSpell.SPELL_BASE_SPELL_POWER = baseSpellPower;
            CarianSlicerSpell.SPELL_SPELL_POWER_PER_LEVEL = spellPowerPerLevel;
            CarianSlicerSpell.SPELL_CAST_TIME_TICKS = castTimeTicks;
            CarianSlicerSpell.DAMAGE_PER_SPELL_POWER = damagePerSpellPower;
            CarianSlicerSpell.SLASH_RADIUS_BLOCKS = slashRadiusBlocks;
            CarianSlicerSpell.SLASH_HALF_ANGLE_DEGREES = slashHalfAngleDegrees;
            CarianSlicerSpell.SLASH_KNOCKBACK_STRENGTH = slashKnockbackStrength;
        }

        static void applyGreatsword(
                int baseManaCost,
                int manaCostPerLevel,
                float baseSpellPower,
                float spellPowerPerLevel,
                int castTimeTicks,
                float damagePerSpellPower,
                float slashRadiusBlocks,
                float slashHalfAngleDegrees,
                double slashKnockbackStrength
        ) {
            CarianGreatswordSpell.SPELL_BASE_MANA_COST = baseManaCost;
            CarianGreatswordSpell.SPELL_MANA_COST_PER_LEVEL = manaCostPerLevel;
            CarianGreatswordSpell.SPELL_BASE_SPELL_POWER = baseSpellPower;
            CarianGreatswordSpell.SPELL_SPELL_POWER_PER_LEVEL = spellPowerPerLevel;
            CarianGreatswordSpell.SPELL_CAST_TIME_TICKS = castTimeTicks;
            CarianGreatswordSpell.DAMAGE_PER_SPELL_POWER = damagePerSpellPower;
            CarianGreatswordSpell.SLASH_RADIUS_BLOCKS = slashRadiusBlocks;
            CarianGreatswordSpell.SLASH_HALF_ANGLE_DEGREES = slashHalfAngleDegrees;
            CarianGreatswordSpell.SLASH_KNOCKBACK_STRENGTH = slashKnockbackStrength;
        }

        static void applyPiercer(
                int baseManaCost,
                int manaCostPerLevel,
                float baseSpellPower,
                float spellPowerPerLevel,
                int castTimeTicks,
                float damagePerSpellPower,
                float slashRadiusBlocks,
                float slashHalfAngleDegrees,
                double slashKnockbackStrength
        ) {
            CarianPiercerSpell.SPELL_BASE_MANA_COST = baseManaCost;
            CarianPiercerSpell.SPELL_MANA_COST_PER_LEVEL = manaCostPerLevel;
            CarianPiercerSpell.SPELL_BASE_SPELL_POWER = baseSpellPower;
            CarianPiercerSpell.SPELL_SPELL_POWER_PER_LEVEL = spellPowerPerLevel;
            CarianPiercerSpell.SPELL_CAST_TIME_TICKS = castTimeTicks;
            CarianPiercerSpell.DAMAGE_PER_SPELL_POWER = damagePerSpellPower;
            CarianPiercerSpell.SLASH_RADIUS_BLOCKS = slashRadiusBlocks;
            CarianPiercerSpell.SLASH_HALF_ANGLE_DEGREES = slashHalfAngleDegrees;
            CarianPiercerSpell.SLASH_KNOCKBACK_STRENGTH = slashKnockbackStrength;
        }
    }

    /**
     * 卡利亚斩击咒 toml 默认值。单位与对应 Spell 字段注释一致。
     */
    private record SlashSeed(
            int baseManaCost,
            int manaCostPerLevel,
            float baseSpellPower,
            float spellPowerPerLevel,
            int castTimeTicks,
            float damagePerSpellPower,
            float slashRadiusBlocks,
            float slashHalfAngleDegrees,
            double slashKnockbackStrength
    ) {
    }

    @FunctionalInterface
    private interface SlashApplyTarget {
        void accept(
                int baseManaCost,
                int manaCostPerLevel,
                float baseSpellPower,
                float spellPowerPerLevel,
                int castTimeTicks,
                float damagePerSpellPower,
                float slashRadiusBlocks,
                float slashHalfAngleDegrees,
                double slashKnockbackStrength
        );
    }

    private static SlashSeed carianSlicerSlashSeed() {
        return new SlashSeed(
                CarianSlicerSpell.SPELL_BASE_MANA_COST,
                CarianSlicerSpell.SPELL_MANA_COST_PER_LEVEL,
                CarianSlicerSpell.SPELL_BASE_SPELL_POWER,
                CarianSlicerSpell.SPELL_SPELL_POWER_PER_LEVEL,
                CarianSlicerSpell.SPELL_CAST_TIME_TICKS,
                CarianSlicerSpell.DAMAGE_PER_SPELL_POWER,
                CarianSlicerSpell.SLASH_RADIUS_BLOCKS,
                CarianSlicerSpell.SLASH_HALF_ANGLE_DEGREES,
                CarianSlicerSpell.SLASH_KNOCKBACK_STRENGTH
        );
    }

    private static SlashSeed carianGreatswordSlashSeed() {
        return new SlashSeed(
                CarianGreatswordSpell.SPELL_BASE_MANA_COST,
                CarianGreatswordSpell.SPELL_MANA_COST_PER_LEVEL,
                CarianGreatswordSpell.SPELL_BASE_SPELL_POWER,
                CarianGreatswordSpell.SPELL_SPELL_POWER_PER_LEVEL,
                CarianGreatswordSpell.SPELL_CAST_TIME_TICKS,
                CarianGreatswordSpell.DAMAGE_PER_SPELL_POWER,
                CarianGreatswordSpell.SLASH_RADIUS_BLOCKS,
                CarianGreatswordSpell.SLASH_HALF_ANGLE_DEGREES,
                CarianGreatswordSpell.SLASH_KNOCKBACK_STRENGTH
        );
    }

    private static SlashSeed carianPiercerSlashSeed() {
        return new SlashSeed(
                CarianPiercerSpell.SPELL_BASE_MANA_COST,
                CarianPiercerSpell.SPELL_MANA_COST_PER_LEVEL,
                CarianPiercerSpell.SPELL_BASE_SPELL_POWER,
                CarianPiercerSpell.SPELL_SPELL_POWER_PER_LEVEL,
                CarianPiercerSpell.SPELL_CAST_TIME_TICKS,
                CarianPiercerSpell.DAMAGE_PER_SPELL_POWER,
                CarianPiercerSpell.SLASH_RADIUS_BLOCKS,
                CarianPiercerSpell.SLASH_HALF_ANGLE_DEGREES,
                CarianPiercerSpell.SLASH_KNOCKBACK_STRENGTH
        );
    }

    public static final class MagicGlintbladeValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.IntValue hoverDurationTicks;
        private final HomingFlightKeys flight;

        private MagicGlintbladeValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.IntValue hoverDurationTicks,
                HomingFlightKeys flight
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.hoverDurationTicks = hoverDurationTicks;
            this.flight = flight;
        }

        static MagicGlintbladeValues create(ModConfigSpec.Builder builder) {
            builder.push("magic_glintblade");
            SpellBookKeys book = SpellBookKeys.define(
                    builder,
                    MagicGlintbladeSpell.SPELL_BASE_MANA_COST,
                    MagicGlintbladeSpell.SPELL_MANA_COST_PER_LEVEL,
                    MagicGlintbladeSpell.SPELL_BASE_SPELL_POWER,
                    MagicGlintbladeSpell.SPELL_SPELL_POWER_PER_LEVEL,
                    MagicGlintbladeSpell.SPELL_CAST_TIME_TICKS
            );
            MagicGlintbladeValues values = new MagicGlintbladeValues(
                    book,
                    ConfigSpecHelper.floating(builder, "damage_per_spell_power", "命中伤害 = 法强 × 本系数。", MagicGlintbladeSpell.DAMAGE_PER_SPELL_POWER, 0.0, 20.0),
                    ConfigSpecHelper.integer(builder, "hover_duration_ticks", "漩涡凝结时长（tick）。到期后发射。", MagicGlintbladeSpell.HOVER_DURATION_TICKS, 0, 200),
                    HomingFlightKeys.define(builder, new HomingSeed(
                            MagicGlintbladeSpell.SPELL_BASE_MANA_COST,
                            MagicGlintbladeSpell.SPELL_MANA_COST_PER_LEVEL,
                            MagicGlintbladeSpell.SPELL_BASE_SPELL_POWER,
                            MagicGlintbladeSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            MagicGlintbladeSpell.SPELL_CAST_TIME_TICKS,
                            MagicGlintbladeSpell.PROJECTILE_FLIGHT_SPEED,
                            MagicGlintbladeSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                            MagicGlintbladeSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                            MagicGlintbladeSpell.DAMAGE_PER_SPELL_POWER,
                            null,
                            MagicGlintbladeSpell.PROJECTILE_MAX_RANGE_BLOCKS
                    ), false)
            );
            builder.pop();
            return values;
        }

        void apply() {
            MagicGlintbladeSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            MagicGlintbladeSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            MagicGlintbladeSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            MagicGlintbladeSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            MagicGlintbladeSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            MagicGlintbladeSpell.DAMAGE_PER_SPELL_POWER = read(damagePerSpellPower).floatValue();
            MagicGlintbladeSpell.HOVER_DURATION_TICKS = read(hoverDurationTicks);
            MagicGlintbladeSpell.PROJECTILE_FLIGHT_SPEED = read(flight.speed).floatValue();
            MagicGlintbladeSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = read(flight.range);
            MagicGlintbladeSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = read(flight.turn).floatValue();
            MagicGlintbladeSpell.PROJECTILE_MAX_RANGE_BLOCKS = read(flight.maxRange);
        }
    }

    /**
     * 辉剑圆阵 / 卡利亚圆阵 / 巨剑阵共用玩法键：蓝耗 / 单剑伤害 / 剑数 / 触发距离 / 跟手寿命 / 射出后追踪。
     */
    public static final class GlintbladePhalanxValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.IntValue bladeCount;
        private final ModConfigSpec.DoubleValue autoLaunchRangeBlocks;
        private final ModConfigSpec.IntValue hoverLifetimeTicks;
        private final HomingFlightKeys flight;
        private final PhalanxApplyTarget applyTarget;

        private GlintbladePhalanxValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.IntValue bladeCount,
                ModConfigSpec.DoubleValue autoLaunchRangeBlocks,
                ModConfigSpec.IntValue hoverLifetimeTicks,
                HomingFlightKeys flight,
                PhalanxApplyTarget applyTarget
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.bladeCount = bladeCount;
            this.autoLaunchRangeBlocks = autoLaunchRangeBlocks;
            this.hoverLifetimeTicks = hoverLifetimeTicks;
            this.flight = flight;
            this.applyTarget = applyTarget;
        }

        static GlintbladePhalanxValues create(
                ModConfigSpec.Builder builder,
                String section,
                String bladeCountComment,
                PhalanxSeed seed,
                PhalanxApplyTarget applyTarget
        ) {
            builder.push(section);
            SpellBookKeys book = SpellBookKeys.define(
                    builder,
                    seed.baseMana,
                    seed.manaPerLevel,
                    seed.basePower,
                    seed.powerPerLevel,
                    seed.castTime
            );
            GlintbladePhalanxValues values = new GlintbladePhalanxValues(
                    book,
                    ConfigSpecHelper.floating(
                            builder,
                            "damage_per_spell_power",
                            "单剑命中伤害 = 法强 × 本系数。总伤约等于本系数 × 剑数。",
                            seed.damage,
                            0.0,
                            20.0
                    ),
                    ConfigSpecHelper.integer(
                            builder,
                            "blade_count",
                            bladeCountComment,
                            seed.bladeCount,
                            1,
                            16
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "auto_launch_range_blocks",
                            "玩家周围多少格内有敌人就自动射出（方块）。",
                            seed.autoLaunchRange,
                            1.0,
                            64.0
                    ),
                    ConfigSpecHelper.integer(
                            builder,
                            "hover_lifetime_ticks",
                            "一直没有敌人时跟手多久后消失（tick）。20 tick = 1 秒。",
                            seed.hoverLifetimeTicks,
                            20,
                            600
                    ),
                    HomingFlightKeys.define(builder, new HomingSeed(
                            seed.baseMana,
                            seed.manaPerLevel,
                            seed.basePower,
                            seed.powerPerLevel,
                            seed.castTime,
                            seed.flightSpeed,
                            seed.trackingRange,
                            seed.turnAngle,
                            seed.damage,
                            null,
                            seed.maxRangeBlocks
                    ), false),
                    applyTarget
            );
            builder.pop();
            return values;
        }

        void apply() {
            applyTarget.accept(
                    read(book.baseManaCost),
                    read(book.manaCostPerLevel),
                    read(book.baseSpellPower).floatValue(),
                    read(book.spellPowerPerLevel).floatValue(),
                    read(book.castTimeTicks),
                    read(damagePerSpellPower).floatValue(),
                    read(bladeCount),
                    read(autoLaunchRangeBlocks),
                    read(hoverLifetimeTicks),
                    read(flight.speed).floatValue(),
                    read(flight.range),
                    read(flight.turn).floatValue(),
                    read(flight.maxRange)
            );
        }

        private static void applyGlintblade(
                int mana,
                int manaPer,
                float power,
                float powerPer,
                int castTime,
                float damage,
                int blades,
                double autoLaunch,
                int hover,
                float speed,
                double range,
                float turn,
                double maxRange
        ) {
            GlintbladePhalanxSpell.SPELL_BASE_MANA_COST = mana;
            GlintbladePhalanxSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            GlintbladePhalanxSpell.SPELL_BASE_SPELL_POWER = power;
            GlintbladePhalanxSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            GlintbladePhalanxSpell.SPELL_CAST_TIME_TICKS = castTime;
            GlintbladePhalanxSpell.DAMAGE_PER_SPELL_POWER = damage;
            GlintbladePhalanxSpell.BLADE_COUNT = blades;
            GlintbladePhalanxSpell.AUTO_LAUNCH_RANGE_BLOCKS = autoLaunch;
            GlintbladePhalanxSpell.HOVER_LIFETIME_TICKS = hover;
            GlintbladePhalanxSpell.PROJECTILE_FLIGHT_SPEED = speed;
            GlintbladePhalanxSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            GlintbladePhalanxSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            GlintbladePhalanxSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
        }

        private static void applyCarian(
                int mana,
                int manaPer,
                float power,
                float powerPer,
                int castTime,
                float damage,
                int blades,
                double autoLaunch,
                int hover,
                float speed,
                double range,
                float turn,
                double maxRange
        ) {
            CarianPhalanxSpell.SPELL_BASE_MANA_COST = mana;
            CarianPhalanxSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            CarianPhalanxSpell.SPELL_BASE_SPELL_POWER = power;
            CarianPhalanxSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            CarianPhalanxSpell.SPELL_CAST_TIME_TICKS = castTime;
            CarianPhalanxSpell.DAMAGE_PER_SPELL_POWER = damage;
            CarianPhalanxSpell.BLADE_COUNT = blades;
            CarianPhalanxSpell.AUTO_LAUNCH_RANGE_BLOCKS = autoLaunch;
            CarianPhalanxSpell.HOVER_LIFETIME_TICKS = hover;
            CarianPhalanxSpell.PROJECTILE_FLIGHT_SPEED = speed;
            CarianPhalanxSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            CarianPhalanxSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            CarianPhalanxSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
        }

        private static void applyGreatblade(
                int mana,
                int manaPer,
                float power,
                float powerPer,
                int castTime,
                float damage,
                int blades,
                double autoLaunch,
                int hover,
                float speed,
                double range,
                float turn,
                double maxRange
        ) {
            GreatbladePhalanxSpell.SPELL_BASE_MANA_COST = mana;
            GreatbladePhalanxSpell.SPELL_MANA_COST_PER_LEVEL = manaPer;
            GreatbladePhalanxSpell.SPELL_BASE_SPELL_POWER = power;
            GreatbladePhalanxSpell.SPELL_SPELL_POWER_PER_LEVEL = powerPer;
            GreatbladePhalanxSpell.SPELL_CAST_TIME_TICKS = castTime;
            GreatbladePhalanxSpell.DAMAGE_PER_SPELL_POWER = damage;
            GreatbladePhalanxSpell.BLADE_COUNT = blades;
            GreatbladePhalanxSpell.AUTO_LAUNCH_RANGE_BLOCKS = autoLaunch;
            GreatbladePhalanxSpell.HOVER_LIFETIME_TICKS = hover;
            GreatbladePhalanxSpell.PROJECTILE_FLIGHT_SPEED = speed;
            GreatbladePhalanxSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = range;
            GreatbladePhalanxSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = turn;
            GreatbladePhalanxSpell.PROJECTILE_MAX_RANGE_BLOCKS = maxRange;
        }
    }

    private record PhalanxSeed(
            int baseMana,
            int manaPerLevel,
            float basePower,
            float powerPerLevel,
            int castTime,
            float damage,
            int bladeCount,
            double autoLaunchRange,
            int hoverLifetimeTicks,
            float flightSpeed,
            double trackingRange,
            float turnAngle,
            double maxRangeBlocks
    ) {
    }

    @FunctionalInterface
    private interface PhalanxApplyTarget {
        void accept(
                int mana,
                int manaPer,
                float power,
                float powerPer,
                int castTime,
                float damage,
                int bladeCount,
                double autoLaunch,
                int hover,
                float speed,
                double range,
                float turn,
                double maxRange
        );
    }

    private static PhalanxSeed phalanxSeedFromGlintblade() {
        return new PhalanxSeed(
                GlintbladePhalanxSpell.SPELL_BASE_MANA_COST,
                GlintbladePhalanxSpell.SPELL_MANA_COST_PER_LEVEL,
                GlintbladePhalanxSpell.SPELL_BASE_SPELL_POWER,
                GlintbladePhalanxSpell.SPELL_SPELL_POWER_PER_LEVEL,
                GlintbladePhalanxSpell.SPELL_CAST_TIME_TICKS,
                GlintbladePhalanxSpell.DAMAGE_PER_SPELL_POWER,
                GlintbladePhalanxSpell.BLADE_COUNT,
                GlintbladePhalanxSpell.AUTO_LAUNCH_RANGE_BLOCKS,
                GlintbladePhalanxSpell.HOVER_LIFETIME_TICKS,
                GlintbladePhalanxSpell.PROJECTILE_FLIGHT_SPEED,
                GlintbladePhalanxSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                GlintbladePhalanxSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                GlintbladePhalanxSpell.PROJECTILE_MAX_RANGE_BLOCKS
        );
    }

    private static PhalanxSeed phalanxSeedFromCarian() {
        return new PhalanxSeed(
                CarianPhalanxSpell.SPELL_BASE_MANA_COST,
                CarianPhalanxSpell.SPELL_MANA_COST_PER_LEVEL,
                CarianPhalanxSpell.SPELL_BASE_SPELL_POWER,
                CarianPhalanxSpell.SPELL_SPELL_POWER_PER_LEVEL,
                CarianPhalanxSpell.SPELL_CAST_TIME_TICKS,
                CarianPhalanxSpell.DAMAGE_PER_SPELL_POWER,
                CarianPhalanxSpell.BLADE_COUNT,
                CarianPhalanxSpell.AUTO_LAUNCH_RANGE_BLOCKS,
                CarianPhalanxSpell.HOVER_LIFETIME_TICKS,
                CarianPhalanxSpell.PROJECTILE_FLIGHT_SPEED,
                CarianPhalanxSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                CarianPhalanxSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                CarianPhalanxSpell.PROJECTILE_MAX_RANGE_BLOCKS
        );
    }

    private static PhalanxSeed phalanxSeedFromGreatblade() {
        return new PhalanxSeed(
                GreatbladePhalanxSpell.SPELL_BASE_MANA_COST,
                GreatbladePhalanxSpell.SPELL_MANA_COST_PER_LEVEL,
                GreatbladePhalanxSpell.SPELL_BASE_SPELL_POWER,
                GreatbladePhalanxSpell.SPELL_SPELL_POWER_PER_LEVEL,
                GreatbladePhalanxSpell.SPELL_CAST_TIME_TICKS,
                GreatbladePhalanxSpell.DAMAGE_PER_SPELL_POWER,
                GreatbladePhalanxSpell.BLADE_COUNT,
                GreatbladePhalanxSpell.AUTO_LAUNCH_RANGE_BLOCKS,
                GreatbladePhalanxSpell.HOVER_LIFETIME_TICKS,
                GreatbladePhalanxSpell.PROJECTILE_FLIGHT_SPEED,
                GreatbladePhalanxSpell.PROJECTILE_TRACKING_RANGE_BLOCKS,
                GreatbladePhalanxSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK,
                GreatbladePhalanxSpell.PROJECTILE_MAX_RANGE_BLOCKS
        );
    }

    /**
     * 结晶连弹玩法键：蓝耗 / 法强 / 最长按住 / 弹速 / 射程 / 散射半角 / 连射间隔 / 伤害系数。
     */
    public static final class CrystalBarrageValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.DoubleValue flightSpeed;
        private final ModConfigSpec.DoubleValue maxRangeBlocks;
        private final ModConfigSpec.DoubleValue scatterHalfAngleDegrees;
        private final ModConfigSpec.IntValue shardSpawnIntervalTicks;

        private CrystalBarrageValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.DoubleValue flightSpeed,
                ModConfigSpec.DoubleValue maxRangeBlocks,
                ModConfigSpec.DoubleValue scatterHalfAngleDegrees,
                ModConfigSpec.IntValue shardSpawnIntervalTicks
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.flightSpeed = flightSpeed;
            this.maxRangeBlocks = maxRangeBlocks;
            this.scatterHalfAngleDegrees = scatterHalfAngleDegrees;
            this.shardSpawnIntervalTicks = shardSpawnIntervalTicks;
        }

        static CrystalBarrageValues create(ModConfigSpec.Builder builder) {
            builder.push("crystal_barrage");
            CrystalBarrageValues values = new CrystalBarrageValues(
                    SpellBookKeys.define(
                            builder,
                            CrystalBarrageSpell.SPELL_BASE_MANA_COST,
                            CrystalBarrageSpell.SPELL_MANA_COST_PER_LEVEL,
                            CrystalBarrageSpell.SPELL_BASE_SPELL_POWER,
                            CrystalBarrageSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            CrystalBarrageSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "spell_damage_per_spell_power",
                            "单片伤害 = 法强 × 本系数。连射很密，默认比迅魔砾单发低。",
                            CrystalBarrageSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                            0.0,
                            20.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_flight_speed",
                            "碎片速度（方块/tick）。越大越难躲。",
                            CrystalBarrageSpell.PROJECTILE_FLIGHT_SPEED,
                            0.05,
                            8.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_max_range_blocks",
                            "直线最大射程（方块）。超过就碎裂消失。",
                            CrystalBarrageSpell.PROJECTILE_MAX_RANGE_BLOCKS,
                            2.0,
                            64.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "scatter_half_angle_degrees",
                            "散射锥半角（度）。调大更散，不会叠成一条线。",
                            CrystalBarrageSpell.SCATTER_HALF_ANGLE_DEGREES,
                            1.0,
                            45.0
                    ),
                    ConfigSpecHelper.integer(
                            builder,
                            "shard_spawn_interval_ticks",
                            "相邻两发间隔（tick）。1=每 tick 一发。",
                            CrystalBarrageSpell.SHARD_SPAWN_INTERVAL_TICKS,
                            1,
                            20
                    )
            );
            builder.pop();
            return values;
        }

        void apply() {
            CrystalBarrageSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            CrystalBarrageSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            CrystalBarrageSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            CrystalBarrageSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            CrystalBarrageSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            CrystalBarrageSpell.SPELL_DAMAGE_PER_SPELL_POWER = read(damagePerSpellPower).floatValue();
            CrystalBarrageSpell.PROJECTILE_FLIGHT_SPEED = read(flightSpeed).floatValue();
            CrystalBarrageSpell.PROJECTILE_MAX_RANGE_BLOCKS = read(maxRangeBlocks);
            CrystalBarrageSpell.SCATTER_HALF_ANGLE_DEGREES = read(scatterHalfAngleDegrees).floatValue();
            CrystalBarrageSpell.SHARD_SPAWN_INTERVAL_TICKS = read(shardSpawnIntervalTicks);
        }
    }

    /**
     * 结晶散射玩法键：蓝耗 / 法强 / 弹速 / 射程 / 散射半角 / 齐射片数 / 伤害系数。
     */
    public static final class CrystalBurstValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.DoubleValue flightSpeed;
        private final ModConfigSpec.DoubleValue maxRangeBlocks;
        private final ModConfigSpec.DoubleValue scatterHalfAngleDegrees;
        private final ModConfigSpec.IntValue projectileCount;

        private CrystalBurstValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.DoubleValue flightSpeed,
                ModConfigSpec.DoubleValue maxRangeBlocks,
                ModConfigSpec.DoubleValue scatterHalfAngleDegrees,
                ModConfigSpec.IntValue projectileCount
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.flightSpeed = flightSpeed;
            this.maxRangeBlocks = maxRangeBlocks;
            this.scatterHalfAngleDegrees = scatterHalfAngleDegrees;
            this.projectileCount = projectileCount;
        }

        static CrystalBurstValues create(ModConfigSpec.Builder builder) {
            builder.push("crystal_burst");
            CrystalBurstValues values = new CrystalBurstValues(
                    SpellBookKeys.define(
                            builder,
                            CrystalBurstSpell.SPELL_BASE_MANA_COST,
                            CrystalBurstSpell.SPELL_MANA_COST_PER_LEVEL,
                            CrystalBurstSpell.SPELL_BASE_SPELL_POWER,
                            CrystalBurstSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            CrystalBurstSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "spell_damage_per_spell_power",
                            "单片伤害 = 法强 × 本系数。齐射很密，默认比迅魔砾单发低。",
                            CrystalBurstSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                            0.0,
                            20.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_flight_speed",
                            "碎片速度（方块/tick）。越大越难躲。",
                            CrystalBurstSpell.PROJECTILE_FLIGHT_SPEED,
                            0.05,
                            8.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_max_range_blocks",
                            "直线最大射程（方块）。超过就碎裂消失。",
                            CrystalBurstSpell.PROJECTILE_MAX_RANGE_BLOCKS,
                            2.0,
                            64.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "scatter_half_angle_degrees",
                            "散射锥半角（度）。比结晶连弹更开。调大更散。",
                            CrystalBurstSpell.SCATTER_HALF_ANGLE_DEGREES,
                            1.0,
                            60.0
                    ),
                    ConfigSpecHelper.integer(
                            builder,
                            "projectile_count",
                            "一次齐射的碎片数量。",
                            CrystalBurstSpell.PROJECTILE_COUNT,
                            2,
                            32
                    )
            );
            builder.pop();
            return values;
        }

        void apply() {
            CrystalBurstSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            CrystalBurstSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            CrystalBurstSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            CrystalBurstSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            CrystalBurstSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            CrystalBurstSpell.SPELL_DAMAGE_PER_SPELL_POWER = read(damagePerSpellPower).floatValue();
            CrystalBurstSpell.PROJECTILE_FLIGHT_SPEED = read(flightSpeed).floatValue();
            CrystalBurstSpell.PROJECTILE_MAX_RANGE_BLOCKS = read(maxRangeBlocks);
            CrystalBurstSpell.SCATTER_HALF_ANGLE_DEGREES = read(scatterHalfAngleDegrees).floatValue();
            CrystalBurstSpell.PROJECTILE_COUNT = read(projectileCount);
        }
    }

    /**
     * 辉石弯弧玩法键：蓝耗 / 法强 / 弹速 / 射程 / 起止半宽 / 穿透次数 / 伤害系数。
     */
    public static final class GlintstoneArcValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.DoubleValue flightSpeed;
        private final ModConfigSpec.DoubleValue maxRangeBlocks;
        private final ModConfigSpec.DoubleValue startHalfWidthBlocks;
        private final ModConfigSpec.DoubleValue maxHalfWidthBlocks;
        private final ModConfigSpec.IntValue maxEntityHits;

        private GlintstoneArcValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.DoubleValue flightSpeed,
                ModConfigSpec.DoubleValue maxRangeBlocks,
                ModConfigSpec.DoubleValue startHalfWidthBlocks,
                ModConfigSpec.DoubleValue maxHalfWidthBlocks,
                ModConfigSpec.IntValue maxEntityHits
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.flightSpeed = flightSpeed;
            this.maxRangeBlocks = maxRangeBlocks;
            this.startHalfWidthBlocks = startHalfWidthBlocks;
            this.maxHalfWidthBlocks = maxHalfWidthBlocks;
            this.maxEntityHits = maxEntityHits;
        }

        static GlintstoneArcValues create(ModConfigSpec.Builder builder) {
            builder.push("glintstone_arc");
            GlintstoneArcValues values = new GlintstoneArcValues(
                    SpellBookKeys.define(
                            builder,
                            GlintstoneArcSpell.SPELL_BASE_MANA_COST,
                            GlintstoneArcSpell.SPELL_MANA_COST_PER_LEVEL,
                            GlintstoneArcSpell.SPELL_BASE_SPELL_POWER,
                            GlintstoneArcSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            GlintstoneArcSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "spell_damage_per_spell_power",
                            "单次命中伤害 = 法强 × 本系数。弯弧能穿一排，默认略低于魔砾。",
                            GlintstoneArcSpell.SPELL_DAMAGE_PER_SPELL_POWER,
                            0.0,
                            20.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_flight_speed",
                            "弯弧速度（方块/tick）。越大越难躲。",
                            GlintstoneArcSpell.PROJECTILE_FLIGHT_SPEED,
                            0.05,
                            8.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_max_range_blocks",
                            "直线最大射程（方块）。超过就碎裂消失。",
                            GlintstoneArcSpell.PROJECTILE_MAX_RANGE_BLOCKS,
                            2.0,
                            64.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "arc_start_half_width_blocks",
                            "出手时弯弧半宽（方块）。调大 → 出手就已经很宽。",
                            GlintstoneArcSpell.ARC_START_HALF_WIDTH_BLOCKS,
                            0.3,
                            16.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "arc_max_half_width_blocks",
                            "飞到最大射程时的弯弧半宽（方块）。调大 → 横向扩散更夸张。",
                            GlintstoneArcSpell.ARC_MAX_HALF_WIDTH_BLOCKS,
                            0.5,
                            24.0
                    ),
                    ConfigSpecHelper.integer(
                            builder,
                            "max_entity_hits",
                            "最多穿透命中次数。每个敌人只结算一次。",
                            GlintstoneArcSpell.PROJECTILE_MAX_ENTITY_HITS,
                            1,
                            64
                    )
            );
            builder.pop();
            return values;
        }

        void apply() {
            GlintstoneArcSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            GlintstoneArcSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            GlintstoneArcSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            GlintstoneArcSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            GlintstoneArcSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            GlintstoneArcSpell.SPELL_DAMAGE_PER_SPELL_POWER = read(damagePerSpellPower).floatValue();
            GlintstoneArcSpell.PROJECTILE_FLIGHT_SPEED = read(flightSpeed).floatValue();
            GlintstoneArcSpell.PROJECTILE_MAX_RANGE_BLOCKS = read(maxRangeBlocks);
            GlintstoneArcSpell.ARC_START_HALF_WIDTH_BLOCKS = read(startHalfWidthBlocks).floatValue();
            GlintstoneArcSpell.ARC_MAX_HALF_WIDTH_BLOCKS = read(maxHalfWidthBlocks).floatValue();
            GlintstoneArcSpell.PROJECTILE_MAX_ENTITY_HITS = read(maxEntityHits);
        }
    }

    /**
     * 重力球：蓝耗 / 弹速 / 射程 / 命中半径 / 1 级拉取格数（无伤害）。
     */
    public static final class GravityBallValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue flightSpeed;
        private final ModConfigSpec.DoubleValue maxRangeBlocks;
        private final ModConfigSpec.DoubleValue hitRadiusBlocks;
        private final ModConfigSpec.DoubleValue pullBlocksAtLevel1;
        private final ModConfigSpec.DoubleValue pullBlocksPerLevel;
        private final ModConfigSpec.DoubleValue standOffBlocks;

        private GravityBallValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue flightSpeed,
                ModConfigSpec.DoubleValue maxRangeBlocks,
                ModConfigSpec.DoubleValue hitRadiusBlocks,
                ModConfigSpec.DoubleValue pullBlocksAtLevel1,
                ModConfigSpec.DoubleValue pullBlocksPerLevel,
                ModConfigSpec.DoubleValue standOffBlocks
        ) {
            this.book = book;
            this.flightSpeed = flightSpeed;
            this.maxRangeBlocks = maxRangeBlocks;
            this.hitRadiusBlocks = hitRadiusBlocks;
            this.pullBlocksAtLevel1 = pullBlocksAtLevel1;
            this.pullBlocksPerLevel = pullBlocksPerLevel;
            this.standOffBlocks = standOffBlocks;
        }

        static GravityBallValues create(ModConfigSpec.Builder builder) {
            builder.push("gravity_ball");
            GravityBallValues values = new GravityBallValues(
                    SpellBookKeys.define(
                            builder,
                            GravityBallSpell.SPELL_BASE_MANA_COST,
                            GravityBallSpell.SPELL_MANA_COST_PER_LEVEL,
                            GravityBallSpell.SPELL_BASE_SPELL_POWER,
                            GravityBallSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            GravityBallSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_flight_speed",
                            "弹道速度（方块/tick）。越大越难躲。",
                            GravityBallSpell.PROJECTILE_FLIGHT_SPEED,
                            0.05,
                            8.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_max_range_blocks",
                            "弹道最大射程（方块）。飞过这段距离后消失。默认 25。",
                            GravityBallSpell.PROJECTILE_MAX_RANGE_BLOCKS,
                            1.0,
                            128.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "hit_radius_blocks",
                            "命中搜敌半径（方块）。落点球心范围内敌人被拉，无伤害。",
                            GravityBallSpell.HIT_RADIUS_BLOCKS,
                            0.5,
                            32.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "suction_pull_blocks_at_level_1",
                            "1 级最大拉取格数。距离≤此值拉到身前；更大则只拉近这么多格。",
                            GravityBallSpell.SUCTION_PULL_BLOCKS_AT_LEVEL_1,
                            0.0,
                            64.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "suction_pull_blocks_per_level",
                            "每升一级额外拉取格数。当前最大等级 1 时不生效。",
                            GravityBallSpell.SUCTION_PULL_BLOCKS_PER_LEVEL,
                            0.0,
                            32.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "suction_stand_off_blocks",
                            "拉到身前时停在施法者中心前多少格，避免嵌进碰撞箱。",
                            GravityBallSpell.SUCTION_STAND_OFF_BLOCKS,
                            0.25,
                            8.0
                    )
            );
            builder.pop();
            return values;
        }

        void apply() {
            GravityBallSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            GravityBallSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            GravityBallSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            GravityBallSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            GravityBallSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            GravityBallSpell.PROJECTILE_FLIGHT_SPEED = read(flightSpeed).floatValue();
            GravityBallSpell.PROJECTILE_MAX_RANGE_BLOCKS = read(maxRangeBlocks);
            GravityBallSpell.HIT_RADIUS_BLOCKS = read(hitRadiusBlocks).floatValue();
            GravityBallSpell.SUCTION_PULL_BLOCKS_AT_LEVEL_1 = read(pullBlocksAtLevel1);
            GravityBallSpell.SUCTION_PULL_BLOCKS_PER_LEVEL = read(pullBlocksPerLevel);
            GravityBallSpell.SUCTION_STAND_OFF_BLOCKS = read(standOffBlocks);
        }
    }

    /**
     * 碎星：蓝耗 / 齐射发数 / 散射半角 / 弹速 / 射程 / 命中半径 / 拉取格数（无伤害）。
     */
    public static final class CollapsingStarsValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.IntValue projectileCount;
        private final ModConfigSpec.DoubleValue scatterHalfAngleDegrees;
        private final ModConfigSpec.DoubleValue flightSpeed;
        private final ModConfigSpec.DoubleValue maxRangeBlocks;
        private final ModConfigSpec.DoubleValue hitRadiusBlocks;
        private final ModConfigSpec.DoubleValue pullBlocksAtLevel1;
        private final ModConfigSpec.DoubleValue pullBlocksPerLevel;
        private final ModConfigSpec.DoubleValue standOffBlocks;

        private CollapsingStarsValues(
                SpellBookKeys book,
                ModConfigSpec.IntValue projectileCount,
                ModConfigSpec.DoubleValue scatterHalfAngleDegrees,
                ModConfigSpec.DoubleValue flightSpeed,
                ModConfigSpec.DoubleValue maxRangeBlocks,
                ModConfigSpec.DoubleValue hitRadiusBlocks,
                ModConfigSpec.DoubleValue pullBlocksAtLevel1,
                ModConfigSpec.DoubleValue pullBlocksPerLevel,
                ModConfigSpec.DoubleValue standOffBlocks
        ) {
            this.book = book;
            this.projectileCount = projectileCount;
            this.scatterHalfAngleDegrees = scatterHalfAngleDegrees;
            this.flightSpeed = flightSpeed;
            this.maxRangeBlocks = maxRangeBlocks;
            this.hitRadiusBlocks = hitRadiusBlocks;
            this.pullBlocksAtLevel1 = pullBlocksAtLevel1;
            this.pullBlocksPerLevel = pullBlocksPerLevel;
            this.standOffBlocks = standOffBlocks;
        }

        static CollapsingStarsValues create(ModConfigSpec.Builder builder) {
            builder.push("collapsing_stars");
            CollapsingStarsValues values = new CollapsingStarsValues(
                    SpellBookKeys.define(
                            builder,
                            CollapsingStarsSpell.SPELL_BASE_MANA_COST,
                            CollapsingStarsSpell.SPELL_MANA_COST_PER_LEVEL,
                            CollapsingStarsSpell.SPELL_BASE_SPELL_POWER,
                            CollapsingStarsSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            CollapsingStarsSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.integer(
                            builder,
                            "projectile_count",
                            "一次齐射的重力球数量。调大扇面更密。",
                            CollapsingStarsSpell.PROJECTILE_COUNT,
                            1,
                            32
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "scatter_half_angle_degrees",
                            "散射锥半角（度）。调大更散。",
                            CollapsingStarsSpell.SCATTER_HALF_ANGLE_DEGREES,
                            1.0,
                            90.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_flight_speed",
                            "弹道速度（方块/tick）。越大越难躲。",
                            CollapsingStarsSpell.PROJECTILE_FLIGHT_SPEED,
                            0.05,
                            8.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "projectile_max_range_blocks",
                            "弹道最大射程（方块）。飞过这段距离后消失。",
                            CollapsingStarsSpell.PROJECTILE_MAX_RANGE_BLOCKS,
                            1.0,
                            128.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "hit_radius_blocks",
                            "命中搜敌半径（方块）。落点球心范围内敌人被拉，无伤害。",
                            CollapsingStarsSpell.HIT_RADIUS_BLOCKS,
                            0.5,
                            32.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "suction_pull_blocks_at_level_1",
                            "1 级最大拉取格数。距离≤此值拉到身前；更大则只拉近这么多格。",
                            CollapsingStarsSpell.SUCTION_PULL_BLOCKS_AT_LEVEL_1,
                            0.0,
                            64.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "suction_pull_blocks_per_level",
                            "每升一级额外拉取格数。",
                            CollapsingStarsSpell.SUCTION_PULL_BLOCKS_PER_LEVEL,
                            0.0,
                            32.0
                    ),
                    ConfigSpecHelper.floating(
                            builder,
                            "suction_stand_off_blocks",
                            "拉到身前时停在施法者中心前多少格，避免嵌进碰撞箱。",
                            CollapsingStarsSpell.SUCTION_STAND_OFF_BLOCKS,
                            0.25,
                            8.0
                    )
            );
            builder.pop();
            return values;
        }

        void apply() {
            CollapsingStarsSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            CollapsingStarsSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            CollapsingStarsSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            CollapsingStarsSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            CollapsingStarsSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            CollapsingStarsSpell.PROJECTILE_COUNT = read(projectileCount);
            CollapsingStarsSpell.SCATTER_HALF_ANGLE_DEGREES = read(scatterHalfAngleDegrees).floatValue();
            CollapsingStarsSpell.PROJECTILE_FLIGHT_SPEED = read(flightSpeed).floatValue();
            CollapsingStarsSpell.PROJECTILE_MAX_RANGE_BLOCKS = read(maxRangeBlocks);
            CollapsingStarsSpell.HIT_RADIUS_BLOCKS = read(hitRadiusBlocks).floatValue();
            CollapsingStarsSpell.SUCTION_PULL_BLOCKS_AT_LEVEL_1 = read(pullBlocksAtLevel1);
            CollapsingStarsSpell.SUCTION_PULL_BLOCKS_PER_LEVEL = read(pullBlocksPerLevel);
            CollapsingStarsSpell.SUCTION_STAND_OFF_BLOCKS = read(standOffBlocks);
        }
    }

    /**
     * 岩石球：蓝耗 / 单块伤害 / 岩石数 / 弹速 / 射程 / 索敌 / 转向 / 击退。
     */
    /**
     * 亚杜拉的月光剑：书本数值 / 斩击扇形（同卡利亚大剑）/ 剑气弹速、射程、宽度、穿透 / 冻结。
     */
    public static final class AdulasMoonbladeValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.DoubleValue waveDamagePerSpellPower;
        private final ModConfigSpec.DoubleValue slashRadiusBlocks;
        private final ModConfigSpec.DoubleValue slashHalfAngleDegrees;
        private final ModConfigSpec.DoubleValue slashKnockbackStrength;
        private final ModConfigSpec.DoubleValue waveFlightSpeed;
        private final ModConfigSpec.DoubleValue waveMaxRangeBlocks;
        private final ModConfigSpec.DoubleValue waveStartHalfWidthBlocks;
        private final ModConfigSpec.DoubleValue waveMaxHalfWidthBlocks;
        private final ModConfigSpec.IntValue waveMaxEntityHits;
        private final ModConfigSpec.IntValue frostSeconds;

        private AdulasMoonbladeValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.DoubleValue waveDamagePerSpellPower,
                ModConfigSpec.DoubleValue slashRadiusBlocks,
                ModConfigSpec.DoubleValue slashHalfAngleDegrees,
                ModConfigSpec.DoubleValue slashKnockbackStrength,
                ModConfigSpec.DoubleValue waveFlightSpeed,
                ModConfigSpec.DoubleValue waveMaxRangeBlocks,
                ModConfigSpec.DoubleValue waveStartHalfWidthBlocks,
                ModConfigSpec.DoubleValue waveMaxHalfWidthBlocks,
                ModConfigSpec.IntValue waveMaxEntityHits,
                ModConfigSpec.IntValue frostSeconds
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.waveDamagePerSpellPower = waveDamagePerSpellPower;
            this.slashRadiusBlocks = slashRadiusBlocks;
            this.slashHalfAngleDegrees = slashHalfAngleDegrees;
            this.slashKnockbackStrength = slashKnockbackStrength;
            this.waveFlightSpeed = waveFlightSpeed;
            this.waveMaxRangeBlocks = waveMaxRangeBlocks;
            this.waveStartHalfWidthBlocks = waveStartHalfWidthBlocks;
            this.waveMaxHalfWidthBlocks = waveMaxHalfWidthBlocks;
            this.waveMaxEntityHits = waveMaxEntityHits;
            this.frostSeconds = frostSeconds;
        }

        static AdulasMoonbladeValues create(ModConfigSpec.Builder builder) {
            builder.push("adulas_moonblade");
            AdulasMoonbladeValues values = new AdulasMoonbladeValues(
                    SpellBookKeys.define(
                            builder,
                            AdulasMoonbladeSpell.SPELL_BASE_MANA_COST,
                            AdulasMoonbladeSpell.SPELL_MANA_COST_PER_LEVEL,
                            AdulasMoonbladeSpell.SPELL_BASE_SPELL_POWER,
                            AdulasMoonbladeSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            AdulasMoonbladeSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(builder, "spell_damage_per_spell_power", "每刀近身斩击伤害 = 法强 × 本系数。", AdulasMoonbladeSpell.DAMAGE_PER_SPELL_POWER, 0.0, 20.0),
                    ConfigSpecHelper.floating(builder, "wave_damage_per_spell_power", "每道剑气命中一个敌人的伤害 = 法强 × 本系数（默认 0.3 = 斩击的 30%）。与斩击各自结算。", AdulasMoonbladeSpell.WAVE_DAMAGE_PER_SPELL_POWER, 0.0, 20.0),
                    ConfigSpecHelper.floating(builder, "slash_radius_blocks", "近身斩击扇形半径（方块）。", AdulasMoonbladeSpell.SLASH_RADIUS_BLOCKS, 0.5, 32.0),
                    ConfigSpecHelper.floating(builder, "slash_half_angle_degrees", "近身斩击扇形半角（度），相对视线左右各半角。", AdulasMoonbladeSpell.SLASH_HALF_ANGLE_DEGREES, 1.0, 180.0),
                    ConfigSpecHelper.floating(builder, "slash_knockback_strength", "近身斩击击退强度。0 = 不击退。", AdulasMoonbladeSpell.SLASH_KNOCKBACK_STRENGTH, 0.0, 8.0),
                    ConfigSpecHelper.floating(builder, "wave_flight_speed", "剑气飞行速度（方块/tick）。", AdulasMoonbladeSpell.WAVE_FLIGHT_SPEED, 0.05, 8.0),
                    ConfigSpecHelper.floating(builder, "wave_max_range_blocks", "剑气直线最大射程（方块），飞满后碎裂。须满足：射程 ≤ 300 × 弹速。", AdulasMoonbladeSpell.WAVE_MAX_RANGE_BLOCKS, 1.0, 512.0),
                    ConfigSpecHelper.floating(builder, "wave_start_half_width_blocks", "剑气出手时半宽（方块）。", AdulasMoonbladeSpell.WAVE_START_HALF_WIDTH_BLOCKS, 0.1, 16.0),
                    ConfigSpecHelper.floating(builder, "wave_max_half_width_blocks", "剑气张满后的半宽（方块），约 10 格内张满。", AdulasMoonbladeSpell.WAVE_MAX_HALF_WIDTH_BLOCKS, 0.1, 16.0),
                    ConfigSpecHelper.integer(builder, "wave_max_entity_hits", "单道剑气最多结算几个敌人（每个敌人只吃一次）。", AdulasMoonbladeSpell.WAVE_MAX_ENTITY_HITS, 1, 64),
                    ConfigSpecHelper.integer(builder, "frost_seconds", "斩击与剑气命中后原版完全冻结（结霜 + 冻伤扣血）持续秒数。连续命中只刷新不叠加；0 = 不结霜。不会冻进冰牢。", AdulasMoonbladeSpell.SPELL_FROST_SECONDS, 0, 60)
            );
            builder.pop();
            return values;
        }

        void apply() {
            AdulasMoonbladeSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            AdulasMoonbladeSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            AdulasMoonbladeSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            AdulasMoonbladeSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            AdulasMoonbladeSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            AdulasMoonbladeSpell.DAMAGE_PER_SPELL_POWER = read(damagePerSpellPower).floatValue();
            AdulasMoonbladeSpell.WAVE_DAMAGE_PER_SPELL_POWER = read(waveDamagePerSpellPower).floatValue();
            AdulasMoonbladeSpell.SLASH_RADIUS_BLOCKS = read(slashRadiusBlocks).floatValue();
            AdulasMoonbladeSpell.SLASH_HALF_ANGLE_DEGREES = read(slashHalfAngleDegrees).floatValue();
            AdulasMoonbladeSpell.SLASH_KNOCKBACK_STRENGTH = read(slashKnockbackStrength);
            AdulasMoonbladeSpell.WAVE_FLIGHT_SPEED = read(waveFlightSpeed).floatValue();
            AdulasMoonbladeSpell.WAVE_MAX_RANGE_BLOCKS = read(waveMaxRangeBlocks);
            AdulasMoonbladeSpell.WAVE_START_HALF_WIDTH_BLOCKS = read(waveStartHalfWidthBlocks).floatValue();
            AdulasMoonbladeSpell.WAVE_MAX_HALF_WIDTH_BLOCKS = read(waveMaxHalfWidthBlocks).floatValue();
            AdulasMoonbladeSpell.WAVE_MAX_ENTITY_HITS = read(waveMaxEntityHits);
            AdulasMoonbladeSpell.SPELL_FROST_SECONDS = read(frostSeconds);
        }
    }

    public static final class RockSlingValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.IntValue rockCount;
        private final ModConfigSpec.DoubleValue flightSpeed;
        private final ModConfigSpec.DoubleValue maxRangeBlocks;
        private final ModConfigSpec.DoubleValue trackingRangeBlocks;
        private final ModConfigSpec.DoubleValue maxTurnAngleDegreesPerTick;
        private final ModConfigSpec.DoubleValue knockbackStrength;

        private RockSlingValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.IntValue rockCount,
                ModConfigSpec.DoubleValue flightSpeed,
                ModConfigSpec.DoubleValue maxRangeBlocks,
                ModConfigSpec.DoubleValue trackingRangeBlocks,
                ModConfigSpec.DoubleValue maxTurnAngleDegreesPerTick,
                ModConfigSpec.DoubleValue knockbackStrength
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.rockCount = rockCount;
            this.flightSpeed = flightSpeed;
            this.maxRangeBlocks = maxRangeBlocks;
            this.trackingRangeBlocks = trackingRangeBlocks;
            this.maxTurnAngleDegreesPerTick = maxTurnAngleDegreesPerTick;
            this.knockbackStrength = knockbackStrength;
        }

        static RockSlingValues create(ModConfigSpec.Builder builder) {
            builder.push("rock_sling");
            RockSlingValues values = new RockSlingValues(
                    SpellBookKeys.define(
                            builder,
                            RockSlingSpell.SPELL_BASE_MANA_COST,
                            RockSlingSpell.SPELL_MANA_COST_PER_LEVEL,
                            RockSlingSpell.SPELL_BASE_SPELL_POWER,
                            RockSlingSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            RockSlingSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(builder, "spell_damage_per_spell_power", "单块岩石伤害 = 法强 × 本系数。每块独立结算，全中约为 3 倍。", RockSlingSpell.SPELL_DAMAGE_PER_SPELL_POWER, 0.0, 20.0),
                    ConfigSpecHelper.integer(builder, "rock_count", "一次凝聚的岩石数量（横排）。", RockSlingSpell.ROCK_COUNT, 1, 7),
                    ConfigSpecHelper.floating(builder, "projectile_flight_speed", "岩石飞行速度（方块/tick）。越大越难躲。", RockSlingSpell.PROJECTILE_FLIGHT_SPEED, 0.05, 8.0),
                    ConfigSpecHelper.floating(builder, "projectile_max_range_blocks", "最大射程（方块）。飞过这段距离后碎裂。铁魔法弹道从生成起最多活 300 tick（含约 30 tick 环绕），须满足：射程 ≤ (300 − 发射前 tick) × 弹速。", RockSlingSpell.PROJECTILE_MAX_RANGE_BLOCKS, 1.0, 512.0),
                    ConfigSpecHelper.floating(builder, "projectile_tracking_range_blocks", "发射时索敌半径（方块）。", RockSlingSpell.PROJECTILE_TRACKING_RANGE_BLOCKS, 0.0, 128.0),
                    ConfigSpecHelper.floating(builder, "projectile_max_turn_angle_degrees_per_tick", "飞行中每 tick 最大转向（度）。0 = 不追踪。", RockSlingSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK, 0.0, 180.0),
                    ConfigSpecHelper.floating(builder, "knockback_strength", "单块命中击退强度（原版 knockback，受击退抗性削减）。0 = 不击退。", RockSlingSpell.KNOCKBACK_STRENGTH, 0.0, 8.0)
            );
            builder.pop();
            return values;
        }

        void apply() {
            RockSlingSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            RockSlingSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            RockSlingSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            RockSlingSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            RockSlingSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            RockSlingSpell.SPELL_DAMAGE_PER_SPELL_POWER = read(damagePerSpellPower).floatValue();
            RockSlingSpell.ROCK_COUNT = read(rockCount);
            RockSlingSpell.PROJECTILE_FLIGHT_SPEED = read(flightSpeed).floatValue();
            RockSlingSpell.PROJECTILE_MAX_RANGE_BLOCKS = read(maxRangeBlocks);
            RockSlingSpell.PROJECTILE_TRACKING_RANGE_BLOCKS = read(trackingRangeBlocks);
            RockSlingSpell.PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = read(maxTurnAngleDegreesPerTick).floatValue();
            RockSlingSpell.KNOCKBACK_STRENGTH = read(knockbackStrength).floatValue();
        }
    }

    /**
     * 陨石：蓝耗（每 10 tick 一次）/ 单颗伤害 / 张开时长 / 出弹间隔 / 弹速 / 射程 / 下坠角 / 散布 / 爆炸 / 击退。
     */
    public static final class MeteoriteValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.IntValue voidOpeningDurationTicks;
        private final ModConfigSpec.IntValue spawnIntervalTicks;
        private final ModConfigSpec.DoubleValue flightSpeed;
        private final ModConfigSpec.DoubleValue maxRangeBlocks;
        private final ModConfigSpec.DoubleValue descentBaseAngleDegrees;
        private final ModConfigSpec.DoubleValue descentMinAngleDegrees;
        private final ModConfigSpec.DoubleValue descentMaxAngleDegrees;
        private final ModConfigSpec.DoubleValue descentJitterDegrees;
        private final ModConfigSpec.DoubleValue scatterHalfAngleDegrees;
        private final ModConfigSpec.DoubleValue explosionRadiusBlocks;
        private final ModConfigSpec.DoubleValue knockbackStrength;

        private MeteoriteValues(
                SpellBookKeys book,
                ModConfigSpec.DoubleValue damagePerSpellPower,
                ModConfigSpec.IntValue voidOpeningDurationTicks,
                ModConfigSpec.IntValue spawnIntervalTicks,
                ModConfigSpec.DoubleValue flightSpeed,
                ModConfigSpec.DoubleValue maxRangeBlocks,
                ModConfigSpec.DoubleValue descentBaseAngleDegrees,
                ModConfigSpec.DoubleValue descentMinAngleDegrees,
                ModConfigSpec.DoubleValue descentMaxAngleDegrees,
                ModConfigSpec.DoubleValue descentJitterDegrees,
                ModConfigSpec.DoubleValue scatterHalfAngleDegrees,
                ModConfigSpec.DoubleValue explosionRadiusBlocks,
                ModConfigSpec.DoubleValue knockbackStrength
        ) {
            this.book = book;
            this.damagePerSpellPower = damagePerSpellPower;
            this.voidOpeningDurationTicks = voidOpeningDurationTicks;
            this.spawnIntervalTicks = spawnIntervalTicks;
            this.flightSpeed = flightSpeed;
            this.maxRangeBlocks = maxRangeBlocks;
            this.descentBaseAngleDegrees = descentBaseAngleDegrees;
            this.descentMinAngleDegrees = descentMinAngleDegrees;
            this.descentMaxAngleDegrees = descentMaxAngleDegrees;
            this.descentJitterDegrees = descentJitterDegrees;
            this.scatterHalfAngleDegrees = scatterHalfAngleDegrees;
            this.explosionRadiusBlocks = explosionRadiusBlocks;
            this.knockbackStrength = knockbackStrength;
        }

        static MeteoriteValues create(ModConfigSpec.Builder builder) {
            builder.push("meteorite");
            MeteoriteValues values = new MeteoriteValues(
                    SpellBookKeys.define(
                            builder,
                            MeteoriteSpell.SPELL_BASE_MANA_COST,
                            MeteoriteSpell.SPELL_MANA_COST_PER_LEVEL,
                            MeteoriteSpell.SPELL_BASE_SPELL_POWER,
                            MeteoriteSpell.SPELL_SPELL_POWER_PER_LEVEL,
                            MeteoriteSpell.SPELL_CAST_TIME_TICKS
                    ),
                    ConfigSpecHelper.floating(builder, "spell_damage_per_spell_power", "单颗陨石（含落地爆炸）伤害 = 法强 × 本系数。", MeteoriteSpell.SPELL_DAMAGE_PER_SPELL_POWER, 0.0, 20.0),
                    ConfigSpecHelper.integer(builder, "void_opening_duration_ticks", "黑洞张开时长（tick），期间不落陨石。20=1 秒。", MeteoriteSpell.VOID_OPENING_DURATION_TICKS, 0, 200),
                    ConfigSpecHelper.integer(builder, "meteorite_spawn_interval_ticks", "相邻两颗陨石间隔（tick）。10=每秒 2 颗。", MeteoriteSpell.METEORITE_SPAWN_INTERVAL_TICKS, 1, 40),
                    ConfigSpecHelper.floating(builder, "projectile_flight_speed", "陨石飞行速度（方块/tick）。越大越难躲。", MeteoriteSpell.PROJECTILE_FLIGHT_SPEED, 0.05, 8.0),
                    ConfigSpecHelper.floating(builder, "projectile_max_range_blocks", "最大射程（方块）。飞过这段距离还没落地就碎裂。", MeteoriteSpell.PROJECTILE_MAX_RANGE_BLOCKS, 4.0, 512.0),
                    ConfigSpecHelper.floating(builder, "descent_base_angle_degrees", "平视时的下坠角（度，相对水平向下），视线俯角叠加其上。越大落得越近。", MeteoriteSpell.DESCENT_BASE_ANGLE_DEGREES, 0.0, 89.0),
                    ConfigSpecHelper.floating(builder, "descent_min_angle_degrees", "下坠角下限（度）。抬头时不低于它。", MeteoriteSpell.DESCENT_MIN_ANGLE_DEGREES, 1.0, 89.0),
                    ConfigSpecHelper.floating(builder, "descent_max_angle_degrees", "下坠角上限（度）。低头时不高于它。", MeteoriteSpell.DESCENT_MAX_ANGLE_DEGREES, 1.0, 89.0),
                    ConfigSpecHelper.floating(builder, "descent_jitter_degrees", "下坠角随机抖动（度，±），让落点前后错开。", MeteoriteSpell.DESCENT_JITTER_DEGREES, 0.0, 30.0),
                    ConfigSpecHelper.floating(builder, "scatter_half_angle_degrees", "左右散布半角（度）。越大落区扇面越宽。", MeteoriteSpell.SCATTER_HALF_ANGLE_DEGREES, 0.0, 60.0),
                    ConfigSpecHelper.floating(builder, "explosion_radius_blocks", "落地爆炸半径（方块）。范围内每个敌人各吃一次伤害。", MeteoriteSpell.EXPLOSION_RADIUS_BLOCKS, 0.0, 8.0),
                    ConfigSpecHelper.floating(builder, "knockback_strength", "爆炸击退强度（原版 knockback，受击退抗性削减）。0 = 不击退。", MeteoriteSpell.KNOCKBACK_STRENGTH, 0.0, 8.0)
            );
            builder.pop();
            return values;
        }

        void apply() {
            MeteoriteSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            MeteoriteSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            MeteoriteSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            MeteoriteSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            MeteoriteSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            MeteoriteSpell.SPELL_DAMAGE_PER_SPELL_POWER = read(damagePerSpellPower).floatValue();
            MeteoriteSpell.VOID_OPENING_DURATION_TICKS = read(voidOpeningDurationTicks);
            MeteoriteSpell.METEORITE_SPAWN_INTERVAL_TICKS = read(spawnIntervalTicks);
            MeteoriteSpell.PROJECTILE_FLIGHT_SPEED = read(flightSpeed).floatValue();
            MeteoriteSpell.PROJECTILE_MAX_RANGE_BLOCKS = read(maxRangeBlocks);
            MeteoriteSpell.DESCENT_BASE_ANGLE_DEGREES = read(descentBaseAngleDegrees).floatValue();
            MeteoriteSpell.DESCENT_MIN_ANGLE_DEGREES = read(descentMinAngleDegrees).floatValue();
            MeteoriteSpell.DESCENT_MAX_ANGLE_DEGREES = read(descentMaxAngleDegrees).floatValue();
            MeteoriteSpell.DESCENT_JITTER_DEGREES = read(descentJitterDegrees).floatValue();
            MeteoriteSpell.SCATTER_HALF_ANGLE_DEGREES = read(scatterHalfAngleDegrees).floatValue();
            MeteoriteSpell.EXPLOSION_RADIUS_BLOCKS = read(explosionRadiusBlocks).floatValue();
            MeteoriteSpell.KNOCKBACK_STRENGTH = read(knockbackStrength).floatValue();
        }
    }

    /**
     * 艾斯提陨石：蓝耗（每 10 tick 一次）/ 单颗伤害 / 裂缝数量与节奏 / 扇形选点 / 弹速 / 射程 / 下坠角 / 爆炸 / 击退。
     */
    public static final class AstelMeteoriteValues {
        private final SpellBookKeys book;
        private final ModConfigSpec.DoubleValue damagePerSpellPower;
        private final ModConfigSpec.IntValue castWindupTicks;
        private final ModConfigSpec.IntValue maxConcurrentRifts;
        private final ModConfigSpec.IntValue meteoritesPerRiftMin;
        private final ModConfigSpec.IntValue meteoritesPerRiftMax;
        private final ModConfigSpec.IntValue riftOpeningDurationTicks;
        private final ModConfigSpec.IntValue riftMeteoriteIntervalTicks;
        private final ModConfigSpec.IntValue riftSpawnIntervalTicks;
        private final ModConfigSpec.DoubleValue riftFanHalfAngleDegrees;
        private final ModConfigSpec.DoubleValue riftFacingSpreadFraction;
        private final ModConfigSpec.DoubleValue riftForwardMinBlocks;
        private final ModConfigSpec.DoubleValue riftForwardMaxBlocks;
        private final ModConfigSpec.DoubleValue riftHeightMinBlocks;
        private final ModConfigSpec.DoubleValue riftHeightMaxBlocks;
        private final ModConfigSpec.DoubleValue flightSpeed;
        private final ModConfigSpec.DoubleValue maxRangeBlocks;
        private final ModConfigSpec.DoubleValue descentBaseAngleDegrees;
        private final ModConfigSpec.DoubleValue descentMinAngleDegrees;
        private final ModConfigSpec.DoubleValue descentMaxAngleDegrees;
        private final ModConfigSpec.DoubleValue descentJitterDegrees;
        private final ModConfigSpec.DoubleValue meteoriteYawJitterDegrees;
        private final ModConfigSpec.DoubleValue explosionRadiusBlocks;
        private final ModConfigSpec.DoubleValue knockbackStrength;

        /** 按 toml 中出现的顺序逐项定义；调用前后由 {@link #create} 负责 push / pop。 */
        private AstelMeteoriteValues(ModConfigSpec.Builder builder) {
            this.book = SpellBookKeys.define(
                    builder,
                    AstelMeteoriteSpell.SPELL_BASE_MANA_COST,
                    AstelMeteoriteSpell.SPELL_MANA_COST_PER_LEVEL,
                    AstelMeteoriteSpell.SPELL_BASE_SPELL_POWER,
                    AstelMeteoriteSpell.SPELL_SPELL_POWER_PER_LEVEL,
                    AstelMeteoriteSpell.SPELL_CAST_TIME_TICKS
            );
            this.damagePerSpellPower = ConfigSpecHelper.floating(builder, "spell_damage_per_spell_power", "单颗陨石（含落地爆炸）伤害 = 法强 × 本系数。", AstelMeteoriteSpell.SPELL_DAMAGE_PER_SPELL_POWER, 0.0, 20.0);
            this.castWindupTicks = ConfigSpecHelper.integer(builder, "cast_windup_ticks", "起手蓄力时长（tick）：只张开第一道裂缝，不落陨石、不开其它裂缝。20=1 秒，同陨石。", AstelMeteoriteSpell.CAST_WINDUP_TICKS, 0, 200);
            this.maxConcurrentRifts = ConfigSpecHelper.integer(builder, "max_concurrent_rifts", "同时存活的虚空裂缝上限（道）。", AstelMeteoriteSpell.MAX_CONCURRENT_RIFTS, 1, 8);
            this.meteoritesPerRiftMin = ConfigSpecHelper.integer(builder, "meteorites_per_rift_min", "每道裂缝最少落几颗陨石后坍缩。", AstelMeteoriteSpell.METEORITES_PER_RIFT_MIN, 1, 10);
            this.meteoritesPerRiftMax = ConfigSpecHelper.integer(builder, "meteorites_per_rift_max", "每道裂缝最多落几颗陨石后坍缩。", AstelMeteoriteSpell.METEORITES_PER_RIFT_MAX, 1, 10);
            this.riftOpeningDurationTicks = ConfigSpecHelper.integer(builder, "rift_opening_duration_ticks", "裂缝张开时长（tick），期间不落陨石。", AstelMeteoriteSpell.RIFT_OPENING_DURATION_TICKS, 1, 100);
            this.riftMeteoriteIntervalTicks = ConfigSpecHelper.integer(builder, "rift_meteorite_interval_ticks", "同一道裂缝相邻两颗陨石的间隔（tick）。", AstelMeteoriteSpell.RIFT_METEORITE_INTERVAL_TICKS, 1, 40);
            this.riftSpawnIntervalTicks = ConfigSpecHelper.integer(builder, "rift_spawn_interval_ticks", "两次开新裂缝之间的最短间隔（tick）。", AstelMeteoriteSpell.RIFT_SPAWN_INTERVAL_TICKS, 1, 40);
            this.riftFanHalfAngleDegrees = ConfigSpecHelper.floating(builder, "rift_fan_half_angle_degrees", "裂缝选点扇形半角（度，相对施法者朝向）。越大覆盖越宽。", AstelMeteoriteSpell.RIFT_FAN_HALF_ANGLE_DEGREES, 0.0, 90.0);
            this.riftFacingSpreadFraction = ConfigSpecHelper.floating(builder, "rift_facing_spread_fraction", "裂缝朝向保留位置偏角的比例（0–1）。越小陨石越集中砸向正前方；1 = 朝向与位置一致。", AstelMeteoriteSpell.RIFT_FACING_SPREAD_FRACTION, 0.0, 1.0);
            this.riftForwardMinBlocks = ConfigSpecHelper.floating(builder, "rift_forward_min_blocks", "裂缝中心最小水平前移（方块）。", AstelMeteoriteSpell.RIFT_FORWARD_MIN_BLOCKS, 0.0, 16.0);
            this.riftForwardMaxBlocks = ConfigSpecHelper.floating(builder, "rift_forward_max_blocks", "裂缝中心最大水平前移（方块）。", AstelMeteoriteSpell.RIFT_FORWARD_MAX_BLOCKS, 0.0, 16.0);
            this.riftHeightMinBlocks = ConfigSpecHelper.floating(builder, "rift_height_min_blocks", "裂缝中心最小上抬高度（方块，相对眼睛）。", AstelMeteoriteSpell.RIFT_HEIGHT_MIN_BLOCKS, 0.0, 16.0);
            this.riftHeightMaxBlocks = ConfigSpecHelper.floating(builder, "rift_height_max_blocks", "裂缝中心最大上抬高度（方块，相对眼睛）。", AstelMeteoriteSpell.RIFT_HEIGHT_MAX_BLOCKS, 0.0, 16.0);
            this.flightSpeed = ConfigSpecHelper.floating(builder, "projectile_flight_speed", "陨石飞行速度（方块/tick）。越大越难躲。", AstelMeteoriteSpell.PROJECTILE_FLIGHT_SPEED, 0.05, 8.0);
            this.maxRangeBlocks = ConfigSpecHelper.floating(builder, "projectile_max_range_blocks", "最大射程（方块）。飞过这段距离还没落地就碎裂。", AstelMeteoriteSpell.PROJECTILE_MAX_RANGE_BLOCKS, 4.0, 512.0);
            this.descentBaseAngleDegrees = ConfigSpecHelper.floating(builder, "descent_base_angle_degrees", "平视时的下坠角（度，相对水平向下），视线俯角叠加其上。越大落得越近。", AstelMeteoriteSpell.DESCENT_BASE_ANGLE_DEGREES, 0.0, 89.0);
            this.descentMinAngleDegrees = ConfigSpecHelper.floating(builder, "descent_min_angle_degrees", "下坠角下限（度）。抬头时不低于它。", AstelMeteoriteSpell.DESCENT_MIN_ANGLE_DEGREES, 1.0, 89.0);
            this.descentMaxAngleDegrees = ConfigSpecHelper.floating(builder, "descent_max_angle_degrees", "下坠角上限（度）。低头时不高于它。", AstelMeteoriteSpell.DESCENT_MAX_ANGLE_DEGREES, 1.0, 89.0);
            this.descentJitterDegrees = ConfigSpecHelper.floating(builder, "descent_jitter_degrees", "下坠角随机抖动（度，±），让落点前后错开。", AstelMeteoriteSpell.DESCENT_JITTER_DEGREES, 0.0, 30.0);
            this.meteoriteYawJitterDegrees = ConfigSpecHelper.floating(builder, "meteorite_yaw_jitter_degrees", "单颗陨石相对所在裂缝朝向的左右随机偏转（度，±）。", AstelMeteoriteSpell.METEORITE_YAW_JITTER_DEGREES, 0.0, 45.0);
            this.explosionRadiusBlocks = ConfigSpecHelper.floating(builder, "explosion_radius_blocks", "落地爆炸半径（方块）。范围内每个敌人各吃一次伤害。", AstelMeteoriteSpell.EXPLOSION_RADIUS_BLOCKS, 0.0, 8.0);
            this.knockbackStrength = ConfigSpecHelper.floating(builder, "knockback_strength", "爆炸击退强度（原版 knockback，受击退抗性削减）。0 = 不击退。", AstelMeteoriteSpell.KNOCKBACK_STRENGTH, 0.0, 8.0);
        }

        static AstelMeteoriteValues create(ModConfigSpec.Builder builder) {
            builder.push("meteorite_of_astel");
            AstelMeteoriteValues values = new AstelMeteoriteValues(builder);
            builder.pop();
            return values;
        }

        void apply() {
            AstelMeteoriteSpell.SPELL_BASE_MANA_COST = read(book.baseManaCost);
            AstelMeteoriteSpell.SPELL_MANA_COST_PER_LEVEL = read(book.manaCostPerLevel);
            AstelMeteoriteSpell.SPELL_BASE_SPELL_POWER = read(book.baseSpellPower).floatValue();
            AstelMeteoriteSpell.SPELL_SPELL_POWER_PER_LEVEL = read(book.spellPowerPerLevel).floatValue();
            AstelMeteoriteSpell.SPELL_CAST_TIME_TICKS = read(book.castTimeTicks);
            AstelMeteoriteSpell.SPELL_DAMAGE_PER_SPELL_POWER = read(damagePerSpellPower).floatValue();
            AstelMeteoriteSpell.CAST_WINDUP_TICKS = read(castWindupTicks);
            AstelMeteoriteSpell.MAX_CONCURRENT_RIFTS = read(maxConcurrentRifts);
            AstelMeteoriteSpell.METEORITES_PER_RIFT_MIN = read(meteoritesPerRiftMin);
            AstelMeteoriteSpell.METEORITES_PER_RIFT_MAX = read(meteoritesPerRiftMax);
            AstelMeteoriteSpell.RIFT_OPENING_DURATION_TICKS = read(riftOpeningDurationTicks);
            AstelMeteoriteSpell.RIFT_METEORITE_INTERVAL_TICKS = read(riftMeteoriteIntervalTicks);
            AstelMeteoriteSpell.RIFT_SPAWN_INTERVAL_TICKS = read(riftSpawnIntervalTicks);
            AstelMeteoriteSpell.RIFT_FAN_HALF_ANGLE_DEGREES = read(riftFanHalfAngleDegrees).floatValue();
            AstelMeteoriteSpell.RIFT_FACING_SPREAD_FRACTION = read(riftFacingSpreadFraction).floatValue();
            AstelMeteoriteSpell.RIFT_FORWARD_MIN_BLOCKS = read(riftForwardMinBlocks);
            AstelMeteoriteSpell.RIFT_FORWARD_MAX_BLOCKS = read(riftForwardMaxBlocks);
            AstelMeteoriteSpell.RIFT_HEIGHT_MIN_BLOCKS = read(riftHeightMinBlocks);
            AstelMeteoriteSpell.RIFT_HEIGHT_MAX_BLOCKS = read(riftHeightMaxBlocks);
            AstelMeteoriteSpell.PROJECTILE_FLIGHT_SPEED = read(flightSpeed).floatValue();
            AstelMeteoriteSpell.PROJECTILE_MAX_RANGE_BLOCKS = read(maxRangeBlocks);
            AstelMeteoriteSpell.DESCENT_BASE_ANGLE_DEGREES = read(descentBaseAngleDegrees).floatValue();
            AstelMeteoriteSpell.DESCENT_MIN_ANGLE_DEGREES = read(descentMinAngleDegrees).floatValue();
            AstelMeteoriteSpell.DESCENT_MAX_ANGLE_DEGREES = read(descentMaxAngleDegrees).floatValue();
            AstelMeteoriteSpell.DESCENT_JITTER_DEGREES = read(descentJitterDegrees).floatValue();
            AstelMeteoriteSpell.METEORITE_YAW_JITTER_DEGREES = read(meteoriteYawJitterDegrees).floatValue();
            AstelMeteoriteSpell.EXPLOSION_RADIUS_BLOCKS = read(explosionRadiusBlocks).floatValue();
            AstelMeteoriteSpell.KNOCKBACK_STRENGTH = read(knockbackStrength).floatValue();
        }
    }
}
