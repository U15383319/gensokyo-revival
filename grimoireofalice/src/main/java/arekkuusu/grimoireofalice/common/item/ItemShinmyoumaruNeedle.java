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
import arekkuusu.grimoireofalice.common.ModParticles;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Shinmyoumaru's needle. Charging and letting go of it swings it on its own for as long as it was charged, up to two
 * and a half seconds, hitting everything in front for 6 damage. Letting go while sneaking charges without swinging.
 */
public class ItemShinmyoumaruNeedle extends ItemBaseSword {

	private static final String SHIFTING = "NeedleMode";

	public ItemShinmyoumaruNeedle(Item.Properties properties) {
		super(Tiers.IRON, properties);
		enchantability(0);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(!(level instanceof ServerLevel server) || !(entity instanceof Player player) || !selected) {
			return;
		}
		if(player.getCooldowns().isOnCooldown(this) && !wasShifting(stack) && player.tickCount % 2 == 0) {
			InteractionHand hand = player.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
			player.swing(hand, true);
			Vec3 look = player.getLookAngle();
			float distance = 4F + level.random.nextInt(3);
			server.sendParticles(ModParticles.NEEDLE_SWING.get(), player.getX() + look.x * distance, player.getY() + 2.5 + look.y * distance,
					player.getZ() + look.z * distance, 0, level.random.nextFloat(), 0, 0, 1);
			level.playSound(null, player.blockPosition(), GrimoireSoundEvents.NEEDLE_SWEEP.get(), SoundSource.PLAYERS, 1F, 1F);
			level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().move(look.x * 2, 0, look.z * 2).inflate(4D),
					e -> e != player).forEach(e -> e.hurt(player.damageSources().playerAttack(player), 6));
		}
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player) {
			int timeUsed = Math.min(50, getUseDuration(stack) - timeLeft);
			stack.getOrCreateTag().putBoolean(SHIFTING, player.isShiftKeyDown());
			player.getCooldowns().addCooldown(this, timeUsed);
		}
		stack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(e.getUsedItemHand()));
	}

	private static boolean wasShifting(ItemStack stack) {
		return stack.getTag() != null && stack.getTag().getBoolean(SHIFTING);
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 500;
	}
}
