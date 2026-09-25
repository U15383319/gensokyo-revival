// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.spellcard;

import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.AtomColors;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Marisa's Light Sign "Earth Light Ray". Pillars of light rise at random places around the user.
 */
public class EarthLight extends SpellcardEntity {
    public EarthLight(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    private double randomOffset() {
        return (rng.nextBoolean() ? -1 : 1) * rng.nextDouble() * 25;
    }

    @Override
    public void onSpellcardUpdate() {
        if (time % 2 != 0) {
            return;
        }
        DanmakuCreationHelper.createCircleShot(DanmakuTemplate.builder()
                .setUser(getUser())
                .setPos(posUser().add(randomOffset(), 0, randomOffset()))
                .setShot(LibShotData.SHOT_LASER.setMainColor(AtomColors.ATOM_COLOR_CYAN))
                .setDirection(Vector3.UP.rotate(rng.nextDouble() * 6, Vector3.FORWARD))
                .setMovementData(0)
                .build(), 1, 1F, 1D);
    }
}
