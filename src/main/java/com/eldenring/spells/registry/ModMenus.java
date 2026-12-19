package com.eldenring.spells.registry;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.item.physick.menu.PhysickFlaskMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * 本模组容器菜单注册。
 * <p>
 * 即使灵药物品暂时取消注册，菜单类型仍注册（与 NeoForge HEAD 一致），
 * 便于日后解开注释即可联调界面。
 */
public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, EldenRingSpellsMod.MOD_ID);

    public static final RegistryObject<MenuType<PhysickFlaskMenu>> PHYSICK_FLASK =
            MENUS.register("physick_flask", () -> IForgeMenuType.create(PhysickFlaskMenu::fromNetwork));

    private ModMenus() {
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
