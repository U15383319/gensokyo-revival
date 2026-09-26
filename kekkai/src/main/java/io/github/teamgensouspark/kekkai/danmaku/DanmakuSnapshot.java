// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku;

import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.NetworkCodecs;
import io.github.teamgensouspark.kekkai.danmaku.data.OrientedBoundingBox;
import io.github.teamgensouspark.kekkai.danmaku.data.RotationData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The full state of a danmaku, as sent from the server to the client. Decoded on the network thread, and applied on
 * the main thread.
 */
public record DanmakuSnapshot(
        int id,
        int ticksExisted,
        Vector3 pos,
        Vector3 prevPos,
        Quat orientation,
        Quat prevOrientation,
        Vector3 motion,
        Vector3 direction,
        ShotData shot,
        MovementData movement,
        RotationData rotation,
        List<OrientedBoundingBox> rawBoundingBoxes,
        int userId,
        int sourceId,
        boolean frozen,
        byte[] subEntityData
) {
    private static final int NO_ENTITY = -1;

    public static DanmakuSnapshot of(Danmaku danmaku) {
        FriendlyByteBuf subEntityBuf = new FriendlyByteBuf(Unpooled.buffer());
        danmaku.subEntity().writeSyncData(subEntityBuf);
        byte[] subEntityData = new byte[subEntityBuf.readableBytes()];
        subEntityBuf.readBytes(subEntityData);
        subEntityBuf.release();

        return new DanmakuSnapshot(
                danmaku.id(),
                danmaku.ticksExisted(),
                danmaku.pos(),
                danmaku.prevPos(),
                danmaku.orientation(),
                danmaku.prevOrientation(),
                danmaku.motion(),
                danmaku.direction(),
                danmaku.shot(),
                danmaku.movement(),
                danmaku.rotation(),
                danmaku.rawBoundingBoxes(),
                danmaku.user() == null ? NO_ENTITY : danmaku.user().getId(),
                danmaku.source() == null ? NO_ENTITY : danmaku.source().getId(),
                danmaku.isFrozen(),
                subEntityData);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(id);
        buf.writeVarInt(ticksExisted);
        NetworkCodecs.writeVector3(buf, pos);
        NetworkCodecs.writeVector3(buf, prevPos);
        NetworkCodecs.writeQuat(buf, orientation);
        NetworkCodecs.writeQuat(buf, prevOrientation);
        NetworkCodecs.writeVector3(buf, motion);
        NetworkCodecs.writeVector3(buf, direction);
        shot.write(buf);
        movement.write(buf);
        rotation.write(buf);
        buf.writeCollection(rawBoundingBoxes, (b, box) -> box.write(b));
        buf.writeVarInt(userId);
        buf.writeVarInt(sourceId);
        buf.writeBoolean(frozen);
        buf.writeByteArray(subEntityData);
    }

    public static DanmakuSnapshot read(FriendlyByteBuf buf) {
        return new DanmakuSnapshot(
                buf.readVarInt(),
                buf.readVarInt(),
                NetworkCodecs.readVector3(buf),
                NetworkCodecs.readVector3(buf),
                NetworkCodecs.readQuat(buf),
                NetworkCodecs.readQuat(buf),
                NetworkCodecs.readVector3(buf),
                NetworkCodecs.readVector3(buf),
                ShotData.read(buf),
                MovementData.read(buf),
                RotationData.read(buf),
                buf.readList(OrientedBoundingBox::read),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readByteArray());
    }

    /** Creates a new client side danmaku from this snapshot. */
    Danmaku create(Level level) {
        Entity userEntity = userId == NO_ENTITY ? null : level.getEntity(userId);
        Danmaku danmaku = new Danmaku(
                id,
                level,
                pos,
                orientation,
                motion,
                direction,
                shot,
                movement,
                rotation,
                rawBoundingBoxes,
                userEntity instanceof LivingEntity living ? living : null,
                sourceId == NO_ENTITY ? null : level.getEntity(sourceId));
        applyTo(danmaku);
        danmaku.subEntity().onInstantiate(danmaku);
        return danmaku;
    }

    /** Overwrites the state of an existing danmaku with this snapshot. */
    void applyTo(Danmaku danmaku) {
        danmaku.setRawState(
                ticksExisted, pos, prevPos, orientation, prevOrientation, motion, direction, shot, movement, rotation);
        danmaku.setRawBoundingBoxes(rawBoundingBoxes);
        danmaku.setFrozen(frozen);
        if (subEntityData.length > 0) {
            FriendlyByteBuf subEntityBuf = new FriendlyByteBuf(Unpooled.wrappedBuffer(subEntityData));
            danmaku.subEntity().readSyncData(subEntityBuf);
        }
    }
}
