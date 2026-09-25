// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.data;

import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

/**
 * Rotation applied to the direction and orientation of a danmaku each tick, until {@code endTime}. If {@code pivot}
 * is not zero, the danmaku also orbits around that point (in the danmaku's local space).
 */
public record RotationData(boolean enabled, Quat rotationQuat, int endTime, Vector3 pivot) {
    public static final RotationData NONE = new RotationData(false, Quat.IDENTITY, 9999, Vector3.ZERO);

    public static RotationData of(Quat rotation) {
        return new RotationData(true, rotation, 9999, Vector3.ZERO);
    }

    /** Rotation of {@code angle} degrees around {@code axis} each tick. */
    public static RotationData of(Vector3 axis, float angle) {
        return of(axis, angle, 9999);
    }

    public static RotationData of(Vector3 axis, float angle, int endTime) {
        return of(axis, angle, endTime, Vector3.ZERO);
    }

    public static RotationData of(Vector3 axis, float angle, int endTime, Vector3 pivot) {
        return new RotationData(true, Quat.fromAxisAngle(axis, angle), endTime, pivot);
    }

    public RotationData setEnabled(boolean enabled) {
        return new RotationData(enabled, rotationQuat, endTime, pivot);
    }

    public RotationData setRotationQuat(Quat rotationQuat) {
        return new RotationData(enabled, rotationQuat, endTime, pivot);
    }

    public RotationData setEndTime(int endTime) {
        return new RotationData(enabled, rotationQuat, endTime, pivot);
    }

    public RotationData setPivot(Vector3 pivot) {
        return new RotationData(enabled, rotationQuat, endTime, pivot);
    }

    public RotationData setRotationVec(Vector3 axis) {
        return setRotationQuat(Quat.fromAxisAngle(axis, rotationQuat.computeAngle()));
    }

    public RotationData setRotationAngle(double angle) {
        return setRotationQuat(Quat.fromAxisAngle(rotationQuat.computeVector(), angle));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(enabled);
        NetworkCodecs.writeQuat(buf, rotationQuat);
        buf.writeVarInt(endTime);
        NetworkCodecs.writeVector3(buf, pivot);
    }

    public static RotationData read(FriendlyByteBuf buf) {
        return new RotationData(
                buf.readBoolean(), NetworkCodecs.readQuat(buf), buf.readVarInt(), NetworkCodecs.readVector3(buf));
    }

    public CompoundTag toNbt() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("enabled", enabled);
        tag.put("rotation", NetworkCodecs.quatToNbt(rotationQuat));
        tag.putInt("end", endTime);
        tag.put("pivot", NetworkCodecs.vector3ToNbt(pivot));
        return tag;
    }

    public static RotationData fromNbt(CompoundTag tag) {
        return new RotationData(
                tag.getBoolean("enabled"),
                NetworkCodecs.quatFromNbt(tag.getList("rotation", CompoundTag.TAG_DOUBLE)),
                tag.getInt("end"),
                NetworkCodecs.vector3FromNbt(tag.getList("pivot", CompoundTag.TAG_DOUBLE)));
    }
}
