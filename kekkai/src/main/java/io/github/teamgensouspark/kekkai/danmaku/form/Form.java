// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.danmaku.form;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.RotationData;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * The shape of a danmaku. Forms are registered in {@link KekkaiRegistries#FORM_KEY}. How a form is drawn is decided on
 * the client by the {@code FormRenderer} registered for it.
 */
public class Form {
    private String descriptionId;

    public ResourceLocation getRegistryName() {
        return KekkaiRegistries.FORMS.get().getKey(this);
    }

    public String getDescriptionId() {
        if (descriptionId == null) {
            descriptionId = Util.makeDescriptionId("form", getRegistryName());
        }
        return descriptionId;
    }

    public Component getName() {
        return Component.translatable(getDescriptionId());
    }

    /** Called each tick after the sub entity has ticked, as long as the danmaku is alive. */
    public void onTick(Danmaku danmaku) {
    }

    /** Lets the form veto or adjust new shot data. */
    public ShotData onShotDataChange(ShotData oldShot, ShotData newShot) {
        return newShot;
    }

    public MovementData onMovementDataChange(MovementData oldMovement, MovementData newMovement) {
        return newMovement;
    }

    public RotationData onRotationDataChange(RotationData oldRotation, RotationData newRotation) {
        return newRotation;
    }

    public void playShotSound(LivingEntity user, ShotData shot) {
        user.playSound(SoundEvents.SNOWBALL_THROW, 0.1F, 1F);
    }

    public void playShotSound(Level level, Vector3 pos, ShotData shot) {
        level.playSound(null, pos.x(), pos.y(), pos.z(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.1F, 1F);
    }

    @Override
    public String toString() {
        return "Form[" + getRegistryName() + "]";
    }
}
