// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living;

import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/**
 * Entities on the same side: danmaku shot by one don't hurt another, but when one is shot down, the explosion hurts
 * the others around it, see {@link DanmakuMob}. DanmakuCore's {@code AllyDanmakuHitBehavior}.
 */
public interface DanmakuAlly {

    /** If danmaku from {@code shooter} should pass through {@code hit} harmlessly. */
    static boolean areAllies(@Nullable Entity shooter, Entity hit) {
        return shooter instanceof DanmakuAlly && hit instanceof DanmakuAlly;
    }
}
