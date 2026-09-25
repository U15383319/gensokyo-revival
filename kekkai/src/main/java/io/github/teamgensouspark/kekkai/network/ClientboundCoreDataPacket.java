// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.network;

import io.github.teamgensouspark.kekkai.touhou.DanmakuCoreData;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Sends the {@link DanmakuCoreData} of an entity to the client.
 */
public record ClientboundCoreDataPacket(int entityId, byte[] data) {

    public ClientboundCoreDataPacket(int entityId, DanmakuCoreData data) {
        this(entityId, serialize(data));
    }

    private static byte[] serialize(DanmakuCoreData data) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        data.write(buf);
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        buf.release();
        return bytes;
    }

    public void applyTo(DanmakuCoreData target) {
        target.read(new FriendlyByteBuf(Unpooled.wrappedBuffer(data)));
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeByteArray(data);
    }

    public static ClientboundCoreDataPacket decode(FriendlyByteBuf buf) {
        return new ClientboundCoreDataPacket(buf.readVarInt(), buf.readByteArray());
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleCoreData(this)));
        ctx.get().setPacketHandled(true);
    }
}
