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
package arekkuusu.grimoireofalice.common.danmaku;

import io.github.teamgensouspark.kekkai.danmaku.Danmaku;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.subentity.DefaultSubEntity;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A small sun. It burns everything near it except its user, and bounces off blocks, losing some speed.
 */
public class SubEntitySunBullet extends DefaultSubEntity {

	private static final double BOUNCE = 0.8D;

	@Override
	public void tick(Danmaku danmaku) {
		super.tick(danmaku);
		if(danmaku.isDead() || danmaku.level().isClientSide) {
			return;
		}
		ShotData shot = danmaku.shot();
		AABB area = new AABB(BlockPos.containing(danmaku.pos().x(), danmaku.pos().y(), danmaku.pos().z()))
				.inflate(shot.sizeX(), shot.sizeY(), shot.sizeZ());
		LivingEntity user = danmaku.user();
		for(LivingEntity entity : danmaku.level().getEntitiesOfClass(LivingEntity.class, area, e -> e != user)) {
			entity.setSecondsOnFire(5);
		}
	}

	/** Mirrors the flight along the side of the block that was hit, if it is still flying into it. */
	@Override
	protected void impactBlock(Danmaku danmaku, AABB blockBox, BlockState state) {
		Vec3 center = blockBox.getCenter();
		Vector3 pos = danmaku.pos();
		double dx = (pos.x() - center.x) / Math.max(blockBox.getXsize() / 2, 1.0E-4);
		double dy = (pos.y() - center.y) / Math.max(blockBox.getYsize() / 2, 1.0E-4);
		double dz = (pos.z() - center.z) / Math.max(blockBox.getZsize() / 2, 1.0E-4);
		Vector3 direction = danmaku.direction();
		Vector3 motion = danmaku.motion();
		if(Math.abs(dy) >= Math.abs(dx) && Math.abs(dy) >= Math.abs(dz)) {
			if(direction.y() * dy >= 0) {
				return;
			}
			direction = new Vector3(direction.x(), -direction.y() * BOUNCE, direction.z());
			motion = new Vector3(motion.x(), -motion.y() * BOUNCE, motion.z());
		} else if(Math.abs(dx) >= Math.abs(dz)) {
			if(direction.x() * dx >= 0) {
				return;
			}
			direction = new Vector3(-direction.x() * BOUNCE, direction.y(), direction.z());
			motion = new Vector3(-motion.x() * BOUNCE, motion.y(), motion.z());
		} else {
			if(direction.z() * dz >= 0) {
				return;
			}
			direction = new Vector3(direction.x(), direction.y(), -direction.z() * BOUNCE);
			motion = new Vector3(motion.x(), motion.y(), -motion.z() * BOUNCE);
		}
		danmaku.setDirection(direction.normalize());
		danmaku.setMotion(motion);
	}
}
