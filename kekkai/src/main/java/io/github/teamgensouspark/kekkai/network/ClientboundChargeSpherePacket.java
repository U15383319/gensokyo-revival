// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Motes gathering into an entity as it charges up, see
 * {@link io.github.teamgensouspark.kekkai.touhou.TouhouHelper#chargeSphere}.
 */
public record ClientboundChargeSpherePacket(int entityId, int amount, double offset, double divSpeed, float red,
                                            float green, float blue, int lifetime) {

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeVarInt(amount);
        buf.writeDouble(offset);
        buf.writeDouble(divSpeed);
        buf.writeFloat(red);
        buf.writeFloat(green);
        buf.writeFloat(blue);
        buf.writeVarInt(lifetime);
    }

    public static ClientboundChargeSpherePacket decode(FriendlyByteBuf buf) {
        return new ClientboundChargeSpherePacket(buf.readVarInt(), buf.readVarInt(), buf.readDouble(),
                buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleChargeSphere(this)));
        ctx.get().setPacketHandled(true);
    }
}
