// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.spellcard;

import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPSubEntities;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Marisa's Love Sign "Master Spark". One huge rainbow laser that keeps growing.
 */
public class MasterSpark extends SpellcardEntity {
    public MasterSpark(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    @Override
    public void onSpellcardUpdate() {
        if (time == 1) {
            danmakuManager().spawn(DanmakuTemplate.builder()
                    .setUser(getUser())
                    .setMovementData(1.05)
                    .setShot(LibShotData.SHOT_LASER.setDamage(20F)
                            .setSubEntity(GoPSubEntities.MASTER_SPARK.get())
                            .setEnd(200))
                    .build());
        }
    }
}
