/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.common.world;

import arekkuusu.grimoireofalice.common.lib.LibMod;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The world generation types. What generates where is data: {@code worldgen/} and {@code forge/biome_modifier/}.
 */
public final class ModWorldGen {

	private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, LibMod.MOD_ID);
	private static final DeferredRegister<Codec<? extends BiomeModifier>> BIOME_MODIFIERS =
			DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, LibMod.MOD_ID);

	public static final RegistryObject<Feature<NoneFeatureConfiguration>> SHROOMS = FEATURES.register("shrooms",
			WorldGenPlants.Shrooms::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> KYOUMARUBOTAN = FEATURES.register("kyoumarubotan",
			WorldGenPlants.Kyoumarubotan::new);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> HIHIIROKANE_ORE = FEATURES.register("hihiirokane_ore",
			WorldGenOre::new);

	public static final RegistryObject<Codec<YoukaiBookSpawns>> YOUKAI_BOOK_SPAWNS = BIOME_MODIFIERS.register("youkai_book_spawns",
			() -> YoukaiBookSpawns.CODEC);

	private ModWorldGen() {
	}

	public static void register(IEventBus modBus) {
		FEATURES.register(modBus);
		BIOME_MODIFIERS.register(modBus);
	}
}
