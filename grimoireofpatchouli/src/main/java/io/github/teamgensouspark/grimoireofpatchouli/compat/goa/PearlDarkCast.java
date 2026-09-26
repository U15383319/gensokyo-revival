// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.compat.goa;

import arekkuusu.grimoireofalice.common.entity.EntityHakureiOrb;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Reimu's "Pearl Cast into the Dark": three big yin-yang orbs of Grimoire of Alice fall from above her and roll off
 * where she looks. Only registered when Grimoire of Alice is installed.
 */
public class PearlDarkCast extends SpellcardEntity {
    static final float ORB_SIZE = 4F;

    public PearlDarkCast(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    @Override
    public void onSpellcardUpdate() {
        if (time != 10 && time != 30 && time != 60) {
            return;
        }
        LivingEntity user = getUser();
        Level level = user.level();
        if (!level.isClientSide) {
            EntityHakureiOrb orb = new EntityHakureiOrb(level, user);
            orb.setSize(ORB_SIZE);
            level.addFreshEntity(orb);
        }
    }
}
