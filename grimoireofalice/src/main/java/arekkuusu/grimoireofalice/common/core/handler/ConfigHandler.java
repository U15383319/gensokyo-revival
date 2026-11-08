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
package arekkuusu.grimoireofalice.common.core.handler;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The crafting switches of the 1.12.2 config are gone: recipes and altar recipes are data now, so a data pack can
 * remove them.
 */
public final class ConfigHandler {

	public static final ForgeConfigSpec SPEC;

	public static final ForgeConfigSpec.BooleanValue LOOT_GEN;
	public static final ForgeConfigSpec.IntValue SHROOM_SPAWN_RATE;
	public static final ForgeConfigSpec.IntValue KYOUMARUBOTAN_SPAWN_RATE;
	public static final ForgeConfigSpec.IntValue IMPURE_STONE_SPAWN_RATE;
	public static final ForgeConfigSpec.IntValue IMPURE_STONE_QUANTITY;

	public static final ForgeConfigSpec.BooleanValue SWORD_OF_KUSANAGI;
	public static final ForgeConfigSpec.BooleanValue ALLOW_GOOD_DROPS;
	public static final ForgeConfigSpec.IntValue DRAGON_SCALE_RARITY;
	public static final ForgeConfigSpec.BooleanValue ALLOW_FLY;
	public static final ForgeConfigSpec.BooleanValue ALLOW_REVIVE;
	public static final ForgeConfigSpec.BooleanValue TIME_STOP_EFFECT;
	public static final ForgeConfigSpec.IntValue GAP_RANGE;
	public static final ForgeConfigSpec.BooleanValue SHRINK_ANIMATION;
	public static final ForgeConfigSpec.BooleanValue HEAVENLY_PEACH;

	public static final ForgeConfigSpec.BooleanValue BOOK_SPAWNING;
	public static final ForgeConfigSpec.IntValue MIN_BOOKS;
	public static final ForgeConfigSpec.IntValue MAX_BOOKS;

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

		builder.comment("Here simply change the spawning rate of worldgen features").push("worldGen");
		LOOT_GEN = builder.comment("Can players find Loot in Chests?").define("lootGen", true);
		SHROOM_SPAWN_RATE = builder.comment("How many shroom spawn tries per chunk?")
				.defineInRange("shroomSpawnRate", 25, 0, 256);
		KYOUMARUBOTAN_SPAWN_RATE = builder.comment("How many kyoumarubotan spawn tries per chunk?")
				.defineInRange("kyoumarubotanSpawnRate", 5, 0, 256);
		IMPURE_STONE_SPAWN_RATE = builder.comment("How many impure stone spawn tries per chunk?")
				.defineInRange("impureStoneSpawnRate", 16, 0, 256);
		IMPURE_STONE_QUANTITY = builder.comment("How many impure stone per chunk?")
				.defineInRange("impureStoneQuantity", 3, 0, 64);
		builder.pop();

		builder.comment("Here you can turn certain features or abilities on and off").push("features");
		SWORD_OF_KUSANAGI = builder.comment("Can the ender dragon drop the sword of kusanagi?")
				.define("swordOfKusanagi", true);
		ALLOW_GOOD_DROPS = builder.comment("Allow shichi seiken drop goods?").define("allowGoodDrops", true);
		DRAGON_SCALE_RARITY = builder.comment("Dragon Scale rarity?").defineInRange("dragonScaleRarity", 5, 1, 1000);
		ALLOW_FLY = builder.comment("Allow flying Items?").define("allowFly", true);
		ALLOW_REVIVE = builder.comment("Allow items and potions that allow the player to revive")
				.define("allowRevive", true);
		TIME_STOP_EFFECT = builder.comment("Allow time stop effect of sakuya's stop watch")
				.define("timeStopEffect", true);
		GAP_RANGE = builder.comment("Max range between Gaps").defineInRange("gapRange", 100, 1, 30_000_000);
		SHRINK_ANIMATION = builder.comment("Do mallet shrink animation").define("shrinkAnimation", true);
		HEAVENLY_PEACH = builder.comment("Can players get the heavenly peach from high leaves with the sword of Hisou?")
				.define("heavenlyPeach", true);
		builder.pop();

		builder.comment("Here you can turn mob spawning on and off").push("spawning");
		BOOK_SPAWNING = builder.comment("Set this to false to prevent books from spawning naturally")
				.define("bookSpawning", true);
		MIN_BOOKS = builder.comment("Minimum books that can spawn in one place").defineInRange("minBooks", 1, 1, 64);
		MAX_BOOKS = builder.comment("Maximum books that can spawn in one place").defineInRange("maxBooks", 4, 1, 64);
		builder.pop();

		SPEC = builder.build();
	}

	private ConfigHandler() {
	}
}
