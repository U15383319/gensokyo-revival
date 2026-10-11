// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living.ai;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Wanders to random places up to 10 blocks away and 7 up or down, in the air too. */
public class WanderHoverGoal extends RandomStrollGoal {

    public WanderHoverGoal(PathfinderMob mob, double speed, int interval) {
        super(mob, speed, interval);
    }

    @Nullable
    @Override
    protected Vec3 getPosition() {
        return FlyingRandomPos.getPos(mob, 10, 7);
    }
}
