// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
// Derived from Mirror (MIT License), Copyright (c) 2017-2018 Katrix. See NOTICE.
package io.github.teamgensouspark.kekkai.math;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Immutable double precision vector. Mirrors the API of the old Mirror {@code Vector3} so that
 * code written against DanmakuCore 1.12 can be ported with minimal changes.
 *
 * <p>Coordinate conventions follow Minecraft: +Y is up, "forward" is +Z (south), "right" is +X.
 */
public record Vector3(double x, double y, double z) {
    public static final Vector3 ZERO = new Vector3(0, 0, 0);
    public static final Vector3 CENTER = new Vector3(0.5, 0.5, 0.5);
    public static final Vector3 ONE = new Vector3(1, 1, 1);

    public static final Vector3 UP = new Vector3(0, 1, 0);
    public static final Vector3 DOWN = new Vector3(0, -1, 0);
    public static final Vector3 NORTH = new Vector3(0, 0, -1);
    public static final Vector3 SOUTH = new Vector3(0, 0, 1);
    public static final Vector3 WEST = new Vector3(-1, 0, 0);
    public static final Vector3 EAST = new Vector3(1, 0, 0);

    public static final Vector3 FORWARD = new Vector3(0, 0, 1);
    public static final Vector3 BACKWARD = new Vector3(0, 0, -1);
    public static final Vector3 LEFT = new Vector3(-1, 0, 0);
    public static final Vector3 RIGHT = new Vector3(1, 0, 0);

    private static final RandomSource RAND = RandomSource.create();

    /* ============================== Construction ============================== */

    public static Vector3 of(Vec3 vec) {
        return new Vector3(vec.x, vec.y, vec.z);
    }

    public static Vector3 of(Vec3i vec) {
        return new Vector3(vec.getX(), vec.getY(), vec.getZ());
    }

    /** Position of the entity. For living entities, use {@link #eyePos(LivingEntity)} to get the old Mirror behavior. */
    public static Vector3 posOf(Entity entity) {
        return new Vector3(entity.getX(), entity.getY(), entity.getZ());
    }

    /**
     * The position used by Mirror's {@code new Vector3(entity)}: feet position for plain entities, eye position for
     * living entities.
     */
    public static Vector3 of(Entity entity) {
        return entity instanceof LivingEntity living ? eyePos(living) : posOf(entity);
    }

    public static Vector3 eyePos(LivingEntity living) {
        return new Vector3(living.getX(), living.getY() + living.getEyeHeight(), living.getZ());
    }

    public static Vector3 entityCenter(Entity entity) {
        return new Vector3(entity.getX(), entity.getY() + entity.getBbHeight() / 2, entity.getZ());
    }

    /* ============================== Arithmetic ============================== */

    public Vector3 add(Vector3 other) {
        return add(other.x, other.y, other.z);
    }

    public Vector3 add(double other) {
        return add(other, other, other);
    }

    public Vector3 add(double x, double y, double z) {
        return new Vector3(this.x + x, this.y + y, this.z + z);
    }

    public Vector3 subtract(Vector3 other) {
        return subtract(other.x, other.y, other.z);
    }

    public Vector3 subtract(double other) {
        return subtract(other, other, other);
    }

    public Vector3 subtract(double x, double y, double z) {
        return new Vector3(this.x - x, this.y - y, this.z - z);
    }

    public Vector3 multiply(Vector3 other) {
        return multiply(other.x, other.y, other.z);
    }

    public Vector3 multiply(double other) {
        return multiply(other, other, other);
    }

    public Vector3 multiply(double x, double y, double z) {
        return new Vector3(this.x * x, this.y * y, this.z * z);
    }

    public Vector3 divide(Vector3 other) {
        return divide(other.x, other.y, other.z);
    }

    public Vector3 divide(double other) {
        return divide(other, other, other);
    }

    public Vector3 divide(double x, double y, double z) {
        return new Vector3(this.x / x, this.y / y, this.z / z);
    }

    public Vector3 negate() {
        return new Vector3(-x, -y, -z);
    }

    public Vector3 normalize() {
        double len = lengthSquared();
        return len == 0 || len == 1 ? this : multiply(1D / Math.sqrt(len));
    }

    public double dot(Vector3 other) {
        return dot(other.x, other.y, other.z);
    }

    public double dot(double x, double y, double z) {
        return this.x * x + this.y * y + this.z * z;
    }

    public Vector3 cross(Vector3 other) {
        return cross(other.x, other.y, other.z);
    }

    public Vector3 cross(double x, double y, double z) {
        return new Vector3(this.y * z - this.z * y, this.z * x - this.x * z, this.x * y - this.y * x);
    }

    public double length() {
        return Math.sqrt(lengthSquared());
    }

    public double lengthSquared() {
        return x * x + y * y + z * z;
    }

    public double distance(Vector3 other) {
        return Math.sqrt(distanceSquared(other));
    }

    public double distanceSquared(Vector3 other) {
        return distanceSquared(other.x, other.y, other.z);
    }

    public double distanceSquared(double x, double y, double z) {
        double dx = x - this.x;
        double dy = y - this.y;
        double dz = z - this.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public Vector3 offset(Vector3 direction, double distance) {
        return add(direction.multiply(distance));
    }

    /** Angle in radians between the two vectors. */
    public double angle(Vector3 other) {
        return Math.acos(Mth.clamp(normalize().dot(other.normalize()), -1, 1));
    }

    public Vector3 rotate(Quat quat) {
        return quat.rotate(this);
    }

    /** Rotates around the axis by the angle in degrees. */
    public Vector3 rotate(double angle, Vector3 axis) {
        return rotate(Quat.fromAxisAngle(axis, angle));
    }

    public Vector3 rotateRad(double angle, Vector3 axis) {
        return rotate(Quat.fromAxisAngleRad(axis, angle));
    }

    public double yawRad() {
        return -Math.atan2(x, z);
    }

    public double yaw() {
        return Math.toDegrees(yawRad());
    }

    public double pitchRad() {
        return -Math.atan2(y, Math.sqrt(x * x + z * z));
    }

    public double pitch() {
        return Math.toDegrees(pitchRad());
    }

    public Vector3 lerp(Vector3 target, double alpha) {
        return new Vector3(
                x + (target.x - x) * alpha,
                y + (target.y - y) * alpha,
                z + (target.z - z) * alpha);
    }

    /** Spherical interpolation between two unit vectors. */
    public Vector3 slerp(Vector3 target, double alpha) {
        double dot = Mth.clamp(dot(target), -1, 1);
        if (dot > 0.9995) {
            return lerp(target, alpha).normalize();
        }
        double theta = Math.acos(dot) * alpha;
        Vector3 relative = target.subtract(multiply(dot)).normalize();
        return multiply(Math.cos(theta)).add(relative.multiply(Math.sin(theta)));
    }

    /* ============================== Conversion ============================== */

    public Vec3 toVec3() {
        return new Vec3(x, y, z);
    }

    public Vector3f toVector3f() {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    public BlockPos toBlockPos() {
        return BlockPos.containing(x, y, z);
    }

    /* ============================== Directions ============================== */

    /** Direction from yaw and pitch in degrees, using Minecraft's rotation conventions. */
    public static Vector3 fromSpherical(double yaw, double pitch) {
        double clampedPitch = pitch > 90 || pitch < -90 ? Math.IEEEremainder(pitch, 180) : pitch;
        double clampedYaw = yaw > 180 || yaw < -180 ? Math.IEEEremainder(yaw, 360) : yaw;
        return fromSphericalRad(Math.toRadians(clampedYaw), Math.toRadians(clampedPitch));
    }

    public static Vector3 fromSphericalRad(double yaw, double pitch) {
        double cosPitch = Math.cos(pitch);
        return new Vector3(-Math.sin(yaw) * cosPitch, -Math.sin(pitch), Math.cos(yaw) * cosPitch);
    }

    public static Vector3 directionEntity(Entity entity) {
        return fromSpherical(entity.getYRot(), entity.getXRot());
    }

    public static Vector3 directionToPos(Vector3 from, Vector3 to) {
        return to.subtract(from).normalize();
    }

    public static Vector3 directionToEntity(Vector3 from, Entity to) {
        return directionToPos(from, of(to));
    }

    public static Vector3 directionToEntity(Entity from, Entity to) {
        return directionToPos(of(from), of(to));
    }

    public static Vector3 randomDirection() {
        return fromSpherical(RAND.nextFloat() * 360F, RAND.nextFloat() * 180F - 90F);
    }

    /** Randomly rotates the direction by up to half of {@code limitAngle} degrees. */
    public static Vector3 limitRandomDirection(Vector3 direction, float limitAngle) {
        return direction.rotate(RAND.nextFloat() * limitAngle - limitAngle / 2F, randomDirection());
    }

    public static Vector3 gravity(double gravityY) {
        return new Vector3(0, gravityY, 0);
    }

    public static Vector3 withoutY(Vector3 vec) {
        return new Vector3(vec.x, 0, vec.z).normalize();
    }
}
