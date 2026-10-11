/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.spellcard;

import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import io.github.teamgensouspark.kekkai.spellcard.SimpleSpellcard;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Rumia's three spellcards and two of Yukari's. */
public final class JTGSpellcards {

    private static final DeferredRegister<Spellcard> SPELLCARDS =
            DeferredRegister.create(KekkaiRegistries.SPELLCARD_KEY, LibMod.MOD_ID);

    public static final RegistryObject<Spellcard> MOONLIGHT_RAY = register("moonlight_ray",
            TouhouCharacter.RUMIA, 1, 50, 80, SpellcardMoonlightRay::new);
    public static final RegistryObject<Spellcard> NIGHT_BIRD = register("night_bird",
            TouhouCharacter.RUMIA, 1, 80, 120, SpellcardNightBird::new);
    public static final RegistryObject<Spellcard> DEMARCATION = register("demarcation",
            TouhouCharacter.RUMIA, 2, 100, 120, SpellcardDemarcation::new);
    public static final RegistryObject<Spellcard> MESH_LIGHT_DARKNESS = register("mesh_light_darkness",
            TouhouCharacter.YUKARI_YAKUMO, 5, 50, 150, SpellcardMeshLightDarkness::new);
    public static final RegistryObject<Spellcard> CURSE_DREAMS_REALITY = register("curse_dreams_reality",
            TouhouCharacter.YUKARI_YAKUMO, 4, 50, 160, SpellcardCurseDreamsReality::new);

    private JTGSpellcards() {
    }

    private static RegistryObject<Spellcard> register(String name, TouhouCharacter character, int level,
                                                      int removeTime, int endTime, SimpleSpellcard.Factory factory) {
        return SPELLCARDS.register(name, () -> SimpleSpellcard.builder(character)
                .level(level)
                .removeTime(removeTime)
                .endTime(endTime)
                .factory(factory)
                .build());
    }

    public static void register(IEventBus modBus) {
        SPELLCARDS.register(modBus);
    }
}
