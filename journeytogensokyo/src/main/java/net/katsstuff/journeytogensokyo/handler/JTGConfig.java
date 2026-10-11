/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.handler;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The 1.12.2 spawn settings became data: the spawn weights and group sizes are in the biome modifiers under
 * {@code data/journeytogensokyo/forge/biome_modifier}, so data packs change them.
 */
public final class JTGConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue NEUTRAL_FAIRIES;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("behavior");
        NEUTRAL_FAIRIES = builder
                .comment("If fairies only attack players who hurt them")
                .define("neutralFairies", true);
        builder.pop();
        SPEC = builder.build();
    }

    private JTGConfig() {
    }
}
