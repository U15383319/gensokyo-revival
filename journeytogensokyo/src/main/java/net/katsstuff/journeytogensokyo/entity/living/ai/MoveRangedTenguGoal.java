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
package net.katsstuff.journeytogensokyo.entity.living.ai;

import io.github.teamgensouspark.kekkai.entity.living.ai.MoveRangedGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;

/**
 * The ranged movement of the crow tengu, which keeps the paths its phase gives it to hop around: in range, it only
 * stops a path that ends within 5 blocks of the target. 1.12.2 also used the horizontal range for the height.
 */
public class MoveRangedTenguGoal extends MoveRangedGoal {

    public MoveRangedTenguGoal(Mob mob, double speed, float maxDistanceXZ) {
        super(mob, speed, maxDistanceXZ, maxDistanceXZ);
    }

    @Override
    protected void stopApproaching(LivingEntity target) {
        Path path = mob.getNavigation().getPath();
        if (path != null) {
            Node last = path.getEndNode();
            if (last != null && target.distanceToSqr(last.x, last.y, last.z) < 5 * 5) {
                mob.getNavigation().stop();
            }
        }
    }
}
