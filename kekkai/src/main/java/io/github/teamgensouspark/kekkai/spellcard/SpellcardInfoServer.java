// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.spellcard;

import io.github.teamgensouspark.kekkai.network.ClientboundSpellcardInfoPacket;
import io.github.teamgensouspark.kekkai.network.KekkaiNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The spellcard name shown on the screen of players near a spellcard. It slides up from the bottom right corner to
 * the top, like in the Touhou games. Positions are fractions of the screen size.
 */
public class SpellcardInfoServer {
    public static final float DESTINATION_HEIGHT = 0.02F;

    private final UUID uuid = UUID.randomUUID();
    private final List<ServerPlayer> sentTo = new ArrayList<>();
    private Component name;
    private boolean mirrorText = true;
    private float position = 1F;

    public SpellcardInfoServer(Component name) {
        this.name = name;
    }

    public float getPosX() {
        return 1F;
    }

    public float getPosY() {
        return position;
    }

    public void tick() {
        if (position <= DESTINATION_HEIGHT) {
            return;
        }
        double acceleration = (position - 1F) * -1 + 0.01;
        position = (float) (position - 0.35F * acceleration);
        if (position < DESTINATION_HEIGHT) {
            position = DESTINATION_HEIGHT;
            sendAll(ClientboundSpellcardInfoPacket.pos(uuid, getPosX(), getPosY(), true));
        } else {
            sendAll(ClientboundSpellcardInfoPacket.pos(uuid, getPosX(), getPosY(), false));
        }
    }

    /** Skips the slide in. */
    public void setNoAnimation() {
        position = DESTINATION_HEIGHT;
        sendAll(ClientboundSpellcardInfoPacket.pos(uuid, getPosX(), getPosY(), true));
    }

    public void setName(Component name) {
        this.name = name;
        sendAll(ClientboundSpellcardInfoPacket.name(uuid, name));
    }

    public void setMirrorText(boolean mirrorText) {
        this.mirrorText = mirrorText;
        sendAll(ClientboundSpellcardInfoPacket.mirror(uuid, mirrorText));
    }

    public void addPlayer(ServerPlayer player) {
        sentTo.add(player);
        KekkaiNetwork.sendTo(player, ClientboundSpellcardInfoPacket.add(uuid, name, mirrorText, getPosX(), getPosY()));
    }

    public void removePlayer(ServerPlayer player) {
        sentTo.remove(player);
        KekkaiNetwork.sendTo(player, ClientboundSpellcardInfoPacket.remove(uuid));
    }

    public void clear() {
        sendAll(ClientboundSpellcardInfoPacket.remove(uuid));
        sentTo.clear();
    }

    private void sendAll(ClientboundSpellcardInfoPacket packet) {
        for (ServerPlayer player : sentTo) {
            KekkaiNetwork.sendTo(player, packet);
        }
    }
}
