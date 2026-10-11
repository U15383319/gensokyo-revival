// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living.ai;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.NodeEvaluator;

/**
 * Flies to wanted positions, and also strafes, which vanilla's flying move control can't. Strafing uses the flying
 * speed in the air and the ground speed on the ground, where it doesn't strafe off ledges.
 */
public class HoverMoveControl extends FlyingMoveControl {

    public HoverMoveControl(Mob mob) {
        super(mob, 10, false);
    }

    @Override
    public void tick() {
        if (operation != Operation.STRAFE) {
            super.tick();
            return;
        }
        mob.setNoGravity(true);
        float mediumSpeed = (float) (speedModifier * mob.getAttributeValue(
                mob.onGround() ? Attributes.MOVEMENT_SPEED : Attributes.FLYING_SPEED));
        float speed = (float) speedModifier * mediumSpeed;
        float forward = strafeForwards;
        float right = strafeRight;
        float length = Math.max(1F, Mth.sqrt(forward * forward + right * right));
        forward *= speed / length;
        right *= speed / length;

        float sin = Mth.sin(mob.getYRot() * Mth.DEG_TO_RAD);
        float cos = Mth.cos(mob.getYRot() * Mth.DEG_TO_RAD);
        float moveX = forward * cos - right * sin;
        float moveZ = right * cos + forward * sin;
        // Only on the ground, where it keeps the mob from walking off ledges. DanmakuCore checked in the air too,
        // where there is never ground to walk on, so strafing mobs flew straight at their target instead
        NodeEvaluator nodes = mob.getNavigation().getNodeEvaluator();
        if (mob.onGround() && nodes != null && nodes.getBlockPathType(mob.level(), Mth.floor(mob.getX() + moveX),
                Mth.floor(mob.getY()), Mth.floor(mob.getZ() + moveZ)) != BlockPathTypes.WALKABLE) {
            strafeForwards = 1F;
            strafeRight = 0F;
            speed = mediumSpeed;
        }
        mob.setSpeed(speed);
        mob.setZza(strafeForwards);
        mob.setXxa(strafeRight);
        operation = Operation.WAIT;
    }
}
