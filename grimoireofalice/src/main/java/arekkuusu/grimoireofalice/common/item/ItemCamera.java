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

import arekkuusu.grimoireofalice.api.sound.GrimoireSoundEvents;
import arekkuusu.grimoireofalice.common.entity.EntityCameraSquare;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * A tengu camera. Holding it grows a viewfinder in front of its user, letting go takes the picture. Aya's and
 * Hatate's were subclasses, they only differed in the size and angle of the viewfinder.
 */
public class ItemCamera extends Item {

	private final int size;
	private final float angle;

	public ItemCamera(int size, float angle, Item.Properties properties) {
		super(properties);
		this.size = size;
		this.angle = angle;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		if(!level.isClientSide) {
			level.addFreshEntity(new EntityCameraSquare(level, player, size, angle));
		}
		level.playSound(player, player.blockPosition(), GrimoireSoundEvents.CAMERA_BEEP.get(), SoundSource.PLAYERS, 1F, 1F);
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player) {
			if(!player.getAbilities().instabuild && !level.isClientSide) {
				stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
			}
			level.playSound(player, player.blockPosition(), GrimoireSoundEvents.CAMERA_SHOOT.get(), SoundSource.PLAYERS, 1F, 1F);
			player.getCooldowns().addCooldown(this, 100);
		}
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 7000;
	}

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return false;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.NONE;
	}
}
