// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Keeps a mob at shooting range from its target, like vanilla's bow attack without the attack: it closes in until it
 * has seen the target for a second while in range, then strafes around it and flies up and down to keep within
 * {@code maxDistanceY} of its height. The danmaku come from the mob's phases.
 */
public class MoveRangedGoal extends Goal {
    protected final Mob mob;
    protected final double speed;
    protected final float maxDistanceXZSqr;
    protected final float maxDistanceYSqr;
    protected int seeTime;
    protected boolean strafingClockwise;
    protected boolean strafingBackwards;
    protected boolean flyingUp;
    protected int strafingTime = -1;

    public MoveRangedGoal(Mob mob, double speed, float maxDistanceXZ, float maxDistanceY) {
        this.mob = mob;
        this.speed = speed;
        this.maxDistanceXZSqr = maxDistanceXZ * maxDistanceXZ;
        this.maxDistanceYSqr = maxDistanceY * maxDistanceY;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return mob.getTarget() != null;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse() || !mob.getNavigation().isDone();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        super.stop();
        seeTime = 0;
    }

    /** In range: stop closing in, to strafe instead. */
    protected void stopApproaching(LivingEntity target) {
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null) {
            return;
        }
        // The height is checked on its own
        double distanceXZ = mob.distanceToSqr(target.getX(), mob.getY(), target.getZ());
        double distanceY = mob.getY() - target.getY();
        boolean canSee = mob.getSensing().hasLineOfSight(target);
        if (canSee != seeTime > 0) {
            seeTime = 0;
        }
        seeTime += canSee ? 1 : -1;

        if ((distanceXZ <= maxDistanceXZSqr || Math.abs(distanceY) <= maxDistanceYSqr) && seeTime >= 20) {
            stopApproaching(target);
            strafingTime++;
        } else {
            mob.getNavigation().moveTo(target, speed);
            strafingTime = -1;
        }

        if (strafingTime >= 20) {
            if (mob.getRandom().nextFloat() < 0.3F) {
                strafingClockwise = !strafingClockwise;
            }
            if (mob.getRandom().nextFloat() < 0.3F) {
                strafingBackwards = !strafingBackwards;
            }
            strafingTime = 0;
        }

        if (strafingTime > -1) {
            if (distanceXZ > maxDistanceXZSqr * 0.75F) {
                strafingBackwards = false;
            } else if (distanceXZ < maxDistanceXZSqr * 0.25F) {
                strafingBackwards = true;
            }
            if (distanceY > maxDistanceYSqr * 0.5F) {
                flyingUp = false;
            } else if (distanceY < maxDistanceYSqr * -0.5F) {
                flyingUp = true;
            }
            mob.getMoveControl().strafe(strafingBackwards ? -0.5F : 0.5F, strafingClockwise ? 0.5F : -0.5F);
            mob.setYya(flyingUp ? 0.5F : -0.5F);
            mob.lookAt(target, 30F, 30F);
        } else {
            mob.getLookControl().setLookAt(target, 30F, 30F);
        }
    }
}
