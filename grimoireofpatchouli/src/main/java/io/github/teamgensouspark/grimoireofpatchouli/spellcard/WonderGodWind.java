// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.spellcard;

import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Sanae's Great Miracle "Yasaka's Divine Wind". Rings of blue orbs, with waves of ovals that start one after another.
 */
public class WonderGodWind extends SpellcardEntity {
    public WonderGodWind(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    @Override
    public void onSpellcardUpdate() {
        if (time % 10 == 0) {
            DanmakuCreationHelper.createCircleShot(DanmakuTemplate.builder()
                    .setUser(getUser())
                    .setShot(LibShotData.SHOT_MEDIUM.setSize(1F).setMainColor(LibColor.COLOR_VANILLA_BLUE))
                    .build(), 12, 0F, 0.7D);
        }
        if (time % 30 == 0) {
            int color = time % 20 == 0 ? LibColor.COLOR_SATURATED_GREEN : LibColor.COLOR_VANILLA_BLUE;
            for (int d = 5; d >= 0; d--) {
                DanmakuCreationHelper.createCircleShot(DanmakuTemplate.builder()
                        .setUser(getUser())
                        .setShot(LibShotData.SHOT_OVAL.setMainColor(color).setSize(0.8F).setDelay(12 - d))
                        .build(), 20, d, d);
            }
        }
    }
}
