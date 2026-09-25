// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * Adds, changes or removes a spellcard name shown on the client's screen.
 */
public record ClientboundSpellcardInfoPacket(Action action, UUID uuid, Component name, boolean mirror, float posX,
                                             float posY, boolean absolute) {
    public enum Action {
        ADD, REMOVE, NAME, MIRROR, POS
    }

    public static ClientboundSpellcardInfoPacket add(UUID uuid, Component name, boolean mirror, float posX,
                                                     float posY) {
        return new ClientboundSpellcardInfoPacket(Action.ADD, uuid, name, mirror, posX, posY, true);
    }

    public static ClientboundSpellcardInfoPacket remove(UUID uuid) {
        return new ClientboundSpellcardInfoPacket(Action.REMOVE, uuid, Component.empty(), false, 0, 0, true);
    }

    public static ClientboundSpellcardInfoPacket name(UUID uuid, Component name) {
        return new ClientboundSpellcardInfoPacket(Action.NAME, uuid, name, false, 0, 0, true);
    }

    public static ClientboundSpellcardInfoPacket mirror(UUID uuid, boolean mirror) {
        return new ClientboundSpellcardInfoPacket(Action.MIRROR, uuid, Component.empty(), mirror, 0, 0, true);
    }

    public static ClientboundSpellcardInfoPacket pos(UUID uuid, float posX, float posY, boolean absolute) {
        return new ClientboundSpellcardInfoPacket(Action.POS, uuid, Component.empty(), false, posX, posY, absolute);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(action);
        buf.writeUUID(uuid);
        switch (action) {
            case ADD -> {
                buf.writeComponent(name);
                buf.writeBoolean(mirror);
                buf.writeFloat(posX);
                buf.writeFloat(posY);
            }
            case NAME -> buf.writeComponent(name);
            case MIRROR -> buf.writeBoolean(mirror);
            case POS -> {
                buf.writeFloat(posX);
                buf.writeFloat(posY);
                buf.writeBoolean(absolute);
            }
            case REMOVE -> {
            }
        }
    }

    public static ClientboundSpellcardInfoPacket decode(FriendlyByteBuf buf) {
        Action action = buf.readEnum(Action.class);
        UUID uuid = buf.readUUID();
        return switch (action) {
            case ADD -> add(uuid, buf.readComponent(), buf.readBoolean(), buf.readFloat(), buf.readFloat());
            case REMOVE -> remove(uuid);
            case NAME -> name(uuid, buf.readComponent());
            case MIRROR -> mirror(uuid, buf.readBoolean());
            case POS -> pos(uuid, buf.readFloat(), buf.readFloat(), buf.readBoolean());
        };
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleSpellcardInfo(this)));
        ctx.get().setPacketHandled(true);
    }
}
