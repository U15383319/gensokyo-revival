// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living.ai;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Paths for hovering mobs. In the air they skip ahead to any node up to six blocks away they can fly straight to;
 * on the ground they follow the path like walking mobs. Paths to entities end one block above them.
 */
public class HoverNavigation extends FlyingPathNavigation {

    public HoverNavigation(Mob mob, Level level) {
        super(mob, level);
        setCanOpenDoors(false);
        setCanFloat(true);
        setCanPassDoors(true);
    }

    @Nullable
    @Override
    public Path createPath(Entity entity, int accuracy) {
        return createPath(entity.blockPosition().above(), accuracy);
    }

    @Override
    protected void followThePath() {
        if (mob.onGround()) {
            super.followThePath();
            return;
        }
        Vec3 pos = getTempMobPos();
        float width = mob.getBbWidth() * mob.getBbWidth();
        if (pos.distanceToSqr(path.getEntityPosAtNode(mob, path.getNextNodeIndex())) < width) {
            path.advance();
        }
        for (int i = Math.min(path.getNextNodeIndex() + 6, path.getNodeCount() - 1); i > path.getNextNodeIndex(); i--) {
            Vec3 node = path.getEntityPosAtNode(mob, i);
            if (node.distanceToSqr(pos) <= 36 && canMoveDirectly(pos, node)) {
                path.setNextNodeIndex(i);
                break;
            }
        }
        doStuckDetection(pos);
    }
}
