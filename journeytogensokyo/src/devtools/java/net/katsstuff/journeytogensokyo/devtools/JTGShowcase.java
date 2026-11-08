/*
 * Development tool of TeamGensouSpark (2026), not part of the mod jar.
 */
package net.katsstuff.journeytogensokyo.devtools;

import io.github.teamgensouspark.kekkai.danmaku.KekkaiDanmakuVariants;
import io.github.teamgensouspark.kekkai.item.ItemDanmaku;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import net.katsstuff.journeytogensokyo.JourneyToGensokyo;
import net.katsstuff.journeytogensokyo.block.JTGBlocks;
import net.katsstuff.journeytogensokyo.client.dialogue.ClientDialogue;
import net.katsstuff.journeytogensokyo.crafting.DanmakuCraftingMenu;
import net.katsstuff.journeytogensokyo.entity.JTGEntities;
import net.katsstuff.journeytogensokyo.entity.living.EntityFairy;
import net.katsstuff.journeytogensokyo.entity.living.EntityPhantom;
import net.katsstuff.journeytogensokyo.entity.living.EntityReimuNPC;
import net.katsstuff.journeytogensokyo.entity.living.boss.EntityRumiaEasy;
import net.katsstuff.journeytogensokyo.item.JTGItems;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.katsstuff.journeytogensokyo.spellcard.JTGSpellcards;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import net.minecraftforge.registries.RegistryObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Makes a flat world, sets up views of the mod's blocks, items and mobs, takes a screenshot of each into
 * {@code run-showcase/screenshots} and quits. {@code -Ponly=mobs,fight} picks views. Logs "Showcase:" lines.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID, value = Dist.CLIENT)
public final class JTGShowcase {

    private static final boolean ENABLED = Boolean.getBoolean("journeytogensokyo.showcase");
    private static final List<String> ONLY = Stream.of(System.getProperty("journeytogensokyo.showcase.only", "")
            .split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    private static final String WORLD = "jtg_showcase";
    private static final int START = 60;

    private static final Map<Integer, List<Runnable>> STEPS = new TreeMap<>();
    private static boolean worldCreated;
    private static int ticksInWorld;
    private static int cursor = START;
    private static int ground;

    private JTGShowcase() {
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
        Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
        if (Files.exists(saves)) {
            try (Stream<Path> files = Files.walk(saves)) {
                files.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            } catch (IOException e) {
                JourneyToGensokyo.LOGGER.warn("Could not delete the showcase world", e);
            }
        }
        GameRules rules = new GameRules();
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
        LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.NORMAL, true, rules,
                WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(0, false, false),
                registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                        .value().createWorldDimensions());
        planViews();
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (!ENABLED || event.phase != TickEvent.Phase.END || mc.level == null || mc.player == null
                || mc.getSingleplayerServer() == null) {
            return;
        }
        ticksInWorld++;
        List<Runnable> steps = STEPS.remove(ticksInWorld);
        if (steps != null) {
            steps.forEach(Runnable::run);
        }
    }

    // ------------------------------- Planning -------------------------------

    private static void at(int delay, Runnable action) {
        cursor += delay;
        STEPS.computeIfAbsent(cursor, t -> new ArrayList<>()).add(action);
    }

    private static void server(Consumer<ServerPlayer> action) {
        MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
        server.execute(() -> action.accept(server.getPlayerList().getPlayers().get(0)));
    }

    private static void log(String message, Object... args) {
        JourneyToGensokyo.LOGGER.info("Showcase: " + message, args);
    }

    private static boolean shows(String view) {
        return ONLY.isEmpty() || ONLY.contains(view);
    }

    private static void screenshot(String name) {
        at(0, () -> Screenshot.grab(Minecraft.getInstance().gameDirectory, "jtg_" + name + ".png",
                Minecraft.getInstance().getMainRenderTarget(), msg -> log("{}", msg.getString())));
    }

    /** Moves the player to x, a few blocks up, looking north and a little down. */
    private static void standAt(int x, float pitch) {
        at(1, () -> server(player -> {
            ServerLevel level = player.serverLevel();
            ground = level.getSharedSpawnPos().getY();
            player.getAbilities().flying = true;
            player.getAbilities().invulnerable = true;
            player.onUpdateAbilities();
            player.teleportTo(level, x + 0.5, ground + 1, 0.5, 180F, pitch);
        }));
    }

    private static <T extends Mob> T spawn(ServerLevel level, EntityType<T> type, double x, double y, double z,
                                           boolean ai) {
        T mob = type.create(level);
        mob.moveTo(x, y, z, 0F, 0F);
        mob.setNoAi(!ai);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
        return mob;
    }

    private static void planViews() {
        if (shows("blocks")) {
            standAt(0, 25F);
            at(1, () -> server(player -> {
                ServerLevel level = player.serverLevel();
                int i = 0;
                for (var block : List.of(JTGBlocks.DANMAKU_CRAFTING_TABLE, JTGBlocks.GENSOKYO_ORE,
                        JTGBlocks.DEEPSLATE_GENSOKYO_ORE, JTGBlocks.MAKAI_ORE, JTGBlocks.CELESTIAL_ORE)) {
                    level.setBlockAndUpdate(new BlockPos(-4 + 2 * i++, ground, -3), block.get().defaultBlockState());
                }
            }));
            at(30, () -> {
            });
            screenshot("blocks");
        }

        if (shows("items")) {
            List<RegistryObject<net.minecraft.world.item.Item>> items = new ArrayList<>(JTGItems.ITEMS.getEntries());
            for (int page = 0; page * 9 < items.size(); page++) {
                int from = page * 9;
                at(5, () -> server(player -> {
                    player.getInventory().clearContent();
                    for (int slot = 0; slot < 9 && from + slot < items.size(); slot++) {
                        player.getInventory().setItem(slot, new ItemStack(items.get(from + slot).get()));
                    }
                    player.inventoryMenu.broadcastChanges();
                }));
                at(10, () -> {
                });
                screenshot("items_" + page);
            }
        }

        if (shows("mobs")) {
            standAt(40, 10F);
            at(1, () -> server(player -> {
                ServerLevel level = player.serverLevel();
                for (byte form = 0; form < 4; form++) {
                    EntityFairy fairy = spawn(level, JTGEntities.FAIRY.get(), 37.5 + form * 1.5, ground + 1, -4.5,
                            false);
                    fairy.setForm(form);
                    if (form == 0) {
                        fairy.setLikedFlower(new ItemStack(Items.POPPY));
                        fairy.setHoldingFlower(true);
                    }
                }
            }));
            at(40, () -> {
            });
            screenshot("mobs");
        }

        if (shows("birds")) {
            standAt(60, 10F);
            at(1, () -> server(player -> {
                ServerLevel level = player.serverLevel();
                spawn(level, JTGEntities.TENGU_CROW.get(), 58.5, ground + 1, -4.5, false);
                spawn(level, JTGEntities.HELL_RAVEN.get(), 62.5, ground + 1, -4.5, false);
            }));
            at(40, () -> {
            });
            screenshot("birds");
        }

        // At night, or they burn
        if (shows("phantoms")) {
            standAt(120, 10F);
            at(1, () -> server(player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(18000);
                for (byte form = 0; form < 5; form++) {
                    EntityPhantom phantom = spawn(level, JTGEntities.PHANTOM.get(), 117 + form * 1.5, ground + 2,
                            -3.5, false);
                    phantom.setForm(form);
                }
            }));
            at(40, () -> {
            });
            screenshot("phantoms");
            at(1, () -> server(player -> player.serverLevel().setDayTime(6000)));
        }

        if (shows("fight")) {
            standAt(80, 0F);
            at(1, () -> server(player -> {
                ServerLevel level = player.serverLevel();
                player.setGameMode(GameType.SURVIVAL);
                player.getAbilities().invulnerable = true;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
                for (Mob mob : List.of(
                        spawn(level, JTGEntities.FAIRY.get(), 78.5, ground + 2, -8.5, true),
                        spawn(level, JTGEntities.TENGU_CROW.get(), 80.5, ground + 3, -10.5, true),
                        spawn(level, JTGEntities.HELL_RAVEN.get(), 82.5, ground + 2, -8.5, true))) {
                    mob.setTarget(player);
                }
            }));
            for (int i = 0; i < 4; i++) {
                at(30, () -> server(player -> player.serverLevel().getEntitiesOfClass(Mob.class,
                        player.getBoundingBox().inflate(30)).forEach(mob -> {
                    mob.setTarget(player);
                    log("fight: {} at {} blocks, health {}", mob.getType().getDescriptionId(),
                            String.format("%.1f", mob.distanceTo(player)), mob.getHealth());
                })));
                screenshot("fight_" + i);
            }
        }

        if (shows("rumia")) {
            standAt(160, 5F);
            at(1, () -> server(player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(18000);
                spawn(level, JTGEntities.RUMIA_EASY.get(), 160.5, ground + 1, -3.5, false);
            }));
            at(40, () -> {
            });
            screenshot("rumia");
        }

        // Each spellcard, declared at the player by Rumia, halfway through
        List<RegistryObject<Spellcard>> spellcards = List.of(JTGSpellcards.MOONLIGHT_RAY, JTGSpellcards.NIGHT_BIRD,
                JTGSpellcards.DEMARCATION, JTGSpellcards.MESH_LIGHT_DARKNESS, JTGSpellcards.CURSE_DREAMS_REALITY);
        for (int i = 0; i < spellcards.size(); i++) {
            RegistryObject<Spellcard> spellcard = spellcards.get(i);
            String name = spellcard.getId().getPath();
            if (!shows("spellcards") && !shows(name)) {
                continue;
            }
            int x = 200 + 60 * i;
            standAt(x, 0F);
            at(1, () -> server(player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(18000);
                EntityRumiaEasy rumia = spawn(level, JTGEntities.RUMIA_EASY.get(), x + 0.5, ground + 2, -12.5,
                        false);
                TouhouHelper.declareSpellcard(rumia, player, spellcard.get(), false, true);
            }));
            at(spellcard.get().endTime() / 3, () -> {
            });
            screenshot("spellcard_" + name);
            at(spellcard.get().endTime() / 3, () -> {
            });
            screenshot("spellcard_" + name + "_late");
        }

        // The crafting table: a danmaku with a gold ingot, cores to copy and add to it, and a line in the grid
        if (shows("table")) {
            standAt(520, 30F);
            at(1, () -> server(player -> {
                ServerLevel level = player.serverLevel();
                BlockPos pos = new BlockPos(520, ground, -2);
                level.setBlockAndUpdate(pos, JTGBlocks.DANMAKU_CRAFTING_TABLE.get().defaultBlockState());
                TouhouHelper.getDanmakuCoreData(player).ifPresent(data -> data.setScore(1500));
                TouhouHelper.syncPlayerData(player);
                player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new DanmakuCraftingMenu(id, inventory,
                        ContainerLevelAccess.create(level, pos)), Component.translatable(
                        JTGBlocks.DANMAKU_CRAFTING_TABLE.get().getDescriptionId())));
                AbstractContainerMenu menu = player.containerMenu;
                menu.getSlot(DanmakuCraftingMenu.DANMAKU).set(
                        ItemDanmaku.createStack(KekkaiDanmakuVariants.DEFAULT.get()));
                menu.getSlot(DanmakuCraftingMenu.COPY).set(new ItemStack(JTGItems.BULLET_CORE.get(), 3));
                menu.getSlot(DanmakuCraftingMenu.AMOUNT).set(new ItemStack(JTGItems.BULLET_CORE.get(), 2));
                menu.getSlot(DanmakuCraftingMenu.MATERIAL).set(new ItemStack(Items.GOLD_INGOT));
                menu.getSlot(DanmakuCraftingMenu.GRID + 4).set(new ItemStack(JTGItems.BULLET_CORE.get()));
                menu.broadcastChanges();
            }));
            at(20, () -> {
            });
            screenshot("table");
            at(1, () -> server(player -> player.closeContainer()));
        }

        if (shows("jei")) {
            at(10, ShowcaseJeiPlugin::showDanmakuRecipes);
            at(20, () -> {
            });
            screenshot("jei_danmaku");
            at(1, () -> Minecraft.getInstance().setScreen(null));
        }

        // Reimu's dialogue, step by step: the greeting, the question, the second option picked, the reply
        if (shows("reimu")) {
            standAt(560, 5F);
            at(1, () -> server(player -> {
                ServerLevel level = player.serverLevel();
                level.setDayTime(6000);
                EntityReimuNPC reimu = spawn(level, JTGEntities.REIMU_NPC.get(), 560.5, ground + 1, -3.5, false);
                reimu.interact(player, InteractionHand.MAIN_HAND);
            }));
            at(20, () -> {
            });
            screenshot("reimu_greeting");
            at(1, ClientDialogue.INSTANCE::next);
            at(5, () -> {
            });
            screenshot("reimu_question");
            at(1, () -> ClientDialogue.INSTANCE.select(1));
            at(5, () -> {
            });
            screenshot("reimu_choice");
            at(1, ClientDialogue.INSTANCE::choose);
            at(10, () -> log("reimu: showing {}", ClientDialogue.INSTANCE.current()));
            screenshot("reimu_reply");
        }

        at(20, () -> {
            log("done");
            Minecraft.getInstance().stop();
        });
    }
}
