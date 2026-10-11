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
package net.katsstuff.journeytogensokyo.spellcard;

import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.shape.ShapeHandler;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.katsstuff.journeytogensokyo.helper.JTGSounds;
import net.katsstuff.journeytogensokyo.shape.ShapeWideSlow;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Night Sign "Night Bird": for four seconds, sweeping fans of blue and cyan circles in turns, a few rows high, each
 * row a little faster than the one before.
 */
public class SpellcardNightBird extends SpellcardEntity {

    public SpellcardNightBird(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    @Override
    public void onSpellcardUpdate() {
        if (time >= 80) {
            return;
        }
        if (time % 20 == 0) {
            spawnWave(LibColor.COLOR_SATURATED_BLUE, false);
        }
        if (time % 20 == 10) {
            spawnWave(LibColor.COLOR_SATURATED_CYAN, true);
        }
    }

    private void spawnWave(int color, boolean reverse) {
        danmakuLevel = KekkaiConfig.DanmakuLevel.NORMAL;
        int multiplier = danmakuLevel.getMultiplier();
        int waves = multiplier / 2;
        int height = multiplier / 2;
        for (int i = 1; i <= Math.max(2, waves); i++) {
            for (int j = -height; j <= height; j++) {
                DanmakuTemplate template = DanmakuTemplate.builder()
                        .setUser(getUser())
                        .setSource(cardEntity)
                        .setShot(LibShotData.SHOT_CIRCLE.setEdgeColor(color))
                        .setMovementData(0.2D + 0.025D * i)
                        .setOrientation(Quat.fromEuler(0F, 5 * j, 0F))
                        .build();
                ShapeHandler.createShape(new ShapeWideSlow(template, multiplier * 2, 45F, 20F, i * 0.5D, 8, reverse),
                        getUser());
                JTGSounds.playShotAt(level(), template.pos(), 0.1F);
            }
        }
    }
}
