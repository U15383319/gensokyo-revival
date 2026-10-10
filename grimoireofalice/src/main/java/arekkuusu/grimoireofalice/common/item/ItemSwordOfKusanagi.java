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
import arekkuusu.grimoireofalice.common.core.helper.MiscHelper;
import arekkuusu.grimoireofalice.common.entity.EntityNetherSoul;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * The sword of Kusanagi, dropped by the ender dragon. Every swing sends a soul after the looked at creature. Its
 * owner can also charge it to push monsters away in a burst of smoke.
 */
public class ItemSwordOfKusanagi extends ItemSwordOwner {

	public ItemSwordOfKusanagi(Item.Properties properties) {
		super(ModMaterials.STRONG_GOLD, properties);
		noRepair().enchantability(0);
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		if(entity instanceof Player player && player.getCooldowns().isOnCooldown(this)) {
			return false;
		}
		entity.playSound(GrimoireSoundEvents.ATTTACK_LONG.get(), 0.2F, entity.getRandom().nextFloat() * 0.4F + 0.8F);
		if(!entity.level().isClientSide) {
			Entity lookAt = MiscHelper.getEntityLookedAt(entity, Entity::isPickable, 50D).orElse(null);
			EntityNetherSoul soul = new EntityNetherSoul(entity.level(), entity, lookAt);
			soul.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0, 0.1F, 0);
			entity.level().addFreshEntity(soul);
		}
		if(entity instanceof Player player) {
			player.getCooldowns().addCooldown(this, 15);
		}
		return true;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(!(entity instanceof Player player)) {
			return;
		}
		if(isOwner(stack, player)) {
			int timeUsed = getUseDuration(stack) - timeLeft;
			float convert = timeUsed * 6 / 20F;
			convert = (convert * convert + convert * 2.0F) / 3F;
			convert *= 1.5F;
			// Only a short charge works, which 1.12.2 never said
			if(convert > 10F) {
				ItemHints.hint(player, "kusanagi.too_long");
				return;
			}
			for(int t = 0; t < convert; t++) {
				for(int u = 0; u < 10; u++) {
					spawnSmoke(player, level.random.nextDouble(), level.random.nextDouble());
					spawnSmoke(player, -level.random.nextDouble(), -level.random.nextDouble());
					spawnSmoke(player, level.random.nextDouble(), -level.random.nextDouble());
					spawnSmoke(player, -level.random.nextDouble(), level.random.nextDouble());
				}
			}
			if(!level.isClientSide) {
				float damage = convert;
				MiscHelper.enemiesIn(level, player.getBoundingBox().inflate(4.0D)).forEach(mob -> {
					mob.hurt(level.damageSources().magic(), damage);
					MiscHelper.pushEntity(player, mob);
				});
			}
		} else {
			ItemHints.hint(player, "not_owner");
		}
		level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.PLAYERS, 1F, 1F);
	}

	private static void spawnSmoke(Player player, double vx, double vz) {
		player.level().addParticle(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY(), player.getZ(), vx, 0, vz);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		return true;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 72_000;
	}
}
