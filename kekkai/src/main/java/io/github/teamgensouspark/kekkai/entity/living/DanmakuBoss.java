// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.entity.living;

import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import io.github.teamgensouspark.kekkai.entity.FallingDataEntity;
import io.github.teamgensouspark.kekkai.phase.Phase;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A Touhou boss. Each of its {@link #createPhases() phases} takes a full health bar: the boss bar turns red during
 * spellcards, and a phase that starts with a negative counter keeps the boss invulnerable until it reaches 0. Each
 * phase ends with more power and points than a plain {@link DanmakuMob}, and sometimes a bomb or a life.
 */
public abstract class DanmakuBoss extends DanmakuMob {
    private final ServerBossEvent bossEvent = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.WHITE,
            BossEvent.BossBarOverlay.PROGRESS);

    /** Adds the phases, so they can't use the fields of subclasses, which are not set yet. */
    protected DanmakuBoss(EntityType<? extends DanmakuBoss> type, Level level) {
        super(type, level);
        phaseManager.addPhases(createPhases());
        if (!phaseManager.getPhaseList().isEmpty()) {
            phaseManager.currentPhase().init();
        }
    }

    /** The phases, in order. Called from the constructor. */
    protected abstract List<Phase> createPhases();

    public abstract TouhouCharacter character();

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        boolean spellcard = !phaseManager.getPhaseList().isEmpty() && phaseManager.currentPhase().isSpellcard();
        bossEvent.setColor(spellcard ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.WHITE);
        bossEvent.setProgress(getHealth() / getMaxHealth());
    }

    /** How long the boss can't be hurt at the start of the current phase. */
    public int getInvincibleTime() {
        return phaseManager.getPhaseList().isEmpty() ? 0 : Math.max(0, -phaseManager.currentPhase().getCounter());
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return getInvincibleTime() > 0 || super.isInvulnerableTo(source);
    }

    /** The spellcards in the phases after the current one. */
    public int remainingSpellcards() {
        List<Phase> phases = phaseManager.getPhaseList();
        return (int) phases.subList(Math.min(phaseManager.currentPhaseIndex() + 1, phases.size()), phases.size())
                .stream().filter(Phase::isSpellcard).count();
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        bossEvent.setName(getDisplayName());
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    protected int powerSpawns() {
        return random.nextInt(8) + 3;
    }

    @Override
    protected int pointSpawns() {
        return random.nextInt(10) + 4;
    }

    @Override
    protected void dropPhaseLoot(DamageSource source) {
        super.dropPhaseLoot(source);
        if (random.nextInt(100) < 20) {
            dropFallingData(source, FallingDataEntity.DataType.BOMB, 1);
        }
        if (random.nextInt(100) < 5) {
            dropFallingData(source, FallingDataEntity.DataType.LIFE, 1);
        }
    }
}
