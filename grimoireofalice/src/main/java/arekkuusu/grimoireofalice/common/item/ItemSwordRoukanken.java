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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Youmu's long sword. Charge it and let go to dash forward, cutting everything on the way. The undead take double.
 *
 * <p>The dash moves the player on their client, so the server looks at how far the player moved, not at the
 * motion like in 1.12.2.
 */
public class ItemSwordRoukanken extends ItemBaseSword {

	public ItemSwordRoukanken(Item.Properties properties) {
		super(ModMaterials.STRONG_IRON, properties);
		enchantability(0);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(!(level instanceof ServerLevel server) || !selected || !(entity instanceof Player player)) {
			return;
		}
		Vec3 moved = MiscHelper.lastMovement(player);
		if(moved.horizontalDistanceSqr() <= 3D * 3D) {
			return;
		}
		for(Entity hit : level.getEntities(player, player.getBoundingBox().expandTowards(moved.reverse()).inflate(1.0D))) {
			if(!hit.isPickable()) {
				continue;
			}
			if(hit instanceof LivingEntity living && player.hasLineOfSight(living)) {
				if(living.getMobType() == MobType.UNDEAD) {
					living.hurt(player.damageSources().mobAttack(player), 16.0F);
					player.magicCrit(living);
				} else {
					living.hurt(player.damageSources().mobAttack(player), 8F);
				}
				Vec3 look = player.getLookAngle();
				server.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX(), player.getY() + 1, player.getZ(), 4,
						look.x, look.y, look.z, 0);
				level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP,
						player.getSoundSource(), 0.5F, 1F);
			}
			InteractionHand hand = player.getMainHandItem() == stack ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
			stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
			player.swing(hand, true);
		}
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player && player.onGround()) {
			int timeUsed = Math.min(30, getUseDuration(stack) - timeLeft);
			double speed = timeUsed * 0.3;
			double yaw = Math.toRadians(player.getYRot());
			player.setDeltaMovement(-Math.sin(yaw) * speed, player.getDeltaMovement().y, Math.cos(yaw) * speed);
			player.hurtMarked = true;
			if(!player.getAbilities().instabuild) {
				player.causeFoodExhaustion(1.5F);
			}
		}
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 7000;
	}
}
