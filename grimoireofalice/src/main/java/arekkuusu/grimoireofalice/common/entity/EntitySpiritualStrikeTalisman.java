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

import arekkuusu.grimoireofalice.common.core.helper.MiscHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Pushes everything near its user away for a second, then goes up in smoke.
 */
public class EntitySpiritualStrikeTalisman extends EntityOwned {

	public EntitySpiritualStrikeTalisman(EntityType<? extends EntitySpiritualStrikeTalisman> type, Level level) {
		super(type, level);
		noPhysics = true;
	}

	public EntitySpiritualStrikeTalisman(Level level, LivingEntity user) {
		super(ModEntities.SPIRITUAL_STRIKE_TALISMAN.get(), level, user);
		noPhysics = true;
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			return;
		}
		LivingEntity user = getOwner();
		if(user != null && tickCount < 24) {
			level().getEntities(this, new AABB(user.blockPosition()).inflate(5), e -> e != user)
					.stream()
					.filter(e -> e.distanceToSqr(this) < 5 * 5)
					.forEach(e -> MiscHelper.pushEntity(this, e));
		} else {
			if(level() instanceof ServerLevel server) {
				server.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 30, 0D, 0D, 0D, 0.05D);
			}
			discard();
		}
	}
}
