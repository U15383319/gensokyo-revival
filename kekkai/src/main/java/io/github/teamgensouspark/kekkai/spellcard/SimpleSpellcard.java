// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.spellcard;

import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * A spellcard defined by its numbers and a factory or tick function, without subclassing {@link Spellcard}.
 *
 * <pre>{@code
 * SPELLCARDS.register("my_card", () -> SimpleSpellcard.builder(TouhouCharacter.PATCHULI_KNOWLEDGE)
 *         .level(2).removeTime(50).endTime(200)
 *         .onUpdate(card -> {
 *             if (card.getTime() % 20 == 0) {
 *                 DanmakuCreationHelper.createCircleShot(card.danmakuBuilder().setShot(...).build(), 16, 0, 0.5);
 *             }
 *         })
 *         .build());
 * }</pre>
 */
public class SimpleSpellcard extends Spellcard {
    /** Creates the logic of one declaration. Usually a constructor reference to a {@link SpellcardEntity}. */
    @FunctionalInterface
    public interface Factory {
        SpellcardEntity create(Spellcard spellcard, EntitySpellcard card, @Nullable LivingEntity target);
    }

    private final TouhouCharacter touhouUser;
    private final int level;
    private final int removeTime;
    private final int endTime;
    private final Factory factory;

    public SimpleSpellcard(TouhouCharacter touhouUser, int level, int removeTime, int endTime, Factory factory) {
        this.touhouUser = touhouUser;
        this.level = level;
        this.removeTime = removeTime;
        this.endTime = endTime;
        this.factory = factory;
    }

    public static Builder builder(TouhouCharacter touhouUser) {
        return new Builder(touhouUser);
    }

    @Override
    public SpellcardEntity instantiate(EntitySpellcard card, @Nullable LivingEntity target) {
        return factory.create(this, card, target);
    }

    @Override
    public int level() {
        return level;
    }

    @Override
    public int removeTime() {
        return removeTime;
    }

    @Override
    public int endTime() {
        return endTime;
    }

    @Override
    public TouhouCharacter touhouUser() {
        return touhouUser;
    }

    public static final class Builder {
        private final TouhouCharacter touhouUser;
        private int level = 1;
        private int removeTime = 50;
        private int endTime = 200;
        private Factory factory;

        private Builder(TouhouCharacter touhouUser) {
            this.touhouUser = touhouUser;
        }

        /** Bombs needed to declare. Default 1. */
        public Builder level(int level) {
            this.level = level;
            return this;
        }

        /** Ticks during which danmaku around a player user are cleared. Default 50. */
        public Builder removeTime(int removeTime) {
            this.removeTime = removeTime;
            return this;
        }

        /** How long the spellcard lasts, in ticks. Default 200. */
        public Builder endTime(int endTime) {
            this.endTime = endTime;
            return this;
        }

        /** Uses a {@link SpellcardEntity} subclass for the logic. */
        public Builder factory(Factory factory) {
            this.factory = factory;
            return this;
        }

        /** Uses a function called each tick for the logic. */
        public Builder onUpdate(Consumer<SpellcardEntity> onUpdate) {
            this.factory = (spellcard, card, target) -> new SpellcardEntity(spellcard, card, target) {
                @Override
                public void onSpellcardUpdate() {
                    onUpdate.accept(this);
                }
            };
            return this;
        }

        public SimpleSpellcard build() {
            Objects.requireNonNull(factory, "Set the logic with factory or onUpdate");
            return new SimpleSpellcard(touhouUser, level, removeTime, endTime, factory);
        }
    }
}
