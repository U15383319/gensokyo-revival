// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.shape;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * The danmaku a shape created in one tick, and whether the shape is finished.
 *
 * @param done           If false, the shape is drawn again next tick.
 * @param spawnedDanmaku Danmaku created this tick. They are not spawned yet when the shape returns them.
 */
public record ShapeResult(boolean done, List<Danmaku> spawnedDanmaku) {
    public static final ShapeResult EMPTY_DONE = new ShapeResult(true, List.of());
    public static final ShapeResult EMPTY_NOT_DONE = new ShapeResult(false, List.of());

    public ShapeResult {
        spawnedDanmaku = List.copyOf(spawnedDanmaku);
    }

    public static ShapeResult done(Collection<Danmaku> spawnedDanmaku) {
        return new ShapeResult(true, List.copyOf(spawnedDanmaku));
    }

    public static ShapeResult notDone(Collection<Danmaku> spawnedDanmaku) {
        return new ShapeResult(false, List.copyOf(spawnedDanmaku));
    }

    /** Combines results. Done only if all of them are done. */
    public static ShapeResult combine(Collection<ShapeResult> results) {
        boolean done = true;
        List<Danmaku> all = new ArrayList<>();
        for (ShapeResult result : results) {
            done &= result.done();
            all.addAll(result.spawnedDanmaku());
        }
        return new ShapeResult(done, all);
    }
}
