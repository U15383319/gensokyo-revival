// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living;

import io.github.teamgensouspark.kekkai.entity.living.ai.HoverNavigation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The hovering flight of {@link DanmakuCreature} and {@link DanmakuMob}. Off the ground they fly: gravity doesn't
 * pull them, so they stay where they stop, and they don't take fall damage. On the ground they walk. Places in the
 * air are worth more to them than places on the ground.
 */
public final class Hover {

    private Hover() {
    }

    /** Adds the flying speed hovering mobs need. */
    public static AttributeSupplier.Builder attributes(AttributeSupplier.Builder builder) {
        return builder.add(Attributes.FLYING_SPEED, 0.4);
    }

    static PathNavigation navigation(Mob mob, Level level) {
        return new HoverNavigation(mob, level);
    }

    /** Moves a mob that is off the ground. Returns false for one on the ground, which travels as usual. */
    static boolean travel(Mob mob, Vec3 input) {
        if (!mob.isEffectiveAi() || mob.onGround()) {
            return false;
        }
        mob.moveRelative(0.1F, input);
        mob.move(MoverType.SELF, mob.getDeltaMovement());
        mob.setDeltaMovement(mob.getDeltaMovement().scale(0.9));
        mob.calculateEntityAnimation(false);
        return true;
    }

    static float walkTargetValue(Mob mob, BlockPos pos, float value) {
        return mob.level().isEmptyBlock(pos) ? value + 5F : value;
    }
}
