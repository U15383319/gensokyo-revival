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
package arekkuusu.grimoireofalice.common.item.food;

import arekkuusu.grimoireofalice.common.item.ModItems;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Heals everything but makes the drinker dizzy, or makes a healthy drinker as strong as an oni.
 */
public class ItemIbarakiBoxFilled extends ItemDrink {

	public ItemIbarakiBoxFilled(Item.Properties properties) {
		super(properties);
	}

	@Override
	protected ItemStack onDrunk(ItemStack stack, Level level, LivingEntity entity) {
		if(!(entity instanceof Player player) || !player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		if(!level.isClientSide) {
			if(!Mth.equal(entity.getHealth(), entity.getMaxHealth())) {
				entity.curePotionEffects(new ItemStack(Items.MILK_BUCKET));
				entity.heal(100);
				entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 2400, 0));
			} else {
				entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 2));
			}
		}
		return stack.isEmpty() ? new ItemStack(ModItems.IBARAKI_BOX_EMPTY.get()) : stack;
	}
}
