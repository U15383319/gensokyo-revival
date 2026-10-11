// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living;

import io.github.teamgensouspark.kekkai.character.TouhouSpecies;
import io.github.teamgensouspark.kekkai.entity.living.ai.HoverMoveControl;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A Touhou creature that isn't hostile, and hovers: see {@link Hover}. Give it attributes from
 * {@link #createAttributes()}.
 */
public abstract class DanmakuCreature extends PathfinderMob {
    private TouhouSpecies species = TouhouSpecies.OTHERS;

    protected DanmakuCreature(EntityType<? extends DanmakuCreature> type, Level level) {
        super(type, level);
        moveControl = new HoverMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Hover.attributes(PathfinderMob.createMobAttributes());
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return Hover.navigation(this, level);
    }

    @Override
    public void travel(Vec3 input) {
        if (!Hover.travel(this, input)) {
            super.travel(input);
        }
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return Hover.walkTargetValue(this, pos, super.getWalkTargetValue(pos, level));
    }

    public boolean isFlying() {
        return !onGround();
    }

    @Override
    public boolean onClimbable() {
        return !isFlying() && super.onClimbable();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    public TouhouSpecies getSpecies() {
        return species;
    }

    protected void setSpecies(TouhouSpecies species) {
        this.species = species;
    }

    @Override
    protected float getSoundVolume() {
        return 0.3F;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.95F;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return getRandom().nextInt(4) == 0 ? SoundEvents.BAT_AMBIENT : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }
}
