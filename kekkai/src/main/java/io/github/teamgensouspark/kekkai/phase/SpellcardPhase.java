// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.phase;

import io.github.teamgensouspark.kekkai.item.ItemSpellcard;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.spellcard.SpellcardEntity;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Declares a spellcard at the mob's target, again each time the spellcard ends. The spellcard name is shown by the
 * phase, and the spellcard drops as an item if the mob dies during it.
 */
public class SpellcardPhase extends Phase {
    public static class Type extends PhaseType {
        /** A phase with a random spellcard. */
        @Override
        public SpellcardPhase instantiate(PhaseManager manager) {
            List<Spellcard> all = List.copyOf(KekkaiRegistries.SPELLCARDS.get().getValues());
            Spellcard spellcard = all.isEmpty() ? null : all.get(manager.entity().getRandom().nextInt(all.size()));
            return new SpellcardPhase(this, manager, spellcard);
        }

        public SpellcardPhase instantiate(PhaseManager manager, Spellcard spellcard) {
            return new SpellcardPhase(this, manager, spellcard);
        }
    }

    private final Type type;
    @Nullable
    private Spellcard spellcard;
    private boolean firstAttack;

    public SpellcardPhase(Type type, PhaseManager manager, @Nullable Spellcard spellcard) {
        super(manager);
        this.type = type;
        this.spellcard = spellcard;
    }

    @Override
    public PhaseType phaseType() {
        return type;
    }

    @Override
    public void init() {
        if (spellcard == null) {
            entity().discard();
            return;
        }
        super.init();
        interval = spellcard.endTime();
        firstAttack = true;
        entity().invulnerableTime = 40;
    }

    @Override
    public void serverUpdate() {
        super.serverUpdate();
        if (spellcard == null) {
            entity().discard();
            return;
        }
        if ((isCounterStart() || firstAttack) && canAttack()) {
            Optional<EntitySpellcard> declared = TouhouHelper.declareSpellcard(entity(), entity().getTarget(),
                    spellcard, firstAttack, false);
            declared.ifPresent(card -> {
                firstAttack = false;
                SpellcardEntity logic = card.getSpellcardEntity();
                if (logic != null) {
                    logic.setDanmakuLevel(level);
                }
            });
        }
    }

    @Override
    public Optional<Spellcard> spellcard() {
        return Optional.ofNullable(spellcard);
    }

    @Override
    public void dropLoot(DamageSource source) {
        if (spellcard != null) {
            entity().spawnAtLocation(ItemSpellcard.createStack(spellcard));
        }
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = super.serializeNBT();
        if (spellcard != null) {
            tag.putString("spellcard", spellcard.getRegistryName().toString());
        }
        tag.putBoolean("firstAttack", firstAttack);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        super.deserializeNBT(tag);
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("spellcard"));
        Spellcard loaded = id == null ? null : KekkaiRegistries.SPELLCARDS.get().getValue(id);
        if (loaded != null) {
            spellcard = loaded;
        }
        firstAttack = tag.getBoolean("firstAttack");
    }
}
