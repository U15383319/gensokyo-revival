// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

/**
 * Mobs that come to help their own kind: when one is hurt, the others of the same type within
 * {@link #callDistance()} go after whoever it is fighting. DanmakuCore's {@code CallableEntity} had this, but nothing
 * ever made the call; {@link DanmakuMob} makes it whenever it is hurt.
 */
public interface CallableMob {

    default int callDistance() {
        return 16;
    }

    /** {@code caller} was hurt: this goes after its attacker, or else whatever it is fighting. */
    default void onCalled(LivingEntity caller) {
        LivingEntity enemy = enemyOf(caller);
        if (enemy == null || enemy == this || enemy instanceof CallableMob && enemy.getType() == caller.getType()) {
            return;
        }
        if (this instanceof Mob mob) {
            mob.setTarget(enemy);
        } else if (this instanceof LivingEntity living) {
            living.setLastHurtByMob(enemy);
        }
    }

    /** Calls the mobs of the same type around {@code caller}. */
    static void callAround(LivingEntity caller, int distance) {
        caller.level().getEntitiesOfClass(LivingEntity.class, caller.getBoundingBox().inflate(distance),
                        other -> other != caller && other instanceof CallableMob && other.getType() == caller.getType()
                                && other.isAlive())
                .forEach(other -> ((CallableMob) other).onCalled(caller));
    }

    @Nullable
    private static LivingEntity enemyOf(LivingEntity caller) {
        if (caller.getLastHurtByMob() != null) {
            return caller.getLastHurtByMob();
        }
        if (caller.getLastDamageSource() != null && caller.getLastDamageSource().getEntity() instanceof Mob mob) {
            return mob;
        }
        LivingEntity fighting = caller instanceof Mob mob ? mob.getTarget() : caller.getKillCredit();
        return fighting != null ? fighting : caller.getLastHurtMob();
    }
}
