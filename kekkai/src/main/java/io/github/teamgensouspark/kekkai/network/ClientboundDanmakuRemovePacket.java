// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.network;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Removes danmaku from the client, either because they died or because the player stopped tracking them.
 */
public record ClientboundDanmakuRemovePacket(ResourceKey<Level> dimension, int[] ids) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeResourceKey(dimension);
        buf.writeVarIntArray(ids);
    }

    public static ClientboundDanmakuRemovePacket decode(FriendlyByteBuf buf) {
        return new ClientboundDanmakuRemovePacket(buf.readResourceKey(Registries.DIMENSION), buf.readVarIntArray());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleRemove(this)));
        ctx.get().setPacketHandled(true);
    }
}
