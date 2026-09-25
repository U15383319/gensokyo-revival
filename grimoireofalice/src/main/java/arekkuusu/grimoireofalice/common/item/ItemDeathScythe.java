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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Komachi's scythe. The undead leave its holder alone. Held down, it pulls the looked at creature closer, or pushes
 * it away while sneaking, like Komachi changes distances.
 */
public class ItemDeathScythe extends ItemBaseSword {

	public ItemDeathScythe(Item.Properties properties) {
		super(Tiers.DIAMOND, properties);
		noRepair().enchantability(0);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(!level.isClientSide && entity.tickCount % 10 == 0) {
			level.getEntitiesOfClass(Monster.class, entity.getBoundingBox().inflate(10), mob -> mob.getMobType() == MobType.UNDEAD)
					.forEach(mob -> {
						if(mob.getTarget() == entity) {
							mob.setTarget(null);
						}
						if(mob.getLastHurtByMob() == entity) {
							mob.setLastHurtByMob(null);
						}
					});
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void onUseTick(Level level, LivingEntity user, ItemStack stack, int count) {
		if(level.isClientSide || !(user instanceof Player player)) {
			return;
		}
		MiscHelper.getEntityLookedAt(player, e -> e instanceof LivingEntity, 16D).ifPresent(entity -> {
			Vec3 look = player.getLookAngle().scale(0.6D);
			if(player.isShiftKeyDown()) {
				entity.setDeltaMovement(entity.getDeltaMovement().add(look));
			} else if(entity.distanceToSqr(player) > 2) {
				entity.setDeltaMovement(entity.getDeltaMovement().subtract(look));
			}
			entity.hurtMarked = true;
			stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
		});
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(entity instanceof Player player) {
			player.getCooldowns().addCooldown(this, 10);
		}
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 7000;
	}
}
