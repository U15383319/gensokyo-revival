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

import arekkuusu.grimoireofalice.common.item.ItemSanaeGohei;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Circles around Sanae while she prays with her gohei, gathering charge for its miracles. Every three seconds
 * another circle joins, up to four.
 */
public class EntityMiracleCircle extends EntityOwned {

	private ItemStack stack = ItemStack.EMPTY;
	private int charge;
	private int circles;
	private float turnAngle;

	public EntityMiracleCircle(EntityType<? extends EntityMiracleCircle> type, Level level) {
		super(type, level);
		noPhysics = true;
	}

	/**
	 * @param stack The gohei being charged, or empty for the extra circles.
	 */
	public EntityMiracleCircle(Level level, Player user, ItemStack stack) {
		super(ModEntities.MIRACLE_CIRCLE.get(), level, user);
		noPhysics = true;
		this.stack = stack;
		Vec3 look = user.getLookAngle();
		setPos(user.getX() + look.x * 2, user.getEyeY(), user.getZ() + look.z * 2);
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		if(!(getOwner() instanceof Player user) || !user.isUsingItem()) {
			if(!stack.isEmpty() && getOwner() != null) {
				getOwner().playSound(SoundEvents.PLAYER_LEVELUP, 0.2F, 0.1F);
				ItemSanaeGohei.addCharge(stack, charge);
			}
			discard();
			return;
		}
		if(tickCount > 30) {
			turnAngle += 1.2F;
		}
		setYRot(user.getYRot());
		setXRot(user.getXRot());
		Vec3 around = Vec3.directionFromRotation(0F, getYRot()).yRot(turnAngle / 180.0F * (float) Math.PI);
		setPos(user.getX() + around.x * 2, user.getEyeY(), user.getZ() + around.z * 2);
		if(!stack.isEmpty() && tickCount % 60 == 0 && circles < 4) {
			// Faith was never implemented, so praying always gives 5 charge
			if(ItemSanaeGohei.getCharge(stack) + charge < ItemSanaeGohei.MAX_CHARGE) {
				charge += 5;
			}
			level().addFreshEntity(new EntityMiracleCircle(level(), user, ItemStack.EMPTY));
			++circles;
		}
	}
}
