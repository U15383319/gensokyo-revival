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
 * Koishi's Instinct "Release of the Id". Two rings of hearts spinning in opposite directions.
 */
public class IDRelease extends SpellcardEntity {
    public IDRelease(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    @Override
    public void onSpellcardUpdate() {
        if (time % 3 != 0) {
            return;
        }
        DanmakuTemplate hearts = DanmakuTemplate.builder()
                .setUser(getUser())
                .setShot(LibShotData.SHOT_HEART.setMainColor(AtomColors.ATOM_COLOR_RED))
                .build();
        DanmakuCreationHelper.createCircleShot(hearts, 11, time, 1D);
        DanmakuCreationHelper.createCircleShot(hearts, 11, -time, 1D);
    }
}
