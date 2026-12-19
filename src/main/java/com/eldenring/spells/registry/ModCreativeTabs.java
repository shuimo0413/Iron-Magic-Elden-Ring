package com.eldenring.spells.registry;

import com.eldenring.spells.EldenRingSpellsMod;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 只保留本模组创造栏「艾尔登法环法术」。
 * 里面是铁魔法通用卷轴（可抄写）；每道咒按 {@code minLevel..maxLevel} 全等级塞入，
 * 创造搜索才能找到高等级卷轴（与铁魔法「法术卷轴」栏行为一致）。
 * 铁魔法自己的「法术卷轴」栏会把辉石咒再塞一遍，这里去掉以免两份。
 */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EldenRingSpellsMod.MOD_ID);

    /** 铁魔法「法术卷轴」创造栏 id。 */
    private static final ResourceLocation IRONS_SPELLS_SCROLLS_TAB_ID =
            new ResourceLocation("irons_spellbooks", "spellbook_scrolls");

    public static final RegistryObject<CreativeModeTab> MAIN =
            CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.iss_elden_ring"))
                    .icon(() -> ModItems.createFilledScroll(1))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.STAR_CODEX.get());
                        output.accept(ModItems.ORIGIN_CODEX.get());
                        output.accept(ModItems.ASTROLOGER_STAFF.get());
                        output.accept(ModItems.AZUR_GLINTSTONE_STAFF.get());
                        output.accept(ModItems.LUSAT_GLINTSTONE_STAFF.get());
                        // 观星者套装暂不可制作，不进创造栏；物品仍注册，供观星者 NPC 穿着
                        output.accept(ModItems.CELESTIAL_MAGE_HAT.get());
                        output.accept(ModItems.CELESTIAL_MAGE_ROBE.get());
                        output.accept(ModItems.CELESTIAL_MAGE_LEGGINGS.get());
                        output.accept(ModItems.CELESTIAL_MAGE_BOOTS.get());
                        output.accept(ModItems.KAROLOS_GLINTSTONE_CROWN.get());
                        output.accept(ModItems.LAZULI_GLINTSTONE_CROWN.get());
                        output.accept(ModItems.OLIVINUS_GLINTSTONE_CROWN.get());
                        output.accept(ModItems.TWINSAGE_GLINTSTONE_CROWN.get());
                        // 亚兹勒辉石套装（四部位）。
                        output.accept(ModItems.AZUR_GLINTSTONE_CROWN.get());
                        output.accept(ModItems.AZUR_GLINTSTONE_ROBE.get());
                        output.accept(ModItems.AZUR_GLINTSTONE_LEGGINGS.get());
                        output.accept(ModItems.AZUR_GLINTSTONE_BOOTS.get());
                        // 卢瑟特辉石套装（四部位）。
                        output.accept(ModItems.LUSAT_GLINTSTONE_CROWN.get());
                        output.accept(ModItems.LUSAT_GLINTSTONE_ROBE.get());
                        output.accept(ModItems.LUSAT_GLINTSTONE_LEGGINGS.get());
                        output.accept(ModItems.LUSAT_GLINTSTONE_BOOTS.get());
                        output.accept(ModItems.RAYA_LUCARIA_ROBE.get());
                        output.accept(ModItems.ASTROLOGER_SPAWN_EGG.get());
                        output.accept(ModItems.KAROLOS_SCHOLAR_SPAWN_EGG.get());
                        output.accept(ModItems.TWINSAGE_SCHOLAR_SPAWN_EGG.get());
                        output.accept(ModItems.LAZULI_SCHOLAR_SPAWN_EGG.get());
                        output.accept(ModItems.OLIVINUS_SCHOLAR_SPAWN_EGG.get());
                        output.accept(ModItems.CYAN_GLINTSTONE_SHARD.get());
                        output.accept(ModItems.BLUE_GLINTSTONE_SHARD.get());
                        output.accept(ModItems.PURPLE_GLINTSTONE_SHARD.get());
                        output.accept(ModItems.FROST_GLINTSTONE_ESSENCE.get());
                        output.accept(ModItems.GLINTSTONE_RUNE.get());
                        output.accept(ModItems.GLINTSTONE_UPGRADE_ORB.get());
                        output.accept(ModItems.ORIGIN_CRYSTAL.get());
                        output.accept(ModItems.ORIGIN_POTION.get());
                        // 灵药圣杯瓶与露滴未完成：注册与创造栏入口均暂时注释保留。
                        /*
                        output.accept(ModItems.PHYSICK_FLASK.get());
                        output.accept(ModItems.BLUE_SECRET_TEAR.get());
                        output.accept(ModItems.FIRE_PIERCING_TEAR.get());
                        output.accept(ModItems.LIGHTNING_PIERCING_TEAR.get());
                        output.accept(ModItems.HOLY_PIERCING_TEAR.get());
                        */

                        output.accept(ModItems.ORIGIN_GLINTSTONE.get());
                        output.accept(ModItems.PRIMAL_GLINTSTONE_BLADE.get());
                        output.accept(ModItems.MAGE_SPHERE.get());
                        for (ModBlocks.ColorSet set : ModBlocks.BY_COLOR.values()) {
                            output.accept(set.crystalBlock.get());
                            output.accept(set.cluster.get());
                        }
                        // 黄金树树叶
                        output.accept(ModItems.GOLDEN_TREE_LEAVES.get());
                        // 魔法之境生成器
                        output.accept(ModItems.TERRA_MAGICA_GENERATOR.get());
                        acceptAllScrollLevels(output, ModSpells.GLINTSTONE_PEBBLE);
                        acceptAllScrollLevels(output, ModSpells.SWIFT_GLINTSTONE_SHARD);
                        acceptAllScrollLevels(output, ModSpells.GLINTSTONE_ARC);
                        acceptAllScrollLevels(output, ModSpells.CRYSTAL_BURST);
                        acceptAllScrollLevels(output, ModSpells.CRYSTAL_BARRAGE);
                        acceptAllScrollLevels(output, ModSpells.GREAT_GLINTSTONE_SHARD);
                        acceptAllScrollLevels(output, ModSpells.GLINTSTONE_ICECRAG);
                        acceptAllScrollLevels(output, ModSpells.GLINTSTONE_COMET);
                        acceptAllScrollLevels(output, ModSpells.GLINTSTONE_STARS);
                        acceptAllScrollLevels(output, ModSpells.STAR_SHOWER);
                        acceptAllScrollLevels(output, ModSpells.STARS_OF_RUIN);
                        acceptAllScrollLevels(output, ModSpells.FOUNDING_RAIN_OF_STARS);
                        acceptAllScrollLevels(output, ModSpells.COMET);
                        acceptAllScrollLevels(output, ModSpells.SPIRAL_SHARD);
                        acceptAllScrollLevels(output, ModSpells.STARLIGHT);
                        acceptAllScrollLevels(output, ModSpells.MAGIC_SHIELD);
                        acceptAllScrollLevels(output, ModSpells.TERRA_MAGICA);
                        acceptAllScrollLevels(output, ModSpells.COMET_AZUR);
                        acceptAllScrollLevels(output, ModSpells.GAVEL_OF_HAIMA);
                        acceptAllScrollLevels(output, ModSpells.CANNON_OF_HAIMA);
                        acceptAllScrollLevels(output, ModSpells.CARIAN_SLICER);
                        acceptAllScrollLevels(output, ModSpells.CARIAN_GREATSWORD);
                        acceptAllScrollLevels(output, ModSpells.ADULAS_MOONBLADE);
                        acceptAllScrollLevels(output, ModSpells.CARIAN_PIERCER);
                        acceptAllScrollLevels(output, ModSpells.MAGIC_GLINTBLADE);
                        acceptAllScrollLevels(output, ModSpells.GLINTBLADE_PHALANX);
                        acceptAllScrollLevels(output, ModSpells.CARIAN_PHALANX);
                        acceptAllScrollLevels(output, ModSpells.GREATBLADE_PHALANX);
                        acceptAllScrollLevels(output, ModSpells.LORETTA_GREATBOW);
                        acceptAllScrollLevels(output, ModSpells.GRAVITY_BALL);
                        acceptAllScrollLevels(output, ModSpells.COLLAPSING_STARS);
                        acceptAllScrollLevels(output, ModSpells.ROCK_SLING);
                        acceptAllScrollLevels(output, ModSpells.METEORITE);
                        acceptAllScrollLevels(output, ModSpells.METEORITE_OF_ASTEL);
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_TABS.register(modEventBus);
        modEventBus.addListener(EventPriority.LOW, ModCreativeTabs::hideGlintstoneScrollsFromIronsTab);
    }

    /**
     * 与铁魔法 {@code CreativeTabRegistry} 相同：从 {@link AbstractSpell#getMinLevel()}
     * 到 {@link AbstractSpell#getMaxLevel()} 逐级生成通用卷轴，写入创造栏与搜索。
     */
    private static void acceptAllScrollLevels(
            CreativeModeTab.Output output,
            Supplier<AbstractSpell> spellSupplier
    ) {
        AbstractSpell spell = spellSupplier.get();
        for (int spellLevel = spell.getMinLevel(); spellLevel <= spell.getMaxLevel(); spellLevel++) {
            output.accept(ModItems.createFilledScroll(spellSupplier, spellLevel));
        }
    }

    /**
     * 铁魔法会把所有启用法术填进自己的卷轴栏。辉石咒已经在本模组栏里，这里删掉重复项。
     * <p>
     * Forge 1.20.1 的事件只暴露 {@code getEntries()}（{@code MutableHashedLinkedMap}），
     * 没有 NeoForge 1.21 的 {@code getParentEntries()/remove(stack, TabVisibility)}；
     * 因此先把要删的栈收集起来，再按 key 删除，避免迭代中改集合。
     */
    private static void hideGlintstoneScrollsFromIronsTab(BuildCreativeModeTabContentsEvent event) {
        if (!IRONS_SPELLS_SCROLLS_TAB_ID.equals(event.getTabKey().location())) {
            return;
        }
        List<ItemStack> stacksToRemove = new ArrayList<>();
        for (Map.Entry<ItemStack, CreativeModeTab.TabVisibility> entry : event.getEntries()) {
            if (isEldenRingSpellScroll(entry.getKey())) {
                stacksToRemove.add(entry.getKey());
            }
        }
        for (ItemStack stack : stacksToRemove) {
            event.getEntries().remove(stack);
        }
    }

    private static boolean isEldenRingSpellScroll(ItemStack stack) {
        if (!ISpellContainer.isSpellContainer(stack)) {
            return false;
        }
        ResourceLocation spellId = ISpellContainer.get(stack).getSpellAtIndex(0).getSpell().getSpellResource();
        return EldenRingSpellsMod.MOD_ID.equals(spellId.getNamespace());
    }
}
