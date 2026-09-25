// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Which danmaku {@link DanmakuHelper#removeDanmaku} clears.
 */
public enum RemoveMode {
    /** Everything. */
    ALL {
        @Override
        public boolean shouldRemove(Danmaku danmaku, Entity center) {
            return true;
        }
    },
    /** Danmaku not fired by players. */
    ENEMY {
        @Override
        public boolean shouldRemove(Danmaku danmaku, Entity center) {
            return !(danmaku.user() instanceof Player);
        }
    },
    /** Danmaku fired by players. */
    PLAYER {
        @Override
        public boolean shouldRemove(Danmaku danmaku, Entity center) {
            return danmaku.user() instanceof Player;
        }
    },
    /** Danmaku fired by someone other than the center entity. */
    OTHER {
        @Override
        public boolean shouldRemove(Danmaku danmaku, Entity center) {
            return danmaku.user() != null && danmaku.user() != center;
        }
    };

    public abstract boolean shouldRemove(Danmaku danmaku, Entity center);
}
