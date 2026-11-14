package com.eldenring.spells;

import com.eldenring.spells.entity.MagicShieldEntity;
import com.eldenring.spells.registry.*;
import com.eldenring.spells.recipe.GlintstoneScrollRecipes;
import com.eldenring.spells.spell.MagicShieldSpell;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(EldenRingSpellsMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MagicShieldTests {
    private static LivingEntity target(GameTestHelper helper) {
        var owner = helper.spawn(EntityType.COW, new BlockPos(1, 2, 1));
        owner.setNoAi(true);
        owner.setNoGravity(true);
        return owner;
    }
    private static MagicShieldEntity grant(LivingEntity owner) {
        var shield = new MagicShieldEntity(owner.level(), owner);
        shield.refresh(5);
        owner.level().addFreshEntity(shield);
        owner.getData(ModAttachments.MAGIC_SHIELD).entity = shield;
        owner.addEffect(new MobEffectInstance(ModEffects.MAGIC_SHIELD, 600));
        return shield;
    }
    private static void close(GameTestHelper h, float actual, float expected, String label) {
        h.assertTrue(Math.abs(actual - expected) < 0.001, label + ": " + actual + " != " + expected);
    }
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void hitDirectionDoesNotChangeAbsorption(GameTestHelper h) {
        var owner = target(h);
        var shield = grant(owner);
        close(h, shield.absorb(2, owner.position().add(3, 0, 0)), 0, "east hit absorbed");
        close(h, shield.hitAngle(), 90, "east visual direction");
        close(h, shield.capacity(), 7, "direction has no damage multiplier");
        close(h, shield.absorb(2, owner.position().add(0, 0, -3)), 0, "north hit absorbed");
        close(h, Math.abs(shield.hitAngle()), 180, "north visual direction");
        close(h, shield.capacity(), 5, "shared pool remains unchanged by direction");
        shield.absorb(1, null);
        close(h, shield.hitAngle(), -1000, "environmental damage has no invented direction");
        shield.refresh(5);
        close(h, shield.capacity(), 9, "refresh resets capacity");
        close(h, shield.flash(0), 0, "refresh clears hit animation");
        h.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void absorbsAndOverflows(GameTestHelper h) {
        var owner = target(h);
        var shield = grant(owner);
        float health = owner.getHealth();
        owner.hurt(owner.damageSources().generic(), 8);
        close(h, owner.getHealth(), health, "first hit absorbed");
        close(h, shield.capacity(), 1, "shared capacity consumed once");
        owner.invulnerableTime = 0;
        owner.hurt(owner.damageSources().generic(), 7);
        close(h, owner.getHealth(), health - 6, "overflow reaches health");
        h.assertTrue(shield.isRemoved() && !owner.hasEffect(ModEffects.MAGIC_SHIELD), "break removes shield and buff");
        h.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void resistanceAndAbsorptionOrder(GameTestHelper h) {
        var owner = target(h);
        var shield = grant(owner);
        float health = owner.getHealth();
        owner.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 100, 0));
        owner.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.ABSORPTION, 100, 0));
        close(h, owner.getAbsorptionAmount(), 4, "absorption effect grants four golden hearts");
        // 抗性 I：10 → 约 8。容量 9 时本击不破盾，金色吸收心不动。
        owner.hurt(owner.damageSources().generic(), 10);
        close(h, owner.getHealth(), health, "first mitigated hit fully absorbed by shield");
        close(h, owner.getAbsorptionAmount(), 4, "golden hearts wait until shield overflows");
        close(h, shield.capacity(), 1, "capacity counts post-armor damage");
        h.assertTrue(owner.hasEffect(ModEffects.MAGIC_SHIELD), "buff remains while capacity remains");
        owner.invulnerableTime = 0;
        // 再挨一刀减伤后约 8：挡 1 破盾，溢出 7 → 金色心吃 4，生命扣 3。
        owner.hurt(owner.damageSources().generic(), 10);
        close(h, owner.getAbsorptionAmount(), 0, "golden hearts absorb overflow after the shield");
        close(h, owner.getHealth(), health - 3, "remainder reaches health");
        h.assertTrue(!owner.hasEffect(ModEffects.MAGIC_SHIELD), "buff ends after labeled total damage");
        close(h, shield.capacity(), 0, "capacity emptied on break");
        h.succeed();
    }

    /** 标注容量 5：累计受到 5 点（减伤后）即破盾；完全吸收时清无敌帧，连击都会扣容量。 */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void labeledCapacityBreaksAfterTotalReceived(GameTestHelper h) {
        var owner = target(h);
        var shield = new MagicShieldEntity(owner.level(), owner);
        shield.refresh(1);
        owner.level().addFreshEntity(shield);
        owner.getData(ModAttachments.MAGIC_SHIELD).entity = shield;
        owner.addEffect(new MobEffectInstance(ModEffects.MAGIC_SHIELD, 600));
        close(h, shield.capacity(), 5, "level-1 labeled capacity");
        float health = owner.getHealth();
        owner.hurt(owner.damageSources().generic(), 2);
        close(h, shield.capacity(), 3, "first 2 points counted");
        // 故意不手动清 invulnerableTime：完全吸收时应由事件清掉，否则第二下进不了 Pre。
        owner.hurt(owner.damageSources().generic(), 3);
        close(h, owner.getHealth(), health, "total 5 absorbed with no HP loss");
        h.assertTrue(shield.isRemoved() && !owner.hasEffect(ModEffects.MAGIC_SHIELD),
                "exactly labeled total breaks shield and buff");
        h.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void refreshRecipeAndExpiry(GameTestHelper h) {
        var owner = target(h);
        var shield = grant(owner);
        shield.absorb(8);
        ModSpells.MAGIC_SHIELD.get().onCast(owner.level(), 5, owner, CastSource.SPELLBOOK, new MagicData());
        h.assertTrue(owner.getData(ModAttachments.MAGIC_SHIELD).entity == shield, "recast reuses one shield");
        close(h, shield.capacity(), MagicShieldSpell.capacity(5), "recast resets rather than adds capacity");
        h.assertTrue(GlintstoneScrollRecipes.matchesFocus(ModSpells.MAGIC_SHIELD.get(), new ItemStack(ModItems.CYAN_GLINTSTONE_SHARD.get())), "cyan focus accepted");
        h.assertTrue(!GlintstoneScrollRecipes.matchesFocus(ModSpells.MAGIC_SHIELD.get(), new ItemStack(Items.SHIELD)), "physical shield is not crafting material");
        h.assertTrue(!GlintstoneScrollRecipes.matchesFocus(ModSpells.MAGIC_SHIELD.get(), new ItemStack(ModItems.ORIGIN_GLINTSTONE.get())), "origin focus rejected");
        // Explicitly remove the longer instance so the one-tick test effect replaces it.
        owner.removeEffect(ModEffects.MAGIC_SHIELD);
        owner.addEffect(new MobEffectInstance(ModEffects.MAGIC_SHIELD, 1));
        h.runAfterDelay(3, () -> {
            h.assertTrue(shield.isRemoved(), "expired effect removes visual anchor");
            h.succeed();
        });
    }
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void voidIsNotAbsorbed(GameTestHelper h) {
        var owner = target(h);
        var shield = grant(owner);
        float health = owner.getHealth();
        owner.hurt(owner.damageSources().fellOutOfWorld(), 4);
        close(h, shield.capacity(), 9, "void does not consume shield");
        close(h, owner.getHealth(), health - 4, "void still damages owner");
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void fiveTiersAndInk(GameTestHelper h) {
        // Dedicated GameTests have no player login to trigger Iron's config synchronization.
        io.redspace.ironsspellbooks.api.config.SpellConfigManager.onDatapackSync(
                new net.neoforged.neoforge.event.OnDatapackSyncEvent(h.getLevel().getServer().getPlayerList(), null));
        var spell = ModSpells.MAGIC_SHIELD.get();
        var focus = new ItemStack(ModItems.CYAN_GLINTSTONE_SHARD.get());
        // 稀有度走铁魔法默认档位：初始稀有，1～2 级稀有、3 级史诗、4～5 级传说。
        var rarities = new SpellRarity[]{SpellRarity.RARE, SpellRarity.RARE, SpellRarity.EPIC, SpellRarity.LEGENDARY, SpellRarity.LEGENDARY};
        int[] mana = {25, 28, 31, 34, 37};
        h.assertTrue(spell.getMaxLevel() == 5, "five levels: " + spell.getMaxLevel());
        h.assertTrue(spell.getSpellCooldown() == 500, "twenty-five-second base cooldown: " + spell.getSpellCooldown());
        h.assertTrue(spell.getRarity(1) == SpellRarity.RARE, "level 1 starts at rare");
        for (int i = 0; i < 5; i++) {
            int level = i + 1;
            h.assertTrue(spell.getRarity(level) == rarities[i], "level rarity follows iron's default brackets");
            close(h, spell.getManaCost(level), mana[i], "level mana cost");
            var owner = target(h);
            spell.onCast(owner.level(), level, owner, CastSource.SPELLBOOK, new MagicData());
            var shield = owner.getData(ModAttachments.MAGIC_SHIELD).entity;
            close(h, shield.capacity(), 5 + i, "level shield capacity");
            h.assertTrue(owner.getEffect(ModEffects.MAGIC_SHIELD).getDuration() == 400 + i * 100, "level lifetime");
            h.assertTrue(owner.getEffect(ModEffects.MAGIC_SHIELD).getAmplifier() == i, "buff displays level");
        }
        // 墨水映射沿用铁魔法默认：稀有墨水→1 级、史诗墨水→3 级、传说墨水→4 级；普通/罕见墨水不可抄。
        h.assertTrue(spell.getMinLevelForRarity(SpellRarity.RARE) == 1, "rare ink maps to level 1");
        h.assertTrue(spell.getMinLevelForRarity(SpellRarity.EPIC) == 3, "epic ink maps to level 3");
        h.assertTrue(spell.getMinLevelForRarity(SpellRarity.LEGENDARY) == 4, "legendary ink maps to level 4");
        h.assertTrue(spell.getMinLevelForRarity(SpellRarity.COMMON) == 0 && spell.getMinLevelForRarity(SpellRarity.UNCOMMON) == 0,
                "common and uncommon ink cannot craft");
        h.assertTrue(GlintstoneScrollRecipes.matchesCrafting(spell, focus, new ItemStack(ItemRegistry.INK_RARE.get())), "rare ink accepted");
        h.assertTrue(GlintstoneScrollRecipes.matchesCrafting(spell, focus, new ItemStack(ItemRegistry.INK_EPIC.get())), "epic ink accepted");
        h.assertTrue(GlintstoneScrollRecipes.matchesCrafting(spell, focus, new ItemStack(ItemRegistry.INK_LEGENDARY.get())), "legendary ink accepted");
        h.assertTrue(!GlintstoneScrollRecipes.matchesCrafting(spell, focus, new ItemStack(ItemRegistry.INK_COMMON.get())), "common ink rejected");
        h.assertTrue(!GlintstoneScrollRecipes.matchesCrafting(spell, focus, new ItemStack(ItemRegistry.INK_UNCOMMON.get())), "uncommon ink rejected");
        h.assertTrue(!GlintstoneScrollRecipes.matchesCrafting(spell, focus, new ItemStack(Items.INK_SAC)), "ordinary ink sac cannot bypass magic ink cost");
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void upgradesAndRejectsDowngrade(GameTestHelper h) {
        var spell = ModSpells.MAGIC_SHIELD.get();
        var owner = target(h);
        var data = new MagicData();
        spell.onCast(owner.level(), 1, owner, CastSource.SPELLBOOK, data);
        var shield = owner.getData(ModAttachments.MAGIC_SHIELD).entity;
        shield.absorb(2);
        spell.onCast(owner.level(), 2, owner, CastSource.SPELLBOOK, data);
        h.assertTrue(owner.getData(ModAttachments.MAGIC_SHIELD).entity == shield, "upgrade reuses entity");
        close(h, shield.capacity(), 6, "upgrade replaces rather than adds capacity");
        shield.absorb(3);
        h.assertTrue(!spell.checkPreCastConditions(owner.level(), 1, owner, data), "downgrade rejected before payment");
        spell.onCast(owner.level(), 1, owner, CastSource.SPELLBOOK, data);
        close(h, shield.capacity(), 3, "direct low-level casts cannot restore higher shield");
        h.assertTrue(shield.spellLevel() == 2, "higher tier preserved");
        spell.onCast(owner.level(), 2, owner, CastSource.SPELLBOOK, data);
        close(h, shield.capacity(), 6, "same-tier refresh resets pool");
        spell.onCast(owner.level(), 5, owner, CastSource.SPELLBOOK, data);
        close(h, shield.capacity(), 9, "legendary replaces epic");
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void acquisitionTiers(GameTestHelper h) {
        io.redspace.ironsspellbooks.api.config.SpellConfigManager.onDatapackSync(
                new net.neoforged.neoforge.event.OnDatapackSyncEvent(h.getLevel().getServer().getPlayerList(), null));
        var spell = ModSpells.MAGIC_SHIELD.get();
        h.assertTrue(!spell.allowLooting(), "generic loot must not bypass tiered reward tables");
        // 护盾卷轴不进奖励箱，只由卷轴锻造台（品质墨水）与观星者出售；这里防止有人再塞回表里。
        String[] tables = {"reward_common", "reward_rare", "reward_epic"};
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(h.getLevel())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, h.absoluteVec(new net.minecraft.world.phys.Vec3(1, 2, 1)))
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        for (String name : tables) {
            var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(EldenRingSpellsMod.MOD_ID, "chests/" + name));
            var table = h.getLevel().getServer().reloadableRegistries().getLootTable(key);
            for (int sample = 1; sample <= 300; sample++) {
                for (var stack : table.getRandomItems(params, sample * 7919L)) {
                    if (!io.redspace.ironsspellbooks.api.spells.ISpellContainer.isSpellContainer(stack)) continue;
                    var entry = io.redspace.ironsspellbooks.api.spells.ISpellContainer.get(stack).getSpellAtIndex(0);
                    h.assertTrue(entry.getSpell() != spell, "shield scroll must not come from chests/" + name);
                }
            }
        }
        int sales = 0;
        for (int sample = 0; sample < 100; sample++) {
            var offers = com.eldenring.spells.entity.astrologer.AstrologerTrades.createOffers(net.minecraft.util.RandomSource.create(sample * 7919L), false);
            for (var offer : offers) {
                var stack = offer.getResult();
                if (!io.redspace.ironsspellbooks.api.spells.ISpellContainer.isSpellContainer(stack)) continue;
                var entry = io.redspace.ironsspellbooks.api.spells.ISpellContainer.get(stack).getSpellAtIndex(0);
                if (entry.getSpell() != spell) continue;
                sales++;
                h.assertTrue(entry.getLevel() == 1 && offer.getMaxUses() == 1, "merchant only sells limited level-1 shield");
                h.assertTrue(offer.getCostA().getCount() >= 8 && offer.getCostA().getCount() <= 12, "level-1 shield emerald price");
            }
        }
        h.assertTrue(sales > 0 && sales < 100, "merchant shield is available but not guaranteed");
        h.succeed();
    }
}
