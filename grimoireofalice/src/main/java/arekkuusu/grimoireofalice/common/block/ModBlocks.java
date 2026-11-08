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
package arekkuusu.grimoireofalice.common.block;

import arekkuusu.grimoireofalice.common.lib.LibMod;
import arekkuusu.grimoireofalice.common.lib.LibName;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

/**
 * In 1.12.2 the explosion resistance was set with {@code setResistance(r)}, which is {@code 0.6 * r} in 1.20.
 */
public final class ModBlocks {

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, LibMod.MOD_ID);

	public static final RegistryObject<Block> COMPACT_STONE = BLOCKS.register(LibName.COMPACT_STONE, () -> new Block(
			BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(2.0F, 0F)));
	public static final RegistryObject<Block> KYOUMARUBOTAN = BLOCKS.register(LibName.KYOUMARUBOTAN, () -> new BlockKyoumarubotan(
			BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().strength(0.5F).lightLevel(s -> 7)
					.sound(SoundType.METAL).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY)));
	public static final RegistryObject<Block> ONBASHIRA = BLOCKS.register(LibName.ONBASHIRA, () -> new BlockOnbashira(
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F, 1200F).sound(SoundType.STONE).noOcclusion()));
	public static final RegistryObject<Block> SHIDE = BLOCKS.register(LibName.SHIDE, () -> new BlockShide(
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).noCollission().strength(0.5F, 3F).sound(SoundType.WOOL)
					.noOcclusion()));
	public static final RegistryObject<Block> SHIMENAWA = BLOCKS.register(LibName.SHIMENAWA, () -> new BlockShimenawa(
			BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5F, 3F).sound(SoundType.LADDER).noOcclusion()));
	public static final RegistryObject<Block> CRAFTING_ALTAR = BLOCKS.register(LibName.MINI_SHRINE, () -> new BlockMiniShrine(
			BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(2.0F, 1200F)
					.sound(SoundType.STONE).noOcclusion()));
	public static final RegistryObject<Block> HIHIIROKANE_ORE = BLOCKS.register(LibName.HIHIIROKANE_ORE, () -> new BlockHihiirokaneOre(
			BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(5F, 6F)));
	/** As vanilla deepslate ores: harder than the stone one by 1.5. */
	public static final RegistryObject<Block> DEEPSLATE_HIHIIROKANE_ORE = BLOCKS.register(LibName.DEEPSLATE_HIHIIROKANE_ORE,
			() -> new BlockHihiirokaneOre(BlockBehaviour.Properties.copy(HIHIIROKANE_ORE.get()).mapColor(MapColor.DEEPSLATE)
					.strength(6.5F, 6F).sound(SoundType.DEEPSLATE)));
	public static final RegistryObject<Block> RAW_HIHIIROKANE_BLOCK = BLOCKS.register(LibName.RAW_HIHIIROKANE_BLOCK, () -> new Block(
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).requiresCorrectToolForDrops().strength(5F, 6F)));
	public static final RegistryObject<Block> DRAGON_STONE = BLOCKS.register(LibName.DRAGON_STONE, () -> new BlockDragonStone(
			BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1F).noOcclusion()));
	public static final RegistryObject<Block> STONE_SPHERE = BLOCKS.register(LibName.STONE_SPHERE, () -> new BlockStoneSphere(
			BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(2.0F, 1200F)
					.sound(SoundType.STONE).noOcclusion()));

	/** The shroom used to be one block with a colour property, now there is one per colour. */
	public static final Map<DyeColor, RegistryObject<Block>> SHROOMS = new EnumMap<>(DyeColor.class);

	static {
		for(DyeColor color : DyeColor.values()) {
			SHROOMS.put(color, BLOCKS.register(shroomName(color), () -> new BlockShroom(color,
					BlockBehaviour.Properties.of().mapColor(color).noCollission().instabreak().lightLevel(s -> 7)
							.sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY))));
		}
	}

	private ModBlocks() {
	}

	public static String shroomName(DyeColor color) {
		return LibName.SHROOM + "_" + color.getName();
	}

	public static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
	}
}
