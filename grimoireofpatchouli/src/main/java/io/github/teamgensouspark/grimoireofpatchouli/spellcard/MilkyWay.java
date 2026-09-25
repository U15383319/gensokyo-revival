// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.spellcard;

import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.lib.AtomColors;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Marisa's Magic Sign "Milky Way". Circles of stars in three colors.
 */
public class MilkyWay extends SpellcardEntity {
    public MilkyWay(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    private DanmakuTemplate stars(ShotData shot) {
        return DanmakuTemplate.builder().setUser(getUser()).setShot(shot).build();
    }

    @Override
    public void onSpellcardUpdate() {
        if (time % 8 == 0) {
            DanmakuCreationHelper.createCircleShot(
                    stars(LibShotData.SHOT_STAR.setMainColor(AtomColors.ATOM_COLOR_RED)), 11, time % 20, 1D);
        }
        if (time % 6 == 0) {
            DanmakuCreationHelper.createCircleShot(
                    stars(LibShotData.SHOT_STAR.setMainColor(AtomColors.ATOM_COLOR_GREEN).scaleSize(0.3F)), 8,
                    time % 10, 1D);
        }
        if (time % 12 == 0) {
            DanmakuCreationHelper.createCircleShot(
                    stars(LibShotData.SHOT_STAR.setMainColor(AtomColors.ATOM_COLOR_CYAN)), 11, time % 20, 1D);
        }
    }
}
