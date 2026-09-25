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

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Nitori's hat. Swims fast, walks slowly on dry land, and mends itself in the rain.
 */
public class ItemKappaHat extends ItemBaseArmor {

	public ItemKappaHat(Item.Properties properties) {
		super(ModMaterials.Armor.WEAK_PAPER, ArmorItem.Type.HELMET, "kappa_hat", properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(!level.isClientSide && level.isRaining() && stack.isDamaged()) {
			stack.setDamageValue(stack.getDamageValue() - 1);
		}
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		// Movement of players happens on their client
		if(level.isClientSide && !player.getAbilities().flying && player.zza > 0F) {
			if(player.isInWater() || player.isEyeInFluid(FluidTags.WATER)) {
				player.moveRelative(0.085F, new Vec3(0, 0, 1F));
			} else if(!player.isInWaterRainOrBubble()) {
				Vec3 motion = player.getDeltaMovement();
				player.setDeltaMovement(motion.x * 0.4, motion.y, motion.z * 0.4);
			}
		}
	}

	@Override
	public boolean isRepairable(ItemStack stack) {
		return false;
	}
}
