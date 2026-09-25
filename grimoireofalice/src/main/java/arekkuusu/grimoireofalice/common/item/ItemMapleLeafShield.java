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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;

/**
 * Momiji's shield. Lowering it gives a burst of speed.
 */
public class ItemMapleLeafShield extends ShieldItem {

	public ItemMapleLeafShield(Item.Properties properties) {
		super(properties);
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(!level.isClientSide) {
			entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 0));
		}
	}

	@Override
	public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
		return repair.is(Items.IRON_INGOT);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity user) {
		stack.hurtAndBreak(10, user, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		return true;
	}

	/** ShieldItem names itself after its banner colour, this one has none. */
	@Override
	public String getDescriptionId(ItemStack stack) {
		return getDescriptionId();
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
