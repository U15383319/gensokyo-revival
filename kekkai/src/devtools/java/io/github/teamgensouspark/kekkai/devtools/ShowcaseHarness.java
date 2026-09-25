// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.devtools;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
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

        if (ticksInWorld == 60 + 30 * VIEWS.size()) {
            Kekkai.LOGGER.info("Showcase: done, {} danmaku alive", DanmakuManager.get(mc.level).count());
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
