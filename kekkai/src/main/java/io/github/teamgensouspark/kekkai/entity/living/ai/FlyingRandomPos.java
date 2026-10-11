// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Random places for hovering mobs to go to, in the air as well as on the ground. Like vanilla's random positions,
 * it tries ten places around the mob and keeps the one the mob likes best, staying near its home if it has one.
 */
public final class FlyingRandomPos {

    private FlyingRandomPos() {
    }

    @Nullable
    public static Vec3 getPos(PathfinderMob mob, int maxXz, int maxY) {
        return generate(mob, maxXz, maxY, null);
    }

    /** A place on the side of {@code target}. */
    @Nullable
    public static Vec3 getPosTowards(PathfinderMob mob, int maxXz, int maxY, Vec3 target) {
        return generate(mob, maxXz, maxY, target.subtract(mob.position()));
    }

    /** A place on the side away from {@code awayFrom}. */
    @Nullable
    public static Vec3 getPosAway(PathfinderMob mob, int maxXz, int maxY, Vec3 awayFrom) {
        return generate(mob, maxXz, maxY, mob.position().subtract(awayFrom));
    }

    @Nullable
    private static Vec3 generate(PathfinderMob mob, int maxXz, int maxY, @Nullable Vec3 direction) {
        RandomSource random = mob.getRandom();
        boolean nearHome = false;
        if (mob.hasRestriction()) {
            double distance = mob.getRestrictCenter().distSqr(mob.blockPosition()) + 4;
            double maxDistance = mob.getRestrictRadius() + maxXz;
            nearHome = distance < maxDistance * maxDistance;
        }

        Vec3 best = null;
        float bestWeight = -99999F;
        for (int i = 0; i < 10; i++) {
            int x = random.nextInt(2 * maxXz + 1) - maxXz;
            int y = random.nextInt(2 * maxY + 1) - maxY;
            int z = random.nextInt(2 * maxXz + 1) - maxXz;
            if (direction != null && x * direction.x + y * direction.y + z * direction.z < 0) {
                continue;
            }
            if (mob.hasRestriction() && maxXz > 1) {
                BlockPos home = mob.getRestrictCenter();
                x += towardsHome(random, mob.getX(), home.getX(), maxXz);
                y += towardsHome(random, mob.getY(), home.getY(), maxY);
                z += towardsHome(random, mob.getZ(), home.getZ(), maxXz);
            }
            BlockPos pos = BlockPos.containing(mob.getX() + x, mob.getY() + y, mob.getZ() + z);
            if ((!nearHome || mob.isWithinRestriction(pos))
                    && (mob.getNavigation().isStableDestination(pos) || mob.level().isEmptyBlock(pos))) {
                float weight = mob.getWalkTargetValue(pos);
                if (weight > bestWeight) {
                    bestWeight = weight;
                    best = new Vec3(mob.getX() + x, mob.getY() + y, mob.getZ() + z);
                }
            }
        }
        return best;
    }

    private static int towardsHome(RandomSource random, double pos, int home, int max) {
        int step = random.nextInt(Math.max(1, max / 2));
        return pos > home ? -step : step;
    }
}
