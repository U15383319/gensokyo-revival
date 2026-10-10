// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class KekkaiConfig {
    public static final Common COMMON;
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Client CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;

    static {
        Pair<Common, ForgeConfigSpec> common = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON = common.getLeft();
        COMMON_SPEC = common.getRight();
        Pair<Client, ForgeConfigSpec> client = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT = client.getLeft();
        CLIENT_SPEC = client.getRight();
    }

    private KekkaiConfig() {
    }

    public static final class Common {
        public final ForgeConfigSpec.IntValue resyncInterval;
        public final ForgeConfigSpec.EnumValue<DanmakuLevel> danmakuLevel;
        public final ForgeConfigSpec.BooleanValue resetBombsOnDeath;
        public final ForgeConfigSpec.IntValue defaultLives;
        public final ForgeConfigSpec.IntValue defaultBombs;
        public final ForgeConfigSpec.BooleanValue deathDrops;

        Common(ForgeConfigSpec.Builder builder) {
            builder.push("danmaku");
            resyncInterval = builder
                    .comment("How often, in ticks, the server resends each danmaku to correct client drift. 0 disables.")
                    .defineInRange("resyncInterval", 100, 0, 72000);
            danmakuLevel = builder
                    .comment("The difficulty of danmaku. Changes the damage dealt by danmaku from non-players.")
                    .defineEnum("danmakuLevel", DanmakuLevel.NORMAL);
            builder.pop();

            builder.push("gameplay");
            resetBombsOnDeath = builder
                    .comment("If bombs are reset to the default amount each time a player loses a life")
                    .define("resetBombsOnDeath", true);
            defaultLives = builder
                    .comment("Lives new players start with. A player killed by danmaku loses a life instead of dying.")
                    .defineInRange("defaultLives", 2, 0, 9);
            defaultBombs = builder
                    .comment("Bombs new players start with. Declaring a spellcard costs as many bombs as its level.")
                    .defineInRange("defaultBombs", 2, 0, 9);
            deathDrops = builder
                    .comment("If bosses and players killed by a player drop power, points and bombs (and bosses a life),",
                            "which fly to the killer")
                    .define("deathDrops", true);
            builder.pop();
        }
    }

    public static final class Client {
        public final ForgeConfigSpec.BooleanValue showHud;
        public final ForgeConfigSpec.IntValue hudX;
        public final ForgeConfigSpec.IntValue hudY;

        Client(ForgeConfigSpec.Builder builder) {
            builder.push("hud");
            showHud = builder
                    .comment("Show power, score, lives and bombs")
                    .define("showHud", true);
            hudX = builder
                    .comment("Distance of the HUD from the left edge of the screen")
                    .defineInRange("x", 8, 0, 10000);
            hudY = builder
                    .comment("Distance of the bottom of the HUD from the bottom edge of the screen")
                    .defineInRange("y", 24, 0, 10000);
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
