// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
// Derived from Mirror (MIT License), Copyright (c) 2017-2018 Katrix. See NOTICE.
package io.github.teamgensouspark.kekkai.math;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Quaternionf;

/**
 * Immutable double precision quaternion, with the same conventions as the old Mirror {@code Quat}.
 */
public record Quat(double x, double y, double z, double w) {
    public static final Quat IDENTITY = new Quat(0, 0, 0, 1);

    /* ============================== Arithmetic ============================== */

    public Quat add(Quat other) {
        return new Quat(x + other.x, y + other.y, z + other.z, w + other.w);
    }

    /** Hamilton product {@code this * other}. Applying the result rotates by {@code other} first, then {@code this}. */
    public Quat multiply(Quat other) {
        return multiply(other.x, other.y, other.z, other.w);
    }

    public Quat multiply(double x, double y, double z, double w) {
        return new Quat(
                this.w * x + this.x * w + this.y * z - this.z * y,
                this.w * y + this.y * w + this.z * x - this.x * z,
                this.w * z + this.z * w + this.x * y - this.y * x,
                this.w * w - this.x * x - this.y * y - this.z * z);
    }

    public Quat multiply(double scalar) {
        return new Quat(x * scalar, y * scalar, z * scalar, w * scalar);
    }

    /** {@code other * this}. */
    public Quat mulLeft(Quat other) {
        return other.multiply(this);
    }

    public Quat conjugate() {
        return new Quat(-x, -y, -z, w);
    }

    public double length() {
        return Math.sqrt(lengthSquared());
    }

    public double lengthSquared() {
        return x * x + y * y + z * z + w * w;
    }

    public Quat normalize() {
        double len2 = lengthSquared();
        if (len2 == 0 || Math.abs(len2 - 1) < 1e-12) {
            return this;
        }
        double len = Math.sqrt(len2);
        return new Quat(x / len, y / len, z / len, w / len);
    }

    public double dot(Quat other) {
        return x * other.x + y * other.y + z * other.z + w * other.w;
    }

    /** Rotates the vector by this quaternion. */
    public Vector3 rotate(Vector3 vec) {
        double tx = 2 * (y * vec.z() - z * vec.y());
        double ty = 2 * (z * vec.x() - x * vec.z());
        double tz = 2 * (x * vec.y() - y * vec.x());

        double cx = y * tz - z * ty;
        double cy = z * tx - x * tz;
        double cz = x * ty - y * tx;

        return new Vector3(vec.x() + w * tx + cx, vec.y() + w * ty + cy, vec.z() + w * tz + cz);
    }

    public Quat slerp(Quat end, float alpha) {
        double dot = dot(end);
        double absDot = Math.abs(dot);

        double scale0 = 1 - alpha;
        double scale1 = alpha;

        if (1 - absDot > 0.1) {
            double angle = Math.acos(absDot);
            double invSinTheta = 1 / Math.sin(angle);
            scale0 = Math.sin((1 - alpha) * angle) * invSinTheta;
            scale1 = Math.sin(alpha * angle) * invSinTheta;
        }

        if (dot < 0) {
            scale1 = -scale1;
        }

        return new Quat(
                scale0 * x + scale1 * end.x,
                scale0 * y + scale1 * end.y,
                scale0 * z + scale1 * end.z,
                scale0 * w + scale1 * end.w);
    }

    /* ============================== Angles ============================== */

    /** +1 for north pole, -1 for south pole, 0 when there is no gimbal lock. */
    public int gimbalPole() {
        double t = y * x + z * w;
        return t > 0.499 ? 1 : t < -0.499 ? -1 : 0;
    }

    public double rollRad() {
        int pole = gimbalPole();
        return pole == 0
                ? Math.atan2(2 * (w * z + y * x), 1 - 2 * (x * x + z * z))
                : pole * 2 * Math.atan2(y, w);
    }

    public double roll() {
        return Math.toDegrees(rollRad());
    }

    public double pitchRad() {
        int pole = gimbalPole();
        return pole == 0 ? -Math.asin(Mth.clamp(2 * (w * x - z * y), -1, 1)) : pole * Math.PI * 0.5;
    }

    public double pitch() {
        return Math.toDegrees(pitchRad());
    }

    public double yawRad() {
        return gimbalPole() == 0 ? Math.atan2(2 * (y * w + x * z), 1 - 2 * (y * y + x * x)) : 0;
    }

    public double yaw() {
        return Math.toDegrees(yawRad());
    }

    /** Rotation angle in degrees. */
    public double computeAngle() {
        Quat n = w > 1 ? normalize() : this;
        return Math.toDegrees(2 * Math.acos(n.w));
    }

    /** Rotation axis. */
    public Vector3 computeVector() {
        Quat n = w > 1 ? normalize() : this;
        double scalar = Math.sqrt(1 - n.w * n.w);
        return scalar < 0.000001 ? new Vector3(n.x, n.y, n.z) : new Vector3(n.x / scalar, n.y / scalar, n.z / scalar);
    }

    public Quaternionf toQuaternionf() {
        return new Quaternionf((float) x, (float) y, (float) z, (float) w);
    }

    /* ============================== Factories ============================== */

    public static Quat of(Quaternionf q) {
        return new Quat(q.x, q.y, q.z, q.w);
    }

    public static Quat fromAxisAngleRad(Vector3 axis, double angle) {
        double half = angle * 0.5;
        double sin = Math.sin(half);
        return new Quat(axis.x() * sin, axis.y() * sin, axis.z() * sin, Math.cos(half));
    }

    /** Angle in degrees. */
    public static Quat fromAxisAngle(Vector3 axis, double angle) {
        return fromAxisAngleRad(axis, Math.toRadians(angle));
    }

    /** Yaw, pitch and roll in degrees, with Minecraft's entity rotation conventions. */
    public static Quat fromEuler(float yaw, float pitch, float roll) {
        double clampedPitch = pitch > 90 || pitch < -90 ? Math.IEEEremainder(pitch, 180) : pitch;
        double clampedYaw = yaw > 180 || yaw < -180 ? Math.IEEEremainder(yaw, 360) : yaw;
        double clampedRoll = roll > 180 || roll < -180 ? Math.IEEEremainder(roll, 360) : roll;
        return fromEulerRad(Math.toRadians(clampedYaw), Math.toRadians(clampedPitch), Math.toRadians(clampedRoll));
    }

    public static Quat fromEulerRad(double yaw, double pitch, double roll) {
        double cy = Math.cos(yaw / 2);
        double cp = Math.cos(pitch / 2);
        double cr = Math.cos(roll / 2);
        double sy = -Math.sin(yaw / 2);
        double sp = Math.sin(pitch / 2);
        double sr = Math.sin(roll / 2);

        return new Quat(
                sy * sr * cp + cy * cr * sp,
                sy * cr * cp + cy * sr * sp,
                cy * sr * cp - sy * cr * sp,
                cy * cr * cp - sy * sr * sp);
    }

    /**
     * Yaw, pitch and roll in degrees applied around the local axes of {@code orientation}.
     */
    public static Quat fromEulerLocal(float yaw, float pitch, float roll, Quat orientation) {
        double clampedPitch = pitch > 90 || pitch < -90 ? Math.IEEEremainder(pitch, 180) : pitch;
        double clampedYaw = yaw > 180 || yaw < -180 ? Math.IEEEremainder(yaw, 360) : yaw;
        double clampedRoll = roll > 180 || roll < -180 ? Math.IEEEremainder(roll, 360) : roll;

        Quat yawQ = fromAxisAngle(orientation.rotate(Vector3.UP), clampedYaw);
        Quat pitchQ = fromAxisAngle(orientation.rotate(Vector3.RIGHT), clampedPitch);
        Quat rollQ = fromAxisAngle(orientation.rotate(Vector3.FORWARD), clampedRoll);
        return yawQ.multiply(pitchQ).multiply(rollQ);
    }

    public static Quat orientationOfVec(Vector3 direction) {
        return fromEulerRad(direction.yawRad(), direction.pitchRad(), 0);
    }

    public static Quat orientationOf(Entity entity) {
        return fromEuler(entity.getYRot(), entity.getXRot(), 0);
    }

    public static Quat lookRotation(Vector3 forward, Vector3 up) {
        Vector3 zAxis = forward.normalize();
        Vector3 xAxis = up.cross(forward).normalize();
        Vector3 yAxis = forward.cross(xAxis);
        return fromAxes(xAxis, yAxis, zAxis);
    }

    public static Quat fromAxes(Vector3 xAxis, Vector3 yAxis, Vector3 zAxis) {
        return fromAxes(
                xAxis.x(), yAxis.x(), zAxis.x(),
                xAxis.y(), yAxis.y(), zAxis.y(),
                xAxis.z(), yAxis.z(), zAxis.z());
    }

    // https://github.com/libgdx/libgdx/blob/master/gdx/src/com/badlogic/gdx/math/Quaternion.java
    public static Quat fromAxes(
            double xx, double xy, double xz,
            double yx, double yy, double yz,
            double zx, double zy, double zz) {
        double t = xx + yy + zz;
        if (t >= 0) {
            double squared = Math.sqrt(t + 1);
            double s = 0.5 / squared;
            return new Quat((zy - yz) * s, (xz - zx) * s, (yx - xy) * s, 0.5 * squared);
        } else if (xx > yy && xx > zz) {
            double squared = Math.sqrt(1 + xx - yy - zz);
            double s = 0.5 / squared;
            return new Quat(squared * 0.5, (yx + xy) * s, (xz + zx) * s, (zy - yz) * s);
        } else if (yy > zz) {
            double squared = Math.sqrt(1 + yy - xx - zz);
            double s = 0.5 / squared;
            return new Quat((yx + xy) * s, squared * 0.5, (zy + yz) * s, (xz - zx) * s);
        } else {
            double squared = Math.sqrt(1 + zz - xx - yy);
            double s = 0.5 / squared;
            return new Quat((xz + zx) * s, (zy + yz) * s, squared * 0.5, (yx - xy) * s);
        }
    }
}
