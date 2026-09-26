// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.compat.goa;

import io.github.teamgensouspark.grimoireofpatchouli.Patchouli;
import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import io.github.teamgensouspark.kekkai.spellcard.SimpleSpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * What GoP adds when Grimoire of Alice is installed. Only loaded then: its classes use GoA's.
 */
public final class GoACompat {
    private static final DeferredRegister<Spellcard> SPELLCARDS =
            DeferredRegister.create(KekkaiRegistries.SPELLCARD_KEY, Patchouli.MOD_ID);

    public static final RegistryObject<Spellcard> PEARL_DARK_CAST = SPELLCARDS.register("pearl_dark_cast",
            () -> SimpleSpellcard.builder(TouhouCharacter.REIMU_HAKUREI)
                    .level(1)
                    .removeTime(50)
                    .endTime(80)
                    .factory(PearlDarkCast::new)
                    .build());

    private GoACompat() {
    }

    public static void register(IEventBus modBus) {
        SPELLCARDS.register(modBus);
    }
}
