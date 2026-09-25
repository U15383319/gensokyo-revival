// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class KekkaiConfig {
    public static final Common COMMON;
    public static final ForgeConfigSpec COMMON_SPEC;

    static {
        Pair<Common, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON = pair.getLeft();
        COMMON_SPEC = pair.getRight();
    }

    private KekkaiConfig() {
    }

    public static final class Common {
        public final ForgeConfigSpec.IntValue resyncInterval;
        public final ForgeConfigSpec.EnumValue<DanmakuLevel> danmakuLevel;

        Common(ForgeConfigSpec.Builder builder) {
            builder.push("danmaku");
            resyncInterval = builder
                    .comment("How often, in ticks, the server resends each danmaku to correct client drift. 0 disables.")
                    .defineInRange("resyncInterval", 100, 0, 72000);
            danmakuLevel = builder
                    .comment("The difficulty of danmaku. Changes the damage dealt by danmaku from non-players.")
                    .defineEnum("danmakuLevel", DanmakuLevel.NORMAL);
            builder.pop();
        }
    }

    /** Difficulty of danmaku, same levels as DanmakuCore's {@code EnumDanmakuLevel}. */
    public enum DanmakuLevel {
        PEACEFUL(0, 1F),
        EASY(1, 0.7F),
        NORMAL(2, 1F),
        HARD(3, 1.3F),
        LUNATIC(5, 1.5F),
        EXTRA(7, 2F),
        LAST_SPELL(10, 2.5F),
        LAST_WORD(12, 3F);

        private final int multiplier;
        private final float damageMultiplier;

        DanmakuLevel(int multiplier, float damageMultiplier) {
            this.multiplier = multiplier;
            this.damageMultiplier = damageMultiplier;
        }

        /** Used by patterns to scale the amount of danmaku. */
        public int getMultiplier() {
            return multiplier;
        }

        /** Multiplier on damage from non-player danmaku. */
        public float damageMultiplier() {
            return damageMultiplier;
        }
    }
}
