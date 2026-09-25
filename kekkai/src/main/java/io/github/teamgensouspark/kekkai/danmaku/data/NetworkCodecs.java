// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.data;

import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.AABB;

/**
 * Buffer and NBT helpers for kekkai's math types.
 */
public final class NetworkCodecs {
    private NetworkCodecs() {
    }

    public static void writeVector3(FriendlyByteBuf buf, Vector3 vec) {
        buf.writeDouble(vec.x());
        buf.writeDouble(vec.y());
        buf.writeDouble(vec.z());
    }

    public static Vector3 readVector3(FriendlyByteBuf buf) {
        return new Vector3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void writeQuat(FriendlyByteBuf buf, Quat quat) {
        buf.writeDouble(quat.x());
        buf.writeDouble(quat.y());
        buf.writeDouble(quat.z());
        buf.writeDouble(quat.w());
    }

    public static Quat readQuat(FriendlyByteBuf buf) {
        return new Quat(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void writeAABB(FriendlyByteBuf buf, AABB aabb) {
        buf.writeDouble(aabb.minX);
        buf.writeDouble(aabb.minY);
        buf.writeDouble(aabb.minZ);
        buf.writeDouble(aabb.maxX);
        buf.writeDouble(aabb.maxY);
        buf.writeDouble(aabb.maxZ);
    }

    public static AABB readAABB(FriendlyByteBuf buf) {
        return new AABB(
                buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static ListTag vector3ToNbt(Vector3 vec) {
        ListTag list = new ListTag();
        list.add(DoubleTag.valueOf(vec.x()));
        list.add(DoubleTag.valueOf(vec.y()));
        list.add(DoubleTag.valueOf(vec.z()));
        return list;
    }

    public static Vector3 vector3FromNbt(ListTag list) {
        return list.size() < 3 ? Vector3.ZERO : new Vector3(list.getDouble(0), list.getDouble(1), list.getDouble(2));
    }

    public static ListTag quatToNbt(Quat quat) {
        ListTag list = new ListTag();
        list.add(DoubleTag.valueOf(quat.x()));
        list.add(DoubleTag.valueOf(quat.y()));
        list.add(DoubleTag.valueOf(quat.z()));
        list.add(DoubleTag.valueOf(quat.w()));
        return list;
    }

    public static Quat quatFromNbt(ListTag list) {
        return list.size() < 4
                ? Quat.IDENTITY
                : new Quat(list.getDouble(0), list.getDouble(1), list.getDouble(2), list.getDouble(3));
    }
}
