// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.data;

import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

/**
 * How a danmaku accelerates. Speed changes by {@code speedAcceleration} each tick, clamped to the limits. Gravity is
 * added on top of that.
 */
public record MovementData(
        double speedOriginal,
        double lowerSpeedLimit,
        double upperSpeedLimit,
        double speedAcceleration,
        Vector3 gravity
) {
    public static MovementData constant(double speed) {
        return new MovementData(speed, speed, speed, 0, Vector3.ZERO);
    }

    public static MovementData noGravity(double start, double lowerLimit, double upperLimit, double acceleration) {
        return new MovementData(start, lowerLimit, upperLimit, acceleration, Vector3.ZERO);
    }

    public MovementData setSpeedOriginal(double speedOriginal) {
        return new MovementData(speedOriginal, lowerSpeedLimit, upperSpeedLimit, speedAcceleration, gravity);
    }

    public MovementData setLowerSpeedLimit(double lowerSpeedLimit) {
        return new MovementData(speedOriginal, lowerSpeedLimit, upperSpeedLimit, speedAcceleration, gravity);
    }

    public MovementData setSpeedLimit(double upperSpeedLimit) {
        return new MovementData(speedOriginal, lowerSpeedLimit, upperSpeedLimit, speedAcceleration, gravity);
    }

    public MovementData setSpeedAcceleration(double speedAcceleration) {
        return new MovementData(speedOriginal, lowerSpeedLimit, upperSpeedLimit, speedAcceleration, gravity);
    }

    public MovementData setGravity(Vector3 gravity) {
        return new MovementData(speedOriginal, lowerSpeedLimit, upperSpeedLimit, speedAcceleration, gravity);
    }

    public MovementData setConstant(double speed) {
        return new MovementData(speed, speed, speed, 0, gravity);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeDouble(speedOriginal);
        buf.writeDouble(lowerSpeedLimit);
        buf.writeDouble(upperSpeedLimit);
        buf.writeDouble(speedAcceleration);
        NetworkCodecs.writeVector3(buf, gravity);
    }

    public static MovementData read(FriendlyByteBuf buf) {
        return new MovementData(
                buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), NetworkCodecs.readVector3(buf));
    }

    public CompoundTag toNbt() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("original", speedOriginal);
        tag.putDouble("lowerLimit", lowerSpeedLimit);
        tag.putDouble("upperLimit", upperSpeedLimit);
        tag.putDouble("acceleration", speedAcceleration);
        tag.put("gravity", NetworkCodecs.vector3ToNbt(gravity));
        return tag;
    }

    public static MovementData fromNbt(CompoundTag tag) {
        return new MovementData(
                tag.getDouble("original"),
                tag.getDouble("lowerLimit"),
                tag.getDouble("upperLimit"),
                tag.getDouble("acceleration"),
                NetworkCodecs.vector3FromNbt(tag.getList("gravity", CompoundTag.TAG_DOUBLE)));
    }
}
