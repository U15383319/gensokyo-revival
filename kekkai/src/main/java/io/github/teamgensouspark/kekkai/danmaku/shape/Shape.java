// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.shape;

import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;

import java.util.List;

/**
 * A pattern of danmaku. Shapes only create danmaku, spawning them is up to the caller, usually
 * {@link ShapeHandler} or {@link io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper}.
 *
 * <p>A shape can take several ticks to finish. It is drawn once per tick, with {@code tick} counting from 0, until it
 * returns a result that is done.
 */
@FunctionalInterface
public interface Shape {

    /**
     * @param pos         Where the shape is centered.
     * @param orientation Which way the shape is facing.
     * @param tick        How many ticks this shape has been drawn for.
     */
    ShapeResult draw(Vector3 pos, Quat orientation, int tick);

    /**
     * Called after each draw, with the result of this tick and all earlier ones. Use for sounds and particles.
     */
    default void doEffects(Vector3 pos, Quat orientation, int tick, ShapeResult resultThisTick,
                           List<ShapeResult> allResults) {
    }
}
