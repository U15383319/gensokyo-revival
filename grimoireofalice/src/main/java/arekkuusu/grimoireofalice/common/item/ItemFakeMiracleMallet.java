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

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Seija's fake mallet. Every swing hits everything in front of her for 10 damage.
 */
public class ItemFakeMiracleMallet extends Item {

	public ItemFakeMiracleMallet(Item.Properties properties) {
		super(properties);
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		if(entity instanceof Player player && !player.getCooldowns().isOnCooldown(this)) {
			if(!player.level().isClientSide) {
				Vec3 look = player.getLookAngle();
				List<LivingEntity> hit = player.level().getEntitiesOfClass(LivingEntity.class,
						player.getBoundingBox().move(look.x * 2, look.y * 2, look.z * 2).inflate(3D), e -> e != player);
				if(!hit.isEmpty()) {
					hit.forEach(e -> e.hurt(player.damageSources().mobAttack(player), 10F));
					stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
				}
			}
			player.getCooldowns().addCooldown(this, 10);
		}
		entity.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1F, entity.getRandom().nextFloat() * 0.4F + 0.8F);
		return super.onEntitySwing(stack, entity);
	}

	@Override
	public boolean isRepairable(ItemStack stack) {
		return false;
	}
}
