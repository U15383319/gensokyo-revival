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
package net.katsstuff.journeytogensokyo.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

/**
 * Adds each spawn once to the biomes in any of its biome sets. 1.12.2 spawned mobs in all biomes of several biome
 * dictionary types; with one vanilla modifier per tag, a biome in two of the tags would get the spawn twice.
 */
public record JTGSpawns(List<Entry> spawns) implements BiomeModifier {

    private static final DeferredRegister<Codec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, LibMod.MOD_ID);

    public static final RegistryObject<Codec<JTGSpawns>> CODEC = SERIALIZERS.register("spawns",
            () -> RecordCodecBuilder.create(instance -> instance.group(
                    Entry.CODEC.listOf().fieldOf("spawns").forGetter(JTGSpawns::spawns)
            ).apply(instance, JTGSpawns::new)));

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD) {
            return;
        }
        for (Entry entry : spawns) {
            if (entry.biomes().stream().anyMatch(set -> set.contains(biome))) {
                builder.getMobSpawnSettings().addSpawn(entry.spawner().type.getCategory(), entry.spawner());
            }
        }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
        return CODEC.get();
    }

    public record Entry(List<HolderSet<Biome>> biomes, MobSpawnSettings.SpawnerData spawner) {

        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Biome.LIST_CODEC.listOf().fieldOf("biomes").forGetter(Entry::biomes),
                MobSpawnSettings.SpawnerData.CODEC.fieldOf("spawner").forGetter(Entry::spawner)
        ).apply(instance, Entry::new));
    }
}
