// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.gametest;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuDamage;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.RemoveMode;
import io.github.teamgensouspark.kekkai.danmaku.KekkaiDanmakuVariants;
import io.github.teamgensouspark.kekkai.danmaku.data.MovementData;
import io.github.teamgensouspark.kekkai.danmaku.data.RotationData;
import io.github.teamgensouspark.kekkai.danmaku.form.KekkaiForms;
import io.github.teamgensouspark.kekkai.item.ItemDanmaku;
import io.github.teamgensouspark.kekkai.phase.KekkaiPhases;
import io.github.teamgensouspark.kekkai.phase.PhaseManager;
import net.minecraft.world.item.ItemStack;
import io.github.teamgensouspark.kekkai.danmaku.shape.ShapeHandler;
import io.github.teamgensouspark.kekkai.danmaku.shape.ShapeResult;
import io.github.teamgensouspark.kekkai.danmaku.shape.Shapes;
import io.github.teamgensouspark.kekkai.danmaku.subentity.KekkaiSubEntities;
import io.github.teamgensouspark.kekkai.entity.FallingDataEntity;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import io.github.teamgensouspark.kekkai.spellcard.EntitySpellcard;
import io.github.teamgensouspark.kekkai.spellcard.KekkaiSpellcards;
import io.github.teamgensouspark.kekkai.touhou.DanmakuCoreData;
import io.github.teamgensouspark.kekkai.touhou.TouhouHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Checks of shapes, sub entities, spellcards and Touhou player data.
 */
@GameTestHolder(Kekkai.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GameplayGameTests {
    // The floor of the structure is at relative y = 1, so things standing on it are at y = 2
    private static final String FLOOR = "floor9x9";

    private GameplayGameTests() {
    }

    private static DanmakuTemplate template(GameTestHelper helper, Vec3 relativePos, Vector3 direction) {
        return DanmakuTemplate.builder()
                .setLevel(helper.getLevel())
                .setShot(LibShotData.SHOT_SMALL.setEnd(100))
                .setPos(Vector3.of(helper.absoluteVec(relativePos)))
                .setDirection(direction)
                .setMovementData(0)
                .build();
    }

    /**
     * A server player that isn't added to the player list. GameTestHelper's mock player goes through the login
     * process, which Forge can't handle without a real network channel.
     */
    private static ServerPlayer mockPlayer(GameTestHelper helper, Vec3 relativePos) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = new ServerPlayer(level.getServer(), level,
                new GameProfile(UUID.randomUUID(), "kekkai-test-player"));
        player.connection = new ServerGamePacketListenerImpl(level.getServer(),
                new Connection(PacketFlow.SERVERBOUND), player);
        Vec3 pos = helper.absoluteVec(relativePos);
        player.moveTo(pos.x, pos.y, pos.z);
        player.setGameMode(GameType.SURVIVAL);
        return player;
    }

    private static void assertNear(GameTestHelper helper, double actual, double expected, String what) {
        helper.assertTrue(Math.abs(actual - expected) < 1e-4, what + " was " + actual + ", expected " + expected);
    }

    @GameTest(template = FLOOR)
    public static void shapesMakeTheRightDanmaku(GameTestHelper helper) {
        DanmakuTemplate template = template(helper, new Vec3(4.5, 3, 4.5), Vector3.SOUTH);
        Vector3 pos = template.pos();
        Quat orientation = template.orientation();
        Vector3 forward = orientation.rotate(Vector3.FORWARD);
        Vector3 up = orientation.rotate(Vector3.UP);

        List<Danmaku> circle = Shapes.circle(template, 16, 0, 0).draw(pos, orientation, 0).spawnedDanmaku();
        helper.assertTrue(circle.size() == 16, "Circle made " + circle.size());
        for (Danmaku d : circle) {
            assertNear(helper, d.direction().dot(up), 0, "Circle danmaku going up");
        }

        List<Danmaku> ring = Shapes.ring(template, 12, 30, 0, 0).draw(pos, orientation, 0).spawnedDanmaku();
        helper.assertTrue(ring.size() == 12, "Ring made " + ring.size());
        for (Danmaku d : ring) {
            assertNear(helper, Math.toDegrees(d.direction().angle(forward)), 30, "Ring angle");
        }

        List<Danmaku> wide = Shapes.wide(template, 5, 90, 0, 0).draw(pos, orientation, 0).spawnedDanmaku();
        helper.assertTrue(wide.size() == 5, "Wide made " + wide.size());
        assertNear(helper, Math.toDegrees(wide.get(0).direction().angle(forward)), 45, "Wide edge angle");
        assertNear(helper, Math.toDegrees(wide.get(2).direction().angle(forward)), 0, "Wide middle angle");

        List<Danmaku> sphere = Shapes.sphere(template, 8, 8, 0, 0).draw(pos, orientation, 0).spawnedDanmaku();
        helper.assertTrue(sphere.size() == 32, "Sphere made " + sphere.size());

        List<Danmaku> arrow = Shapes.arrow(template, 4, 0.5, 0.5).draw(pos, orientation, 0).spawnedDanmaku();
        helper.assertTrue(arrow.size() == 8, "Arrow made " + arrow.size());

        helper.assertTrue(DanmakuManager.get(helper.getLevel()).count() == 0, "Shapes should not spawn by themselves");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void creationHelperSpawns(GameTestHelper helper) {
        DanmakuTemplate template = template(helper, new Vec3(4.5, 3, 4.5), Vector3.SOUTH);
        List<Danmaku> spawned = DanmakuCreationHelper.createCircleShot(template, 8, 0, 0.5);
        DanmakuManager manager = DanmakuManager.get(helper.getLevel());
        helper.succeedWhen(() -> helper.assertTrue(spawned.stream().allMatch(d -> manager.byId(d.id()) != null),
                "Not all danmaku were spawned"));
    }

    @GameTest(template = FLOOR)
    public static void shapeHandlerWaitsForDelay(GameTestHelper helper) {
        DanmakuTemplate template = template(helper, new Vec3(4.5, 3, 4.5), Vector3.SOUTH);
        List<ShapeResult> results = new ArrayList<>();
        ShapeHandler.Entry entry = ShapeHandler.createShape(helper.getLevel(), Shapes.delay(Shapes.single(template), 5),
                template.pos(), template.orientation(), true, results::add);

        helper.runAfterDelay(3, () -> helper.assertTrue(
                results.stream().allMatch(r -> r.spawnedDanmaku().isEmpty()), "Shape drew before its delay"));
        helper.succeedWhen(() -> {
            helper.assertTrue(entry.isDone(), "Shape not done");
            helper.assertTrue(results.stream().mapToInt(r -> r.spawnedDanmaku().size()).sum() == 1,
                    "Shape didn't draw exactly one danmaku");
            helper.assertTrue(results.size() == 6, "Shape was drawn " + results.size() + " times");
        });
    }

    @GameTest(template = FLOOR, timeoutTicks = 200, batch = "spellcard")
    public static void spellcardFiresAndEnds(GameTestHelper helper) {
        Zombie user = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 2, 1.5));
        Pig target = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 7.5));
        user.setInvulnerable(true);
        target.setInvulnerable(true);

        Optional<EntitySpellcard> card = TouhouHelper.declareSpellcard(user, target,
                KekkaiSpellcards.DELUSION_OF_ENLIGHTENMENT.get(), false, true);
        helper.assertTrue(card.isPresent(), "Spellcard was not declared");

        DanmakuManager manager = DanmakuManager.get(helper.getLevel());
        helper.runAfterDelay(60, () -> helper.assertTrue(
                manager.all().stream().anyMatch(d -> d.user() == user), "Spellcard didn't fire any danmaku"));
        helper.runAfterDelay(160, () -> {
            helper.assertTrue(card.get().isRemoved(), "Spellcard didn't end");
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void livesSavePlayersFromDanmaku(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 4.5));
        DanmakuCoreData data = TouhouHelper.getDanmakuCoreData(player).orElseThrow();
        data.setLives(1);
        data.setBombs(0);

        Danmaku danmaku = DanmakuManager.get(helper.getLevel())
                .create(template(helper, new Vec3(4.5, 3, 4.5), Vector3.SOUTH));
        // New players are invulnerable for a while, so the death event is fired directly
        player.setHealth(0);
        boolean saved = ForgeHooks.onLivingDeath(player, DanmakuDamage.source(danmaku));
        helper.assertTrue(saved, "Death with a life left was not cancelled");
        helper.assertTrue(player.getHealth() == player.getMaxHealth(), "Player was not healed");
        helper.assertTrue(data.getLives() == 0, "Life was not used");
        helper.assertTrue(data.getBombs() == 2, "Bombs were not reset to the default");

        player.setHealth(0);
        helper.assertFalse(ForgeHooks.onLivingDeath(player, DanmakuDamage.source(danmaku)),
                "Death without lives was cancelled");
        helper.assertFalse(ForgeHooks.onLivingDeath(player, helper.getLevel().damageSources().generic()),
                "Death from something else than danmaku was cancelled");
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void deathsDropItemsForTheKiller(GameTestHelper helper) {
        ServerPlayer killer = mockPlayer(helper, new Vec3(1.5, 2, 1.5));
        DanmakuCoreData data = TouhouHelper.getDanmakuCoreData(killer).orElseThrow();
        data.setBombs(0);
        data.setLives(0);

        // A player: a bomb, but no life
        ServerPlayer victim = mockPlayer(helper, new Vec3(4.5, 2, 4.5));
        helper.assertFalse(ForgeHooks.onLivingDeath(victim, helper.getLevel().damageSources().playerAttack(killer)),
                "The player's death was cancelled");
        List<FallingDataEntity> fromPlayer = takeDrops(helper);
        helper.assertTrue(count(fromPlayer, FallingDataEntity.DataType.BOMB) == 1, "A killed player dropped no bomb");
        helper.assertTrue(count(fromPlayer, FallingDataEntity.DataType.LIFE) == 0, "A killed player dropped a life");
        fromPlayer.forEach(item -> item.playerTouch(killer));
        helper.assertTrue(data.getBombs() == 1, "The bomb was not picked up");

        // A boss: a life, a bomb and a big power
        var wither = EntityType.WITHER.create(helper.getLevel());
        Vec3 pos = helper.absoluteVec(new Vec3(4.5, 2, 4.5));
        wither.moveTo(pos.x, pos.y, pos.z);
        ForgeHooks.onLivingDeath(wither, helper.getLevel().damageSources().playerAttack(killer));
        List<FallingDataEntity> fromBoss = takeDrops(helper);
        helper.assertTrue(count(fromBoss, FallingDataEntity.DataType.LIFE) == 1
                        && count(fromBoss, FallingDataEntity.DataType.BOMB) == 1
                        && count(fromBoss, FallingDataEntity.DataType.BIG_POWER) == 1,
                "The boss dropped " + fromBoss.stream().map(FallingDataEntity::getDataType).toList());
        fromBoss.forEach(item -> item.playerTouch(killer));
        helper.assertTrue(data.getLives() == 1 && data.getBombs() == 2 && data.getPower() >= 1.2F,
                "Picked up lives " + data.getLives() + ", bombs " + data.getBombs() + ", power " + data.getPower());

        // Anything else drops nothing
        Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 4.5));
        ForgeHooks.onLivingDeath(pig, helper.getLevel().damageSources().playerAttack(killer));
        helper.assertTrue(takeDrops(helper).isEmpty(), "A pig dropped items");
        pig.discard();
        helper.succeed();
    }

    /** The items dropped in the test area. Picking one up removes it. */
    private static List<FallingDataEntity> takeDrops(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(FallingDataEntity.class,
                new AABB(helper.absolutePos(net.minecraft.core.BlockPos.ZERO)).inflate(16), item -> !item.isRemoved());
    }

    private static long count(List<FallingDataEntity> items, FallingDataEntity.DataType type) {
        return items.stream().filter(item -> item.getDataType() == type).count();
    }

    @GameTest(template = FLOOR)
    public static void fallingDataIsPickedUp(GameTestHelper helper) {
        ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 4.5));
        DanmakuCoreData data = TouhouHelper.getDanmakuCoreData(player).orElseThrow();
        data.setScore(0);
        ServerLevel level = helper.getLevel();
        FallingDataEntity score = TouhouHelper.createScoreBlue(level, null, Vector3.posOf(player), Vector3.DOWN);
        level.addFreshEntity(score);
        score.playerTouch(player);
        helper.assertTrue(data.getScore() == 100, "Score is " + data.getScore());
        helper.assertTrue(score.isRemoved(), "Item was not removed");

        FallingDataEntity power = TouhouHelper.createBigPower(level, Vector3.posOf(player), Vector3.DOWN);
        level.addFreshEntity(power);
        power.playerTouch(player);
        helper.assertTrue(data.getPower() == 1F, "Power is " + data.getPower());
        helper.succeed();
    }

    @GameTest(template = FLOOR, batch = "remove_danmaku")
    public static void removeDanmakuDropsScore(GameTestHelper helper) {
        Zombie enemy = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(1.5, 2, 1.5));
        Pig center = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 4.5));
        DanmakuManager manager = DanmakuManager.get(helper.getLevel());
        List<Danmaku> enemyDanmaku = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            enemyDanmaku.add(manager.spawn(template(helper, new Vec3(3.5 + i, 4, 4.5), Vector3.UP).toBuilder()
                    .setUser(enemy).setPos(Vector3.of(helper.absoluteVec(new Vec3(3.5 + i, 4, 4.5)))).build()));
        }

        helper.runAfterDelay(2, () -> {
            int removed = DanmakuHelper.removeDanmaku(center, 5, RemoveMode.ENEMY, true);
            helper.assertTrue(removed == 3, "Removed " + removed + " danmaku");
            helper.assertTrue(enemyDanmaku.stream().allMatch(Danmaku::isDead), "Danmaku were not killed");
            AABB area = new AABB(helper.absolutePos(net.minecraft.core.BlockPos.ZERO)).inflate(12);
            int items = helper.getLevel().getEntitiesOfClass(FallingDataEntity.class, area).size();
            helper.assertTrue(items >= 3, "Only " + items + " score items dropped");
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void homingDanmakuTurnsToTarget(GameTestHelper helper) {
        Zombie user = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 2, 1.5));
        Pig target = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 8.5));
        user.setTarget(target);
        user.setInvulnerable(true);
        target.setInvulnerable(true);

        Danmaku danmaku = DanmakuManager.get(helper.getLevel()).spawn(DanmakuTemplate.builder()
                .setLevel(helper.getLevel())
                .setUser(user)
                .setShot(LibShotData.SHOT_SMALL.setSubEntity(KekkaiSubEntities.HOMING.get())
                        .addSubEntityProperty("homing_turn", 15).setEnd(100))
                .setPos(Vector3.of(helper.absoluteVec(new Vec3(4.5, 3, 2.5))))
                .setDirection(Vector3.NORTH)
                .setMovementData(0.05)
                .build());

        helper.runAfterDelay(15, () -> {
            Vector3 toTarget = Vector3.directionToPos(danmaku.pos(), Vector3.entityCenter(target));
            double dot = danmaku.direction().dot(toTarget);
            helper.assertTrue(dot > 0.9, "Homing danmaku is not facing the target, dot " + dot);
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR, timeoutTicks = 120, batch = "phases")
    public static void phasesShootAndAdvance(GameTestHelper helper) {
        Zombie user = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 2, 1.5));
        Pig target = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 7.5));
        user.setTarget(target);
        user.setInvulnerable(true);
        target.setInvulnerable(true);

        PhaseManager manager = new PhaseManager(user);
        manager.addPhase(KekkaiPhases.SHAPE_CIRCLE.get().instantiate(manager, 6, 0F, 0F, 0.5,
                LibShotData.SHOT_SMALL.setEnd(40), MovementData.constant(0.2), RotationData.NONE));
        manager.addPhase(KekkaiPhases.SPELLCARD.get().instantiate(manager,
                KekkaiSpellcards.DELUSION_OF_ENLIGHTENMENT.get()));
        helper.onEachTick(manager::tick);

        DanmakuManager danmaku = DanmakuManager.get(helper.getLevel());
        helper.runAfterDelay(12, () -> {
            helper.assertTrue(danmaku.all().stream().anyMatch(d -> d.user() == user), "Shape phase didn't shoot");
            manager.nextPhase();
        });
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(manager.currentPhase().isSpellcard(), "Not in the spellcard phase");
            helper.assertFalse(helper.getLevel().getEntitiesOfClass(EntitySpellcard.class,
                    user.getBoundingBox().inflate(8), card -> card.getUser() == user).isEmpty(),
                    "Spellcard phase didn't declare its spellcard");

            PhaseManager loaded = new PhaseManager(user);
            loaded.deserializeNBT(manager.serializeNBT());
            helper.assertTrue(loaded.getPhaseList().size() == 2, "Loaded " + loaded.getPhaseList().size() + " phases");
            helper.assertTrue(loaded.currentPhaseIndex() == 1, "Loaded phase index " + loaded.currentPhaseIndex());
            helper.assertTrue(loaded.getPhaseList().get(0).phaseType() == KekkaiPhases.SHAPE_CIRCLE.get(),
                    "First phase type changed");
            helper.assertTrue(loaded.currentPhase().spellcard().orElse(null)
                    == KekkaiSpellcards.DELUSION_OF_ENLIGHTENMENT.get(), "Spellcard of the phase changed");
            manager.currentPhase().deconstruct();
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void danmakuItemShootsItsPattern(GameTestHelper helper) {
        Zombie user = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(4.5, 2, 4.5));
        user.setInvulnerable(true);
        Vector3 pos = Vector3.of(helper.absoluteVec(new Vec3(4.5, 4, 4.5)));

        ItemStack stack = ItemDanmaku.createStack(KekkaiDanmakuVariants.CIRCLE.get());
        ItemDanmaku.setAmount(stack, 8);
        ItemDanmaku.setPattern(stack, ItemDanmaku.Pattern.CIRCLE);
        List<Danmaku> fired = ItemDanmaku.shootDanmaku(stack, helper.getLevel(), user, false, pos, Vector3.SOUTH, 0);
        helper.assertTrue(fired.size() == 8, "Fired " + fired.size());
        helper.assertTrue(fired.stream().allMatch(d -> d.shot().form() == KekkaiForms.CIRCLE.get()),
                "Variant form not used");
        helper.assertTrue(fired.stream().allMatch(d -> Math.abs(d.movement().speedOriginal() - 0.3) < 1e-9),
                "Variant speed not used");

        ItemStack custom = ItemDanmaku.createStack(KekkaiDanmakuVariants.DEFAULT.get());
        ItemDanmaku.setCustom(custom, true);
        LibShotData.SHOT_KUNAI.writeToItemStack(custom);
        ItemDanmaku.setPattern(custom, ItemDanmaku.Pattern.LINE);
        ItemDanmaku.setAmount(custom, 3);
        List<Danmaku> line = ItemDanmaku.shootDanmaku(custom, helper.getLevel(), user, false, pos, Vector3.SOUTH, 0);
        helper.assertTrue(line.size() == 3, "Line fired " + line.size());
        helper.assertTrue(line.stream().allMatch(d -> d.shot().form() == KekkaiForms.KUNAI.get()),
                "Custom shot not used");
        helper.succeed();
    }
}
