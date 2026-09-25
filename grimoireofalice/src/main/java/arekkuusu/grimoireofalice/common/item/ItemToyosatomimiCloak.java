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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/**
 * Miko's cloak makes its wearer run faster, and never wears out.
 */
public class ItemToyosatomimiCloak extends ItemBaseArmor {

	public ItemToyosatomimiCloak(Item.Properties properties) {
		super(ModMaterials.Armor.WEAK_PAPER, ArmorItem.Type.CHESTPLATE, "toyosatomimi_cloak", properties);
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		if(level.isClientSide && player.onGround() && !player.getAbilities().flying && player.zza > 0F
				&& !player.isEyeInFluid(FluidTags.WATER)) {
			player.moveRelative(0.085F, new Vec3(0, 0, 1F));
		}
	}

	@Override
	public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<T> onBroken) {
		return 0;
	}

	@Override
	public boolean isRepairable(ItemStack stack) {
		return false;
	}
}
