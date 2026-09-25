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

import arekkuusu.grimoireofalice.common.block.BlockShroom;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * A shroom can be placed, or eaten. Two thirds of the colours are poisonous.
 */
public class ItemBlockShroom extends BlockItem {

	public ItemBlockShroom(BlockShroom block, Item.Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if(!(entity instanceof Player player) || !player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		if(!level.isClientSide && isPoisonous()) {
			entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 2400, 0));
			entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 2400, 0));
			entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2400, 1));
			entity.addEffect(new MobEffectInstance(MobEffects.HUNGER, 600, 0));
			entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 2400, 1));
			entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 2400, 0));
		}
		return stack;
	}

	/** The colours whose 1.12.2 metadata was a multiple of 3 are safe to eat. */
	public boolean isPoisonous() {
		return ((BlockShroom) getBlock()).getColor().getId() % 3 != 0;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.EAT;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 32;
	}
}
