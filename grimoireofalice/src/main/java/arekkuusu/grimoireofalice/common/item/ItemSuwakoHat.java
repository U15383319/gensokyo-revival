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

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/**
 * Suwako's frog hat. It comes with Thorns X, and makes its wearer strong in water but weak outside of it.
 */
public class ItemSuwakoHat extends ItemBaseArmor {

	public ItemSuwakoHat(Item.Properties properties) {
		super(ModMaterials.Armor.STRONG_LEATHER, ArmorItem.Type.HELMET, "suwako_hat", properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(!level.isClientSide && !stack.isEnchanted()) {
			stack.enchant(Enchantments.THORNS, 10);
		}
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		if(level.isClientSide) {
			return;
		}
		player.addEffect(new MobEffectInstance(MobEffects.JUMP, 15, 1));
		if(player.isInWaterRainOrBubble()) {
			player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 30, 0));
		} else {
			player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 0));
		}
	}

	@Override
	public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
		return repair.is(Items.SLIME_BALL);
	}
}
