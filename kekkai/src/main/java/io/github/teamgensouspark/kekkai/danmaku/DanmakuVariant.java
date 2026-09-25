// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku;

import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.RotationData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * A named preset of shot, movement and rotation, used by {@link io.github.teamgensouspark.kekkai.item.ItemDanmaku}.
 * Registered in {@link KekkaiRegistries#DANMAKU_VARIANT_KEY}.
 */
public class DanmakuVariant {
    private final Supplier<ShotData> shot;
    private final MovementData movement;
    private final RotationData rotation;
    private String descriptionId;

    /** The shot is a supplier because preset shots can only be created once forms are registered. */
    public DanmakuVariant(Supplier<ShotData> shot, MovementData movement, RotationData rotation) {
        this.shot = shot;
        this.movement = movement;
        this.rotation = rotation;
    }

    public static DanmakuVariant withSpeed(Supplier<ShotData> shot, double speed) {
        return new DanmakuVariant(shot, MovementData.constant(speed), RotationData.NONE);
    }

    public ShotData getShotData() {
        return shot.get();
    }

    public MovementData getMovementData() {
        return movement;
    }

    public RotationData getRotationData() {
        return rotation;
    }

    /** A template for this variant, fired from {@code pos} towards {@code direction}. */
    public DanmakuTemplate create(Level level, @Nullable LivingEntity user, boolean alternateMode, Vector3 pos,
                                  Vector3 direction) {
        return DanmakuTemplate.builder()
                .setLevel(level)
                .setUser(user)
                .setShot(getShotData())
                .setMovementData(movement)
                .setRotationData(rotation)
                .setPos(pos)
                .setDirection(direction)
                .build();
    }

    public ResourceLocation getRegistryName() {
        return KekkaiRegistries.DANMAKU_VARIANTS.get().getKey(this);
    }

    public String getDescriptionId() {
        if (descriptionId == null) {
            descriptionId = Util.makeDescriptionId("danmaku_variant", getRegistryName());
        }
        return descriptionId;
    }

    public Component getName() {
        return Component.translatable(getDescriptionId());
    }

    @Override
    public String toString() {
        return "DanmakuVariant[" + getRegistryName() + "]";
    }
}
