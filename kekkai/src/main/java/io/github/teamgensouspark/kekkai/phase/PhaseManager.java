// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.phase;

import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.common.util.INBTSerializable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * The list of phases of a mob, and which one is running. Tick it from the mob's tick, see {@link io.github.teamgensouspark.kekkai.entity.living.DanmakuMob} for a
 * mob that does everything needed.
 */
public class PhaseManager implements INBTSerializable<CompoundTag> {
    private final Mob entity;
    private final List<Phase> phases = new ArrayList<>();
    private int currentPhaseIndex;

    public PhaseManager(Mob entity) {
        this.entity = entity;
    }

    public Mob entity() {
        return entity;
    }

    public void tick() {
        if (phases.isEmpty()) {
            return;
        }
        Phase phase = currentPhase();
        if (!phase.isActive()) {
            phase.init();
        }
        if (entity.level().isClientSide) {
            phase.clientUpdate();
        } else {
            phase.serverUpdate();
        }
    }

    public Phase currentPhase() {
        return phases.get(currentPhaseIndex);
    }

    public int currentPhaseIndex() {
        return currentPhaseIndex;
    }

    /** Replaces the current phase. */
    public void setCurrentPhase(Phase phase) {
        currentPhase().deconstruct();
        phases.set(currentPhaseIndex, phase);
        phase.init();
    }

    public boolean hasNextPhase() {
        return currentPhaseIndex < phases.size() - 1;
    }

    public void nextPhase() {
        currentPhase().deconstruct();
        currentPhaseIndex++;
        currentPhase().init();
    }

    public void previousPhase() {
        currentPhase().deconstruct();
        currentPhaseIndex--;
        currentPhase().init();
    }

    /** Jumps to a phase without calling init and deconstruct. */
    public void changePhase(int index) {
        currentPhaseIndex = index;
    }

    public void addPhase(Phase phase) {
        phases.add(phase);
    }

    public void addPhases(Collection<? extends Phase> toAdd) {
        phases.addAll(toAdd);
    }

    public void setPhase(Phase phase, int index) {
        phases.set(index, phase);
    }

    public void removePhase(Phase phase) {
        phases.remove(phase);
    }

    public int phaseIndexOf(Phase phase) {
        return phases.indexOf(phase);
    }

    public List<Phase> getPhaseList() {
        return List.copyOf(phases);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("index", currentPhaseIndex);
        ListTag list = new ListTag();
        for (Phase phase : phases) {
            list.add(phase.serializeNBT());
        }
        tag.put("phases", list);
        return tag;
    }

    /**
     * Loads phases. Phases already added (usually by the mob's constructor) are reused when their type matches, so
     * settings that are not saved survive.
     */
    @Override
    public void deserializeNBT(CompoundTag tag) {
        ListTag list = tag.getList("phases", Tag.TAG_COMPOUND);
        List<Phase> existing = new ArrayList<>(phases);
        List<Phase> loaded = new ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            CompoundTag phaseTag = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(phaseTag.getString(Phase.NBT_NAME));
            PhaseType type = id == null ? null : KekkaiRegistries.PHASE_TYPES.get().getValue(id);
            if (type == null) {
                type = KekkaiPhases.FALLBACK.get();
            }
            PhaseType finalType = type;
            Phase phase = existing.stream().filter(p -> p.phaseType() == finalType).findFirst().orElse(null);
            if (phase != null) {
                existing.remove(phase);
            } else {
                phase = type.instantiate(this);
            }
            phase.deserializeNBT(phaseTag);
            loaded.add(phase);
        }
        phases.forEach(p -> {
            if (p.isActive()) {
                p.deconstruct();
            }
        });
        phases.clear();
        phases.addAll(loaded);
        currentPhaseIndex = Math.max(0, Math.min(tag.getInt("index"), phases.size() - 1));
    }
}
