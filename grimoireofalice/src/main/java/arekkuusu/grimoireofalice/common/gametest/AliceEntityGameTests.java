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
package arekkuusu.grimoireofalice.common.gametest;

import arekkuusu.grimoireofalice.common.core.helper.FreezeHelper;
import arekkuusu.grimoireofalice.common.entity.EntityDragonJewel;
import arekkuusu.grimoireofalice.common.entity.EntityGap;
import arekkuusu.grimoireofalice.common.entity.EntityHakureiOrb;
import arekkuusu.grimoireofalice.common.entity.EntityIceBlock;
import arekkuusu.grimoireofalice.common.entity.EntityStopWatch;
import arekkuusu.grimoireofalice.common.entity.ModEntities;
import arekkuusu.grimoireofalice.common.item.ItemRodOfRemorse;
import arekkuusu.grimoireofalice.common.item.Miracles;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import com.mojang.authlib.GameProfile;
import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;

/**
 * Checks of the entities and the items using them. The floor of the structure is at relative y = 1.
 */
@GameTestHolder(LibMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AliceEntityGameTests {

	private static final String FLOOR = "floor9x9";

	private AliceEntityGameTests() {
	}

	/** Like GoP's: the helper's mock server player does not work with Forge. */
	static ServerPlayer mockPlayer(GameTestHelper helper, Vec3 relativePos) {
		ServerLevel level = helper.getLevel();
		ServerPlayer player = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), "alice-test-player"));
		player.connection = new ServerGamePacketListenerImpl(level.getServer(), new Connection(PacketFlow.SERVERBOUND), player);
		Vec3 pos = helper.absoluteVec(relativePos);
		player.moveTo(pos.x, pos.y, pos.z);
		player.setGameMode(GameType.SURVIVAL);
		return player;
	}

	@GameTest(template = FLOOR, batch = "entities")
	public static void everyEntityTicks(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ForgeRegistries.ENTITY_TYPES.getEntries().stream()
				.filter(entry -> entry.getKey().location().getNamespace().equals(LibMod.MOD_ID))
				.forEach(entry -> {
					Entity entity = entry.getValue().create(level);
					helper.assertTrue(entity != null, "Could not create " + entry.getKey().location());
					Vec3 pos = helper.absoluteVec(new Vec3(4.5, 3, 4.5));
					entity.setPos(pos.x, pos.y, pos.z);
					level.addFreshEntity(entity);
				});
		// Entities without an owner remove themselves, which must not crash either
		helper.runAfterDelay(5, helper::succeed);
	}

	@GameTest(template = FLOOR)
	public static void yinYangOrbHurtsEverythingItCovers(GameTestHelper helper) {
		ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 6.5));
		player.setYRot(180F);
		Zombie left = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(2.5, 2, 1.5));
		Zombie right = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(6.5, 2, 1.5));
		EntityHakureiOrb orb = new EntityHakureiOrb(helper.getLevel(), player);
		orb.setSize(4);
		Vec3 pos = helper.absoluteVec(new Vec3(4.5, 2.5, 3.5));
		orb.setPos(pos.x, pos.y, pos.z);
		helper.getLevel().addFreshEntity(orb);
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(orb.isRemoved(), "The orb did not burst");
			helper.assertTrue(left.getHealth() <= 16 && right.getHealth() <= 16,
					"Not both zombies were hurt: " + left.getHealth() + ", " + right.getHealth());
			helper.assertTrue(player.getHealth() == player.getMaxHealth(), "The thrower was hurt");
			helper.succeed();
		});
	}

	@GameTest(template = FLOOR, batch = "freeze", timeoutTicks = 200)
	public static void iceBlockFreezesAndMelts(GameTestHelper helper) {
		Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 4.5));
		EntityIceBlock ice = new EntityIceBlock(helper.getLevel(), pig);
		helper.getLevel().addFreshEntity(ice);
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(FreezeHelper.isFrozen(pig), "Pig is not frozen");
			pig.setDeltaMovement(1, 0, 0);
		});
		helper.runAfterDelay(15, () -> {
			helper.assertTrue(Math.abs(pig.getX() - helper.absoluteVec(new Vec3(4.5, 2, 4.5)).x) < 0.01, "Frozen pig moved");
		});
		helper.runAfterDelay(160, () -> {
			helper.assertTrue(ice.isRemoved(), "Ice block did not melt");
			helper.assertFalse(FreezeHelper.isFrozen(pig), "Pig is still frozen");
			helper.succeed();
		});
	}

	@GameTest(template = FLOOR, batch = "freeze", timeoutTicks = 200)
	public static void stopWatchStopsTimeAroundItsUser(GameTestHelper helper) {
		ServerPlayer player = mockPlayer(helper, new Vec3(1.5, 2, 1.5));
		Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(6.5, 2, 6.5));
		Danmaku danmaku = DanmakuManager.get(helper.getLevel()).spawn(DanmakuTemplate.builder()
				.setLevel(helper.getLevel())
				.setShot(LibShotData.SHOT_SMALL.setEnd(200))
				.setPos(Vector3.of(helper.absoluteVec(new Vec3(4.5, 4, 1.5))))
				.setDirection(Vector3.SOUTH)
				.setMovementData(0.05D)
				.build());
		EntityStopWatch watch = new EntityStopWatch(helper.getLevel(), player);
		helper.getLevel().addFreshEntity(watch);
		Vector3[] frozenAt = new Vector3[1];
		helper.runAfterDelay(5, () -> {
			helper.assertTrue(FreezeHelper.isFrozen(pig), "Pig is not frozen");
			helper.assertTrue(danmaku.isFrozen(), "Danmaku is not frozen");
			frozenAt[0] = danmaku.pos();
			helper.assertFalse(FreezeHelper.isFrozen(player), "The user is frozen");
		});
		helper.runAfterDelay(10, () -> {
			helper.assertTrue(danmaku.pos().equals(frozenAt[0]), "Danmaku moved in stopped time");
			// Getting hungry ends it
			player.getFoodData().setFoodLevel(6);
		});
		helper.runAfterDelay(15, () -> {
			helper.assertTrue(watch.isRemoved(), "Stop watch did not stop");
			helper.assertTrue(player.getInventory().contains(new ItemStack(ModItems.STOPWATCH.get())), "Stop watch not returned");
		});
		helper.runAfterDelay(20, () -> {
			helper.assertFalse(FreezeHelper.isFrozen(pig), "Pig is still frozen");
			helper.assertFalse(danmaku.isFrozen(), "Danmaku is still frozen");
			helper.assertTrue(danmaku.pos().z() > frozenAt[0].z(), "Danmaku did not move on");
			DanmakuManager.get(helper.getLevel()).clear();
			helper.succeed();
		});
	}

	@GameTest(template = FLOOR, batch = "gaps")
	public static void gapsTeleportToTheClosestGap(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		EntityGap from = new EntityGap(ModEntities.GAP.get(), level);
		Vec3 fromPos = helper.absoluteVec(new Vec3(1.5, 2, 4.5));
		from.moveTo(fromPos.x, fromPos.y, fromPos.z, 0, 0);
		EntityGap to = new EntityGap(ModEntities.GAP.get(), level);
		Vec3 toPos = helper.absoluteVec(new Vec3(7.5, 2, 4.5));
		to.moveTo(toPos.x, toPos.y, toPos.z, 0, 0);
		level.addFreshEntity(from);
		level.addFreshEntity(to);
		Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(1.5, 2, 4.5));
		helper.succeedWhen(() -> helper.assertTrue(pig.distanceToSqr(toPos) < 4, "Pig was not teleported, it is at " + pig.position()));
	}

	@GameTest(template = FLOOR)
	public static void substituteJizoTakesTheHit(GameTestHelper helper) {
		ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		player.getInventory().add(new ItemStack(ModItems.SUBSTITUTE_JIZO.get(), 2));
		float left = ForgeHooks.onLivingHurt(player, player.damageSources().generic(), 5);
		helper.assertTrue(left == 0, "The jizo did not take the hit");
		helper.assertTrue(player.getInventory().countItem(ModItems.SUBSTITUTE_JIZO.get()) == 1, "The jizo was not used up");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void rodOfRemorseTakesAQuarter(GameTestHelper helper) {
		ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(4.5, 2, 5.5));
		ItemStack rod = new ItemStack(ModItems.ROD_REMORSE.get());
		rod.getItem().hurtEnemy(rod, pig, player);
		helper.assertTrue(Math.abs(pig.getHealth() - pig.getMaxHealth() * 0.75F) < 1e-4, "Pig has " + pig.getHealth());
		helper.assertTrue(ItemRodOfRemorse.isUsed(rod), "Rod is not used");
		rod.getItem().hurtEnemy(rod, pig, player);
		helper.assertTrue(Math.abs(pig.getHealth() - pig.getMaxHealth() * 0.75F) < 1e-4, "A used rod worked again");
		helper.succeed();
	}

	@GameTest(template = FLOOR, batch = "jewel")
	public static void dragonJewelSurroundsMonsters(GameTestHelper helper) {
		ServerPlayer player = mockPlayer(helper, new Vec3(1.5, 2, 1.5));
		Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new Vec3(6.5, 2, 6.5));
		helper.getLevel().addFreshEntity(new EntityDragonJewel(helper.getLevel(), player));
		helper.runAfterDelay(52, () -> {
			helper.assertTrue(DanmakuManager.get(helper.getLevel()).getDanmakuInAABB(zombie.getBoundingBox().inflate(3), d -> true).size() > 0,
					"No danmaku around the zombie");
			helper.assertTrue(player.getInventory().contains(new ItemStack(ModItems.DRAGON_JEWEL.get())), "Jewel not returned");
			DanmakuManager.get(helper.getLevel()).clear();
			helper.succeed();
		});
	}

	@GameTest(template = FLOOR, batch = "miracles")
	public static void miraclesChangeTheWorld(GameTestHelper helper) {
		ServerPlayer player = mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		ServerLevel level = helper.getLevel();
		boolean wasRaining = level.isRaining();

		helper.assertTrue(Miracles.RAIN.execute(ModItems.SANAE_GOHEI.get(), 30, player) == 4, "Rain miracle cost");
		helper.assertTrue(level.getLevelData().isRaining(), "It does not rain");
		Miracles.CLEAR.execute(ModItems.SANAE_GOHEI.get(), 30, player);
		helper.assertFalse(level.getLevelData().isRaining(), "It still rains");
		level.setWeatherParameters(0, 6000, wasRaining, false);

		ZombieVillager zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE_VILLAGER, new Vec3(6.5, 2, 4.5));
		helper.assertTrue(Miracles.TESTIFICATE.execute(ModItems.SANAE_GOHEI.get(), 30, player) == 15, "Testificate miracle cost");
		helper.assertTrue(zombie.isConverting(), "The zombie villager is not being cured");
		helper.succeed();
	}
}
