// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/** Like vanilla's move towards target, but to a random place in the air on the target's side. */
public class MoveTowardsTargetHoverGoal extends Goal {
    protected final PathfinderMob mob;
    private final double speed;
    private final float maxDistance;
    @Nullable
    private LivingEntity target;
    private Vec3 wanted = Vec3.ZERO;

    public MoveTowardsTargetHoverGoal(PathfinderMob mob, double speed, float maxDistance) {
        this.mob = mob;
        this.speed = speed;
        this.maxDistance = maxDistance;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        target = mob.getTarget();
        if (target == null || target.distanceToSqr(mob) > maxDistance * maxDistance) {
            return false;
        }
        Vec3 pos = FlyingRandomPos.getPosTowards(mob, 16, 7, target.position());
        if (pos == null) {
            return false;
        }
        wanted = pos;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getNavigation().isDone() && target != null && target.isAlive()
                && target.distanceToSqr(mob) < maxDistance * maxDistance;
    }

    @Override
    public void start() {
        mob.getNavigation().moveTo(wanted.x, wanted.y, wanted.z, speed);
    }

    @Override
    public void stop() {
        target = null;
    }
}
