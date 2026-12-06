package com.eldenring.spells;

import com.eldenring.spells.config.EldenRingConfigs;
import com.eldenring.spells.network.AzurStaffSettingsPayload;
import com.eldenring.spells.network.TrackingIgnorePrefsPayload;
import com.eldenring.spells.registry.ModAttachments;
import com.eldenring.spells.registry.ModAttributes;
import com.eldenring.spells.registry.ModBlockEntities;
import com.eldenring.spells.registry.ModBlocks;
import com.eldenring.spells.registry.ModCreativeTabs;
import com.eldenring.spells.registry.ModDataComponents;
import com.eldenring.spells.registry.ModEffects;
import com.eldenring.spells.registry.ModMenus;
import com.eldenring.spells.registry.ModEntityAttributes;
import com.eldenring.spells.registry.ModEntities;
import com.eldenring.spells.registry.ModFeatures;
import com.eldenring.spells.registry.ModFluids;
import com.eldenring.spells.registry.ModItems;
import com.eldenring.spells.registry.ModParticles;
import com.eldenring.spells.registry.ModSchools;
import com.eldenring.spells.registry.ModSounds;
import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.registry.ModStructures;
import com.eldenring.spells.registry.ModRecipes;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(EldenRingSpellsMod.MOD_ID)
public class EldenRingSpellsMod {
    public static final String MOD_ID = "iss_elden_ring";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EldenRingSpellsMod(IEventBus modEventBus, ModContainer modContainer) {
        
        EldenRingConfigs.register(modContainer, modEventBus);
        ModAttachments.register(modEventBus);
        ModAttributes.register(modEventBus);
        ModSchools.register(modEventBus);
        ModEffects.register(modEventBus);
        // DataComponent 须先于物品：PhysickFlaskItem 默认 component 依赖它
        ModDataComponents.register(modEventBus);
        // 方块必须先于物品：BlockItem 依赖方块 DeferredHolder
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModFluids.register(modEventBus);
        ModItems.register(modEventBus);
        ModMenus.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModStructures.register(modEventBus);
        ModParticles.register(modEventBus);
        ModSounds.register(modEventBus);
        ModEntities.register(modEventBus);
        ModEntityAttributes.register(modEventBus);
        ModSpells.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(AzurStaffSettingsPayload::register);
        modEventBus.addListener(TrackingIgnorePrefsPayload::register);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Iron's Spells 'n Spellbooks: Elden Ring loaded (Iron's Spells dependency OK).");
        // 火焰表非线程安全，放进主线程队列注册
        event.enqueueWork(() -> {
            FireBlock fire = (FireBlock) Blocks.FIRE;
            // 参数 = (点燃几率, 烧毁几率)，数值对齐原版树叶 30/60：
            // 调大 = 火更容易蔓延到该方块 / 更快被烧掉
            fire.setFlammable(ModBlocks.GOLDEN_TREE_LEAVES.get(), 30, 60);
        });
    }
}
