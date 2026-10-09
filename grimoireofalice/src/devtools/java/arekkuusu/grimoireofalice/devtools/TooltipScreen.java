// Development only, not part of the mod jar.
package arekkuusu.grimoireofalice.devtools;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Shows the tooltips of some items side by side, like when hovering them, for the showcase screenshots.
 */
class TooltipScreen extends Screen {

	private final List<ItemStack> stacks;

	TooltipScreen(List<ItemStack> stacks) {
		super(Component.empty());
		this.stacks = stacks;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		for(int i = 0; i < stacks.size(); i++) {
			int y = 10 + i * (height / stacks.size());
			graphics.renderItem(stacks.get(i), 10, y);
			graphics.renderTooltip(font, stacks.get(i), 30, y + 12);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
