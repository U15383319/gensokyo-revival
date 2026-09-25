// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku;

import io.github.teamgensouspark.kekkai.danmaku.shape.Shape;
import io.github.teamgensouspark.kekkai.danmaku.shape.Shapes;

import java.util.List;

/**
 * Spawns common patterns right away, centered on the template's position and facing its orientation. Angles are in
 * degrees.
 *
 * <p>Each method returns the danmaku it created. They are spawned unless {@code spawnDanmaku} is false.
 */
public final class DanmakuCreationHelper {
    private DanmakuCreationHelper() {
    }

    /** A fan of {@code amount} danmaku, spread over {@code wideAngle} degrees. */
    public static List<Danmaku> createWideShot(DanmakuTemplate danmaku, int amount, float wideAngle,
                                               float baseAngle, double distance, boolean spawnDanmaku) {
        return drawSingle(danmaku, Shapes.wide(danmaku, amount, wideAngle, baseAngle, distance), spawnDanmaku);
    }

    public static List<Danmaku> createWideShot(DanmakuTemplate danmaku, int amount, float wideAngle,
                                               float baseAngle, double distance) {
        return createWideShot(danmaku, amount, wideAngle, baseAngle, distance, true);
    }

    /** A full circle of {@code amount} danmaku. */
    public static List<Danmaku> createCircleShot(DanmakuTemplate danmaku, int amount, float baseAngle,
                                                 double distance, boolean spawnDanmaku) {
        return drawSingle(danmaku, Shapes.circle(danmaku, amount, baseAngle, distance), spawnDanmaku);
    }

    public static List<Danmaku> createCircleShot(DanmakuTemplate danmaku, int amount, float baseAngle,
                                                 double distance) {
        return createCircleShot(danmaku, amount, baseAngle, distance, true);
    }

    /** A cone of danmaku, opening {@code size} degrees from the forward direction. */
    public static List<Danmaku> createRingShot(DanmakuTemplate danmaku, int amount, float size, float baseAngle,
                                               double distance, boolean spawnDanmaku) {
        return drawSingle(danmaku, Shapes.ring(danmaku, amount, size, baseAngle, distance), spawnDanmaku);
    }

    public static List<Danmaku> createRingShot(DanmakuTemplate danmaku, int amount, float size, float baseAngle,
                                               double distance) {
        return createRingShot(danmaku, amount, size, baseAngle, distance, true);
    }

    /** Danmaku fired in random directions within a cone of {@code size} degrees. */
    public static List<Danmaku> createRandomRingShot(DanmakuTemplate danmaku, int amount, float size,
                                                     double distance, boolean spawnDanmaku) {
        return drawSingle(danmaku, Shapes.randomRing(danmaku, amount, size, distance), spawnDanmaku);
    }

    public static List<Danmaku> createRandomRingShot(DanmakuTemplate danmaku, int amount, float size,
                                                     double distance) {
        return createRandomRingShot(danmaku, amount, size, distance, true);
    }

    /** A sphere of danmaku. */
    public static List<Danmaku> createSphereShot(DanmakuTemplate danmaku, int rings, int bands, float baseAngle,
                                                 double distance, boolean spawnDanmaku) {
        return drawSingle(danmaku, Shapes.sphere(danmaku, rings, bands, baseAngle, distance), spawnDanmaku);
    }

    public static List<Danmaku> createSphereShot(DanmakuTemplate danmaku, int rings, int bands, float baseAngle,
                                                 double distance) {
        return createSphereShot(danmaku, rings, bands, baseAngle, distance, true);
    }

    /** Draws the first tick of a shape at the template's position and orientation. */
    public static List<Danmaku> drawSingle(DanmakuTemplate danmaku, Shape shape, boolean spawnDanmaku) {
        List<Danmaku> res = shape.draw(danmaku.pos(), danmaku.orientation(), 0).spawnedDanmaku();
        if (spawnDanmaku && !res.isEmpty()) {
            DanmakuManager.get(danmaku.level()).spawn(res);
        }
        return res;
    }
}
