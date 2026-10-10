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
import arekkuusu.grimoireofalice.common.entity.EntityUnzanFist;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Ichirin's ring directs Unzan. With Unzan worn, letting go of the ring throws a fist, or starts a rush of fists
 * while sneaking, and every hit lands a heavy blow.
 */
public class ItemIchirinRing extends ItemBaseSword {

	public ItemIchirinRing(Item.Properties properties) {
		super(ModMaterials.WEAK_MATERIAL, properties);
		noRepair().enchantability(0);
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
		if(!isWearingUnzan(player)) {
			ItemHints.hint(player, "ichirin.unzan");
			return;
		}
		if(player.isShiftKeyDown()) {
			player.getCooldowns().addCooldown(ModItems.ICHIRIN_UNZAN.get(), 125);
			player.getCooldowns().addCooldown(this, 125);
			player.playSound(GrimoireSoundEvents.ORA.get(), 1F, 1F);
		} else {
			if(!level.isClientSide) {
				Vec3 look = player.getLookAngle();
				float distance = 5F;
				EntityUnzanFist fist = new EntityUnzanFist(level, player);
				fist.setPos(player.getX() + look.x * distance, player.getY() + 1 + look.y * distance, player.getZ() + look.z * distance);
				fist.shootFromRotation(player, player.getXRot(), player.getYRot(), 0F, 2F, 0F);
				level.addFreshEntity(fist);
			}
			player.getCooldowns().addCooldown(this, 10);
			player.playSound(SoundEvents.IRON_GOLEM_HURT, 1F, level.random.nextFloat() * 0.4F + 0.8F);
		}
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if(attacker instanceof Player player && !isWearingUnzan(player)) {
			stack.hurtAndBreak(1, attacker, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		} else {
			target.hurt(attacker.damageSources().thorns(attacker), 5);
			attacker.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1F, attacker.getRandom().nextFloat() * 0.4F + 0.8F);
		}
		float yaw = (float) Math.toRadians(attacker.getYRot());
		target.setDeltaMovement(-Mth.sin(yaw), target.getDeltaMovement().y, Mth.cos(yaw));
		return true;
	}

	public static boolean isWearingUnzan(LivingEntity entity) {
		return entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ICHIRIN_UNZAN.get());
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 100;
	}

	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
		return false;
	}
}
