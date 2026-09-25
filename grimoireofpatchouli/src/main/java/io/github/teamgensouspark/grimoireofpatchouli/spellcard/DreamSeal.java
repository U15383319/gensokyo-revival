// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.spellcard;

import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPSubEntities;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.subentity.BuiltinSubEntities;
import io.github.teamgensouspark.kekkai.lib.AtomColors;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Reimu's Spirit Sign "Fantasy Seal". Colorful orbs rise around the user one by one and chase the target.
 */
public class DreamSeal extends SpellcardEntity {
    private final Iterator<Integer> colors;

    public DreamSeal(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
        List<Integer> list = new ArrayList<>(List.of(LibColor.COLOR_SATURATED_BLUE, LibColor.COLOR_SATURATED_GREEN,
                LibColor.COLOR_SATURATED_RED, LibColor.COLOR_SATURATED_YELLOW, LibColor.COLOR_VANILLA_WHITE,
                AtomColors.ATOM_COLOR_RED, AtomColors.ATOM_COLOR_CYAN, AtomColors.ATOM_COLOR_GREEN,
                AtomColors.ATOM_COLOR_YELLOW));
        Collections.shuffle(list);
        this.colors = list.iterator();
    }

    @Override
    public void onSpellcardUpdate() {
        if (time <= 4 || time % 4 != 0 || !colors.hasNext()) {
            return;
        }
        LivingEntity user = getUser();
        Vector3 pos = Vector3.posOf(user).offset(Vector3.randomDirection(), rng.nextDouble() + 1.2).add(0, 2, 0);
        ShotData shot = LibShotData.SHOT_MEDIUM.setMainColor(colors.next())
                .setDelay(rng.nextInt(4))
                .setSize(rng.nextFloat() + 1.3F)
                .setDamage(8)
                .setSubEntity(GoPSubEntities.DREAM_SEAL.get());
        DanmakuTemplate.Builder builder = DanmakuTemplate.builder()
                .setUser(user)
                .setMovementData(1.2)
                .setPos(pos);
        if (target != null) {
            shot = BuiltinSubEntities.Homing.withTarget(shot, target);
            builder.setDirection(Vector3.directionToEntity(user, target));
        }
        danmakuManager().spawn(builder.setShot(shot).build());
    }
}
