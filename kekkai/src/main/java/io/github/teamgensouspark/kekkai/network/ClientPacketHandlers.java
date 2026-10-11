// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.network;

import io.github.teamgensouspark.kekkai.client.hud.SpellcardHud;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.particle.GlowParticleOptions;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Client side packet logic. Kept separate so the server never loads client classes.
 */
final class ClientPacketHandlers {
    private ClientPacketHandlers() {
    }

    @Nullable
    private static ClientLevel levelFor(ResourceKey<Level> dimension) {
        ClientLevel level = Minecraft.getInstance().level;
        // Packets sent right before a dimension change can arrive late. They are for a level we are no longer in.
        return level != null && level.dimension() == dimension ? level : null;
    }

    static void handleSpawn(ClientboundDanmakuSpawnPacket packet) {
        ClientLevel level = levelFor(packet.dimension());
        if (level != null) {
            DanmakuManager.get(level).applySnapshots(packet.snapshots());
        }
    }

    static void handleCoreData(ClientboundCoreDataPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        Entity entity = level == null ? null : level.getEntity(packet.entityId());
        if (entity != null) {
            TouhouHelper.getDanmakuCoreData(entity).ifPresent(packet::applyTo);
        }
    }

    static void handleSpellcardInfo(ClientboundSpellcardInfoPacket packet) {
        SpellcardHud.INSTANCE.handle(packet);
    }

    static void handleRemove(ClientboundDanmakuRemovePacket packet) {
        ClientLevel level = levelFor(packet.dimension());
        if (level != null) {
            DanmakuManager.get(level).removeByIds(packet.ids());
        }
    }

    /** Motes on a sphere around the middle of the entity, flying in through the middle. */
    static void handleChargeSphere(ClientboundChargeSpherePacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        Entity entity = level == null ? null : level.getEntity(packet.entityId());
        if (entity == null) {
            return;
        }
        Vector3 center = Vector3.entityCenter(entity);
        GlowParticleOptions mote = new GlowParticleOptions(packet.red(), packet.green(), packet.blue(), 3F,
                packet.lifetime());
        for (int i = 0; i < packet.amount(); i++) {
            Vector3 pos = center.offset(Vector3.randomDirection(), packet.offset());
            Vector3 motion = Vector3.directionToPos(pos, center).divide(packet.divSpeed());
            level.addParticle(mote, pos.x(), pos.y(), pos.z(), motion.x(), motion.y(), motion.z());
        }
    }
}
