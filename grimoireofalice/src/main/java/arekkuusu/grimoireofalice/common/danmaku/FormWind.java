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
import io.github.teamgensouspark.kekkai.danmaku.form.Form;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

/**
 * A gust of wind. Nothing is drawn, it is seen by the explosions it leaves behind and heard as it flies.
 */
public class FormWind extends Form {

	@Override
	public void onTick(Danmaku danmaku) {
		Level level = danmaku.level();
		Vector3 pos = danmaku.pos();
		level.addParticle(ParticleTypes.EXPLOSION_EMITTER, pos.x(), pos.y(), pos.z(), 0.0D, 0.0D, 0.0D);
		level.playSound(null, pos.x(), pos.y(), pos.z(), SoundEvents.ELYTRA_FLYING, SoundSource.NEUTRAL, 1.5F, 0F);
	}
}
