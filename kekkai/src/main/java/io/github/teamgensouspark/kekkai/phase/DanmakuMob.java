// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.phase;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/**
 * A mob that attacks with phases. Add phases to {@link #phaseManager} in the constructor. When the mob dies with
 * more phases left, it moves on to the next phase instead, with full health.
 */
public abstract class DanmakuMob extends PathfinderMob {
    protected final PhaseManager phaseManager = new PhaseManager(this);

    protected DanmakuMob(EntityType<? extends DanmakuMob> type, Level level) {
        super(type, level);
    }

    public PhaseManager getPhaseManager() {
        return phaseManager;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && isAlive()) {
            phaseManager.tick();
        }
    }

    @Override
    public void die(DamageSource source) {
        if (!level().isClientSide && phaseManager.hasNextPhase()) {
            setHealth(getMaxHealth());
            phaseManager.nextPhase();
            return;
        }
        super.die(source);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        if (!phaseManager.getPhaseList().isEmpty()) {
            phaseManager.currentPhase().dropLoot(source);
        }
    }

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
}
