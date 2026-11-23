package com.eldenring.spells.item;


import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.registry.ModAttributes;
import io.redspace.ironsspellbooks.entity.armor.GenericArmorModel;
import io.redspace.ironsspellbooks.entity.armor.GenericCustomArmorRenderer;
import io.redspace.ironsspellbooks.item.armor.ImbuableChestplateArmorItem;
import io.redspace.ironsspellbooks.registries.ArmorMaterialRegistry;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

/**
 * 亚兹勒的辉石套装
 */

public class AzurGlintstoneArmorItem extends ImbuableChestplateArmorItem {
    public AzurGlintstoneArmorItem(ArmorItem.Type armorType, Properties properties) {
        super(
                ArmorMaterialRegistry.SCHOOL, // 学派
                armorType,
                properties, // 属性
                schoolAttributes(ModAttributes.GLINTSTONE_SPELL_POWER) // 学派法力强度
        );
    }
    /**
     * 亚兹勒的辉石套装
     */
    @Override
    @OnlyIn(Dist.CLIENT)
    public GeoArmorRenderer<?> supplyRenderer() {
        return new GenericCustomArmorRenderer<>(
                new GenericArmorModel<AzurGlintstoneArmorItem>(
                    EldenRingSpellsMod.MOD_ID,
                    "azur_glintstone"
                )
        );
    }


}


