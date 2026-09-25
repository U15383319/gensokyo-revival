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
package arekkuusu.grimoireofalice.common.block.tile;

import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import arekkuusu.grimoireofalice.common.lib.LibName;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModTiles {

	private static final DeferredRegister<BlockEntityType<?>> TILES =
			DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, LibMod.MOD_ID);

	@SuppressWarnings("DataFlowIssue")
	public static final RegistryObject<BlockEntityType<TileMiniShrine>> MINI_SHRINE = TILES.register(LibName.MINI_SHRINE,
			() -> BlockEntityType.Builder.of(TileMiniShrine::new, ModBlocks.CRAFTING_ALTAR.get()).build(null));
	@SuppressWarnings("DataFlowIssue")
	public static final RegistryObject<BlockEntityType<TileStoneSphere>> STONE_SPHERE = TILES.register(LibName.STONE_SPHERE,
			() -> BlockEntityType.Builder.of(TileStoneSphere::new, ModBlocks.STONE_SPHERE.get()).build(null));

	private ModTiles() {
	}

	public static void register(IEventBus modBus) {
		TILES.register(modBus);
	}
}
