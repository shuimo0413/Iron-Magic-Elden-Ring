package com.eldenring.spells.spell.cyanGlintstone;

import com.eldenring.spells.spell.base.EldenRingAbstractSpell;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.entity.SpiralShardProjectile;
import com.eldenring.spells.registry.ModSchools;
import com.eldenring.spells.sigil.AcademySigilFx;
import com.eldenring.spells.spell.helper.GlintstoneCastHelper;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;
import com.eldenring.spells.entity.GlintstoneTrailStyle;

/**
 * 旋飞魔砾（Spiral Shard）：瞬时射出一对沿欧拉双螺旋互旋的辉石彗星。
 * <p>
 * 表面上像两发，世界里其实只有<strong>一个</strong> {@link SpiralShardProjectile}：
 * 实体沿中心轴弱追踪前进，渲染 / 碰撞在轴两侧各画一股螺旋。
 * 这样两股永远同步、不会因网络不同步拧成麻花。
 * <p>
 * 可穿透有限个实体（次数见 {@link #PROJECTILE_MAX_ENTITY_HITS}），法术书用 {@code Pierce ×N} 提示。
 * 螺旋半径、角速度、穿透次数改 {@link SpiralShardSpell}。
 */
public class SpiralShardSpell extends EldenRingAbstractSpell {

    // —— 玩法/视觉数字（toml 只覆盖玩法字段）——
    // -------------------------------------------------------------------------
        // 弹道飞行与弱追踪（作用在螺旋中心轴上）
        // -------------------------------------------------------------------------

        /**
         * 中心轴前进速度（方块/tick）。
         * 调大 → 螺旋整体冲得更快，双星轨迹更被拉长；调小 → 螺旋更密、更易看清互旋。
         */
        public static float PROJECTILE_FLIGHT_SPEED = 0.95f;

        /** 索敌半径（方块）。 */
        public static double PROJECTILE_TRACKING_RANGE_BLOCKS = 22.0;

    /**
     * 最大射程（方块，按飞行路径长度）。飞满后直接消失。
     * 须 ≤ 300 tick × 弹速（铁魔法硬寿命）。调小 → 落空弹道更早消失。
     */
    public static double PROJECTILE_MAX_RANGE_BLOCKS = 128.0;


        /**
         * 每 tick 最大转向（度）。弱追踪：只缓缓弯中心轴，保持双螺旋外形。
         * 调大 → 更容易拐弯；调小 → 更接近直飞螺旋。
         */
        public static float PROJECTILE_MAX_TURN_ANGLE_DEGREES_PER_TICK = 2.0f;

        /** 出手后直飞、不追踪的 tick 数。 */
        public static int PROJECTILE_TRACKING_START_DELAY_TICKS = 4;

        /** 索敌锥半角（度）。 */
        public static float PROJECTILE_TRACKING_ACQUIRE_CONE_HALF_ANGLE_DEGREES = 35.0f;

        public static double PROJECTILE_SPAWN_FORWARD_OFFSET_BLOCKS = 0.40;
        public static double PROJECTILE_MINIMUM_SPEED_FOR_HOMING = 1.0e-4;
        public static double PROJECTILE_DIRECTION_ALIGN_EPSILON_RADIANS = 1.0e-5;

        /**
         * 实体穿透次数：每次命中敌人消耗 1 次，可重复命中同一目标；撞方块仍直接销毁。
         * <p>
         * 实现写入铁魔法 {@code pierceLevel = 本值 - 1}：命中时若剩余 &gt;0 则减 1 续飞，
         * 剩余为 0 时本命中结算后销毁，故 {@code 7} = 整段飞行最多结算 7 次实体伤害。
         * 调大 → 穿透更久；调小 → 更快消散。
         */
        public static int PROJECTILE_MAX_ENTITY_HITS = 14;

        /**
         * 彗星命中判定相对目标碰撞箱的外扩（方块）。
         * 调大 → 更容易在螺旋扫过时连续挂上目标；调小 → 更挑准心。
         */
        public static float PROJECTILE_HIT_INFLATION_BLOCKS = 0.55f;

        // -------------------------------------------------------------------------
        // 欧拉双螺旋（两颗彗星相对中心轴）
        // -------------------------------------------------------------------------

        /**
         * 螺旋半径（方块）：彗星到中心轴的距离。
         * 调大 → 两条轨迹分得更开；调小 → 更贴轴、像拧成一股。
         */
        public static double SPIRAL_ORBIT_RADIUS_BLOCKS = 0.65;

        /**
         * 绕轴角速度（度/tick），对应欧拉相位 θ。
         * 调大 → 互旋更快、螺旋更密；调小 → 大螺距、旋转更慢。
         */
        public static float SPIRAL_ANGULAR_SPEED_DEGREES_PER_TICK = 28.0f;

        /**
         * 出手后螺旋半径从 0 涨到满值的 tick 数，避免出生点两星重叠穿模。
         * 调大 → 展开更慢；0 = 立刻满半径。
         */
        public static int SPIRAL_RADIUS_RAMP_TICKS = 3;

        // -------------------------------------------------------------------------
        // 彗星头视觉（单颗略小于魔砾，强调「双星」）
        // -------------------------------------------------------------------------

        public static float COMET_HEAD_BODY_SCALE = 0.34f;
        public static float COMET_HEAD_GLOW_SCALE = 0.78f;
        public static float COMET_HEAD_GLOW_PULSE_AMPLITUDE = 0.075f;
        public static float COMET_HEAD_GLOW_SPIN_DEGREES_PER_TICK = 24.0f;

        public static float COMET_HEAD_CORE_RED = 0.18f;
        public static float COMET_HEAD_CORE_GREEN = 0.90f;
        public static float COMET_HEAD_CORE_BLUE = 1.0f;

        public static float COMET_HEAD_GLOW_RED = 0.14f;
        public static float COMET_HEAD_GLOW_GREEN = 0.92f;
        public static float COMET_HEAD_GLOW_BLUE = 1.0f;
        public static float COMET_HEAD_GLOW_ALPHA = 0.86f;

        /**
         * 旋飞魔砾单颗曲线光轨：每条最多保留约 32 方块 / 64 点，完整展现双螺旋。
         */
        public static com.eldenring.spells.entity.GlintstoneTrailStyle TRAIL_STYLE =
                new com.eldenring.spells.entity.GlintstoneTrailStyle(32.0, 0.050f, 0.012f, 0.26f, 0.08f, 64);

        /** 拖尾点缀强度倍率；不影响几何光束长宽。 */
        public static float TRAIL_PARTICLE_INTENSITY = 0.70f;
        public static float IMPACT_PARTICLE_INTENSITY = 1.15f;
        public static float CAST_BURST_PARTICLE_INTENSITY = 1.1f;

        // -------------------------------------------------------------------------
        // 法术数值
        // -------------------------------------------------------------------------

        public static int SPELL_BASE_MANA_COST = 23;
        public static int SPELL_MANA_COST_PER_LEVEL = 3;
        public static float SPELL_BASE_SPELL_POWER = 6;
        public static float SPELL_SPELL_POWER_PER_LEVEL = 1;
        public static int SPELL_CAST_TIME_TICKS = 0;
        public static double SPELL_COOLDOWN_SECONDS = 2.0;
        /** 最大等级种子（数值表）；运行时还可被铁魔法 JSON 覆盖。 */
        public static int SPELL_MAX_LEVEL = 7;

        /**
         * 命中伤害系数（任一彗星命中即结算并销毁整对）。
         * 最终伤害 = spellPower × 本系数。
         */
        public static float SPELL_DAMAGE_PER_SPELL_POWER = 1.0f;

        public static double SPELL_CAST_BURST_FORWARD_OFFSET_BLOCKS = 0.60;

    /** 注册 ID：{@code iss_elden_ring:spiral_shard}。 */
    private final ResourceLocation spellResourceLocation =
            new ResourceLocation(EldenRingSpellsMod.MOD_ID, "spiral_shard");

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.RARE)
            .setSchoolResource(ModSchools.GLINTSTONE_RESOURCE)
            .setMaxLevel(SpiralShardSpell.SPELL_MAX_LEVEL)
            .setCooldownSeconds(SpiralShardSpell.SPELL_COOLDOWN_SECONDS)
            .build();

    public SpiralShardSpell() {
        this.manaCostPerLevel = SpiralShardSpell.SPELL_MANA_COST_PER_LEVEL;
        this.baseSpellPower = Math.round(SpiralShardSpell.SPELL_BASE_SPELL_POWER);
        this.spellPowerPerLevel = Math.round(SpiralShardSpell.SPELL_SPELL_POWER_PER_LEVEL);
        this.castTime = SpiralShardSpell.SPELL_CAST_TIME_TICKS;
        this.baseManaCost = SpiralShardSpell.SPELL_BASE_MANA_COST;
    }

    /**
     * 法术书：单次命中伤害 + 最多可穿透的实体数。
     * 「Pierce」沿用铁魔法玩家熟悉的穿透措辞；数字来自本类字段，不是随等级涨。
     */
    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable(
                        "ui.irons_spellbooks.damage",
                        Utils.stringTruncation(getDamageAmount(spellLevel, caster), 2)
                ),
                Component.literal("Pierce ×" + SpiralShardSpell.PROJECTILE_MAX_ENTITY_HITS)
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

    @Override
    public ResourceLocation getSpellResource() {
        return spellResourceLocation;
    }

    /**
     * 只生成一发螺旋实体。双股视觉与穿透计数都在 {@link SpiralShardProjectile} 内部，
     * 不要在这里循环 spawn 两次，否则两发会各自追踪、螺旋对不齐。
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
            AcademySigilFx.spawnAboveHead(level, castingEntity);
            GlintstoneCastHelper.spawnAlongLook(
                    level,
                    castingEntity,
                    SpiralShardProjectile::new,
                    SpiralShardSpell.PROJECTILE_SPAWN_FORWARD_OFFSET_BLOCKS,
                    SpiralShardSpell.SPELL_CAST_BURST_FORWARD_OFFSET_BLOCKS,
                    SpiralShardSpell.CAST_BURST_PARTICLE_INTENSITY,
                    getDamageAmount(spellLevel, castingEntity),
                    castingEntity.getLookAngle(),
                    true
            );
        }
        super.onCast(level, spellLevel, castingEntity, castSource, playerMagicData);
    }

    private float getDamageAmount(int spellLevel, LivingEntity castingEntity) {
        return damageFromTableAttack(SpiralShardSpell.SPELL_BASE_SPELL_POWER, SpiralShardSpell.SPELL_SPELL_POWER_PER_LEVEL, spellLevel, castingEntity, SpiralShardSpell.SPELL_DAMAGE_PER_SPELL_POWER);
    }
}
