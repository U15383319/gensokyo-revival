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
package arekkuusu.grimoireofalice.client.effect;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/**
 * The particles of 1.12.2's {@code ParticleBase} and its subclasses: full bright and translucent, and some shrink
 * and fade over their life.
 *
 * <p>The spawners used to pass the life and scale, now each kind picks them like the old callers did.
 */
public class GlowParticle extends TextureSheetParticle {

	/** How fast the red mist is pulled back. */
	private static final double RETURN_STRENGTH = 0.01D;

	private final SpriteSet sprites;
	private final boolean fade;
	private final float initSize;
	private final float initAlpha;
	private final boolean homing;
	private double targetX;
	private double targetY;
	private double targetZ;

	protected GlowParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites,
						   Kind kind) {
		super(level, x, y, z, 0, 0, 0);
		this.sprites = sprites;
		this.xd = vx;
		this.yd = vy;
		this.zd = vz;
		this.hasPhysics = false;
		this.gravity = 0;
		RandomSource rand = level.random;
		boolean fades;
		this.homing = kind == Kind.RED_MIST;
		switch(kind) {
			case RED_MIST -> {
				// The speed is where the mist returns to
				targetX = vx;
				targetY = vy;
				targetZ = vz;
				xd = yd = zd = 0;
				lifetime = (int) Math.sqrt(distanceToSqr(x, y, z, vx, vy, vz)) * 3;
				quadSize = 0.1F * (16F + rand.nextInt(4));
				fades = false;
			}
			case NEEDLE_SWING -> {
				lifetime = 20;
				quadSize = 0.1F * (0.5F + rand.nextFloat());
				fades = true;
			}
			case NETHER_FIRE -> {
				lifetime = 40 + rand.nextInt(40);
				quadSize = 0.1F * (0.1F + rand.nextFloat());
				fades = true;
			}
			case GAS -> {
				yd *= 0.2;
				if(vx == 0 && vz == 0) {
					xd *= 0.1;
					zd *= 0.1;
				}
				lifetime = (int) (8.0D / (Math.random() * 0.8D + 0.2D));
				quadSize *= rand.nextFloat();
				fades = false;
			}
			default -> {
				if(vx == 0 && vz == 0) {
					xd *= 0.1;
					zd *= 0.1;
				}
				lifetime = (int) (8.0D / (Math.random() * 0.8D + 0.2D));
				quadSize = 0.1F * 0.4F * rand.nextFloat();
				fades = false;
			}
		}
		// The sprite is picked by age over lifetime: a mist from right next to its target would divide by zero
		lifetime = Math.max(1, lifetime);
		this.fade = fades;
		this.initSize = quadSize;
		this.alpha = fades ? 0.25F : 1F;
		this.initAlpha = alpha;
		setSpriteFromAge(sprites);
	}

	private static double distanceToSqr(double x, double y, double z, double tx, double ty, double tz) {
		return (tx - x) * (tx - x) + (ty - y) * (ty - y) + (tz - z) * (tz - z);
	}

	@Override
	public void tick() {
		if(homing) {
			double dx = x - targetX;
			double dy = y - targetY;
			double dz = z - targetZ;
			double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
			if(d > 1.0E-4) {
				xd -= RETURN_STRENGTH * dx / d;
				yd -= RETURN_STRENGTH * dy / d;
				zd -= RETURN_STRENGTH * dz / d;
			}
		}
		super.tick();
		if(fade) {
			float life = (float) age / (float) lifetime;
			quadSize = initSize - initSize * life;
			alpha = initAlpha * (1F - life);
		}
		setSpriteFromAge(sprites);
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	@Override
	protected int getLightColor(float partialTick) {
		return 0xF000F0;
	}

	public enum Kind {
		NEEDLE_SWING,
		NETHER_FIRE,
		GAS,
		SPARKLE,
		/** Drifts back to the position given as its speed. */
		RED_MIST
	}

	public record Provider(SpriteSet sprites, Kind kind) implements ParticleProvider<SimpleParticleType> {

		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
									   double vx, double vy, double vz) {
			return new GlowParticle(level, x, y, z, vx, vy, vz, sprites, kind);
		}
	}
}
