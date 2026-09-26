// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.network;

import io.github.teamgensouspark.kekkai.Kekkai;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class KekkaiNetwork {
    // 2: danmaku snapshots carry whether they are frozen
    private static final String PROTOCOL = "2";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            Kekkai.id("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private KekkaiNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, ClientboundDanmakuSpawnPacket.class,
                ClientboundDanmakuSpawnPacket::encode, ClientboundDanmakuSpawnPacket::decode,
                ClientboundDanmakuSpawnPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ClientboundDanmakuRemovePacket.class,
                ClientboundDanmakuRemovePacket::encode, ClientboundDanmakuRemovePacket::decode,
                ClientboundDanmakuRemovePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ClientboundCoreDataPacket.class,
                ClientboundCoreDataPacket::encode, ClientboundCoreDataPacket::decode,
                ClientboundCoreDataPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ClientboundSpellcardInfoPacket.class,
                ClientboundSpellcardInfoPacket::encode, ClientboundSpellcardInfoPacket::decode,
                ClientboundSpellcardInfoPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    /** Sends a packet to a player, skipping players without a live connection (like GameTest mock players). */
    public static void sendTo(ServerPlayer player, Object packet) {
        if (!player.hasDisconnected() && player.connection != null && player.connection.connection.channel() != null) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
        }
    }
}
