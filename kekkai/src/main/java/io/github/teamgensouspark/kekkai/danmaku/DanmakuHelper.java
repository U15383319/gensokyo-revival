// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku;

import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Helpers for working with danmaku in the world.
 */
public final class DanmakuHelper {
    /** A good gravity for falling danmaku. */
    public static final double GRAVITY_DEFAULT = -0.03;

    private DanmakuHelper() {
    }

    public static void playSoundAt(Level level, Vector3 pos, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, pos.x(), pos.y(), pos.z(), sound, SoundSource.NEUTRAL, volume, pitch);
    }

    /** An explosion sound and particles, without an actual explosion. */
    public static void explosionEffect(Level level, Vector3 pos, float explosionSize) {
        level.playSound(null, pos.x(), pos.y(), pos.z(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2F, 3F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(explosionSize >= 2F ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION,
                    pos.x(), pos.y(), pos.z(), 1, 0, 0, 0, 0);
        }
    }

    /**
     * Removes danmaku around an entity.
     *
     * @param dropBonus If the removed danmaku should turn into score items.
     * @return How many danmaku were removed.
     */
    public static int removeDanmaku(Entity center, double range, RemoveMode mode, boolean dropBonus) {
        List<Danmaku> present = DanmakuManager.get(center.level()).getDanmakuInAABB(
                center.getBoundingBox().inflate(range), d -> mode.shouldRemove(d, center));
        for (Danmaku danmaku : present) {
            if (dropBonus) {
                finishDanmaku(danmaku);
            } else {
                danmaku.kill();
            }
        }
        return present.size();
    }

    /**
     * Kills the danmaku, and drops green score items flying towards whoever last hurt its user. Long danmaku drop one
     * item per block of length.
     */
    public static void finishDanmaku(Danmaku danmaku) {
        danmaku.kill();
        Level level = danmaku.level();
        if (level.isClientSide) {
            return;
        }
        ShotData shot = danmaku.shot();
        @Nullable LivingEntity target = null;
        if (danmaku.user() != null && danmaku.user().getLastDamageSource() != null
                && danmaku.user().getLastDamageSource().getDirectEntity() instanceof LivingEntity living) {
            target = living;
        }
        Vector3 pos = danmaku.pos();
        Vector3 launchDirection = target == null ? Vector3.DOWN : Vector3.directionToEntity(pos, target);

        if (shot.sizeZ() > 1F && shot.sizeZ() / shot.sizeX() > 3 && shot.sizeZ() / shot.sizeY() > 3) {
            for (int zPos = 0; zPos < (int) shot.sizeZ(); zPos++) {
                level.addFreshEntity(
                        TouhouHelper.createScoreGreen(level, target, pos.offset(launchDirection, zPos), launchDirection));
            }
        } else {
            level.addFreshEntity(TouhouHelper.createScoreGreen(level, target, pos, launchDirection));
        }
    }
}
