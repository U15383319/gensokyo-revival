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
package arekkuusu.grimoireofalice.common.event;

import arekkuusu.grimoireofalice.common.item.ISpecialArmor;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Lets {@link ISpecialArmor} change the damage its wearer takes.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class ArmorEvents {

	private ArmorEvents() {
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onLivingHurt(LivingHurtEvent event) {
		LivingEntity entity = event.getEntity();
		if(entity.level().isClientSide) {
			return;
		}
		float damage = event.getAmount();
		for(ItemStack armor : entity.getArmorSlots()) {
			if(!armor.isEmpty() && armor.getItem() instanceof ISpecialArmor special) {
				damage = special.onWearerHurt(entity, armor, event.getSource(), damage);
			}
		}
		if(damage <= 0) {
			event.setCanceled(true);
		} else {
			event.setAmount(damage);
		}
	}
}
