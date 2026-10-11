// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living;

import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.character.TouhouSpecies;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuDamage;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuHelper;
import io.github.teamgensouspark.kekkai.entity.FallingDataEntity;
import io.github.teamgensouspark.kekkai.entity.living.ai.HoverMoveControl;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.phase.PhaseManager;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A hostile Touhou mob that hovers (see {@link Hover}) and attacks with phases. Add phases to {@link #phaseManager}
 * in the constructor. When the mob dies with more phases left, it moves on to the next phase instead, with full
 * health. Give it attributes from {@link #createAttributes()}.
 * <p>
 * Like in DanmakuCore:
 * <ul>
 *     <li>Only danmaku hurt it fully; anything else does 40%.</li>
 *     <li>It drops power and points, which fly to the player who killed it.</li>
 *     <li>Shot down by danmaku, it explodes, hurting the {@link DanmakuAlly} mobs around it.</li>
 *     <li>It doesn't attack at the peaceful danmaku level.</li>
 * </ul>
 * If it is a {@link CallableMob}, the others of its type come to help when it is hurt.
 */
public abstract class DanmakuMob extends Monster {
    private static final int CHAIN_EXPLOSION_TIME = 7;
    private static final float CHAIN_EXPLOSION_RANGE = 5F;
    private static final float CHAIN_EXPLOSION_DAMAGE = 5F;

    protected final PhaseManager phaseManager = new PhaseManager(this);
    private TouhouSpecies species = TouhouSpecies.OTHERS;

    protected DanmakuMob(EntityType<? extends DanmakuMob> type, Level level) {
        super(type, level);
        moveControl = new HoverMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Hover.attributes(Monster.createMonsterAttributes());
    }

    public PhaseManager getPhaseManager() {
        return phaseManager;
    }

    public TouhouSpecies getSpecies() {
        return species;
    }

    protected void setSpecies(TouhouSpecies species) {
        this.species = species;
    }

    // ------------------------------- Hovering -------------------------------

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

    // ------------------------------- Fighting -------------------------------

    @Override
    public void tick() {
        if (KekkaiConfig.COMMON.danmakuLevel.get() == KekkaiConfig.DanmakuLevel.PEACEFUL) {
            setTarget(null);
        }
        super.tick();
        if (!level().isClientSide && isAlive()) {
            phaseManager.tick();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!source.is(DanmakuDamage.DANMAKU) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            amount *= 0.4F;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide && this instanceof CallableMob callable) {
            CallableMob.callAround(this, callable.callDistance());
        }
        return hurt;
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        DamageSource killedBy = getLastDamageSource();
        if (!level().isClientSide && deathTime == CHAIN_EXPLOSION_TIME && killedBy != null
                && killedBy.is(DanmakuDamage.DANMAKU)) {
            DanmakuHelper.explosionEffect(level(), Vector3.posOf(this), 1F + deathTime * 0.1F);
            chainExplosion(killedBy);
        }
    }

    /** Hurts the allies around, less the further they are. Shot down by it, they explode in turn. */
    private void chainExplosion(DamageSource killedBy) {
        for (LivingEntity ally : level().getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(CHAIN_EXPLOSION_RANGE), e -> e != this && e instanceof DanmakuAlly)) {
            float distance = ally.distanceTo(this);
            if (distance <= CHAIN_EXPLOSION_RANGE) {
                ally.hurt(DanmakuDamage.chain(this, killedBy.getEntity()),
                        CHAIN_EXPLOSION_DAMAGE * (1F - distance / CHAIN_EXPLOSION_RANGE));
            }
        }
    }

    // ------------------------------- Dying -------------------------------

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide && phaseManager.hasNextPhase()) {
            setHealth(getMaxHealth());
            dropPhaseLoot(source);
            phaseManager.currentPhase().dropLoot(source);
            phaseManager.nextPhase();
            return;
        }
        super.die(source);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        dropPhaseLoot(source);
        if (!phaseManager.getPhaseList().isEmpty()) {
            phaseManager.currentPhase().dropLoot(source);
        }
    }

    /** How many power items to drop at the end of each phase. */
    protected int powerSpawns() {
        return random.nextInt(4) + 1;
    }

    /** How many point items to drop at the end of each phase. */
    protected int pointSpawns() {
        return random.nextInt(5) + 1;
    }

    /** Power and points at the end of each phase, for the player who ended it. */
    protected void dropPhaseLoot(DamageSource source) {
        for (int i = 0; i < powerSpawns(); i++) {
            dropFallingData(source, FallingDataEntity.DataType.POWER, 0.05F);
        }
        for (int i = 0; i < pointSpawns(); i++) {
            dropFallingData(source, FallingDataEntity.DataType.SCORE_BLUE, 100);
        }
    }

    /**
     * One item flying to the player who killed this. Without such a player, it flies towards whatever did, or else
     * falls. DanmakuCore didn't make them follow the player.
     */
    protected void dropFallingData(DamageSource source, FallingDataEntity.DataType type, float amount) {
        Entity killer = source.getEntity() instanceof Player player ? player : null;
        Entity towards = source.getDirectEntity();
        Vector3 pos = Vector3.entityCenter(this).offset(Vector3.UP, 0.5);
        Vector3 direction = towards != null ? Vector3.directionToEntity(pos, towards) : Vector3.DOWN;
        level().addFreshEntity(TouhouHelper.createFallingData(level(), type, pos, direction, killer, amount));
    }

    // ------------------------------- Phases -------------------------------

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (!phaseManager.getPhaseList().isEmpty()) {
            phaseManager.currentPhase().addTrackingPlayer(player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (!phaseManager.getPhaseList().isEmpty()) {
            phaseManager.currentPhase().removeTrackingPlayer(player);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!phaseManager.getPhaseList().isEmpty() && phaseManager.currentPhase().isActive()) {
            phaseManager.currentPhase().deconstruct();
        }
        super.remove(reason);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("phaseManager", phaseManager.serializeNBT());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("phaseManager")) {
            phaseManager.deserializeNBT(tag.getCompound("phaseManager"));
        }
    }

    // ------------------------------- Sounds -------------------------------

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
