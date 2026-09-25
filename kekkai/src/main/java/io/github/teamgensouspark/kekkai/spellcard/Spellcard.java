// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.spellcard;

import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * A kind of spellcard, registered in {@link KekkaiRegistries#SPELLCARD_KEY}. When declared, an
 * {@link EntitySpellcard} is spawned, which runs a {@link SpellcardEntity} created by {@link #instantiate} each tick.
 *
 * <p>See {@link SimpleSpellcard} for a way to create spellcards without subclassing.
 */
public abstract class Spellcard {
    private String descriptionId;

    /** Creates the logic of a new declaration of this spellcard. Only called on the server. */
    public abstract SpellcardEntity instantiate(EntitySpellcard card, @Nullable LivingEntity target);

    /** The level of the spellcard. Players need this many bombs to declare it. */
    public abstract int level();

    /** For how many ticks danmaku of others are removed around a player using this spellcard. */
    public abstract int removeTime();

    /** How many ticks the spellcard lasts. */
    public abstract int endTime();

    /** The character this spellcard belongs to. */
    public abstract TouhouCharacter touhouUser();

    /**
     * Called before the spellcard is declared.
     *
     * @return false to cancel the declaration.
     */
    public boolean beforeDeclare(LivingEntity user, @Nullable LivingEntity target, boolean firstAttack) {
        return true;
    }

    /** Declares this spellcard for a player, if they look at a target and have enough bombs. */
    public Optional<EntitySpellcard> create(Player player, boolean firstAttack) {
        return TouhouHelper.declareSpellcardPlayer(player, this, firstAttack);
    }

    /** Declares this spellcard for any entity. Players go through {@link #create(Player, boolean)}. */
    public Optional<EntitySpellcard> create(LivingEntity user, boolean firstAttack) {
        if (user instanceof Player player) {
            return create(player, firstAttack);
        }
        return TouhouHelper.declareSpellcard(user, TouhouHelper.targetOf(user), this, firstAttack, true);
    }

    public ResourceLocation getRegistryName() {
        return KekkaiRegistries.SPELLCARDS.get().getKey(this);
    }

    public String getDescriptionId() {
        if (descriptionId == null) {
            descriptionId = Util.makeDescriptionId("spellcard", getRegistryName());
        }
        return descriptionId;
    }

    /** The name of the spellcard, like {@code Human Sword "Delusion of Enlightenment"}. */
    public Component getName() {
        return Component.translatable(getDescriptionId());
    }

    @Override
    public String toString() {
        return "Spellcard[" + getRegistryName() + "]";
    }
}
