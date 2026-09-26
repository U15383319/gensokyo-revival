/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.client.gui;

import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.common.inventory.ItemInventoryMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * The screen of the pouch and of Marisa's hat. It was {@code AbstractGuiContainer} and its two subclasses.
 */
public class GuiItemInventory extends AbstractContainerScreen<ItemInventoryMenu> {

	private final ResourceLocation background;

	public GuiItemInventory(ItemInventoryMenu menu, Inventory playerInv, Component title) {
		super(menu, playerInv, title);
		this.background = Alice.id("textures/gui/" + menu.getKind().texture + ".png");
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		super.render(graphics, mouseX, mouseY, partialTick);
		renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawString(font, title, imageWidth / 2 - font.width(title) / 2, 0, 0x404040, false);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		graphics.blit(background, leftPos, topPos, 0, 0, imageWidth, imageHeight);
	}
}
