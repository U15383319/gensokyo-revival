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
package arekkuusu.grimoireofalice.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/**
 * Tells the player why an item did nothing, above the hotbar. In 1.12.2 many items failed silently when used the
 * wrong way, and players could not tell a mistake from a broken item.
 */
public final class ItemHints {

	private ItemHints() {
	}

	/** Shows {@code grimoire.hint.<key>}. Only the server sends it, so items that run on both sides say it once. */
	public static void hint(Player player, String key, Object... args) {
		if(!player.level().isClientSide) {
			player.displayClientMessage(Component.translatable("grimoire.hint." + key, args).withStyle(ChatFormatting.GOLD), true);
		}
	}

	/** The width of an item bar showing {@code value} out of {@code max}, like the durability bar. */
	public static int barWidth(int value, int max) {
		return Math.round(13F * Mth.clamp(value, 0, max) / max);
	}
}
