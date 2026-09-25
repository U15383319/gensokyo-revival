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

import arekkuusu.grimoireofalice.api.sound.GrimoireSoundEvents;
import arekkuusu.grimoireofalice.common.item.ItemDragonJewel;
import arekkuusu.grimoireofalice.common.item.ModItems;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * The jewel from a dragon's neck. After a moment it bursts, surrounding every hostile creature nearby with a sphere
 * of stars, and goes back to its owner.
 */
public class EntityDragonJewel extends EntityOwned {

	public EntityDragonJewel(EntityType<? extends EntityDragonJewel> type, Level level) {
		super(type, level);
		noPhysics = true;
	}

	public EntityDragonJewel(Level level, LivingEntity host) {
		super(ModEntities.DRAGON_JEWEL.get(), level, host);
		noPhysics = true;
		setPos(host.getX(), host.getY() + 2, host.getZ());
	}

	@Override
	public void tick() {
		super.tick();
		if(level().isClientSide) {
			if(tickCount % 10 == 0) {
				for(int i = 0; i < 2; ++i) {
					level().addParticle(ParticleTypes.PORTAL,
							getX() + (random.nextDouble() - 0.5D) * getBbWidth(), getY() + random.nextDouble() * getBbHeight() - 0.25D,
							getZ() + (random.nextDouble() - 0.5D) * getBbWidth(),
							(random.nextDouble() - 0.5D) * 2.0D, -random.nextDouble(), (random.nextDouble() - 0.5D) * 2.0D);
				}
			}
			return;
		}
		LivingEntity host = getOwner();
		if(host == null) {
			discard();
		} else if(tickCount % 50 == 0) {
			level().playSound(null, getX(), getY(), getZ(), GrimoireSoundEvents.HORN.get(), SoundSource.NEUTRAL, 0.5F, 1F);
			attackEntities(host);
			stopEntity(host);
		}
	}

	private void attackEntities(LivingEntity host) {
		level().getEntitiesOfClass(Mob.class, new AABB(blockPosition()).inflate(20.0D),
				mob -> mob != host && (mob instanceof Enemy || mob.getTarget() == host)).forEach(mob -> {
			mob.setLastHurtByMob(null);
			int color = ItemDragonJewel.COLORS[random.nextInt(ItemDragonJewel.COLORS.length)];
			DanmakuTemplate template = DanmakuTemplate.builder()
					.setUser(host)
					.setPos(Vector3.of(mob.getEyePosition()))
					.setShot(LibShotData.SHOT_SMALLSTAR.setMainColor(color))
					.setMovementData(-0.01F)
					.build();
			DanmakuCreationHelper.createSphereShot(template, 4, 6, 20, 2);
		});
	}

	private void stopEntity(LivingEntity host) {
		if(host instanceof Player player) {
			if(!player.getAbilities().instabuild) {
				ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(ModItems.DRAGON_JEWEL.get()));
			}
		} else {
			spawnAtLocation(ModItems.DRAGON_JEWEL.get());
		}
		discard();
	}
}
