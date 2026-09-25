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
package arekkuusu.grimoireofalice.common.core.handler;

import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

/**
 * Adds a pool to some vanilla loot tables, which rolls the table of the same name in
 * {@code data/grimoireofalice/loot_tables/inject}.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class WorldGenLoot {

	private static final Set<String> TABLES = Set.of(
			"chests/abandoned_mineshaft", "chests/desert_pyramid", "chests/jungle_temple",
			"chests/stronghold_corridor", "chests/village/village_weaponsmith", "gameplay/fishing"
	);

	private WorldGenLoot() {
	}

	@SubscribeEvent
	public static void onLoot(LootTableLoadEvent event) {
		ResourceLocation name = event.getName();
		if(!name.getNamespace().equals("minecraft") || !TABLES.contains(name.getPath()) || !ConfigHandler.LOOT_GEN.get()) {
			return;
		}
		// The village blacksmith table was split up in 1.14, its weapons went to the weaponsmith
		String path = name.getPath().equals("chests/village/village_weaponsmith") ? "chests/village_blacksmith" : name.getPath();
		event.getTable().addPool(LootPool.lootPool()
				.name("grimoireofalice_pool")
				.setRolls(ConstantValue.exactly(1))
				.setBonusRolls(UniformGenerator.between(0, 1))
				.add(LootTableReference.lootTableReference(ResourceLocation.tryBuild(LibMod.MOD_ID, "inject/" + path)))
				.build());
	}
}
