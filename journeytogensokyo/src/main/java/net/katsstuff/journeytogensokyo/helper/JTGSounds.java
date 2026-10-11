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
package net.katsstuff.journeytogensokyo.helper;

import io.github.teamgensouspark.kekkai.danmaku.DanmakuHelper;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * DanmakuCore's shot sound came from the Touhou games and isn't in kekkai, so a vanilla sound stands in for it.
 */
public final class JTGSounds {

    private JTGSounds() {
    }

    public static void playShot(Entity entity) {
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.SNOWBALL_THROW,
                SoundSource.HOSTILE, 0.5F, 1.4F);
    }

    /** DanmakuCore's power up sound, which mobs played as they charged up. */
    public static void playPowerUp(Entity entity) {
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.BEACON_POWER_SELECT,
                SoundSource.HOSTILE, 0.5F, 1.5F);
    }

    /** The volume of 1.12.2's shot sounds, which spellcards often played quietly. */
    public static void playShotAt(Level level, Vector3 pos, float volume) {
        DanmakuHelper.playSoundAt(level, pos, SoundEvents.SNOWBALL_THROW, volume * 2.5F, 1.4F);
    }
}
