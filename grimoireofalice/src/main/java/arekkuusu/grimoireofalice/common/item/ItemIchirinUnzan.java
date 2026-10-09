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
import arekkuusu.grimoireofalice.common.entity.EntityUnzanFist;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Unzan, Ichirin's cloud, worn on the back. When Ichirin's ring calls for a rush, it stops the wearer in place and
 * throws two fists every few ticks.
 */
public class ItemIchirinUnzan extends ItemBaseArmor {

	public ItemIchirinUnzan(Item.Properties properties) {
		super(ModMaterials.Armor.CHAIN, ArmorItem.Type.CHESTPLATE, "ichirin_unzan", properties);
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		if(!level.isClientSide && player.tickCount % 4 == 0 && player.getCooldowns().isOnCooldown(this)) {
			spawnFist(level, player, 45F);
			spawnFist(level, player, -45F);
			player.setDeltaMovement(Vec3.ZERO);
			if(player instanceof ServerPlayer serverPlayer) {
				Vec3 back = MiscHelper.previousPosition(serverPlayer);
				serverPlayer.teleportTo(back.x, serverPlayer.getY(), back.z);
			}
		}
	}

	private static void spawnFist(Level level, LivingEntity player, float yaw) {
		Vec3 look = player.getLookAngle().yRot((float) Math.toRadians(yaw));
		float distance = 5F;
		EntityUnzanFist fist = new EntityUnzanFist(level, player);
		fist.setPos(player.getX() + look.x * distance, player.getY() + 1 + look.y * distance, player.getZ() + look.z * distance);
		fist.shootFromRotation(player, player.getXRot(), player.getYRot(), 0F, 2F, 50);
		level.addFreshEntity(fist);
	}
}
