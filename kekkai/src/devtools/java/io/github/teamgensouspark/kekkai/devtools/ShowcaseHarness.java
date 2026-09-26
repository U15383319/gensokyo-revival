// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.devtools;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.KekkaiDanmakuVariants;
import io.github.teamgensouspark.kekkai.entity.FallingDataEntity;
import io.github.teamgensouspark.kekkai.item.ItemDanmaku;
import io.github.teamgensouspark.kekkai.item.ItemSpellcard;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import io.github.teamgensouspark.kekkai.spellcard.KekkaiSpellcards;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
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
 * Development only. With {@code -Dkekkai.showcase=true}, creates a flat world, lays out a row of danmaku in front of
 * the player, takes screenshots from a few angles into {@code screenshots/}, and quits.
 */
@Mod.EventBusSubscriber(modid = Kekkai.MOD_ID, value = Dist.CLIENT)
public final class ShowcaseHarness {
    private static final boolean ENABLED = Boolean.getBoolean("kekkai.showcase");
    private static final String WORLD = "kekkai_showcase";
    /** Comma separated spellcard ids. When set, only a gallery of these spellcards is shot. */
    private static final List<String> GALLERY = Stream.of(System.getProperty("kekkai.showcase.spellcards", "")
            .split(",")).map(String::trim).filter(id -> !id.isEmpty()).toList();
    private static final int GALLERY_STEP = 90;
    private static final int GALLERY_SHOT_DELAY = 50;

    private record View(String name, double x, double y, double z, float yaw, float pitch) {
    }

    // The danmaku row is at z = 6, x in [-6, 6], y = 2.6 above the ground
    private static final List<View> VIEWS = List.of(
            new View("front", 0.5, 0, 0.5, 0, 0),
            new View("close", 0.5, 0, 3.5, 0, 0),
            new View("side", 9.5, 0, 6.5, 90, 0),
            new View("above", 0.5, 5, 2.5, 0, 50));

    private static boolean worldCreated;
    private static int ticksInWorld;

    private ShowcaseHarness() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        boolean firstScreen = event.getScreen() instanceof TitleScreen
                || event.getScreen() instanceof AccessibilityOnboardingScreen;
        if (!ENABLED || worldCreated || !firstScreen) {
            return;
        }
        worldCreated = true;
        Minecraft mc = Minecraft.getInstance();
        deleteWorld(mc.gameDirectory.toPath().resolve("saves").resolve(WORLD));

        GameRules rules = new GameRules();
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
        LevelSettings settings = new LevelSettings(
                WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(0, false, false),
                registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
                        .getHolderOrThrow(WorldPresets.FLAT)
                        .value()
                        .createWorldDimensions());
    }

    private static void deleteWorld(Path path) {
        if (!Files.exists(path)) {
            return;
        }
        try (Stream<Path> files = Files.walk(path)) {
            files.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        } catch (IOException e) {
            Kekkai.LOGGER.warn("Could not delete showcase world", e);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        if (mc.level == null || mc.player == null || server == null) {
            return;
        }
        ticksInWorld++;

        if (!GALLERY.isEmpty()) {
            tickGallery(mc, server);
            return;
        }

        if (ticksInWorld == 20) {
            mc.options.hideGui = true;
            server.execute(() -> setUpScene(server));
        }

        // Each view: move at 40 + 30n, screenshot at 60 + 30n
        for (int i = 0; i < VIEWS.size(); i++) {
            View view = VIEWS.get(i);
            if (ticksInWorld == 40 + 30 * i) {
                server.execute(() -> moveTo(server, view));
            } else if (ticksInWorld == 60 + 30 * i) {
                Screenshot.grab(mc.gameDirectory, "kekkai_" + view.name() + ".png", mc.getMainRenderTarget(),
                        msg -> Kekkai.LOGGER.info("Showcase: {}", msg.getString()));
            }
        }

        // Spellcard scene, away from the danmaku row
        int spellcardStart = 60 + 30 * VIEWS.size();
        if (ticksInWorld == spellcardStart) {
            server.execute(() -> setUpSpellcardScene(server));
        } else if (ticksInWorld == spellcardStart + 8) {
            screenshot(mc, "items");
        } else if (ticksInWorld == spellcardStart + 40) {
            mc.options.hideGui = false;
            screenshot(mc, "spellcard");
        } else if (ticksInWorld == spellcardStart + 90) {
            screenshot(mc, "spellcard_late");
        } else if (ticksInWorld == spellcardStart + 95) {
            server.execute(() -> fillHotbar(server));
        } else if (ticksInWorld == spellcardStart + 105) {
            screenshot(mc, "hotbar");
        } else if (ticksInWorld == spellcardStart + 110) {
            Kekkai.LOGGER.info("Showcase: done, {} danmaku alive", DanmakuManager.get(mc.level).count());
            mc.stop();
        }
    }

    private static void tickGallery(Minecraft mc, MinecraftServer server) {
        if (ticksInWorld == 20) {
            mc.options.hideGui = false;
            server.execute(() -> {
                ServerLevel level = player(server).serverLevel();
                level.setDayTime(6000);
                level.setWeatherParameters(6000, 0, false, false);
            });
        }
        for (int i = 0; i < GALLERY.size(); i++) {
            String id = GALLERY.get(i);
            int start = 40 + GALLERY_STEP * i;
            if (ticksInWorld == start) {
                server.execute(() -> declareForGallery(server, id));
            } else if (ticksInWorld == start + GALLERY_SHOT_DELAY) {
                screenshot(mc, "gallery_" + id.replace(':', '_'));
            }
        }
        int end = 40 + GALLERY_STEP * GALLERY.size();
        if (ticksInWorld == end) {
            server.execute(() -> {
                ServerPlayer player = player(server);
                player.getInventory().clearContent();
                for (int i = 0; i < Math.min(9, GALLERY.size()); i++) {
                    Spellcard card = KekkaiRegistries.SPELLCARDS.get().getValue(ResourceLocation.tryParse(GALLERY.get(i)));
                    if (card != null) {
                        player.getInventory().setItem(i, ItemSpellcard.createStack(card));
                    }
                }
                player.inventoryMenu.broadcastChanges();
            });
        } else if (ticksInWorld == end + 10) {
            screenshot(mc, "gallery_hotbar");
        } else if (ticksInWorld == end + 15) {
            Kekkai.LOGGER.info("Showcase: gallery done");
            mc.stop();
        }
    }

    private static void declareForGallery(MinecraftServer server, String id) {
        ServerPlayer player = player(server);
        ServerLevel level = player.serverLevel();
        double ground = level.getSharedSpawnPos().getY();
        DanmakuManager.get(level).clear();
        // Clearing is not sent to clients, the previous spellcard would still show there
        Minecraft.getInstance().execute(() -> {
            if (Minecraft.getInstance().level != null) {
                DanmakuManager.get(Minecraft.getInstance().level).clear();
            }
        });
        // Some spellcards blind or slow their target, which would spoil the next screenshots
        player.removeAllEffects();
        level.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(64)).forEach(Villager::discard);

        Spellcard spellcard = KekkaiRegistries.SPELLCARDS.get().getValue(ResourceLocation.tryParse(id));
        if (spellcard == null) {
            Kekkai.LOGGER.warn("Showcase: unknown spellcard {}", id);
            return;
        }
        moveTo(server, new View("gallery", 0.5, 1, 0.5, 0, -10));
        // The world is peaceful, where monsters are removed right away
        Villager caster = EntityType.VILLAGER.create(level);
        if (caster != null) {
            caster.moveTo(0.5, ground, 12.5, 180, 0);
            caster.setYHeadRot(180);
            caster.setNoAi(true);
            caster.setInvulnerable(true);
            level.addFreshEntity(caster);
            TouhouHelper.declareSpellcard(caster, player, spellcard, false, true);
        }
    }

    private static void screenshot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, "kekkai_" + name + ".png", mc.getMainRenderTarget(),
                msg -> Kekkai.LOGGER.info("Showcase: {}", msg.getString()));
    }

    private static void setUpSpellcardScene(MinecraftServer server) {
        ServerPlayer player = player(server);
        ServerLevel level = player.serverLevel();
        double ground = level.getSharedSpawnPos().getY();
        moveTo(server, new View("spellcard", 40.5, 0, 0.5, 0, 0));

        TouhouHelper.changeAndSyncPlayerData(data -> {
            data.setPower(2.35F);
            data.setScore(12345);
            data.setLives(3);
            data.setBombs(2);
        }, player);

        FallingDataEntity.DataType[] types = FallingDataEntity.DataType.values();
        for (int i = 0; i < types.length; i++) {
            Vector3 pos = new Vector3(38 + i, ground + 1, 4.5);
            level.addFreshEntity(new FallingDataEntity(level, types[i], pos, Vector3.UP, null, 1));
        }

        Pig target = EntityType.PIG.create(level);
        if (target != null) {
            target.moveTo(40.5, ground, 12.5, 180, 0);
            target.setNoAi(true);
            target.setInvulnerable(true);
            level.addFreshEntity(target);
            TouhouHelper.declareSpellcard(player, target, KekkaiSpellcards.DELUSION_OF_ENLIGHTENMENT.get(), false,
                    true);
        }
    }

    private static void fillHotbar(MinecraftServer server) {
        ServerPlayer player = player(server);
        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(ItemSpellcard.createStack(KekkaiSpellcards.DELUSION_OF_ENLIGHTENMENT.get()));
        for (var variant : List.of(KekkaiDanmakuVariants.DEFAULT, KekkaiDanmakuVariants.STAR,
                KekkaiDanmakuVariants.RICE, KekkaiDanmakuVariants.KUNAI, KekkaiDanmakuVariants.BUBBLE,
                KekkaiDanmakuVariants.HEART, KekkaiDanmakuVariants.TALISMAN, KekkaiDanmakuVariants.LASER)) {
            stacks.add(ItemDanmaku.createStack(variant.get()));
        }
        for (int i = 0; i < stacks.size(); i++) {
            player.getInventory().setItem(i, stacks.get(i));
        }
        player.getInventory().selected = 0;
        player.inventoryMenu.broadcastChanges();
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
        double ground = level.getSharedSpawnPos().getY();
        double y = ground + 1.6;

        List<ShotData> shots = List.of(
                LibShotData.SHOT_MEDIUM.setEdgeColor(LibColor.COLOR_SATURATED_RED),
                LibShotData.SHOT_MEDIUM.setEdgeColor(LibColor.COLOR_SATURATED_BLUE),
                LibShotData.SHOT_SMALL.setEdgeColor(LibColor.COLOR_SATURATED_GREEN),
                LibShotData.SHOT_MEDIUM.setSize(1F).setEdgeColor(LibColor.COLOR_SATURATED_MAGENTA),
                LibShotData.SHOT_SPHERE_DARK.setEdgeColor(LibColor.COLOR_SATURATED_CYAN),
                LibShotData.SHOT_RICE.scaleSize(3F).setEdgeColor(LibColor.COLOR_SATURATED_YELLOW),
                LibShotData.SHOT_OVAL.setEdgeColor(LibColor.COLOR_SATURATED_ORANGE),
                LibShotData.SHOT_KUNAI.scaleSize(2F).setEdgeColor(LibColor.COLOR_SATURATED_BLUE),
                LibShotData.SHOT_TALISMAN.scaleSize(2F).setEdgeColor(LibColor.COLOR_SATURATED_RED),
                LibShotData.SHOT_HEART_CARD.scaleSize(2F).setEdgeColor(LibColor.COLOR_SATURATED_MAGENTA),
                LibShotData.SHOT_RHOMB_CARD.scaleSize(2F).setEdgeColor(LibColor.COLOR_SATURATED_GREEN),
                LibShotData.SHOT_LASER.setDelay(0).setSize(0.3F, 0.3F, 6F).setEdgeColor(LibColor.COLOR_SATURATED_RED));

        List<DanmakuTemplate> templates = new ArrayList<>();
        for (int i = 0; i < shots.size() - 1; i++) {
            double x = -6 + i * 1.2 + 0.5;
            templates.add(still(level, shots.get(i), new Vector3(x, y, 6.5), Vector3.SOUTH));
        }
        // A laser lying across the row, above it
        templates.add(still(level, shots.get(shots.size() - 1), new Vector3(0.5, y + 1.5, 6.5), Vector3.EAST));
        // A ring of moving danmaku behind the row
        for (int i = 0; i < 24; i++) {
            Vector3 ringDir = new Vector3(Math.cos(Math.toRadians(i * 15)), Math.sin(Math.toRadians(i * 15)), 0);
            templates.add(DanmakuTemplate.builder()
                    .setLevel(level)
                    .setShot(LibShotData.SHOT_SMALL.setEdgeColor(LibColor.saturatedColors()[i % 8]).setEnd(2000))
                    .setPos(new Vector3(0.5, y + 1, 12.5))
                    .setDirection(ringDir)
                    .setMovementData(0.02)
                    .build());
        }

        DanmakuManager.get(level).spawnAll(templates);
    }

    private static DanmakuTemplate still(ServerLevel level, ShotData shot, Vector3 pos, Vector3 direction) {
        return DanmakuTemplate.builder()
                .setLevel(level)
                .setShot(shot.setEnd(2000))
                .setPos(pos)
                .setDirection(direction)
                .setMovementData(0)
                .build();
    }
}
