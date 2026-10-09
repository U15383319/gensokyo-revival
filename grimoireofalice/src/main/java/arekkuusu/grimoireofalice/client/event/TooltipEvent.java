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
package arekkuusu.grimoireofalice.client.event;

import arekkuusu.grimoireofalice.common.item.ItemBlockShroom;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Tells what the items do. 1.12.2 had removed its tooltips, so many items had uses nobody could find out without
 * reading the code. Every item can have a summary, {@code tooltip.grimoireofalice.<id>}, always shown, and details,
 * {@code tooltip.grimoireofalice.<id>.usage}, shown while holding shift. The same text is shown in JEI.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT)
public final class TooltipEvent {

	private static final String PREFIX = "tooltip." + LibMod.MOD_ID + ".";
	private static final int WIDTH = 200;

	private TooltipEvent() {
	}

	/** The key prefix of an item's text, or null if it has none. The colors of shrooms and powders share theirs. */
	@Nullable
	public static String keyOf(Item item) {
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
		if(id == null || !id.getNamespace().equals(LibMod.MOD_ID)) {
			return null;
		}
		String path = id.getPath();
		if(path.startsWith("shroom_powder_")) {
			path = "shroom_powder";
		} else if(item instanceof ItemBlockShroom) {
			path = "shroom";
		}
		return PREFIX + path;
	}

	public static boolean hasUsage(String key) {
		return I18n.exists(key + ".usage");
	}

	/** The lines of the details, as written in the lang file. */
	public static List<String> usageLines(String key) {
		return List.of(I18n.get(key + ".usage").split("\n"));
	}

	@SubscribeEvent
	public static void onTooltip(ItemTooltipEvent event) {
		String key = keyOf(event.getItemStack().getItem());
		if(key == null || !I18n.exists(key)) {
			return;
		}
		List<Component> lines = new ArrayList<>();
		lines.addAll(wrap(I18n.get(key), ChatFormatting.GRAY));
		if(event.getItemStack().getItem() instanceof ItemBlockShroom shroom) {
			lines.add(shroom.isPoisonous()
					? Component.translatable(PREFIX + "poisonous").withStyle(ChatFormatting.RED)
					: Component.translatable(PREFIX + "edible").withStyle(ChatFormatting.GREEN));
		}
		if(hasUsage(key)) {
			if(Screen.hasShiftDown()) {
				for(String line : usageLines(key)) {
					lines.addAll(wrap(line, ChatFormatting.DARK_AQUA));
				}
			} else {
				lines.add(Component.translatable(PREFIX + "hold_shift").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
			}
		}
		List<Component> tooltip = event.getToolTip();
		tooltip.addAll(Math.min(1, tooltip.size()), lines);
	}

	/** Splits a long line so the tooltip doesn't get wider than the screen. */
	private static List<Component> wrap(String text, ChatFormatting color) {
		List<Component> wrapped = new ArrayList<>();
		for(FormattedText part : Minecraft.getInstance().font.getSplitter().splitLines(text, WIDTH, Style.EMPTY)) {
			wrapped.add(Component.literal(part.getString()).withStyle(color));
		}
		return wrapped;
	}
}
