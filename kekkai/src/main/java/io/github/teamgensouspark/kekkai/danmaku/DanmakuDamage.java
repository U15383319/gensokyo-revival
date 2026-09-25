// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.KekkaiConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;

/**
 * Damage dealt by danmaku. The damage type is defined in {@code data/kekkai/damage_type/danmaku.json}, and tagged as a
 * projectile that ignores armor, like in DanmakuCore.
 */
public final class DanmakuDamage {
    public static final ResourceKey<DamageType> DANMAKU = ResourceKey.create(Registries.DAMAGE_TYPE, Kekkai.id("danmaku"));

    private DanmakuDamage() {
    }

    public static DamageSource source(Danmaku danmaku) {
        return new DamageSource(
                danmaku.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DANMAKU),
                danmaku.source(),
                danmaku.user() != null ? danmaku.user() : danmaku.source(),
                danmaku.pos().toVec3());
    }

    /** Damage from non-player danmaku scales with the configured danmaku level. */
    public static float adjustDamage(Danmaku danmaku, float base) {
        if (danmaku.user() instanceof Player) {
            return base;
        }
        return base * KekkaiConfig.COMMON.danmakuLevel.get().damageMultiplier();
    }
}
