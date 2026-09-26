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
package arekkuusu.grimoireofalice.common.core.network;

import arekkuusu.grimoireofalice.common.Alice;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class PacketHandler {

	private static final String PROTOCOL = "1";

	public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(Alice.id("main"),
			() -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

	private PacketHandler() {
	}

	public static void register() {
		int id = 0;
		INSTANCE.registerMessage(id++, MalletMessage.class, MalletMessage::encode, MalletMessage::decode,
				MalletMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
	}

	/** Sends a packet to a player, skipping players without a live connection (like GameTest mock players). */
	public static void sendTo(ServerPlayer player, Object packet) {
		if(!player.hasDisconnected() && player.connection != null && player.connection.connection.channel() != null) {
			INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), packet);
		}
	}

	/** Sends a packet to the entity, if it is a player, and everyone who can see it. */
	public static void sendToTrackingAndSelf(Entity entity, Object packet) {
		if(entity instanceof ServerPlayer player) {
			sendTo(player, packet);
		}
		if(!entity.level().isClientSide) {
			INSTANCE.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), packet);
		}
	}
}
