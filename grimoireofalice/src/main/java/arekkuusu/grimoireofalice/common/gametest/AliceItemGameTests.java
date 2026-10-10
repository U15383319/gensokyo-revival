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

import arekkuusu.grimoireofalice.api.items.GoheiMode;
import arekkuusu.grimoireofalice.common.core.capability.AliceCapabilities;
import arekkuusu.grimoireofalice.common.core.capability.HouraiCapability;
import arekkuusu.grimoireofalice.common.core.capability.MalletCapability;
import arekkuusu.grimoireofalice.common.danmaku.GOADanmaku;
import arekkuusu.grimoireofalice.common.event.MalletServerEvent;
import arekkuusu.grimoireofalice.common.inventory.ItemInventory;
import arekkuusu.grimoireofalice.common.inventory.ItemInventoryMenu;
import arekkuusu.grimoireofalice.common.item.ItemHakureiGohei;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import arekkuusu.grimoireofalice.common.potion.ModPotions;
import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.item.KekkaiItems;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Checks of the capabilities and the danmaku items. Mock players are not ticked by the level, so their tick events
 * are posted by hand.
 */
@GameTestHolder(LibMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AliceItemGameTests {

	private static final String FLOOR = "floor9x9";

	private AliceItemGameTests() {
	}

	private static void tickPlayer(ServerPlayer player, int times) {
		for(int i = 0; i < times; i++) {
			MinecraftForge.EVENT_BUS.post(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, player));
		}
	}

	@GameTest(template = FLOOR)
	public static void houraiLevelThreeComesBack(GameTestHelper helper) {
		ServerPlayer player = AliceEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		HouraiCapability hourai = AliceCapabilities.hourai(player).orElseThrow();
		hourai.setHouraiLevel((byte) 2);
		player.setHealth(0);
		helper.assertFalse(ForgeHooks.onLivingDeath(player, player.damageSources().generic()), "Level 2 came back");

		hourai.setHouraiLevel((byte) 3);
		helper.assertTrue(ForgeHooks.onLivingDeath(player, player.damageSources().generic()), "Level 3 did not come back");
		helper.assertTrue(player.getHealth() == player.getMaxHealth(), "Not healed");

		player.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
		tickPlayer(player, 1);
		helper.assertFalse(player.hasEffect(MobEffects.POISON), "The poison stayed");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void newGoheiDoesNotSlowJumps(GameTestHelper helper) {
		ServerPlayer player = AliceEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		ItemStack gohei = new ItemStack(ModItems.HAKUREI_GOHEI.get());
		helper.assertTrue(ItemHakureiGohei.getMode(gohei) == GoheiMode.OFFENSIVE, "A new gohei is " + ItemHakureiGohei.getMode(gohei));
		player.setDeltaMovement(0, 0.42, 0);
		gohei.inventoryTick(helper.getLevel(), player, 9, false);
		helper.assertTrue(player.getDeltaMovement().y == 0.42, "A gohei in the inventory slowed a jump");

		gohei.getOrCreateTag().putByte("GoheiMode", GoheiMode.PASSIVE.getType());
		gohei.inventoryTick(helper.getLevel(), player, 9, false);
		helper.assertTrue(player.getDeltaMovement().y < 0.1, "Passive mode did not float");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void elixirEffectSavesFromDeath(GameTestHelper helper) {
		ServerPlayer player = AliceEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		player.addEffect(new MobEffectInstance(ModPotions.ELIXIR.get(), 100));
		player.setHealth(0);
		helper.assertTrue(ForgeHooks.onLivingDeath(player, player.damageSources().generic()), "The elixir did not save");
		helper.assertTrue(player.getHealth() == player.getMaxHealth(), "Not healed");
		helper.assertTrue(player.hasEffect(MobEffects.BLINDNESS), "Not blinded");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void houraiElixirRaisesTheLevel(GameTestHelper helper) {
		ServerPlayer player = AliceEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		ItemStack elixir = new ItemStack(ModItems.HOURAI_ELIXIR.get());
		elixir.finishUsingItem(helper.getLevel(), player);
		helper.assertTrue(AliceCapabilities.hourai(player).orElseThrow().getHouraiLevel() == 1, "Level not raised");
		helper.assertTrue(player.hasEffect(MobEffects.WITHER), "No pain");
		elixir.finishUsingItem(helper.getLevel(), player);
		helper.assertTrue(AliceCapabilities.hourai(player).orElseThrow().getHouraiLevel() == 2, "Level not raised twice");
		helper.assertTrue(elixir.isEmpty(), "The elixir is not empty after two sips");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void malletShrinksAndGrows(GameTestHelper helper) {
		ServerPlayer player = AliceEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		MalletCapability mallet = AliceCapabilities.mallet(player).orElseThrow();
		MalletServerEvent.toggle(player);
		helper.assertTrue(mallet.isSmall() && mallet.doAnimation(), "Not shrinking");
		helper.assertTrue(player.getBbHeight() > 1, "Small before the animation ended");
		tickPlayer(player, MalletCapability.FULL_SCALE);
		helper.assertFalse(mallet.doAnimation(), "Still shrinking");
		helper.assertTrue(Math.abs(player.getBbHeight() - 0.3F) < 1e-4 && Math.abs(player.getBbWidth() - 0.3F) < 1e-4,
				"Size is " + player.getBbWidth() + "x" + player.getBbHeight());
		helper.assertTrue(Math.abs(player.getEyeHeight() - MalletServerEvent.SMALL_EYE_HEIGHT) < 1e-4, "Eyes at " + player.getEyeHeight());

		MalletServerEvent.toggle(player);
		helper.assertTrue(player.getBbHeight() > 1, "Still small while growing");
		tickPlayer(player, MalletCapability.FULL_SCALE);
		helper.assertFalse(mallet.isSmall() || mallet.doAnimation(), "Not big again");
		helper.assertTrue(player.getEyeHeight() > 1, "Eyes at " + player.getEyeHeight());
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void jeweledHouraiLetsPlayersFly(GameTestHelper helper) {
		ServerPlayer player = AliceEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		ItemStack branch = new ItemStack(ModItems.JEWELED_HOURAI.get());
		player.getInventory().add(branch);
		tickPlayer(player, 2);
		helper.assertTrue(player.getAbilities().mayfly, "Cannot fly with the branch");
		player.getInventory().clearContent();
		tickPlayer(player, 1);
		helper.assertFalse(player.getAbilities().mayfly, "Can still fly without the branch");
		player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.UTSUHO_WINGS.get()));
		tickPlayer(player, 2);
		helper.assertTrue(player.getAbilities().mayfly, "Cannot fly with the wings");
		helper.succeed();
	}

	@GameTest(template = FLOOR, batch = "danmaku_items")
	public static void danmakuItemsShoot(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		ServerPlayer player = AliceEntityGameTests.mockPlayer(helper, new Vec3(1.5, 2, 1.5));
		DanmakuManager manager = DanmakuManager.get(level);

		ItemStack violin = new ItemStack(ModItems.LUNASA_VIOLIN.get());
		violin.onUseTick(level, player, 10);
		ItemStack fan = new ItemStack(ModItems.TENGU_FAN.get());
		fan.releaseUsing(level, player, fan.getUseDuration() - 20);
		ItemStack rod = new ItemStack(ModItems.NUCLEAR_ROD.get());
		rod.releaseUsing(level, player, rod.getUseDuration() - 30);
		ItemStack branch = new ItemStack(ModItems.JEWELED_HOURAI.get());
		branch.getOrCreateTag().putShort("Jewels", (short) 3);
		branch.releaseUsing(level, player, branch.getUseDuration() - 10);
		helper.assertTrue(branch.getTag().getShort("Jewels") == 2, "No jewel was used");

		// New danmaku join the level on its next tick
		helper.runAfterDelay(1, () -> {
			// One note, one gust, one sun and a ring of ten crystals
			helper.assertTrue(countOf(manager, player) == 13, "Shot " + countOf(manager, player) + " danmaku");
			manager.clear();
			helper.succeed();
		});
	}

	private static long countOf(DanmakuManager manager, ServerPlayer player) {
		return manager.all().stream().filter(d -> d.user() == player).count();
	}

	@GameTest(template = FLOOR, batch = "sun")
	public static void sunBouncesOffTheFloor(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Danmaku sun = DanmakuManager.get(level).spawn(DanmakuTemplate.builder()
				.setLevel(level)
				.setShot(GOADanmaku.sun().setSize(0.5F))
				.setPos(Vector3.of(helper.absoluteVec(new Vec3(4.5, 4, 4.5))))
				.setDirection(Vector3.DOWN)
				.setMovementData(0.3D)
				.build());
		helper.runAfterDelay(15, () -> {
			helper.assertFalse(sun.isDead(), "The sun died on the floor");
			helper.assertTrue(sun.motion().y() > 0, "The sun did not bounce: " + sun.motion());
			DanmakuManager.get(level).clear();
			helper.succeed();
		});
	}

	@GameTest(template = FLOOR)
	public static void pouchOnlyHoldsSpellcards(GameTestHelper helper) {
		ItemStack pouch = new ItemStack(ModItems.SPELLCARD_POUCH.get());
		ItemInventory inventory = ItemInventoryMenu.Kind.POUCH.inventory(pouch);
		helper.assertTrue(inventory.getSlots() == 8, "The pouch has " + inventory.getSlots() + " slots");
		helper.assertFalse(inventory.insertItem(0, new ItemStack(Items.DIRT), false).isEmpty(), "Dirt went into the pouch");
		helper.assertTrue(inventory.insertItem(0, new ItemStack(KekkaiItems.SPELLCARD.get()), false).isEmpty(), "The spellcard did not fit");
		helper.assertTrue(ItemInventoryMenu.Kind.POUCH.inventory(pouch).getStackInSlot(0).is(KekkaiItems.SPELLCARD.get()),
				"The spellcard was not saved in the pouch");
		ItemStack hat = new ItemStack(ModItems.MARISA_HAT.get());
		ItemInventoryMenu.Kind.HAT.inventory(hat).insertItem(0, new ItemStack(Items.DIAMOND), false);
		helper.assertTrue(ItemInventoryMenu.Kind.POUCH.inventory(hat).getSlots() == 8, "The saved size won over the kind");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void marisaHatSoftensHitsAndSpills(GameTestHelper helper) {
		ServerPlayer player = AliceEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		ItemStack hat = new ItemStack(ModItems.MARISA_HAT.get());
		ItemInventory inventory = ItemInventoryMenu.Kind.HAT.inventory(hat);
		helper.assertFalse(inventory.insertItem(0, new ItemStack(ModItems.SPELLCARD_POUCH.get()), false).isEmpty(),
				"The pouch went into the hat");
		inventory.insertItem(0, new ItemStack(Items.DIAMOND), false);
		player.setItemSlot(EquipmentSlot.HEAD, hat);

		float left = ForgeHooks.onLivingHurt(player, player.damageSources().generic(), 8);
		helper.assertTrue(left == 3, "The hat let " + left + " damage through");
		hat.setDamageValue(hat.getMaxDamage() - 1);
		ForgeHooks.onLivingHurt(player, player.damageSources().generic(), 8);
		helper.assertTrue(player.getItemBySlot(EquipmentSlot.HEAD).isEmpty(), "The hat did not break");
		helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(2))
				.stream().anyMatch(item -> item.getItem().is(Items.DIAMOND)), "The diamond did not fall out");
		helper.succeed();
	}

	/** Every hostile creature glows, not only those 1.12.2 counted as monsters: slimes too. */
	@SuppressWarnings("removal")
	@GameTest(template = FLOOR)
	public static void thirdEyeShowsSlimes(GameTestHelper helper) {
		ServerPlayer player = AliceEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		ItemStack eye = new ItemStack(ModItems.THIRD_EYE.get());
		player.setItemSlot(EquipmentSlot.CHEST, eye);
		Slime slime = helper.spawnWithNoFreeWill(EntityType.SLIME, new Vec3(6.5, 2, 6.5));
		Pig pig = helper.spawnWithNoFreeWill(EntityType.PIG, new Vec3(2.5, 2, 2.5));
		eye.onArmorTick(helper.getLevel(), player);
		helper.assertTrue(slime.hasEffect(MobEffects.GLOWING), "The slime doesn't glow");
		helper.assertFalse(pig.hasEffect(MobEffects.GLOWING), "The pig glows");
		helper.succeed();
	}

	@GameTest(template = FLOOR)
	public static void miracleMalletNeedsAFullStomach(GameTestHelper helper) {
		ServerPlayer player = AliceEntityGameTests.mockPlayer(helper, new Vec3(4.5, 2, 4.5));
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MIRACLE_MALLET.get()));
		player.getFoodData().setFoodLevel(10);
		player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
		helper.assertFalse(AliceCapabilities.mallet(player).orElseThrow().isSmall(), "Shrunk while hungry");
		player.getCooldowns().removeCooldown(ModItems.MIRACLE_MALLET.get());
		player.getFoodData().setFoodLevel(20);
		player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
		helper.assertTrue(AliceCapabilities.mallet(player).orElseThrow().isSmall(), "Did not shrink");
		helper.succeed();
	}
}
