// Development only, not part of the mod jar.
package arekkuusu.grimoireofalice.devtools;

import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.common.block.BlockShroom;
import arekkuusu.grimoireofalice.common.block.ModBlocks;
import arekkuusu.grimoireofalice.common.entity.ModEntities;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import arekkuusu.grimoireofalice.common.world.WorldGenOre;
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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * With {@code -Dgrimoireofalice.worldgen=true}, creates a world with normal terrain, counts the impure stone, shrooms
 * and kyoumarubotan in the generated chunks around spawn, takes screenshots in front of a shroom in a cave, and quits.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT)
public final class AliceWorldgenShowcase {

	private static final boolean ENABLED = Boolean.getBoolean("grimoireofalice.worldgen");
	private static final String WORLD = "alice_worldgen";
	private static final long SEED = 20260926L;
	private static final int RADIUS = 8;
	private static final int SURVEY_TICK = 100;

	private static boolean worldCreated;
	private static int ticksInWorld;
	private static final List<BlockPos> VIEWS = new ArrayList<>();

	private AliceWorldgenShowcase() {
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
		LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules,
				WorldDataConfiguration.DEFAULT);
		mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(SEED, false, false),
				registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL).value()
						.createWorldDimensions());
	}

	private static void deleteWorld(Path path) {
		if(!Files.exists(path)) {
			return;
		}
		try(Stream<Path> files = Files.walk(path)) {
			files.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
		} catch(IOException e) {
			Alice.LOGGER.warn("Could not delete worldgen showcase world", e);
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
		if(ticksInWorld == SURVEY_TICK) {
			mc.options.hideGui = true;
			server.execute(() -> survey(server));
		}
		for(int i = 0; i < 2; i++) {
			int start = SURVEY_TICK + 20 + i * 60;
			int index = i;
			if(ticksInWorld == start) {
				server.execute(() -> lookAt(server, index));
			} else if(ticksInWorld == start + 50 && index < VIEWS.size()) {
				Screenshot.grab(mc.gameDirectory, "alice_worldgen_" + index + ".png", mc.getMainRenderTarget(),
						msg -> Alice.LOGGER.info("Worldgen: {}", msg.getString()));
			}
		}
		if(ticksInWorld == SURVEY_TICK + 150) {
			Alice.LOGGER.info("Worldgen: done");
			mc.stop();
		}
	}

	private static ServerPlayer player(MinecraftServer server) {
		return server.getPlayerList().getPlayers().get(0);
	}

	private static void survey(MinecraftServer server) {
		ServerLevel level = server.overworld();
		ChunkPos center = new ChunkPos(level.getSharedSpawnPos());
		int chunks = 0;
		int ores = 0;
		int deepslateOres = 0;
		int shrooms = 0;
		int kyoumarubotan = 0;
		int chunksWithKyoumarubotan = 0;
		List<BlockPos> shroomsInCaves = new ArrayList<>();
		for(int cx = -RADIUS; cx <= RADIUS; cx++) {
			for(int cz = -RADIUS; cz <= RADIUS; cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(center.x + cx, center.z + cz);
				if(chunk == null) {
					continue;
				}
				chunks++;
				int kyoumarubotanHere = 0;
				ChunkPos pos = chunk.getPos();
				for(BlockPos block : BlockPos.betweenClosed(pos.getMinBlockX(), WorldGenOre.MIN_Y, pos.getMinBlockZ(), pos.getMaxBlockX(), 30, pos.getMaxBlockZ())) {
					BlockState state = chunk.getBlockState(block);
					if(state.is(ModBlocks.HIHIIROKANE_ORE.get())) {
						ores++;
					} else if(state.is(ModBlocks.DEEPSLATE_HIHIIROKANE_ORE.get())) {
						deepslateOres++;
					} else if(state.getBlock() instanceof BlockShroom) {
						shrooms++;
						if(isInCave(level, block)) {
							shroomsInCaves.add(block.immutable());
						}
					} else if(state.is(ModBlocks.KYOUMARUBOTAN.get())) {
						kyoumarubotan++;
						kyoumarubotanHere++;
					}
				}
				if(kyoumarubotanHere > 0) {
					chunksWithKyoumarubotan++;
				}
			}
		}
		Alice.LOGGER.info("Worldgen: {} generated chunks around spawn: {} impure stone, {} in deepslate, {} shrooms "
						+ "({} in open caves), {} kyoumarubotan in {} chunks", chunks, ores, deepslateOres, shrooms,
				shroomsInCaves.size(), kyoumarubotan, chunksWithKyoumarubotan);
		Biome biome = level.getBiome(level.getSharedSpawnPos()).value();
		boolean books = biome.getMobSettings().getMobs(MobCategory.AMBIENT).unwrap().stream()
				.anyMatch(data -> data.type == ModEntities.YOUKAI_BOOK.get());
		Alice.LOGGER.info("Worldgen: spawn biome {} has youkai books: {}",
				level.registryAccess().registryOrThrow(Registries.BIOME).getKey(biome), books);
		shroomsInCaves.sort(Comparator.comparingDouble(pos -> pos.distSqr(level.getSharedSpawnPos())));
		VIEWS.addAll(shroomsInCaves.subList(0, Math.min(2, shroomsInCaves.size())));
	}

	/** Enough air on some side to stand two blocks away and look at it. */
	private static boolean isInCave(ServerLevel level, BlockPos shroom) {
		return viewPoint(level, shroom) != null;
	}

	private static Vec3 viewPoint(ServerLevel level, BlockPos shroom) {
		for(Direction direction : Direction.Plane.HORIZONTAL) {
			BlockPos near = shroom.relative(direction);
			BlockPos far = shroom.relative(direction, 2);
			if(level.isEmptyBlock(near) && level.isEmptyBlock(far) && level.isEmptyBlock(far.above())
					&& level.isEmptyBlock(near.above())) {
				return Vec3.atBottomCenterOf(far);
			}
		}
		return null;
	}

	private static void lookAt(MinecraftServer server, int index) {
		if(index >= VIEWS.size()) {
			return;
		}
		ServerPlayer player = player(server);
		ServerLevel level = server.overworld();
		BlockPos shroom = VIEWS.get(index);
		Vec3 stand = viewPoint(level, shroom);
		if(stand == null) {
			return;
		}
		Vec3 target = Vec3.atCenterOf(shroom);
		Vec3 eye = stand.add(0, player.getEyeHeight(), 0);
		Vec3 look = target.subtract(eye);
		float yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
		float pitch = (float) Math.toDegrees(-Math.atan2(look.y, Math.sqrt(look.x * look.x + look.z * look.z)));
		player.getAbilities().flying = true;
		player.onUpdateAbilities();
		player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1000, 0, false, false));
		player.teleportTo(level, stand.x, stand.y, stand.z, yaw, pitch);
		Alice.LOGGER.info("Worldgen: view {} of {} at {}", index, level.getBlockState(shroom).getBlock(), shroom);
	}
}
