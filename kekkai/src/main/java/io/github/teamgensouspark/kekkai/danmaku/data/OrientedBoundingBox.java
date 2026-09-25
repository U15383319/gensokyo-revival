// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.data;

import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.AABB;

/**
 * An {@link AABB} rotated by {@code orientation} around {@code pos}.
 */
public record OrientedBoundingBox(AABB aabb, Vector3 pos, Quat orientation) {
    private static final Vector3[] IDENTITY_AXES = {Vector3.FORWARD, Vector3.UP, Vector3.RIGHT};

    /**
     * Moves a raw (danmaku local) box into world space. The box is then rotated around the danmaku position.
     */
    public OrientedBoundingBox offset(Vector3 danmakuPos, Quat danmakuOrientation) {
        return new OrientedBoundingBox(
                aabb.move(danmakuPos.x(), danmakuPos.y(), danmakuPos.z()),
                danmakuPos,
                orientation.multiply(danmakuOrientation));
    }

    /** Separating axis test against an axis aligned box. See http://www.dyn4j.org/2010/01/sat/ */
    public boolean intersects(AABB that) {
        Vector3 rotated = orientation.rotate(Vector3.FORWARD);
        if (rotated.distanceSquared(Vector3.FORWARD) < 0.1 * 0.1) {
            return aabb.intersects(that);
        }

        Vector3[] thisPoints = points(aabb);
        for (int i = 0; i < thisPoints.length; i++) {
            thisPoints[i] = orientation.rotate(thisPoints[i].subtract(pos)).add(pos);
        }
        Vector3[] thatPoints = points(that);

        for (Vector3 axis : IDENTITY_AXES) {
            if (!overlaps(thisPoints, thatPoints, axis)) {
                return false;
            }
        }
        for (Vector3 axis : IDENTITY_AXES) {
            if (!overlaps(thisPoints, thatPoints, orientation.rotate(axis))) {
                return false;
            }
        }
        return true;
    }

    private static boolean overlaps(Vector3[] a, Vector3[] b, Vector3 axis) {
        double aMin = Double.POSITIVE_INFINITY, aMax = Double.NEGATIVE_INFINITY;
        for (Vector3 p : a) {
            double d = axis.dot(p);
            aMin = Math.min(aMin, d);
            aMax = Math.max(aMax, d);
        }
        double bMin = Double.POSITIVE_INFINITY, bMax = Double.NEGATIVE_INFINITY;
        for (Vector3 p : b) {
            double d = axis.dot(p);
            bMin = Math.min(bMin, d);
            bMax = Math.max(bMax, d);
        }
        return aMin <= bMax && aMax >= bMin;
    }

    private static Vector3[] points(AABB aabb) {
        return new Vector3[]{
                new Vector3(aabb.minX, aabb.minY, aabb.minZ),
                new Vector3(aabb.maxX, aabb.minY, aabb.minZ),
                new Vector3(aabb.minX, aabb.minY, aabb.maxZ),
                new Vector3(aabb.maxX, aabb.minY, aabb.maxZ),
                new Vector3(aabb.minX, aabb.maxY, aabb.minZ),
                new Vector3(aabb.maxX, aabb.maxY, aabb.minZ),
                new Vector3(aabb.minX, aabb.maxY, aabb.maxZ),
                new Vector3(aabb.maxX, aabb.maxY, aabb.maxZ)
        };
    }

    public void write(FriendlyByteBuf buf) {
        NetworkCodecs.writeAABB(buf, aabb);
        NetworkCodecs.writeVector3(buf, pos);
        NetworkCodecs.writeQuat(buf, orientation);
    }

    public static OrientedBoundingBox read(FriendlyByteBuf buf) {
        return new OrientedBoundingBox(
                NetworkCodecs.readAABB(buf), NetworkCodecs.readVector3(buf), NetworkCodecs.readQuat(buf));
    }
}
