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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Murasa's anchor. Charge it to throw yourself where you look, and crash into things with an explosion. It also
 * drags its holder down in water.
 */
public class ItemGhostAnchor extends ItemBaseSword {

	/** Squared speed above which the anchor crashes into things. */
	public static final double ACTIVE_SPEED = 6D;

	public ItemGhostAnchor(Item.Properties properties) {
		super(ModMaterials.STRONG_IRON, properties);
	}

	public static boolean isActive(Entity entity) {
		return entity.getDeltaMovement().lengthSqr() > ACTIVE_SPEED;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(entity.isInWater()) {
			entity.setDeltaMovement(entity.getDeltaMovement().add(0, -0.05, 0));
		}
		if(!(level instanceof ServerLevel server) || !selected || !(entity instanceof LivingEntity user)) {
			return;
		}
		if(MiscHelper.lastMovement(user).lengthSqr() <= ACTIVE_SPEED) {
			return;
		}
		for(Entity hit : level.getEntities(user, user.getBoundingBox().inflate(2.0D))) {
			if(!hit.isPickable()) {
				continue;
			}
			hit.hurt(user.damageSources().mobAttack(user), 16.0F);
			server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, user.getX(), user.getY() + 1, user.getZ(), 5, 0D, 0D, 0D, 0D);
			if(user instanceof ServerPlayer player) {
				Vec3 back = MiscHelper.previousPosition(player);
				player.teleportTo(back.x, player.getY(), back.z);
			}
			level.playSound(null, user.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1F, 1F);
			user.setDeltaMovement(0, user.getDeltaMovement().y, 0);
			user.hurtMarked = true;
			stack.hurtAndBreak(1, user, e -> e.broadcastBreakEvent(e.getUsedItemHand()));
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player && getUseDuration(stack) - timeLeft >= 20) {
			double speed = 6;
			float yaw = (float) Math.toRadians(player.getYRot());
			float pitch = (float) Math.toRadians(player.getXRot());
			player.setDeltaMovement(new Vec3(-Mth.sin(yaw) * speed, -Mth.sin(pitch) * speed, Mth.cos(yaw) * speed));
			player.hurtMarked = true;
			if(!player.getAbilities().instabuild) {
				player.causeFoodExhaustion(1.5F);
			}
			player.getCooldowns().addCooldown(this, 50);
		}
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
