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
package arekkuusu.grimoireofalice.common.item;

import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;

import java.util.Locale;

/**
 * The 1.12.2 materials, with the same numbers. Their armor textures are never used, the armor items pick their own.
 */
public final class ModMaterials {

	//Tool Materials: harvest level, uses, speed, attack damage bonus, enchantability
	public static final Tier WEAK_MATERIAL = new ForgeTier(3, 10, 15.0F, -2F, 30, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.EMPTY);
	public static final Tier STRONG_GOLD = new ForgeTier(3, 1561, 15.0F, 3F, 30, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.EMPTY);
	public static final Tier STRONG_IRON = new ForgeTier(2, 450, 6.0F, 2.0F, 14, BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.EMPTY);
	public static final Tier STRONG_STONE = new ForgeTier(2, 250, 3.0F, 1.5F, 14, BlockTags.NEEDS_IRON_TOOL, () -> Ingredient.EMPTY);
	public static final Tier NOODLE = new ForgeTier(3, 251, 15.0F, 0F, 30, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.EMPTY);
	public static final Tier BUDAH_BOUL = new ForgeTier(4, 1561, 80.0F, 3.0F, 100, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.EMPTY);

	private ModMaterials() {
	}

	/**
	 * Durability multiplier, defense for feet, legs, chest and head, enchantability and toughness, like 1.12.2.
	 */
	public enum Armor implements ArmorMaterial {
		WEAK_PAPER(33, new int[]{3, 4, 3, 2}, 30, 0),
		STRONG_LEATHER(47, new int[]{3, 4, 3, 2}, 30, 0),
		MASK(141, new int[]{4, 3, 3, 4}, 0, 2),
		STRONG_HIHIIROKANE(453, new int[]{25, 30, 26, 23}, 0, 25),
		ENSHRINED_SHIMENAWA(435, new int[]{10, 18, 14, 11}, 50, 15),
		FIRE_LEATHER(141, new int[]{4, 8, 6, 3}, 50, 25),
		/** Vanilla chain mail, used by the ichirin unzan and the third eye. */
		CHAIN(15, new int[]{1, 4, 5, 2}, 12, 0),
		/** Vanilla leather, used by the tenshi hat. */
		LEATHER(5, new int[]{1, 2, 3, 1}, 15, 0);

		private static final int[] BASE_DURABILITY = {13, 15, 16, 11};

		private final int durability;
		private final int[] defense;
		private final int enchantability;
		private final float toughness;

		Armor(int durability, int[] defense, int enchantability, float toughness) {
			this.durability = durability;
			this.defense = defense;
			this.enchantability = enchantability;
			this.toughness = toughness;
		}

		private static int index(ArmorItem.Type type) {
			return switch(type) {
				case BOOTS -> 0;
				case LEGGINGS -> 1;
				case CHESTPLATE -> 2;
				case HELMET -> 3;
			};
		}

		@Override
		public int getDurabilityForType(ArmorItem.Type type) {
			return BASE_DURABILITY[index(type)] * durability;
		}

		@Override
		public int getDefenseForType(ArmorItem.Type type) {
			return defense[index(type)];
		}

		@Override
		public int getEnchantmentValue() {
			return enchantability;
		}

		@Override
		public SoundEvent getEquipSound() {
			return this == CHAIN ? SoundEvents.ARMOR_EQUIP_CHAIN : SoundEvents.ARMOR_EQUIP_LEATHER;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return Ingredient.EMPTY;
		}

		@Override
		public String getName() {
			return LibMod.MOD_ID + ":" + name().toLowerCase(Locale.ROOT);
		}

		@Override
		public float getToughness() {
			return toughness;
		}

		@Override
		public float getKnockbackResistance() {
			return 0;
		}
	}
}
