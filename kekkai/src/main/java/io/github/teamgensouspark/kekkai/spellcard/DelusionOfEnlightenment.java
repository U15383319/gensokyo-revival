// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.spellcard;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.shape.Shapes;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Youmu's Human Sword "Delusion of Enlightenment", the example spellcard of DanmakuCore. Rice shots rise from the
 * ground around the user while fans of spheres are fired at the target.
 */
public class DelusionOfEnlightenment extends SpellcardEntity {

    public DelusionOfEnlightenment(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target) {
        super(spellcard, card, target);
    }

    @Override
    public void onSpellcardUpdate() {
        int multiplier = Math.max(1, danmakuLevel.getMultiplier());
        if (time == 1) {
            DanmakuHelper.playSoundAt(level(), posUser(), SoundEvents.BEACON_POWER_SELECT, 0.2F, 1F);
        }
        if (time <= 40) {
            return;
        }

        List<Danmaku> toSpawn = new ArrayList<>();
        for (int i = 0; i < multiplier * 2; i++) {
            toSpawn.add(groundDanmaku());
        }

        int time40 = time % 40;
        if (time40 == 10) {
            DanmakuHelper.playSoundAt(level(), posUser(), SoundEvents.SNOWBALL_THROW, 0.2F, 1F);
        }
        if (time40 < 10) {
            int place = Math.max(0, 10 - time40);
            DanmakuTemplate danmaku = danmakuBuilder()
                    .setMovementData(1D / (place + 1))
                    .setShot(LibShotData.SHOT_MEDIUM.setEdgeColor(LibColor.COLOR_SATURATED_RED).setDelay(place))
                    .build();
            toSpawn.addAll(Shapes.wide(danmaku, multiplier * 2, 120F, 180F, 1.25D)
                    .draw(danmaku.pos(), danmaku.orientation(), 0).spawnedDanmaku());
        }
        if (time40 == 1) {
            for (int i = 1; i <= 10; i++) {
                DanmakuTemplate danmaku = danmakuBuilder()
                        .setMovementData(1D / i)
                        .setShot(LibShotData.SHOT_MEDIUM.setEdgeColor(LibColor.COLOR_SATURATED_RED))
                        .build();
                toSpawn.addAll(Shapes.wide(danmaku, multiplier, 30F, 0F, 0.5D)
                        .draw(danmaku.pos(), danmaku.orientation(), 0).spawnedDanmaku());
            }
        }

        danmakuManager().spawn(toSpawn);
    }

    private Danmaku groundDanmaku() {
        Vector3 direction = Vector3.withoutY(Vector3.randomDirection());
        Vector3 posSource = posUser().offset(direction, rng.nextDouble() * 24);
        Vector3 posReach = posSource.offset(Vector3.DOWN, 24);
        HitResult ray = level().clip(new ClipContext(posSource.toVec3(), posReach.toVec3(), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, cardEntity));
        Vector3 spawnPos = ray.getType() == HitResult.Type.MISS ? posReach : Vector3.of(ray.getLocation());
        return danmakuManager().create(DanmakuTemplate.builder()
                .setUser(getUser())
                .setSource(cardEntity)
                .setDirection(Vector3.UP)
                .setMovementData(0.2D)
                .setPos(spawnPos.add(Vector3.UP))
                .setShot(LibShotData.SHOT_RICE.setEdgeColor(LibColor.COLOR_SATURATED_BLUE))
                .build());
    }
}
