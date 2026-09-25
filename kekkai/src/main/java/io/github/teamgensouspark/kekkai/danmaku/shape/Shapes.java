// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.shape;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The shapes that come with kekkai, the same as DanmakuCore's {@code impl.shape} package.
 *
 * <p>Angles are in degrees. {@code distance} is how far from the center each danmaku starts. Shapes that create danmaku
 * only do so on the server, and are empty on the client.
 */
public final class Shapes {
    private Shapes() {
    }

    private static Danmaku create(DanmakuTemplate.Builder builder) {
        DanmakuTemplate template = builder.build();
        return DanmakuManager.get(template.level()).create(template);
    }

    /** Draws nothing. */
    public static Shape empty() {
        return (pos, orientation, tick) -> ShapeResult.EMPTY_DONE;
    }

    /** A single danmaku, placed exactly as the template says. */
    public static Shape single(DanmakuTemplate template) {
        return (pos, orientation, tick) -> template.level().isClientSide
                ? ShapeResult.EMPTY_DONE
                : ShapeResult.done(List.of(DanmakuManager.get(template.level()).create(template)));
    }

    /**
     * A fan of danmaku spread over {@code wideAngle} degrees, turned by {@code baseAngle} around the shape's up axis.
     */
    public static Shape wide(DanmakuTemplate template, int amount, float wideAngle, float baseAngle,
                             double distance) {
        return (pos, orientation, tick) -> {
            if (template.level().isClientSide) {
                return ShapeResult.EMPTY_DONE;
            }
            double rotateAngle = -wideAngle / 2D + baseAngle;
            double stepSize = wideAngle / (amount - 1D);
            DanmakuTemplate.Builder builder = template.toBuilder();
            List<Danmaku> res = new ArrayList<>(amount);
            for (int i = 0; i < amount; i++) {
                Quat rotate = orientation.multiply(Quat.fromAxisAngle(Vector3.UP, rotateAngle));
                Vector3 direction = rotate.rotate(Vector3.FORWARD);
                builder.setDirection(direction).setPos(pos.offset(direction, distance)).setOrientation(rotate);
                res.add(create(builder));
                rotateAngle += stepSize;
            }
            return ShapeResult.done(res);
        };
    }

    /** A flat circle of danmaku around the shape's up axis. */
    public static Shape circle(DanmakuTemplate template, int amount, float baseAngle, double distance) {
        float usedBaseAngle = amount % 2 == 0 ? baseAngle + 360F / (amount * 2F) : baseAngle;
        return wide(template, amount, 360F - 360F / amount, usedBaseAngle, distance);
    }

    /**
     * A cone of danmaku around the shape's forward axis. {@code radius} is the opening angle of the cone, 0 fires
     * everything straight forward and 90 is a flat disc.
     */
    public static Shape ring(DanmakuTemplate template, int amount, float radius, float baseAngle, double distance) {
        return (pos, orientation, tick) -> {
            if (template.level().isClientSide) {
                return ShapeResult.EMPTY_DONE;
            }
            double wideAngle = 360D;
            double rotateAngle = -wideAngle / 2D + baseAngle;
            double stepSize = wideAngle / (amount - 1D);
            Quat rotatedOrientation = orientation.multiply(Quat.fromAxisAngle(Vector3.RIGHT, 90));
            DanmakuTemplate.Builder builder = template.toBuilder();
            List<Danmaku> res = new ArrayList<>(amount);
            for (int i = 0; i < amount; i++) {
                Quat rotate = rotatedOrientation.multiply(Quat.fromAxisAngle(Vector3.UP, rotateAngle)
                        .multiply(Quat.fromAxisAngle(Vector3.LEFT, 90D - radius)));
                Vector3 direction = rotate.rotate(Vector3.FORWARD);
                builder.setDirection(direction).setPos(pos.offset(direction, distance)).setOrientation(rotate);
                res.add(create(builder));
                rotateAngle += stepSize;
            }
            return ShapeResult.done(res);
        };
    }

    /** Like {@link #ring}, but each danmaku gets a random angle within the cone. */
    public static Shape randomRing(DanmakuTemplate template, int amount, float radius, double distance) {
        return (pos, orientation, tick) -> {
            if (template.level().isClientSide) {
                return ShapeResult.EMPTY_DONE;
            }
            RandomSource rand = template.level().random;
            Quat rotatedOrientation = orientation.multiply(Quat.fromAxisAngle(Vector3.RIGHT, 90));
            DanmakuTemplate.Builder builder = template.toBuilder();
            List<Danmaku> res = new ArrayList<>(amount);
            for (int i = 0; i < amount; i++) {
                Quat rotate = rotatedOrientation.multiply(Quat.fromAxisAngle(Vector3.UP, rand.nextDouble() * 360D)
                        .multiply(Quat.fromAxisAngle(Vector3.LEFT, 90D - rand.nextDouble() * radius)));
                Vector3 direction = rotate.rotate(Vector3.FORWARD);
                builder.setDirection(direction).setPos(pos.offset(direction, distance)).setOrientation(rotate);
                res.add(create(builder));
            }
            return ShapeResult.done(res);
        };
    }

    /** A sphere made of {@code bands / 2} circles of {@code rings} danmaku each. */
    public static Shape sphere(DanmakuTemplate template, int rings, int bands, float baseAngle, double distance) {
        int usedBands = bands / 2;
        Shape circle = circle(template, rings, baseAngle, distance);
        return (pos, orientation, tick) -> {
            if (template.level().isClientSide) {
                return ShapeResult.EMPTY_DONE;
            }
            Quat rotatedForward = orientation.multiply(Quat.fromAxisAngle(Vector3.FORWARD, 90));
            float increment = 180F / usedBands;
            List<Danmaku> res = new ArrayList<>();
            for (int i = 0; i < usedBands; i++) {
                Quat rotate = Quat.fromAxisAngle(Vector3.UP, increment * i);
                res.addAll(circle.draw(pos, rotate.multiply(rotatedForward), tick).spawnedDanmaku());
            }
            return ShapeResult.done(res);
        };
    }

    /** Two lines of danmaku trailing back from the tip, like an arrow head. */
    public static Shape arrow(DanmakuTemplate template, int amount, double distance, double width) {
        return (pos, orientation, tick) -> {
            if (template.level().isClientSide) {
                return ShapeResult.EMPTY_DONE;
            }
            Vector3 localForward = orientation.rotate(Vector3.FORWARD);
            Vector3 localLeft = orientation.rotate(Vector3.LEFT);
            Vector3 localRight = orientation.rotate(Vector3.RIGHT);
            DanmakuTemplate.Builder builder = template.toBuilder().setDirection(localForward);
            List<Danmaku> res = new ArrayList<>(amount * 2);
            for (int i = 0; i < amount; i++) {
                Vector3 neutral = pos.offset(localForward, -i * distance);
                res.add(create(builder.setPos(neutral.offset(localLeft, -i * width))));
                res.add(create(builder.setPos(neutral.offset(localRight, -i * width))));
            }
            return ShapeResult.done(res);
        };
    }

    /** Draws another shape several times, spread in a fan like {@link #wide}. */
    public static Shape wideComposite(Level level, Shape shape, int amount, float wideAngle, float baseAngle) {
        return (pos, orientation, tick) -> {
            if (level.isClientSide) {
                return ShapeResult.EMPTY_DONE;
            }
            double rotateAngle = -wideAngle / 2D + baseAngle;
            double stepSize = wideAngle / (amount - 1D);
            List<ShapeResult> results = new ArrayList<>(amount);
            for (int i = 0; i < amount; i++) {
                Quat rotate = orientation.multiply(Quat.fromAxisAngle(Vector3.UP, rotateAngle));
                results.add(shape.draw(pos, rotate, tick));
                rotateAngle += stepSize;
            }
            return ShapeResult.combine(results);
        };
    }

    /** Draws another shape several times, spread in a circle like {@link #circle}. */
    public static Shape circleComposite(Level level, Shape shape, int amount, float baseAngle) {
        float usedBaseAngle = amount % 2 == 0 ? baseAngle + 360F / (amount * 2F) : baseAngle;
        return wideComposite(level, shape, amount, 360F - 360F / amount, usedBaseAngle);
    }

    /** Draws all the shapes every tick, until all of them are done. */
    public static Shape combined(Shape... shapes) {
        List<Shape> list = Arrays.asList(shapes);
        return (pos, orientation, tick) ->
                ShapeResult.combine(list.stream().map(s -> s.draw(pos, orientation, tick)).toList());
    }

    /** Waits {@code delay} ticks before starting to draw the shape. */
    public static Shape delay(Shape shape, int delay) {
        return new Shape() {
            @Override
            public ShapeResult draw(Vector3 pos, Quat orientation, int tick) {
                return tick >= delay ? shape.draw(pos, orientation, tick - delay) : ShapeResult.EMPTY_NOT_DONE;
            }

            @Override
            public void doEffects(Vector3 pos, Quat orientation, int tick, ShapeResult resultThisTick,
                                  List<ShapeResult> allResults) {
                if (tick >= delay) {
                    shape.doEffects(pos, orientation, tick - delay, resultThisTick, allResults);
                }
            }
        };
    }

    /** Draws the shape right away, but keeps going for at least {@code delay} ticks, and delays its effects. */
    public static Shape effectDelay(Shape shape, int delay) {
        return new Shape() {
            @Override
            public ShapeResult draw(Vector3 pos, Quat orientation, int tick) {
                ShapeResult res = shape.draw(pos, orientation, tick);
                return tick < delay ? ShapeResult.notDone(res.spawnedDanmaku()) : res;
            }

            @Override
            public void doEffects(Vector3 pos, Quat orientation, int tick, ShapeResult resultThisTick,
                                  List<ShapeResult> allResults) {
                if (tick >= delay) {
                    shape.doEffects(pos, orientation, tick - delay, resultThisTick, allResults);
                }
            }
        };
    }
}
