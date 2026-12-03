package com.eldenring.spells;

import com.eldenring.spells.recipe.EquipmentUpgradeRecipe;
import com.eldenring.spells.item.AzurStaffBalance;
import com.eldenring.spells.network.AzurStaffSettingsPayload;
import com.eldenring.spells.registry.ModAttributes;
import com.eldenring.spells.registry.ModItems;
import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.spell.cost.SpellManaCostPolicyTest;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.ISpellContainerMutable;
import io.redspace.ironsspellbooks.item.SpellBook;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 独立 GameTestServer 使用的回归测试，不进入发布 JAR。 */
@GameTestHolder(EldenRingSpellsMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EquipmentProgressionTests {
    private EquipmentProgressionTests() {
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void pureManaCostBoundaries(GameTestHelper helper) {
        SpellManaCostPolicyTest.main(new String[0]);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void expandedBookUpgradePreservesData(GameTestHelper helper) {
        ItemStack source = new ItemStack(ModItems.STAR_CODEX.get());
        source.set(DataComponents.CUSTOM_NAME, Component.literal("Expanded personal spellbook"));
        source.set(DataComponents.REPAIR_COST, 7);
        ISpellContainerMutable spells = ISpellContainer.create(14, true, true).mutableCopy();
        spells.setImproved(true);
        helper.assertTrue(spells.addSpellAtIndex(ModSpells.GLINTSTONE_PEBBLE.get(), 1, 0, false), "first slot initialized");
        helper.assertTrue(spells.addSpellAtIndex(ModSpells.STARS_OF_RUIN.get(), 1, 13, true), "last slot initialized");
        ISpellContainer.set(source, spells.toImmutable());
        EquipmentUpgradeRecipe recipe = recipe(helper, "origin_codex");
        SmithingRecipeInput input = new SmithingRecipeInput(item("irons_spellbooks:legendary_ink"), source,
                new ItemStack(ModItems.ORIGIN_CRYSTAL.get()));
        helper.assertTrue(recipe.matches(input, helper.getLevel()), "registered recipe matches ingredients");
        ItemStack output = recipe.assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(output.is(ModItems.ORIGIN_CODEX.get()), "upgraded item type");
        ISpellContainer result = ISpellContainer.get(output);
        helper.assertTrue(result.getMaxSpellCount() == 14, "expanded capacity retained");
        helper.assertTrue(result.isImproved(), "slot-upgrade marker retained");
        helper.assertTrue(result.getActiveSpellCount() == 2, "all spells retained");
        helper.assertTrue(result.getSpellAtIndex(13).getSpell() == ModSpells.STARS_OF_RUIN.get(), "high-index spell retained");
        helper.assertTrue(result.getSpellAtIndex(13).isLocked(), "locked spell retained");
        helper.assertValueEqual(output.get(DataComponents.CUSTOM_NAME), source.get(DataComponents.CUSTOM_NAME), "custom name");
        helper.assertTrue(output.getOrDefault(DataComponents.REPAIR_COST, 0) == 7, "component patch preserved");
        ISpellContainerMutable changedOutput = result.mutableCopy();
        changedOutput.removeSpellAtIndex(13);
        ISpellContainer.set(output, changedOutput.toImmutable());
        helper.assertTrue(ISpellContainer.get(source).getActiveSpellCount() == 2, "input container not aliased or mutated");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void defaultBookCapacityAndWrongIngredient(GameTestHelper helper) {
        ItemStack base = new ItemStack(ModItems.STAR_CODEX.get());
        ((SpellBook) base.getItem()).initializeSpellContainer(base);
        EquipmentUpgradeRecipe recipe = recipe(helper, "origin_codex");
        SmithingRecipeInput input = new SmithingRecipeInput(item("irons_spellbooks:legendary_ink"), base,
                new ItemStack(ModItems.ORIGIN_CRYSTAL.get()));
        ItemStack output = recipe.assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(ISpellContainer.get(output).getMaxSpellCount() == ((SpellBook) output.getItem()).getMaxSpellSlots(),
                "unexpanded book receives target capacity");
        helper.assertFalse(recipe.matches(new SmithingRecipeInput(input.template(), base, new ItemStack(Items.DIRT)),
                helper.getLevel()), "wrong addition is rejected");
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(id("star_codex")).isPresent(), "star recipe loaded");
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(id("astrologer_staff")).isPresent(), "staff crafting loaded");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void azurStaffCraftingRecipeLoaded(GameTestHelper helper) {
        // 亚兹勒杖已改为工作台合成（不再走锻造 equipment_upgrade），只校验配方已注册。
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(id("azur_glintstone_staff")).isPresent(),
                "azur staff crafting loaded");
        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(id("astrologer_staff")).isPresent(),
                "astrologer staff crafting loaded");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void equipmentRecipeNetworkRoundtrip(GameTestHelper helper) {
        EquipmentUpgradeRecipe original = recipe(helper, "origin_codex");
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            EquipmentUpgradeRecipe.Serializer serializer = new EquipmentUpgradeRecipe.Serializer();
            serializer.streamCodec().encode(buffer, original);
            EquipmentUpgradeRecipe decoded = serializer.streamCodec().decode(buffer);
            SmithingRecipeInput input = new SmithingRecipeInput(item("irons_spellbooks:legendary_ink"),
                    new ItemStack(ModItems.STAR_CODEX.get()), new ItemStack(ModItems.ORIGIN_CRYSTAL.get()));
            helper.assertTrue(decoded.matches(input, helper.getLevel()), "client recipe retains ingredients");
            helper.assertTrue(decoded.assemble(input, helper.getLevel().registryAccess()).is(ModItems.ORIGIN_CODEX.get()),
                    "client recipe retains result");
            helper.assertTrue(buffer.readableBytes() == 0, "recipe packet fully consumed");
        } finally {
            buffer.release();
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void staffSettingsCodecAndAttributeRefresh(GameTestHelper helper) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        double previousSpeed = AzurStaffBalance.castSpeedModifier().amount();
        double previousCost = AzurStaffBalance.manaCostMultiplier();
        try {
            AzurStaffSettingsPayload settings = new AzurStaffSettingsPayload(0.25D, 1.5D);
            AzurStaffSettingsPayload.STREAM_CODEC.encode(buffer, settings);
            AzurStaffSettingsPayload decoded = AzurStaffSettingsPayload.STREAM_CODEC.decode(buffer);
            helper.assertValueEqual(decoded, settings, "server settings packet roundtrip");
            AzurStaffBalance.acceptServerSettings(decoded.castTimeReduction(), decoded.manaCostMultiplier());
            helper.assertTrue(AzurStaffBalance.manaCostMultiplier() == 1.5D, "synchronized cost applied");
            ItemStack staff = new ItemStack(ModItems.AZUR_GLINTSTONE_STAFF.get());
            double[] bonus = {0.0D};
            staff.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
                if (modifier.id().equals(AzurStaffBalance.CAST_SPEED_ID)) {
                    bonus[0] += modifier.amount();
                }
            });
            helper.assertTrue(bonus[0] == 0.25D, "attribute event uses new synchronized settings");
            double[] offhandBonus = {0.0D};
            staff.forEachModifier(EquipmentSlot.OFFHAND, (attribute, modifier) -> {
                if (modifier.id().equals(AzurStaffBalance.CAST_SPEED_ID)) {
                    offhandBonus[0] += modifier.amount();
                }
            });
            helper.assertTrue(offhandBonus[0] == 0.0D, "offhand has no casting-speed bonus");
        } finally {
            AzurStaffBalance.acceptServerSettings(previousSpeed, previousCost);
            buffer.release();
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void primevalArmorRecipesLoadedAndAttributes(GameTestHelper helper) {
        // 亚兹勒 / 卢瑟特两套共 8 张工作台配方必须全部被 RecipeManager 加载。
        String[] armorRecipePaths = {
                "azur_glintstone_crown", "azur_glintstone_robe", "azur_glintstone_leggings", "azur_glintstone_boots",
                "lusat_glintstone_crown", "lusat_glintstone_robe", "lusat_glintstone_leggings", "lusat_glintstone_boots"
        };
        for (String armorRecipePath : armorRecipePaths) {
            helper.assertTrue(helper.getLevel().getRecipeManager().byKey(id(armorRecipePath)).isPresent(),
                    "armor recipe loaded: " + armorRecipePath);
        }
        // 每件属性固定为学派护甲标准：防御 3/8/6/3、法力上限 +125、通用法强 +5%、辉石法强 +10%，且每种恰好一条，禁止重复叠加。
        assertArmorAttributes(helper, ModItems.AZUR_GLINTSTONE_CROWN.get(), EquipmentSlot.HEAD, 3.0D);
        assertArmorAttributes(helper, ModItems.AZUR_GLINTSTONE_ROBE.get(), EquipmentSlot.CHEST, 8.0D);
        assertArmorAttributes(helper, ModItems.AZUR_GLINTSTONE_LEGGINGS.get(), EquipmentSlot.LEGS, 6.0D);
        assertArmorAttributes(helper, ModItems.AZUR_GLINTSTONE_BOOTS.get(), EquipmentSlot.FEET, 3.0D);
        assertArmorAttributes(helper, ModItems.LUSAT_GLINTSTONE_CROWN.get(), EquipmentSlot.HEAD, 3.0D);
        assertArmorAttributes(helper, ModItems.LUSAT_GLINTSTONE_ROBE.get(), EquipmentSlot.CHEST, 8.0D);
        assertArmorAttributes(helper, ModItems.LUSAT_GLINTSTONE_LEGGINGS.get(), EquipmentSlot.LEGS, 6.0D);
        assertArmorAttributes(helper, ModItems.LUSAT_GLINTSTONE_BOOTS.get(), EquipmentSlot.FEET, 3.0D);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 40)
    public static void allArmorPiecesAreEnchantable(GameTestHelper helper) {
        // 1.21 附魔（附魔台出保护/耐久、铁砧上书）按原版物品标签判定支持范围：
        // enchantable/armor 由四个槽位标签组成，护甲必须进对应槽位标签才允许附魔。
        TagKey<Item> enchantableArmorTag = TagKey.create(Registries.ITEM,
                ResourceLocation.withDefaultNamespace("enchantable/armor"));
        var protectionEnchantment = helper.getLevel().registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.PROTECTION);
        int armorItemCount = 0;
        for (Item registeredItem : BuiltInRegistries.ITEM) {
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(registeredItem);
            if (!EldenRingSpellsMod.MOD_ID.equals(itemId.getNamespace()) || !(registeredItem instanceof ArmorItem)) {
                continue;
            }
            armorItemCount++;
            ItemStack armorStack = new ItemStack(registeredItem);
            helper.assertTrue(armorStack.is(enchantableArmorTag), itemId.getPath() + " is in enchantable/armor tag");
            helper.assertTrue(armorStack.isEnchantable(), itemId.getPath() + " is enchantable");
            helper.assertTrue(protectionEnchantment.value().canEnchant(armorStack),
                    itemId.getPath() + " accepts protection enchantment");
        }
        // 当前全模组护甲共 21 件（观星者 4 + 学院头冠 4 + 学院长袍 1 + 星辰法师 4 + 亚兹勒 4 + 卢瑟特 4），漏注册会在此暴露。
        helper.assertTrue(armorItemCount == 21, "all 21 armor items checked, found " + armorItemCount);
        helper.succeed();
    }

    /** 逐件核对默认属性修饰符：四种目标属性各恰好一条且数值达标，防止误叠一份 schoolAttributes。 */
    private static void assertArmorAttributes(GameTestHelper helper, Item armorItem, EquipmentSlot equipmentSlot, double expectedArmorDefense) {
        ItemStack armorStack = new ItemStack(armorItem);
        double[] modifierAmounts = new double[4];
        int[] modifierCounts = new int[4];
        armorStack.forEachModifier(equipmentSlot, (attribute, modifier) -> {
            if (attribute.value() == Attributes.ARMOR.value()) {
                modifierAmounts[0] += modifier.amount();
                modifierCounts[0]++;
            } else if (attribute.value() == AttributeRegistry.MAX_MANA.get()) {
                modifierAmounts[1] += modifier.amount();
                modifierCounts[1]++;
            } else if (attribute.value() == AttributeRegistry.SPELL_POWER.get()) {
                modifierAmounts[2] += modifier.amount();
                modifierCounts[2]++;
            } else if (attribute.value() == ModAttributes.GLINTSTONE_SPELL_POWER.get()) {
                modifierAmounts[3] += modifier.amount();
                modifierCounts[3]++;
            }
        });
        String armorName = BuiltInRegistries.ITEM.getKey(armorItem).getPath();
        helper.assertTrue(modifierCounts[0] == 1 && Math.abs(modifierAmounts[0] - expectedArmorDefense) < 1.0E-9D,
                armorName + " armor defense " + expectedArmorDefense);
        helper.assertTrue(modifierCounts[1] == 1 && Math.abs(modifierAmounts[1] - 125.0D) < 1.0E-9D,
                armorName + " max mana +125");
        helper.assertTrue(modifierCounts[2] == 1 && Math.abs(modifierAmounts[2] - 0.05D) < 1.0E-9D,
                armorName + " spell power +5%");
        helper.assertTrue(modifierCounts[3] == 1 && Math.abs(modifierAmounts[3] - 0.10D) < 1.0E-9D,
                armorName + " glintstone spell power +10%");
    }

    private static EquipmentUpgradeRecipe recipe(GameTestHelper helper, String path) {
        var holder = helper.getLevel().getRecipeManager().byKey(id(path)).orElseThrow();
        helper.assertTrue(holder.value() instanceof EquipmentUpgradeRecipe, "custom serializer decoded " + path);
        return (EquipmentUpgradeRecipe) holder.value();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(EldenRingSpellsMod.MOD_ID, path);
    }

    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }
}
