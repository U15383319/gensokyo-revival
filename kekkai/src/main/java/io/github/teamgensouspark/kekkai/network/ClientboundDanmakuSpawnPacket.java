// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.network;

import io.github.teamgensouspark.kekkai.danmaku.DanmakuSnapshot;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/**
 * Creates danmaku on the client, or overwrites the state of danmaku it already knows about.
 */
public record ClientboundDanmakuSpawnPacket(ResourceKey<Level> dimension, List<DanmakuSnapshot> snapshots) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeResourceKey(dimension);
        buf.writeCollection(snapshots, (b, s) -> s.write(b));
    }

    public static ClientboundDanmakuSpawnPacket decode(FriendlyByteBuf buf) {
        return new ClientboundDanmakuSpawnPacket(
                buf.readResourceKey(Registries.DIMENSION), buf.readList(DanmakuSnapshot::read));
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleSpawn(this)));
        ctx.get().setPacketHandled(true);
    }
}
