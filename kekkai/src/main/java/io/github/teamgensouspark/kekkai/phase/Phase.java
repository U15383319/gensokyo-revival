// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.phase;

import io.github.teamgensouspark.kekkai.KekkaiConfig;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardInfoServer;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.common.util.INBTSerializable;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * One stage of a danmaku mob's attack pattern, run by a {@link PhaseManager}.
 *
 * <p>Phases run on a repeating counter from 0 to {@link #interval}. Most attack once each time the counter restarts,
 * see {@link #isCounterStart()}. If {@link #useFreeze()} is true, the counter stops while the mob can't see its
 * target.
 */
public abstract class Phase implements INBTSerializable<CompoundTag> {
    static final String NBT_NAME = "name";

    protected final PhaseManager manager;
    protected int counter;
    protected int interval;
    private int oldInterval = -1;
    protected KekkaiConfig.DanmakuLevel level = KekkaiConfig.COMMON.danmakuLevel.get();
    private boolean active;
    @Nullable
    private SpellcardInfoServer spellcardInfo;

    protected Phase(PhaseManager manager) {
        this.manager = manager;
    }

    public abstract PhaseType phaseType();

    /** Called when the phase becomes the current one. */
    public void init() {
        active = true;
        counter = 0;
        interval = 40;
        spellcardName().ifPresent(name -> {
            if (!entity().level().isClientSide) {
                spellcardInfo = new SpellcardInfoServer(name);
                for (ServerPlayer player : entity().level().getEntitiesOfClass(ServerPlayer.class,
                        entity().getBoundingBox().inflate(32))) {
                    spellcardInfo.addPlayer(player);
                }
            }
        });
    }

    /** Called when the phase stops being the current one. */
    public void deconstruct() {
        active = false;
        if (spellcardInfo != null) {
            spellcardInfo.clear();
            spellcardInfo = null;
        }
    }

    public void clientUpdate() {
        advanceCounter();
    }

    public void serverUpdate() {
        advanceCounter();
        if (spellcardInfo != null) {
            spellcardInfo.tick();
        }

        if (useFreeze() && isCounterStart()) {
            LivingEntity target = entity().getTarget();
            boolean canSee = target != null && entity().getSensing().hasLineOfSight(target);
            if (!isFrozen() && !canSee) {
                oldInterval = interval;
                interval = 0;
            } else if (isFrozen() && canSee) {
                interval = oldInterval;
                oldInterval = -1;
            }
        }
    }

    private void advanceCounter() {
        counter++;
        if (counter > interval) {
            counter = 0;
        }
    }

    public boolean isActive() {
        return active;
    }

    public int getCounter() {
        return counter;
    }

    protected boolean useFreeze() {
        return true;
    }

    protected boolean isFrozen() {
        return oldInterval != -1;
    }

    protected boolean isCounterStart() {
        return counter == 0;
    }

    /** True when the mob has a target it can see, and the phase isn't frozen. */
    protected boolean canAttack() {
        LivingEntity target = entity().getTarget();
        return !isFrozen() && target != null && entity().getSensing().hasLineOfSight(target);
    }

    public void addTrackingPlayer(ServerPlayer player) {
        if (spellcardInfo != null) {
            spellcardInfo.addPlayer(player);
        }
    }

    public void removeTrackingPlayer(ServerPlayer player) {
        if (spellcardInfo != null) {
            spellcardInfo.removePlayer(player);
        }
    }

    public Mob entity() {
        return manager.entity();
    }

    public KekkaiConfig.DanmakuLevel getLevel() {
        return level;
    }

    public void setLevel(KekkaiConfig.DanmakuLevel level) {
        this.level = level;
    }

    /** The spellcard of this phase, if any. Its name is shown to nearby players. */
    public Optional<Spellcard> spellcard() {
        return Optional.empty();
    }

    public Optional<Component> spellcardName() {
        return spellcard().map(Spellcard::getName);
    }

    public boolean isSpellcard() {
        return spellcard().isPresent();
    }

    /** Called when the mob dies during this phase. */
    public void dropLoot(DamageSource source) {
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString(NBT_NAME, String.valueOf(phaseType().getRegistryName()));
        tag.putInt("counter", counter);
        tag.putInt("interval", interval);
        tag.putInt("oldInterval", oldInterval);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        counter = tag.getInt("counter");
        interval = tag.getInt("interval");
        oldInterval = tag.getInt("oldInterval");
    }
}
