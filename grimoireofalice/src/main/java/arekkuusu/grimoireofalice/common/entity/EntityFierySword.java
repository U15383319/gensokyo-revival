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
package arekkuusu.grimoireofalice.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The flaming blade of Laevatein, sweeping around its wielder for a second and setting everything in reach on fire.
 */
public class EntityFierySword extends EntityOwned {

	public EntityFierySword(EntityType<? extends EntityFierySword> type, Level level) {
		super(type, level);
		noPhysics = true;
	}

	public EntityFierySword(Level level, Player player) {
		super(ModEntities.FIERY_SWORD.get(), level, player);
		noPhysics = true;
		setGlowingTag(true);
		moveTo(player.getX(), player.getEyeY(), player.getZ(), player.getYHeadRot() - 65, player.getXRot());
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		LivingEntity player = getOwner();
		if(player == null || tickCount > 20) {
			discard();
			return;
		}
		Vec3 reach = getLookAngle().scale(5);
		AABB area = new AABB(getX() - 1.9, getY() - 2.4, getZ() - 1.9, getX() + 2.5, getY() + 2.5, getZ() + 2.5).move(reach);
		level().getEntitiesOfClass(LivingEntity.class, area, e -> e != player)
				.forEach(e -> e.setSecondsOnFire(3 + random.nextInt(4)));
		moveTo(player.getX(), player.getEyeY(), player.getZ(), getYRot() + 6, getXRot());
	}
}
