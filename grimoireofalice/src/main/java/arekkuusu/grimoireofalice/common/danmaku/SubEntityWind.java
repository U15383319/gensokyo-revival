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
import io.github.teamgensouspark.kekkai.danmaku.subentity.DefaultSubEntity;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * The wind does no damage, it blows the mobs around it away. The stronger the wind, the harder they are pushed.
 */
public class SubEntityWind extends DefaultSubEntity {

	@Override
	public void tick(Danmaku danmaku) {
		super.tick(danmaku);
		if(danmaku.isDead() || danmaku.level().isClientSide) {
			return;
		}
		float strength = danmaku.shot().damage() / 2F;
		Vector3 pos = danmaku.pos();
		for(Entity entity : danmaku.level().getEntities(danmaku.source(), danmaku.encompassingAABB().inflate(3), e -> e instanceof Mob)) {
			Vector3 entityPos = Vector3.of(entity.position());
			double ratio = pos.distance(entityPos) / 4;
			Vector3 away = pos.subtract(entityPos);
			double offset = 1 - ratio;
			entity.setDeltaMovement(new Vec3(-(away.x() - offset) * strength, danmaku.motion().y(),
					-(away.z() - offset) * strength));
			entity.hurtMarked = true;
		}
	}

	@Override
	protected void impactEntity(Danmaku danmaku, Entity entity) {
	}
}
