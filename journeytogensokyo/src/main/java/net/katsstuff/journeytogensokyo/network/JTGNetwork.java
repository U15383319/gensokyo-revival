/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.network;

import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class JTGNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            JourneyToGensokyo.id("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private JTGNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, ClientboundDialoguePacket.class, ClientboundDialoguePacket::encode,
                ClientboundDialoguePacket::decode, ClientboundDialoguePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ServerboundDialogueAnswerPacket.class, ServerboundDialogueAnswerPacket::encode,
                ServerboundDialogueAnswerPacket::decode, ServerboundDialogueAnswerPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    /** Sends a packet to a player, skipping players without a live connection (like GameTest mock players). */
    public static void sendTo(ServerPlayer player, Object packet) {
        if (!player.hasDisconnected() && player.connection != null && player.connection.connection.channel() != null) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
        }
    }
}
