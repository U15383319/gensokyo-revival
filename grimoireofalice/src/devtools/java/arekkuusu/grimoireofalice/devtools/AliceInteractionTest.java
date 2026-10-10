// Development only, not part of the mod jar.
package arekkuusu.grimoireofalice.devtools;

import arekkuusu.grimoireofalice.api.items.GoheiMode;
import arekkuusu.grimoireofalice.common.Alice;
import arekkuusu.grimoireofalice.common.core.capability.AliceCapabilities;
import arekkuusu.grimoireofalice.common.core.capability.MalletCapability;
import arekkuusu.grimoireofalice.common.entity.EntityHakureiOrb;
import arekkuusu.grimoireofalice.common.entity.EntityStopWatch;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * With {@code -Dgrimoireofalice.interaction=true}, plays some items the way a player would, by pressing the game's
 * own keys, so that everything goes through the client and the network like in a real game. It logs what happened
 * as "Interaction:" lines, takes a few screenshots and quits.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT)
public final class AliceInteractionTest {

	private static final boolean ENABLED = Boolean.getBoolean("grimoireofalice.interaction");
	private static final String WORLD = "alice_interaction";
	private static final int START = 60;
	/** Comma separated scenarios to run, all if empty. */
	private static final List<String> ONLY = Stream.of(System.getProperty("grimoireofalice.interaction.only", "").split(","))
			.map(String::trim).filter(s -> !s.isEmpty()).toList();
	private static int watchMallet;

	private static final Map<Integer, List<Runnable>> STEPS = new TreeMap<>();
	private static boolean worldCreated;
	private static int ticksInWorld;
	private static int cursor = START;
	private static double ground;
	private static double maxY;
	private static UUID target;

	private AliceInteractionTest() {
	}

	@SubscribeEvent
	public static void onScreenInit(ScreenEvent.Init.Post event) {
		boolean firstScreen = event.getScreen() instanceof TitleScreen || event.getScreen() instanceof AccessibilityOnboardingScreen;
		if(!ENABLED || worldCreated || !firstScreen) {
			return;
		}
		worldCreated = true;
		Minecraft mc = Minecraft.getInstance();
		Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
		if(Files.exists(saves)) {
			try(Stream<Path> files = Files.walk(saves)) {
				files.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
			} catch(IOException e) {
				Alice.LOGGER.warn("Could not delete the interaction world", e);
			}
		}
		GameRules rules = new GameRules();
		rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
		rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
		rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
		LevelSettings settings = new LevelSettings(WORLD, GameType.SURVIVAL, false, Difficulty.NORMAL, true, rules,
				WorldDataConfiguration.DEFAULT);
		mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(0, false, false),
				registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value()
						.createWorldDimensions());
		planScenarios();
	}

	private static boolean runs(String scenario) {
		return ONLY.isEmpty() || ONLY.contains(scenario);
	}

	/** Which way the server took for a right click, to tell item uses from entity interactions. */
	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		if(ENABLED && !event.getLevel().isClientSide) {
			log("server: right click item {}, sneaking {}", event.getItemStack().getItem(), event.getEntity().isShiftKeyDown());
		}
	}

	@SubscribeEvent
	public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
		if(ENABLED && !event.getLevel().isClientSide) {
			log("server: interact with {}", event.getTarget().getType().getDescriptionId());
		}
	}

	/** The hints shown above the hotbar. */
	@SubscribeEvent
	public static void onSystemMessage(ClientChatReceivedEvent.System event) {
		if(ENABLED) {
			log("{}: {}", event.isOverlay() ? "hint" : "chat", event.getMessage().getString());
		}
	}

	/** The mallet state on the server for a while after each use. */
	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if(ENABLED && watchMallet > 0 && event.phase == TickEvent.Phase.END && !event.player.level().isClientSide) {
			watchMallet--;
			AliceCapabilities.mallet(event.player).ifPresent(m -> log("server mallet: small {}, animating {}, scaled {}, height {}",
					m.isSmall(), m.doAnimation(), m.getScaled(), event.player.getBbHeight()));
		}
	}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if(!ENABLED || event.phase != TickEvent.Phase.END || mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
			return;
		}
		ticksInWorld++;
		maxY = Math.max(maxY, mc.player.getY());
		List<Runnable> steps = STEPS.remove(ticksInWorld);
		if(steps != null) {
			steps.forEach(Runnable::run);
		}
	}

	// ------------------------------- Planning -------------------------------

	private static void at(int delay, Runnable action) {
		cursor += delay;
		STEPS.computeIfAbsent(cursor, t -> new ArrayList<>()).add(action);
	}

	private static Minecraft mc() {
		return Minecraft.getInstance();
	}

	private static void server(java.util.function.Consumer<ServerPlayer> action) {
		MinecraftServer server = mc().getSingleplayerServer();
		server.execute(() -> action.accept(server.getPlayerList().getPlayers().get(0)));
	}

	private static void log(String message, Object... args) {
		Alice.LOGGER.info("Interaction: " + message, args);
	}

	private static void key(KeyMapping key, boolean down) {
		key.setDown(down);
	}

	/** A fresh start: an empty inventory but for one item, full food, standing on the ground looking north. */
	private static void reset(double x, Item held) {
		at(1, () -> {
			key(mc().options.keyUse, false);
			key(mc().options.keyShift, false);
			key(mc().options.keyJump, false);
			mc().options.setCameraType(CameraType.FIRST_PERSON);
			server(player -> {
				ServerLevel level = player.serverLevel();
				ground = level.getSharedSpawnPos().getY();
				player.getInventory().clearContent();
				player.setItemInHand(InteractionHand.MAIN_HAND, held == null ? ItemStack.EMPTY : new ItemStack(held));
				player.getFoodData().setFoodLevel(20);
				player.getFoodData().setSaturation(5);
				player.getAbilities().invulnerable = true;
				player.getAbilities().flying = false;
				player.onUpdateAbilities();
				player.removeAllEffects();
				AliceCapabilities.mallet(player).ifPresent(mallet -> {
					mallet.setSmall(false);
					mallet.doAnimation(false);
				});
				player.refreshDimensions();
				player.teleportTo(level, x + 0.5, ground, 0.5, 180F, 0F);
				player.inventoryMenu.broadcastChanges();
			});
		});
	}

	/** A pig that doesn't move, {@code distance} blocks in front (north) of the player. */
	private static void pig(double x, int distance) {
		at(1, () -> server(player -> {
			Mob pig = EntityType.PIG.create(player.serverLevel());
			pig.moveTo(x + 0.5, ground, 0.5 - distance, 0, 0);
			pig.setNoAi(true);
			player.serverLevel().addFreshEntity(pig);
			target = pig.getUUID();
		}));
	}

	private static void logTarget(String what) {
		at(0, () -> server(player -> {
			Mob mob = (Mob) player.serverLevel().getEntity(target);
			log("{}: target health {} of {}{}", what, mob == null ? "gone" : mob.getHealth(), mob == null ? "?" : mob.getMaxHealth(),
					mob != null && mob.hasEffect(MobEffects.GLOWING) ? ", glowing" : "");
		}));
	}

	private static void holdUse(int ticks) {
		at(1, () -> key(mc().options.keyUse, true));
		at(ticks, () -> key(mc().options.keyUse, false));
	}

	private static void tapUse() {
		at(0, () -> watchMallet = 14);
		holdUse(2);
	}

	private static void jump(String what) {
		at(5, () -> {
			maxY = mc().player.getY();
			key(mc().options.keyJump, true);
		});
		at(2, () -> key(mc().options.keyJump, false));
		at(20, () -> log("{}: jumped {} blocks high", what, String.format("%.2f", maxY - mc().player.getY())));
	}

	private static void screenshot(String name) {
		at(0, () -> Screenshot.grab(mc().gameDirectory, "alice_interaction_" + name + ".png", mc().getMainRenderTarget(),
				msg -> log("{}", msg.getString())));
	}

	private static void planScenarios() {
		// Stop watch: does the user jump as high in stopped time?
		if(runs("stopwatch")) {
		reset(0, null);
		jump("no stop watch");
		reset(0, ModItems.STOPWATCH.get());
		pig(0, 4);
		holdUse(10);
		at(10, () -> server(player -> log("stop watch running: {}",
				!player.serverLevel().getEntitiesOfClass(EntityStopWatch.class, player.getBoundingBox().inflate(4)).isEmpty())));
		jump("in stopped time");
		at(5, () -> {
			maxY = mc().player.getY();
			key(mc().options.keyJump, true);
		});
		at(30, () -> {
			key(mc().options.keyJump, false);
			log("in stopped time, holding jump for 30 ticks: rose {} blocks", String.format("%.2f", maxY - ground));
		});
		at(5, () -> key(mc().options.keyShift, true));
		at(2, () -> KeyMapping.click(mc().options.keyAttack.getKey()));
		at(10, () -> {
			key(mc().options.keyShift, false);
			server(player -> log("stop watch ended by sneak and punch: {}",
					player.serverLevel().getEntitiesOfClass(EntityStopWatch.class, player.getBoundingBox().inflate(4)).isEmpty()));
		});

		}
		// Shou lamp: gather, then sneak and let go
		if(runs("lamp")) {
		reset(40, ModItems.SHOU_LAMP.get());
		holdUse(60);
		at(-1, () -> key(mc().options.keyShift, true));
		at(2, () -> key(mc().options.keyShift, false));
		at(10, () -> server(player -> {
			long server = DanmakuManager.get(player.serverLevel()).all().stream().filter(d -> d.user() == player).count();
			log("shou lamp: {} danmaku on the server, {} on the client, player glowing {}", server,
					DanmakuManager.get(mc().level).count(), player.hasEffect(MobEffects.GLOWING));
		}));
		screenshot("shou_lamp");

		}
		// Miracle mallet
		if(runs("mallet")) {
		reset(80, ModItems.MIRACLE_MALLET.get());
		pig(80, 3);
		tapUse();
		at(20, () -> server(player -> log("mallet, use: small {}, height {}",
				AliceCapabilities.mallet(player).map(MalletCapability::isSmall).orElse(null), player.getBbHeight())));
		at(40, () -> {
			mc().options.setCameraType(CameraType.THIRD_PERSON_BACK);
		});
		screenshot("mallet_small");
		tapUse();
		at(60, () -> server(player -> log("mallet, use again: small {}, height {}",
				AliceCapabilities.mallet(player).map(MalletCapability::isSmall).orElse(null), player.getBbHeight())));
		at(1, () -> key(mc().options.keyShift, true));
		tapUse();
		at(20, () -> {
			key(mc().options.keyShift, false);
			server(player -> log("mallet, sneak and use: small {}",
					AliceCapabilities.mallet(player).map(MalletCapability::isSmall).orElse(null)));
		});
		// After the 50 ticks of cooldown, back to normal size
		at(40, () -> {
		});
		tapUse();
		at(60, () -> KeyMapping.click(mc().options.keyAttack.getKey()));
		at(10, () -> {
		});
		logTarget("mallet, swing");

		}
		// Roukanken: charge and dash into a pig
		if(runs("roukanken")) {
		reset(120, ModItems.ROUKANKEN.get());
		pig(120, 6);
		holdUse(25);
		at(20, () -> {
		});
		logTarget("roukanken, dash");

		}
		// Ghost anchor: charge and fly into a pig
		if(runs("anchor")) {
		reset(160, ModItems.GHOST_ANCHOR.get());
		pig(160, 6);
		at(5, () -> server(player -> player.teleportTo(player.serverLevel(), 160.5, ground, 0.5, 180F, 0F)));
		holdUse(25);
		at(20, () -> {
		});
		logTarget("ghost anchor, crash");

		}
		// Third eye, open, with a zombie around
		if(runs("eye")) {
		reset(200, null);
		at(1, () -> server(player -> {
			player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.THIRD_EYE.get()));
			Mob zombie = EntityType.ZOMBIE.create(player.serverLevel());
			zombie.moveTo(200.5, ground, -4.5, 0, 0);
			zombie.setNoAi(true);
			zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
			player.serverLevel().addFreshEntity(zombie);
			target = zombie.getUUID();
		}));
		at(30, () -> {
		});
		logTarget("third eye, open");
		at(0, () -> {
			var zombies = mc().level.getEntitiesOfClass(Mob.class, mc().player.getBoundingBox().inflate(10));
			log("third eye, open: glowing on the client {}", zombies.stream().anyMatch(Mob::isCurrentlyGlowing));
		});
		screenshot("third_eye");
		}

		// Sword of Hisou: red mist from a creature right in front of the eyes used to crash the client
		if(runs("hisou")) {
		reset(240, ModItems.HISOU_SWORD.get());
		at(1, () -> server(player -> {
			Mob slime = EntityType.SLIME.create(player.serverLevel());
			slime.moveTo(240.5, ground + 1.3, 0.1, 0, 0);
			slime.setNoAi(true);
			slime.setNoGravity(true);
			player.serverLevel().addFreshEntity(slime);
			target = slime.getUUID();
		}));
		holdUse(40);
		at(5, () -> log("hisou, red mist next to the eyes: the client is still running"));
		}

		// Sword of Hisou: tap use near a monster to mark it, then swings strike what you look at
		if(runs("hisou_mark")) {
		reset(280, ModItems.HISOU_SWORD.get());
		at(1, () -> server(player -> {
			Mob zombie = EntityType.ZOMBIE.create(player.serverLevel());
			zombie.moveTo(280.5, ground, -7.5, 0, 0);
			zombie.setNoAi(true);
			zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
			player.serverLevel().addFreshEntity(zombie);
			target = zombie.getUUID();
		}));
		// Too short, then too long: only hints
		holdUse(2);
		at(10, () -> {
		});
		holdUse(30);
		at(10, () -> {
		});
		holdUse(10);
		at(2, () -> server(player -> log("hisou, after the tap: sword on cooldown {}",
				player.getCooldowns().isOnCooldown(ModItems.HISOU_SWORD.get()))));
		logTarget("hisou, marked");
		// Later than the two seconds 1.12.2 gave a lone zombie
		at(60, () -> KeyMapping.click(mc().options.keyAttack.getKey()));
		at(5, () -> {
		});
		logTarget("hisou, swing at the zombie 8 blocks away after 3 seconds");
		}

		// Every item that used to fail silently now says why
		if(runs("hints")) {
		reset(320, ModItems.SANAE_GOHEI.get());
		at(5, () -> KeyMapping.click(mc().options.keyAttack.getKey()));
		at(10, () -> {
		});
		reset(320, ModItems.SHOU_LAMP.get());
		holdUse(10);
		at(10, () -> {
		});
		reset(320, ModItems.SWORD_OF_KUSANAGI.get());
		holdUse(30);
		at(10, () -> {
		});
		reset(320, ModItems.MIRACLE_MALLET.get());
		at(1, () -> server(player -> player.getFoodData().setFoodLevel(10)));
		tapUse();
		at(10, () -> {
		});
		reset(320, ModItems.ICHIRIN_RING.get());
		holdUse(5);
		at(10, () -> {
		});
		reset(320, ModItems.NAZRIN_STICK.get());
		at(1, () -> key(mc().options.keyShift, true));
		tapUse();
		at(10, () -> key(mc().options.keyShift, false));
		reset(320, ModItems.LAEVATEIN.get());
		at(1, () -> key(mc().options.keyShift, true));
		tapUse();
		at(10, () -> key(mc().options.keyShift, false));
		reset(320, ModItems.NAZRIN_PENDULUM.get());
		at(1, () -> server(player -> {
			player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_ORE));
			player.inventoryMenu.broadcastChanges();
		}));
		holdUse(45);
		at(10, () -> log("pendulum tooltip: {}", mc().player.getMainHandItem().getTooltipLines(mc().player,
				net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(c -> c.getString()).toList()));
		reset(320, ModItems.SACRED_SWORD_OF_TOYOSATOMIMI.get());
		pig(320, 3);
		holdUse(60);
		at(10, () -> {
		});
		// The bars of the items that keep a charge
		reset(320, ModItems.SANAE_GOHEI.get());
		at(1, () -> server(player -> {
			ItemStack lamp = new ItemStack(ModItems.SHOU_LAMP.get());
			lamp.getOrCreateTag().putShort("Jewels", (short) 250);
			ItemStack branch = new ItemStack(ModItems.JEWELED_HOURAI.get());
			branch.getOrCreateTag().putShort("Jewels", (short) 3);
			player.getMainHandItem().getOrCreateTag().putInt("GoheiCharge", 10);
			player.getInventory().setItem(1, lamp);
			player.getInventory().setItem(2, branch);
			player.inventoryMenu.broadcastChanges();
		}));
		at(10, () -> {
		});
		screenshot("bars");
		}

		// Hakurei gohei: the aura ring around pushed pigs, then the orb bursting on a zombie
		if(runs("gohei")) {
		reset(360, ModItems.HAKUREI_GOHEI.get());
		at(1, () -> server(player -> {
			player.getMainHandItem().getOrCreateTag().putByte("GoheiMode", GoheiMode.AURA_MANIPULATION.getType());
			player.inventoryMenu.broadcastChanges();
			for(int i = 0; i < 4; i++) {
				Mob pig = EntityType.PIG.create(player.serverLevel());
				pig.moveTo(360.5 + (i % 2 == 0 ? 2 : -2), ground, 0.5 + (i < 2 ? 2 : -2), 0, 0);
				player.serverLevel().addFreshEntity(pig);
			}
		}));
		at(1, () -> {
			mc().options.setCameraType(CameraType.THIRD_PERSON_BACK);
			key(mc().options.keyUse, true);
		});
		at(20, () -> {
		});
		screenshot("gohei_aura");
		at(20, () -> {
			key(mc().options.keyUse, false);
			var pigs = mc().level.getEntitiesOfClass(Mob.class, mc().player.getBoundingBox().inflate(12));
			log("gohei aura: pigs at {} blocks", pigs.stream().map(p -> String.format("%.1f", p.distanceTo(mc().player))).toList());
		});
		reset(400, ModItems.HAKUREI_GOHEI.get());
		at(1, () -> server(player -> {
			player.getMainHandItem().getOrCreateTag().putByte("GoheiMode", GoheiMode.YING_YANG_ORB.getType());
			player.inventoryMenu.broadcastChanges();
			Mob zombie = EntityType.ZOMBIE.create(player.serverLevel());
			zombie.moveTo(400.5, ground, -9.5, 0, 0);
			zombie.setNoAi(true);
			zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
			player.serverLevel().addFreshEntity(zombie);
			target = zombie.getUUID();
			Mob side = EntityType.ZOMBIE.create(player.serverLevel());
			side.moveTo(402.5, ground, -9.5, 0, 0);
			side.setNoAi(true);
			side.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
			player.serverLevel().addFreshEntity(side);
			Mob pig = EntityType.PIG.create(player.serverLevel());
			pig.moveTo(400.5, ground, -5.5, 0, 0);
			pig.setNoAi(true);
			player.serverLevel().addFreshEntity(pig);
		}));
		at(1, () -> mc().options.setCameraType(CameraType.THIRD_PERSON_BACK));
		logTarget("gohei orb, before");
		holdUse(40);
		for(int i = 0; i < 16; i++) {
			int tick = i;
			at(1, () -> server(player -> {
				var orbs = player.serverLevel().getEntitiesOfClass(EntityHakureiOrb.class, player.getBoundingBox().inflate(40));
				Mob mob = (Mob) player.serverLevel().getEntity(target);
				if(tick == 15) {
					log("gohei orb: around the path {}", player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16))
							.stream().map(m -> m.getType().getDescriptionId() + " at x " + (m.getX() - 400.5) + ": " + m.getHealth()).toList());
				}
				log("gohei orb +{}: orbs {}, zombie {}", tick, orbs.stream().map(o -> String.format("%.1f %.1f %.1f size %.1f box %.1f",
						o.getX(), o.getY() - player.getY(), o.getZ(), o.getSize(), o.getBbWidth())).toList(),
						mob == null ? "gone" : mob.getHealth() + " at " + String.format("%.1f", mob.getZ()));
			}));
			if(i == 9 || i == 12) {
				screenshot("gohei_orb_" + i);
			}
		}
		// Fully grown, as the player sees it while holding it
		reset(480, ModItems.HAKUREI_GOHEI.get());
		at(1, () -> server(player -> {
			player.getMainHandItem().getOrCreateTag().putByte("GoheiMode", GoheiMode.YING_YANG_ORB.getType());
			player.inventoryMenu.broadcastChanges();
		}));
		at(1, () -> key(mc().options.keyUse, true));
		at(40, () -> {
		});
		screenshot("gohei_orb_half_first_person");
		at(35, () -> server(player -> log("gohei orb, held: size {}", player.serverLevel()
				.getEntitiesOfClass(EntityHakureiOrb.class, player.getBoundingBox().inflate(20)).stream().map(EntityHakureiOrb::getSize).toList())));
		screenshot("gohei_orb_full_first_person");
		at(1, () -> mc().options.setCameraType(CameraType.THIRD_PERSON_BACK));
		at(3, () -> {
		});
		screenshot("gohei_orb_full_third_person");
		at(1, () -> key(mc().options.keyUse, false));
		at(10, () -> {
		});
		// Thrown at the ground: the bounce
		reset(440, ModItems.HAKUREI_GOHEI.get());
		at(1, () -> server(player -> {
			player.getMainHandItem().getOrCreateTag().putByte("GoheiMode", GoheiMode.YING_YANG_ORB.getType());
			player.setXRot(60F);
			player.connection.teleport(player.getX(), player.getY(), player.getZ(), 180F, 60F);
			player.inventoryMenu.broadcastChanges();
		}));
		at(1, () -> mc().options.setCameraType(CameraType.THIRD_PERSON_BACK));
		holdUse(20);
		at(4, () -> {
		});
		screenshot("gohei_orb_bounce");
		at(10, () -> {
		});
		}

		// kekkai: a boss killed by the player drops power, points, a life and a bomb, which fly to the player
		if(runs("drops")) {
		reset(520, null);
		at(1, () -> server(player -> {
			var wither = EntityType.WITHER.create(player.serverLevel());
			wither.moveTo(520.5, ground + 1, -5.5, 0, 0);
			wither.setNoAi(true);
			player.serverLevel().addFreshEntity(wither);
			target = wither.getUUID();
		}));
		at(5, () -> server(player -> {
			var wither = (net.minecraft.world.entity.boss.wither.WitherBoss) player.serverLevel().getEntity(target);
			wither.setInvulnerableTicks(0);
			wither.hurt(player.damageSources().playerAttack(player), 1000);
			var items = player.serverLevel().getEntitiesOfClass(io.github.teamgensouspark.kekkai.entity.FallingDataEntity.class,
					player.getBoundingBox().inflate(20));
			log("drops: wither dead {}, items {}", wither.isDeadOrDying(), items.stream().map(i -> i.getDataType()).toList());
		}));
		at(4, () -> {
		});
		screenshot("drops_flying");
		at(40, () -> io.github.teamgensouspark.kekkai.touhou.TouhouHelper.getDanmakuCoreData(mc().player).ifPresent(d -> log("drops: client lives {}, bombs {}, power {}, score {}", d.getLives(), d.getBombs(), d.getPower(), d.getScore())));
		screenshot("drops_collected");
		}

		at(20, () -> {
			log("done");
			mc().stop();
		});
	}
}
