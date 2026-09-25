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

import arekkuusu.grimoireofalice.common.core.helper.MiscHelper;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Teleports to the entity the user looks at, or to the closest player when sneaking. Costs one heart of blood.
 */
public class ItemBloodThirstyOrb extends Item {

	public ItemBloodThirstyOrb(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player) {
			if(!level.isClientSide) {
				if(player.isShiftKeyDown()) {
					moveToClosestPlayer(level, player);
				} else {
					moveToMob(player);
				}
			}
			stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
			player.hurt(player.damageSources().generic(), 1);
		}
	}

	private static void moveToClosestPlayer(Level level, Player player) {
		Player closest = level.getNearestPlayer(player.getX(), player.getY(), player.getZ(), 30D, p -> p != player);
		if(closest != null) {
			player.teleportTo(closest.getX(), closest.getY(), closest.getZ());
			playTeleport(player);
		}
	}

	private static void moveToMob(Player player) {
		MiscHelper.getEntityLookedAt(player, e -> true, 32D).ifPresent(target -> {
			player.teleportTo(target.getX(), target.getY(), target.getZ());
			playTeleport(player);
		});
	}

	private static void playTeleport(Player player) {
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDERMAN_TELEPORT,
				player.getSoundSource(), 1F, player.getRandom().nextFloat() * 0.4F + 0.8F);
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 500;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
