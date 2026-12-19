package com.eldenring.spells.client.physick;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.item.physick.menu.PhysickFlaskMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 灵药圣杯瓶装填界面：上方两槽装露滴，下方玩家背包。
 */
public class PhysickFlaskScreen extends AbstractContainerScreen<PhysickFlaskMenu> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(EldenRingSpellsMod.MOD_ID, "textures/gui/physick_flask.png");

    public PhysickFlaskScreen(PhysickFlaskMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 133;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int left = (this.width - this.imageWidth) / 2;
        int top = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(TEXTURE, left, top, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // 1.20.1 的 renderBackground 只有 GuiGraphics 单参
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
