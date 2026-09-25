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
package arekkuusu.grimoireofalice.common;

import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The particles the 1.12.2 proxy spawned directly. Being registered, the server can send them too.
 */
public final class ModParticles {

	private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, LibMod.MOD_ID);

	public static final RegistryObject<SimpleParticleType> NEEDLE_SWING = register("needle_swing");
	public static final RegistryObject<SimpleParticleType> NETHER_FIRE = register("nether_fire");
	public static final RegistryObject<SimpleParticleType> RED_GAS = register("red_gas");
	public static final RegistryObject<SimpleParticleType> RED_MIST = register("red_mist");
	public static final RegistryObject<SimpleParticleType> SHINMYOUMARU_SPARKLE = register("shinmyoumaru_sparkle");

	private ModParticles() {
	}

	private static RegistryObject<SimpleParticleType> register(String name) {
		return PARTICLES.register(name, () -> new SimpleParticleType(false));
	}

	public static void register(IEventBus modBus) {
		PARTICLES.register(modBus);
	}
}
