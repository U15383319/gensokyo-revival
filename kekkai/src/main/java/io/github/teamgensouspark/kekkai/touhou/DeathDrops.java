// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.touhou;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.entity.FallingDataEntity;
import io.github.teamgensouspark.kekkai.entity.FallingDataEntity.DataType;
import io.github.teamgensouspark.kekkai.entity.living.DanmakuMob;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Bosses and players killed by a player drop power, points, and for bosses a life and a bomb, which fly to the
 * killer. Old kekkai could drop 0 to 3 small power from them, but only with a config option that was off by default,
 * and nothing dropped lives or bombs, so a player could not get bombs back.
 * <p>
 * A player saved by a life did not die, so drops nothing: that death event is cancelled before this sees it.
 */
@Mod.EventBusSubscriber(modid = Kekkai.MOD_ID)
public final class DeathDrops {

    private DeathDrops() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        // Danmaku mobs drop their own, at the end of each phase
        if (!(dead.level() instanceof ServerLevel level) || !KekkaiConfig.COMMON.deathDrops.get()
                || dead instanceof DanmakuMob
                || !(event.getSource().getEntity() instanceof Player killer) || killer == dead) {
            return;
        }
        RandomSource random = dead.getRandom();
        if (dead.getType().is(Tags.EntityTypes.BOSSES)) {
            drop(level, dead, killer, DataType.POWER, 0.05F, 4 + random.nextInt(5));
            drop(level, dead, killer, DataType.BIG_POWER, 1F, 1);
            drop(level, dead, killer, DataType.SCORE_BLUE, 100, 3 + random.nextInt(3));
            drop(level, dead, killer, DataType.LIFE, 1, 1);
            drop(level, dead, killer, DataType.BOMB, 1, 1);
        } else if (dead instanceof Player) {
            drop(level, dead, killer, DataType.POWER, 0.05F, random.nextInt(4));
            drop(level, dead, killer, DataType.SCORE_BLUE, 100, 1 + random.nextInt(3));
            drop(level, dead, killer, DataType.BOMB, 1, 1);
        }
    }

    private static void drop(ServerLevel level, LivingEntity dead, Entity killer, DataType type, float amount, int count) {
        // Above the middle, so that the random offset never starts them inside the ground
        Vector3 pos = Vector3.entityCenter(dead).offset(Vector3.UP, 0.5);
        for (int i = 0; i < count; i++) {
            FallingDataEntity item = TouhouHelper.createFallingData(level, type, pos, Vector3.UP, killer, amount);
            level.addFreshEntity(item);
        }
    }
}
