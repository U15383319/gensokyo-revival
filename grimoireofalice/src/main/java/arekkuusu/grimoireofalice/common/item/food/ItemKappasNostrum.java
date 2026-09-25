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

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Cures all effects and regenerates a bit. Four uses.
 */
public class ItemKappasNostrum extends ItemDrink {

	public ItemKappasNostrum(Item.Properties properties) {
		super(properties);
	}

	@Override
	protected ItemStack onDrunk(ItemStack stack, Level level, LivingEntity entity) {
		if(entity instanceof Player player) {
			stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
			player.playSound(SoundEvents.WITCH_DRINK, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
			if(!level.isClientSide) {
				player.curePotionEffects(new ItemStack(Items.MILK_BUCKET));
				player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 0));
			}
		}
		return stack;
	}
}
