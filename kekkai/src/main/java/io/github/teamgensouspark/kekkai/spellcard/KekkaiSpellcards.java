// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.spellcard;

import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The spellcards that come with kekkai.
 */
public final class KekkaiSpellcards {
    public static final RegistryObject<Spellcard> DELUSION_OF_ENLIGHTENMENT =
            KekkaiRegistries.SPELLCARDS_INTERNAL.register("delusion_of_enlightenment",
                    () -> SimpleSpellcard.builder(TouhouCharacter.YOUMU_KONPAKU)
                            .level(1)
                            .removeTime(50)
                            .endTime(140)
                            .factory(DelusionOfEnlightenment::new)
                            .build());

    private KekkaiSpellcards() {
    }

    public static void init() {
    }
}
