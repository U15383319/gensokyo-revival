// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.registry;

import io.github.teamgensouspark.grimoireofpatchouli.Patchouli;
import io.github.teamgensouspark.grimoireofpatchouli.spellcard.DreamSeal;
import io.github.teamgensouspark.grimoireofpatchouli.spellcard.EarthLight;
import io.github.teamgensouspark.grimoireofpatchouli.spellcard.IDRelease;
import io.github.teamgensouspark.grimoireofpatchouli.spellcard.MasterSpark;
import io.github.teamgensouspark.grimoireofpatchouli.spellcard.MilkyWay;
import io.github.teamgensouspark.grimoireofpatchouli.spellcard.WaveAndParticle;
import io.github.teamgensouspark.grimoireofpatchouli.spellcard.WonderGodWind;
import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import io.github.teamgensouspark.kekkai.spellcard.SimpleSpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * The spellcards of Grimoire of Patchouli. All are level 1, and clear danmaku around players for 50 ticks, like with
 * kekkai 1.x's defaults.
 */
public final class GoPSpellcards {
    static final DeferredRegister<Spellcard> SPELLCARDS =
            DeferredRegister.create(KekkaiRegistries.SPELLCARD_KEY, Patchouli.MOD_ID);

    public static final RegistryObject<Spellcard> ID_RELEASE = register("id_release",
            TouhouCharacter.KOISHI_KOMEIJI, 180, IDRelease::new);
    public static final RegistryObject<Spellcard> DREAM_SEAL = register("dream_seal",
            TouhouCharacter.REIMU_HAKUREI, 60, DreamSeal::new);
    public static final RegistryObject<Spellcard> MILKY_WAY = register("milky_way",
            TouhouCharacter.MARISA_KIRISAME, 180, MilkyWay::new);
    public static final RegistryObject<Spellcard> MASTER_SPARK = register("master_spark",
            TouhouCharacter.MARISA_KIRISAME, 200, MasterSpark::new);
    public static final RegistryObject<Spellcard> WAVE_PARTICLE = register("wave_particle",
            TouhouCharacter.YUKARI_YAKUMO, 400, WaveAndParticle::new);
    public static final RegistryObject<Spellcard> WONDER_GODWIND = register("wonder_godwind",
            TouhouCharacter.SANAE_KOCHIYA, 200, WonderGodWind::new);
    public static final RegistryObject<Spellcard> EARTH_LIGHT = register("earth_light",
            TouhouCharacter.MARISA_KIRISAME, 200, EarthLight::new);

    private GoPSpellcards() {
    }

    private static RegistryObject<Spellcard> register(String name, TouhouCharacter character, int endTime,
                                                      SimpleSpellcard.Factory factory) {
        return SPELLCARDS.register(name, () -> SimpleSpellcard.builder(character)
                .level(1)
                .removeTime(50)
                .endTime(endTime)
                .factory(factory)
                .build());
    }

    public static void register(IEventBus modBus) {
        SPELLCARDS.register(modBus);
    }
}
