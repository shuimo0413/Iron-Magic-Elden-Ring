package com.eldenring.spells.registry;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.item.physick.tears.FirePiercingTear;
import com.eldenring.spells.item.physick.tears.HolyPiercingTear;
import com.eldenring.spells.item.physick.tears.LightningPiercingTear;
import com.eldenring.spells.spell.cyanGlintstone.TerraMagicaSpell;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.effect.MagicMobEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 本模组 MobEffect 注册入口。
 * <p>
 * 带属性加成的效果：数值与修饰符 id 写在各自来源类（露滴 / 法术），这里只做挂载。
 * 不要把不同来源的常量互相借用。
 * <p>
 * 末位 {@code cast()} 不能省：铁魔法 1.20.1 给 {@code MagicMobEffect} 加了
 * {@code IBackwardsAttributeCompatMobEffect} 兼容接口，其
 * {@code addAttributeModifier(Supplier&lt;Attribute&gt;, ResourceLocation, double, Operation)}
 * 返回的是接口本身而不是 {@link MobEffect}；{@code cast()} 才把结果转回效果对象。
 */
public final class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, EldenRingSpellsMod.MOD_ID);

    // —— 法术效果 ——

    /** 魔力护盾标记效果：容量与实体引用另存在 {@link com.eldenring.spells.spell.data.MagicShieldData}。 */
    public static final RegistryObject<MobEffect> MAGIC_SHIELD =
            MOB_EFFECTS.register("magic_shield",
                    () -> new MagicMobEffect(MobEffectCategory.BENEFICIAL, 0x39DDEB));

    /**
     * 属性修饰符固定 id（不是效果注册 id）。
     * 同 id 的 {@link AttributeModifier} 会替换而非相加。
     */
    public static final ResourceLocation TERRA_MAGICA_ATTRIBUTE_MODIFIER_ID =
            new ResourceLocation(EldenRingSpellsMod.MOD_ID, "mobeffect_terra_magica");

    /**
     * 魔法之境：全局法术强度 +30%（{@link AttributeRegistry#SPELL_POWER}）。
     * 颜色取辉石青，方便 HUD 图标描边。
     */
    public static final RegistryObject<MobEffect> TERRA_MAGICA =
            MOB_EFFECTS.register("terra_magica", () ->
                    new MagicMobEffect(MobEffectCategory.BENEFICIAL, 0x3EE8F0)
                            .addAttributeModifier(
                                    AttributeRegistry.SPELL_POWER,
                                    TERRA_MAGICA_ATTRIBUTE_MODIFIER_ID,
                                    TerraMagicaSpell.SPELL_POWER_BONUS_MULTIPLIED_TOTAL,
                                    AttributeModifier.Operation.MULTIPLY_TOTAL
                            )
                            .cast()
            );

    // —— 灵药露滴效果（常量在各自 Tear 类）——

    /**
     * 灵药-蓝秘密：标记型，无属性修饰符。
     * 免蓝耗逻辑见 {@link com.eldenring.spells.spell.cost.SpellManaCostCalculator}。
     */
    public static final RegistryObject<MobEffect> BLUE_SECRET =
            MOB_EFFECTS.register("blue_secret",
                    () -> new MagicMobEffect(MobEffectCategory.BENEFICIAL, 0x2F5BFF));

    /**
     * 灵药-带火刺破：火学派强度加成（数值 / 修饰符 id 全部来自 {@link FirePiercingTear}）。
     */
    public static final RegistryObject<MobEffect> FIRE_PIERCING =
            MOB_EFFECTS.register("fire_piercing", () ->
                    new MagicMobEffect(MobEffectCategory.BENEFICIAL, 0xFF6A2A)
                            .addAttributeModifier(
                                    AttributeRegistry.FIRE_SPELL_POWER,
                                    FirePiercingTear.FIRE_SPELL_POWER_MODIFIER_ID,
                                    FirePiercingTear.FIRE_SPELL_POWER_BONUS_MULTIPLIED_TOTAL,
                                    AttributeModifier.Operation.MULTIPLY_TOTAL
                            )
                            .cast()
            );

    /**
     * 灵药-带雷刺破：雷学派强度加成（数值 / 修饰符 id 全部来自 {@link LightningPiercingTear}）。
     */
    public static final RegistryObject<MobEffect> LIGHTNING_PIERCING =
            MOB_EFFECTS.register("lightning_piercing", () ->
                    new MagicMobEffect(MobEffectCategory.BENEFICIAL, 0x5EC8FF)
                            .addAttributeModifier(
                                    AttributeRegistry.LIGHTNING_SPELL_POWER,
                                    LightningPiercingTear.LIGHTNING_SPELL_POWER_MODIFIER_ID,
                                    LightningPiercingTear.LIGHTNING_SPELL_POWER_BONUS_MULTIPLIED_TOTAL,
                                    AttributeModifier.Operation.MULTIPLY_TOTAL
                            )
                            .cast()
            );

    /**
     * 灵药-带圣刺破：圣学派强度加成（数值 / 修饰符 id 全部来自 {@link HolyPiercingTear}）。
     */
    public static final RegistryObject<MobEffect> HOLY_PIERCING =
            MOB_EFFECTS.register("holy_piercing", () ->
                    new MagicMobEffect(MobEffectCategory.BENEFICIAL, 0xFFD700)
                            .addAttributeModifier(
                                    AttributeRegistry.HOLY_SPELL_POWER,
                                    HolyPiercingTear.HOLY_SPELL_POWER_MODIFIER_ID,
                                    HolyPiercingTear.HOLY_SPELL_POWER_BONUS_MULTIPLIED_TOTAL,
                                    AttributeModifier.Operation.MULTIPLY_TOTAL
                            )
                            .cast()
            );

    private ModEffects() {
    }

    public static void register(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
    }
}
