// Development only, not part of the mod jar.
package arekkuusu.grimoireofalice.devtools;

import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.block.tile.TileStoneSphere;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * With {@code -Dgrimoireofalice.showcase=true}, creates a flat world, places every block and a wall of item frames
 * holding every item, takes screenshots into {@code screenshots/}, and quits.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT)
public final class AliceShowcase {

	private static final boolean ENABLED = Boolean.getBoolean("grimoireofalice.showcase");
	private static final String WORLD = "alice_showcase";
	private static final int WALL_WIDTH = 16;

	private record View(String name, double x, double y, double z, float yaw, float pitch) {
	}

	private static final List<View> VIEWS = List.of(
			new View("blocks", 8.5, 1.5, -3.5, 0, 20),
			new View("blocks_close", 3.5, 1, 1.5, 0, 25),
			new View("items", 8.5, 5, 4.5, 0, 0),
			new View("items_top_left", 4.5, 7, 9, 0, 0),
			new View("items_top_right", 12.5, 7, 9, 0, 0),
			new View("items_bottom_left", 4.5, 2.5, 9, 0, 0),
			new View("items_bottom_right", 12.5, 2.5, 9, 0, 0));

	private static boolean worldCreated;
	private static int ticksInWorld;

	private AliceShowcase() {
	}

	@SubscribeEvent
	public static void onScreenInit(ScreenEvent.Init.Post event) {
		boolean firstScreen = event.getScreen() instanceof TitleScreen || event.getScreen() instanceof AccessibilityOnboardingScreen;
		if(!ENABLED || worldCreated || !firstScreen) {
			return;
		}
		worldCreated = true;
		Minecraft mc = Minecraft.getInstance();
		deleteWorld(mc.gameDirectory.toPath().resolve("saves").resolve(WORLD));
		GameRules rules = new GameRules();
		rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
		rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
		rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
		LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules,
				WorldDataConfiguration.DEFAULT);
		mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(0, false, false),
				registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value()
						.createWorldDimensions());
	}

	private static void deleteWorld(Path path) {
		if(!Files.exists(path)) {
			return;
		}
		try(Stream<Path> files = Files.walk(path)) {
			files.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
		} catch(IOException e) {
			Alice.LOGGER.warn("Could not delete showcase world", e);
		}
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if(!ENABLED || event.phase != TickEvent.Phase.END) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		MinecraftServer server = mc.getSingleplayerServer();
		if(mc.level == null || mc.player == null || server == null) {
			return;
		}
		ticksInWorld++;
		if(ticksInWorld == 20) {
			mc.options.hideGui = true;
			server.execute(() -> setUpScene(server));
		}
		for(int i = 0; i < VIEWS.size(); i++) {
			View view = VIEWS.get(i);
			if(ticksInWorld == 60 + 30 * i) {
				server.execute(() -> moveTo(server, view));
			} else if(ticksInWorld == 80 + 30 * i) {
				Screenshot.grab(mc.gameDirectory, "alice_" + view.name() + ".png", mc.getMainRenderTarget(),
						msg -> Alice.LOGGER.info("Showcase: {}", msg.getString()));
			}
		}
		if(ticksInWorld == 80 + 30 * VIEWS.size()) {
			Alice.LOGGER.info("Showcase: done");
			mc.stop();
		}
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().get(0);
	}

	private static void moveTo(MinecraftServer server, View view) {
		ServerPlayer player = player(server);
		double ground = player.serverLevel().getSharedSpawnPos().getY();
		player.getAbilities().flying = true;
		player.onUpdateAbilities();
		player.teleportTo(player.serverLevel(), view.x(), ground + view.y(), view.z(), view.yaw(), view.pitch());
	}

	private static void setUpScene(MinecraftServer server) {
		ServerPlayer player = player(server);
		ServerLevel level = player.serverLevel();
		level.setDayTime(6000);
		level.setWeatherParameters(6000, 0, false, false);
		int ground = level.getSharedSpawnPos().getY();
		BlockPos base = new BlockPos(0, ground, 0);

		// Row 1: single blocks
		List<BlockState> row = List.of(ModBlocks.COMPACT_STONE.get().defaultBlockState(),
				ModBlocks.HIHIIROKANE_ORE.get().defaultBlockState(),
				ModBlocks.DRAGON_STONE.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH),
				ModBlocks.CRAFTING_ALTAR.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH),
				ModBlocks.STONE_SPHERE.get().defaultBlockState(),
				ModBlocks.SHIDE.get().defaultBlockState(),
				ModBlocks.KYOUMARUBOTAN.get().defaultBlockState());
		for(int i = 0; i < row.size(); i++) {
			level.setBlockAndUpdate(base.offset(1 + i * 2, 0, 3), row.get(i));
		}
		if(level.getBlockEntity(base.offset(9, 0, 3)) instanceof TileStoneSphere sphere) {
			sphere.setItemStack(new ItemStack(Items.DIAMOND));
		}
		// An onbashira pillar and a shimenawa with a corner
		for(int y = 0; y < 3; y++) {
			level.setBlockAndUpdate(base.offset(15, y, 3), ModBlocks.ONBASHIRA.get().defaultBlockState());
		}
		for(int x = 0; x < 3; x++) {
			level.setBlockAndUpdate(base.offset(17 + x, 0, 3), ModBlocks.SHIMENAWA.get().defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
		}
		// Row 2: the shrooms on stone
		DyeColor[] colors = DyeColor.values();
		for(int i = 0; i < colors.length; i++) {
			BlockPos pos = base.offset(1 + i, 0, 5);
			level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
			level.setBlockAndUpdate(pos, ModBlocks.SHROOMS.get(colors[i]).get().defaultBlockState());
		}

		// A wall of item frames at z = 12, facing the player
		List<Item> items = ModItems.all().stream().map(RegistryObject::get).toList();
		int rows = (items.size() + WALL_WIDTH - 1) / WALL_WIDTH;
		for(int i = 0; i < items.size(); i++) {
			int x = i % WALL_WIDTH;
			int y = rows - 1 - i / WALL_WIDTH;
			BlockPos wall = base.offset(x + 1, y, 13);
			level.setBlockAndUpdate(wall, Blocks.WHITE_CONCRETE.defaultBlockState());
			ItemFrame frame = new ItemFrame(level, wall.north(), Direction.NORTH);
			frame.setItem(new ItemStack(items.get(i)), false);
			level.addFreshEntity(frame);
		}
		Alice.LOGGER.info("Showcase: {} items on the wall", items.size());
	}
}
