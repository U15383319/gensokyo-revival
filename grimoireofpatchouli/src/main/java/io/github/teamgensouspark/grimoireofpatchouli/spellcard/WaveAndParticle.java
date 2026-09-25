// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.spellcard;

import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.AtomColors;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Yukari's Boundary Sign "Boundary of Wave and Particle". Rice shots in a spiral that turns faster and faster.
 */
public class WaveAndParticle extends SpellcardEntity {
    public WaveAndParticle(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    @Override
    public void onSpellcardUpdate() {
        // love from gsko
        if (time % 2 != 0) {
            return;
        }
        float angle = 5 * (float) (Math.PI / 180 * time * ((float) time / 5));
        DanmakuCreationHelper.createCircleShot(DanmakuTemplate.builder()
                .setUser(getUser())
                .setShot(LibShotData.SHOT_RICE.setMainColor(AtomColors.ATOM_COLOR_PURPLE))
                .build(), 9, angle, 0D);
    }
}
