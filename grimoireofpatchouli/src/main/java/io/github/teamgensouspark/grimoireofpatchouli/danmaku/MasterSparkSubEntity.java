// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.danmaku;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.data.OrientedBoundingBox;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.subentity.BuiltinSubEntities;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;

import java.util.List;

/**
 * Marisa's Master Spark. A rainbow laser that grows longer, wider and stronger every tick.
 */
public class MasterSparkSubEntity extends BuiltinSubEntities.ShiftingRainbow {

    @Override
    public void tick(Danmaku danmaku) {
        ShotData shot = danmaku.shot();
        ShotData grown = shot.setDamage(shot.damage() + 0.05F)
                .setSize(shot.sizeX() + 0.03F, shot.sizeY() + 0.03F, shot.sizeZ() + 1F);
        danmaku.setShot(grown);
        danmaku.setRawBoundingBoxes(List.of(
                new OrientedBoundingBox(Danmaku.createRawBoundingBox(grown), Vector3.ZERO, Quat.IDENTITY)));
        super.tick(danmaku);
    }
}
