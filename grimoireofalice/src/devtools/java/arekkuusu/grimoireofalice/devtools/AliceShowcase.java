// Development only, not part of the mod jar.
package arekkuusu.grimoireofalice.devtools;

import arekkuusu.grimoireofalice.client.event.AltarPreview;
import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.common.block.AltarLayout;
import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.block.tile.TileMiniShrine;
import arekkuusu.grimoireofalice.common.block.tile.TileStoneSphere;
import arekkuusu.grimoireofalice.common.core.capability.AliceCapabilities;
import arekkuusu.grimoireofalice.common.danmaku.GOADanmaku;
import arekkuusu.grimoireofalice.common.entity.*;
import arekkuusu.grimoireofalice.common.inventory.ItemInventory;
import arekkuusu.grimoireofalice.common.inventory.ItemInventoryMenu;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import com.mojang.authlib.GameProfile;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.item.KekkaiItems;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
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
import java.util.UUID;
import java.util.function.Consumer;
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

	private record View(String name, double x, double y, double z, float yaw, float pitch, Consumer<ServerPlayer> action) {

		View(String name, double x, double y, double z, float yaw, float pitch) {
			this(name, x, y, z, yaw, pitch, player -> {
			});
		}
	}

	/** Where the mini shrine with the half built altar stands. */
	private static final int ALTAR_X = 280;
	private static final int ALTAR_Z = 6;

	private static final List<View> VIEWS = List.of(
			new View("blocks", 8.5, 1.5, -3.5, 0, 20),
			new View("blocks_close", 3.5, 1, 1.5, 0, 25),
			new View("items", 8.5, 5, 4.5, 0, 0),
			new View("items_top_left", 4.5, 7, 9, 0, 0),
			new View("items_top_right", 12.5, 7, 9, 0, 0),
			new View("items_bottom_left", 4.5, 2.5, 9, 0, 0),
			new View("items_bottom_right", 12.5, 2.5, 9, 0, 0),
			new View("armor_top", 38, 6, 4.5, 0, 90),
			new View("armor_heads_1", 35, 1.2, 1.2, 0, 5),
			new View("armor_heads_2", 43, 1.2, 1.2, 0, 5),
			new View("armor_heads_3", 50.5, 1.2, 1.2, 0, 5),
			new View("armor_body", 66, 1.2, 0.5, 0, 5),
			new View("armor_back", 66, 1.2, 7.5, 180, 5),
			new View("entities_1", 84.5, 1.5, 1.5, 0, 10),
			new View("entities_2", 96.5, 1.5, 1.5, 0, 10),
			new View("entities_3", 108.5, 1.5, 1.5, 0, 10),
			new View("entities_4", 120.5, 1.5, 1.5, 0, 10),
			new View("entities_book", 128.5, 1.5, 4, 0, 10),
			new View("shrine_beams", 7.5, 1, 0.5, 0, -5),
			new View("danmaku", 155.5, 1.5, 1.5, 0, 10),
			new View("small_player", 171.5, 1, 3.5, 0, 10),
			new View("stop_watch", 240.5, 1.5, 3.5, 0, 10),
			new View("gui_hat", 8.5, 5, 4.5, 0, 0, player -> openInventory(player, ModItems.MARISA_HAT.get(),
					ItemInventoryMenu.Kind.HAT, new ItemStack(Items.DIAMOND), new ItemStack(Items.BOOK))),
			new View("gui_pouch", 8.5, 5, 4.5, 0, 0, player -> openInventory(player, ModItems.SPELLCARD_POUCH.get(),
					ItemInventoryMenu.Kind.POUCH, new ItemStack(KekkaiItems.SPELLCARD.get()), new ItemStack(KekkaiItems.SPELLCARD.get()))),
			new View("jei_altar", 8.5, 5, 4.5, 0, 0, player -> Minecraft.getInstance().execute(ShowcaseJeiPlugin::showAltar)),
			new View("jei_conditions", 8.5, 5, 4.5, 0, 0, player -> Minecraft.getInstance().execute(() ->
					ShowcaseJeiPlugin.showAltarRecipes("altar/fox_mask", "altar/fuku_no_kami_mask", "altar/kanako_onbashira"))),
			new View("jei_info_gohei", 8.5, 5, 4.5, 0, 0, player -> Minecraft.getInstance().execute(() ->
					ShowcaseJeiPlugin.showInfo(ModItems.HAKUREI_GOHEI.get()))),
			new View("jei_info_shrine", 8.5, 5, 4.5, 0, 0, player -> Minecraft.getInstance().execute(() ->
					ShowcaseJeiPlugin.showInfo(ModItems.CRAFTING_ALTAR.get()))),
			new View("tooltips", 8.5, 5, 4.5, 0, 0, player -> Minecraft.getInstance().execute(() ->
					Minecraft.getInstance().setScreen(new TooltipScreen(List.of(new ItemStack(ModItems.HAKUREI_GOHEI.get()),
							new ItemStack(ModItems.SHROOMS.get(DyeColor.RED).get()), new ItemStack(ModItems.STOPWATCH.get())))))),
			new View("altar_preview", ALTAR_X + 0.5, 7, ALTAR_Z - 6.5, 0, 40, player -> Minecraft.getInstance().execute(() -> {
				Minecraft.getInstance().setScreen(null);
				AltarPreview.toggle(new BlockPos(ALTAR_X, (int) player.serverLevel().getSharedSpawnPos().getY(), ALTAR_Z));
			})));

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
		player.closeContainer();
		player.teleportTo(player.serverLevel(), view.x(), ground + view.y(), view.z(), view.yaw(), view.pitch());
		view.action().accept(player);
	}

	/** Opens the screen of an item holding the given stacks, like using it would. */
	private static void openInventory(ServerPlayer player, Item item, ItemInventoryMenu.Kind kind, ItemStack... contents) {
		ItemStack stack = new ItemStack(item);
		ItemInventory inventory = kind.inventory(stack);
		for(int i = 0; i < contents.length; i++) {
			inventory.insertItem(i, contents[i], false);
		}
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		// The client builds its screen from the item in its hand, send it first
		player.inventoryMenu.broadcastChanges();
		ItemInventoryMenu.open(player, kind, InteractionHand.MAIN_HAND);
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

		if(level.getBlockEntity(base.offset(7, 0, 3)) instanceof TileMiniShrine shrine) {
			shrine.setItemStack(new ItemStack(Items.DIAMOND_SWORD));
		}
		setUpArmor(level, base);
		setUpAltar(level, ground);
		Minecraft.getInstance().execute(() -> setUpEntities(ground));
	}

	/** A mini shrine with three of its sixteen pillars built, the rest is shown by the preview. */
	private static void setUpAltar(ServerLevel level, int ground) {
		BlockPos shrine = new BlockPos(ALTAR_X, ground, ALTAR_Z);
		level.setBlockAndUpdate(shrine, ModBlocks.CRAFTING_ALTAR.get().defaultBlockState());
		List<BlockPos> pillars = AltarLayout.pillars().subList(0, 3);
		for(AltarLayout.Part part : AltarLayout.parts()) {
			BlockPos offset = part.offset();
			boolean built = pillars.stream().anyMatch(p -> p.getX() == offset.getX() && p.getZ() == offset.getZ());
			if(built && !part.isWater()) {
				level.setBlockAndUpdate(shrine.offset(offset), part.state());
			}
		}
		for(AltarLayout.Part part : AltarLayout.parts()) {
			BlockPos offset = part.offset();
			boolean nextToBuilt = pillars.stream().anyMatch(p -> Math.abs(p.getX() - offset.getX()) + Math.abs(p.getZ() - offset.getZ()) == 1);
			if(part.isWater() && nextToBuilt) {
				level.setBlockAndUpdate(shrine.offset(offset), part.state());
			}
		}
	}

	/** Armor stands facing the camera, wearing each armor piece. */
	private static void setUpArmor(ServerLevel level, BlockPos base) {
		List<Item> heads = List.of(ModItems.FOX_MASK.get(), ModItems.RAIDEN_MASK.get(), ModItems.MONKEY_MASK.get(),
				ModItems.HYOTTOKO_MASK.get(), ModItems.FUKU_NO_KAMI_MASK.get(), ModItems.UBA_MASK.get(), ModItems.HANNYA_MASK.get(),
				ModItems.KOOMOTE_MASK.get(), ModItems.MASK_OF_HOPE.get(), ModItems.KOKORO_MASKS.get(), ModItems.TOYOSATOMIMI_HAT.get(),
				ModItems.SUWAKO_HAT.get(), ModItems.KAPPA_HAT.get(), ModItems.MARISA_HAT.get(), ModItems.SHINMYOUMARU_HAT.get(),
				ModItems.TENSHI_HAT.get());
		for(int i = 0; i < heads.size(); i++) {
			armorStand(level, base.getX() + 30.5 + i * 1.5, base.getY(), base.getZ() + 4.5, EquipmentSlot.HEAD, heads.get(i));
		}
		List<Item> bodies = List.of(ModItems.KANAKO_SHIMENAWA.get(), ModItems.ICHIRIN_UNZAN.get(), ModItems.FIRE_ROBE.get(),
				ModItems.UTSUHO_WINGS.get(), ModItems.MIKO_CLOAK.get(), ModItems.THIRD_EYE.get(), ModItems.NUCLEAR_BOOTS.get());
		for(int i = 0; i < bodies.size(); i++) {
			Item item = bodies.get(i);
			EquipmentSlot slot = item == ModItems.NUCLEAR_BOOTS.get() ? EquipmentSlot.FEET : EquipmentSlot.CHEST;
			ArmorStand stand = armorStand(level, base.getX() + 60.5 + i * 2, base.getY(), base.getZ() + 4.5, slot, item);
			if(item == ModItems.ICHIRIN_UNZAN.get()) {
				stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.ICHIRIN_RING.get()));
			}
		}
	}

	private static ArmorStand armorStand(ServerLevel level, double x, double y, double z, EquipmentSlot slot, Item item) {
		ArmorStand stand = new ArmorStand(level, x, y, z);
		stand.setYRot(180);
		stand.setYBodyRot(180);
		stand.setYHeadRot(180);
		stand.setShowArms(true);
		stand.setNoBasePlate(true);
		stand.setItemSlot(slot, new ItemStack(item));
		level.addFreshEntity(stand);
		return stand;
	}

	/**
	 * Client side copies of the entities: on the server most of them would go away right away without an owner.
	 */
	private static void setUpEntities(int ground) {
		ClientLevel level = Minecraft.getInstance().level;
		if(level == null) {
			return;
		}
		double y = ground + 1.5;
		EntityHakureiOrb orb = new EntityHakureiOrb(ModEntities.HAKUREI_ORB.get(), level);
		orb.setSize(2);
		EntityMagicCircle circle = new EntityMagicCircle(ModEntities.MAGIC_CIRCLE.get(), level);
		circle.setShowcaseSize(0.5F);
		EntityCameraSquare camera = new EntityCameraSquare(ModEntities.CAMERA_SQUARE.get(), level);
		camera.setShowcaseSize(2);
		EntityEllyScythe scythe = new EntityEllyScythe(ModEntities.ELLY_SCYTHE.get(), level);
		List<Entity> entities = List.of(orb, circle, camera, scythe,
				new EntityBarrier(ModEntities.BARRIER.get(), level),
				new EntityDragonJewel(ModEntities.DRAGON_JEWEL.get(), level),
				new EntityUnzanFist(ModEntities.UNZAN_FIST.get(), level),
				new EntityMiracleLantern(ModEntities.MIRACLE_LANTERN.get(), level),
				new EntityFierySword(ModEntities.FIERY_SWORD.get(), level),
				new EntityMiracleCircle(ModEntities.MIRACLE_CIRCLE.get(), level),
				new EntitySpiritualStrikeTalisman(ModEntities.SPIRITUAL_STRIKE_TALISMAN.get(), level),
				new EntityGap(ModEntities.GAP.get(), level),
				new EntityKinkakuJiCeiling(ModEntities.KINKAKU_JI_CEILING.get(), level),
				new EntityNazrinPendulum(ModEntities.NAZRIN_PENDULUM.get(), level),
				new EntityCursedDecoyDoll(ModEntities.CURSED_DECOY_DOLL.get(), level),
				new EntityYoukaiBook(ModEntities.YOUKAI_BOOK.get(), level));
		for(int i = 0; i < entities.size(); i++) {
			Entity entity = entities.get(i);
			entity.setNoGravity(true);
			entity.moveTo(80.5 + i * 3, y, 6.5, 180, 0);
			level.putNonPlayerEntity(-1000 - i, entity);
		}
		Alice.LOGGER.info("Showcase: {} entities", entities.size());

		// Far from the rest, it inverts the colors of everything within 32 blocks
		EntityStopWatch watch = new EntityStopWatch(ModEntities.STOP_WATCH.get(), level);
		watch.setNoGravity(true);
		watch.moveTo(240.5, y, 6.5, 180, 0);
		level.putNonPlayerEntity(-2000, watch);

		setUpDanmaku(level, y);
		setUpPlayers(level, ground + 1);
	}

	/** Still danmaku of the shots the items use. They are only on the client. */
	private static void setUpDanmaku(ClientLevel level, double y) {
		List<ShotData> shots = List.of(
				LibShotData.SHOT_NOTE1.setMainColor(LibColor.COLOR_SATURATED_CYAN),
				GOADanmaku.sun(),
				GOADanmaku.sun().setMainColor(LibColor.COLOR_SATURATED_RED).setSize(2),
				LibShotData.SHOT_CRYSTAL1.setMainColor(LibColor.COLOR_SATURATED_MAGENTA),
				LibShotData.SHOT_POINTED_LASER_LONG.setMainColor(LibColor.COLOR_SATURATED_YELLOW).setSizeZ(4),
				LibShotData.SHOT_SPHERE_DARK.setMainColor(LibColor.COLOR_SATURATED_RED).setSize(2F),
				LibShotData.SHOT_POINTED_LASER.setSizeZ(4),
				LibShotData.SHOT_CIRCLE.setSize(1.5F));
		DanmakuManager manager = DanmakuManager.get(level);
		for(int i = 0; i < shots.size(); i++) {
			manager.spawn(DanmakuTemplate.builder()
					.setLevel(level)
					.setShot(shots.get(i).setEnd(100_000))
					.setPos(new Vector3(150.5 + i * 1.5, y + 0.5, 6.5))
					.setDirection(Vector3.NORTH)
					.setMovementData(0D)
					.build());
		}
	}

	/** A player made small by the mallet, next to one of normal size. */
	private static void setUpPlayers(ClientLevel level, double y) {
		for(int i = 0; i < 2; i++) {
			RemotePlayer player = new RemotePlayer(level, new GameProfile(UUID.randomUUID(), "alice_" + i));
			player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.MIRACLE_MALLET.get()));
			player.moveTo(170.5 + i * 2, y, 6.5, 180, 0);
			player.setYHeadRot(180);
			player.setYBodyRot(180);
			if(i == 1) {
				AliceCapabilities.mallet(player).ifPresent(mallet -> mallet.setSmall(true));
				player.refreshDimensions();
			}
			level.addPlayer(-3000 - i, player);
		}
	}
}
