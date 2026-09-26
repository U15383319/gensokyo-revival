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

import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import arekkuusu.grimoireofalice.common.entity.ModEntities;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

import java.util.List;

/**
 * Youkai books spawn in magical, spooky, mountain, plains, forest and snowy biomes, see
 * {@code data/grimoireofalice/forge/biome_modifier/youkai_book_spawns.json}. The 1.12.2 biome dictionary types became
 * biome tags. Whether they spawn and how many come together is read from the config when the server starts.
 */
public record YoukaiBookSpawns(List<Entry> spawns) implements BiomeModifier {

	public static final Codec<YoukaiBookSpawns> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Entry.CODEC.listOf().fieldOf("spawns").forGetter(YoukaiBookSpawns::spawns)
	).apply(instance, YoukaiBookSpawns::new));

	@Override
	public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
		if(phase != Phase.ADD || !ConfigHandler.BOOK_SPAWNING.get()) {
			return;
		}
		int min = ConfigHandler.MIN_BOOKS.get();
		int max = Math.max(min, ConfigHandler.MAX_BOOKS.get());
		for(Entry entry : spawns) {
			if(entry.biomes().contains(biome)) {
				builder.getMobSpawnSettings().addSpawn(MobCategory.AMBIENT,
						new MobSpawnSettings.SpawnerData(ModEntities.YOUKAI_BOOK.get(), entry.weight(), min, max));
			}
		}
	}

	@Override
	public Codec<? extends BiomeModifier> codec() {
		return ModWorldGen.YOUKAI_BOOK_SPAWNS.get();
	}

	public record Entry(HolderSet<Biome> biomes, int weight) {

		public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Biome.LIST_CODEC.fieldOf("biomes").forGetter(Entry::biomes),
				Codec.INT.fieldOf("weight").forGetter(Entry::weight)
		).apply(instance, Entry::new));
	}
}
