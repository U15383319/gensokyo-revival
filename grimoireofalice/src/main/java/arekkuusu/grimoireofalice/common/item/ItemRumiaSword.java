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

/**
 * Every swing sets fire to everything in front of the wielder.
 */
public class ItemRumiaSword extends ItemBaseSword {

	public ItemRumiaSword(Item.Properties properties) {
		super(ModMaterials.STRONG_GOLD, properties);
		enchantability(0);
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		if(entity instanceof Player player && !player.level().isClientSide) {
			Vec3 look = player.getLookAngle();
			player.level().getEntitiesOfClass(LivingEntity.class,
					player.getBoundingBox().move(look.x * 2, 0, look.z * 2).inflate(3D), e -> e != player)
					.forEach(e -> e.setSecondsOnFire(50));
		}
		entity.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 1F, entity.getRandom().nextFloat() * 0.4F + 0.8F);
		return super.onEntitySwing(stack, entity);
	}
}
