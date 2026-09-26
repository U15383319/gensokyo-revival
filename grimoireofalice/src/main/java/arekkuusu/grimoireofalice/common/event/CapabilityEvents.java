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
package arekkuusu.grimoireofalice.common.event;

import arekkuusu.grimoireofalice.api.AliceAPI;
import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Flying items and armor let players fly like in creative, as long as they carry them.
 *
 * <p>In 1.12.2, dropping or tossing such an item took the flight away right away. Now the flight is checked every
 * tick on the server, which covers those too.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class CapabilityEvents {

	private static final Set<Player> PLAYERS_FLYING = Collections.newSetFromMap(new WeakHashMap<>());

	private CapabilityEvents() {
	}

	@SubscribeEvent
	public static void updatePlayerFlyStatus(TickEvent.PlayerTickEvent event) {
		Player player = event.player;
		if(event.phase != TickEvent.Phase.END || player.level().isClientSide || !ConfigHandler.ALLOW_FLY.get()) {
			return;
		}
		Abilities abilities = player.getAbilities();
		if(PLAYERS_FLYING.contains(player)) {
			if(canFly(player)) {
				if(!abilities.mayfly) {
					abilities.mayfly = true;
					player.onUpdateAbilities();
				}
			} else {
				if(!player.isSpectator() && !player.isCreative()) {
					abilities.mayfly = false;
					abilities.flying = false;
					player.onUpdateAbilities();
				}
				PLAYERS_FLYING.remove(player);
			}
		} else if(canFly(player)) {
			PLAYERS_FLYING.add(player);
		}
	}

	public static boolean canFly(Player player) {
		return player.getInventory().hasAnyOf(Set.copyOf(AliceAPI.getFlyingItems()))
				|| player.getInventory().armor.stream().anyMatch(stack -> AliceAPI.getFlyingArmor().contains(stack.getItem()));
	}
}
