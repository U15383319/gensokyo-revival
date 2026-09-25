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
package arekkuusu.grimoireofalice.api.sound;

import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class GrimoireSoundEvents {

	private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, LibMod.MOD_ID);

	public static final RegistryObject<SoundEvent> CAMERA_BEEP = register("camera_beep");
	public static final RegistryObject<SoundEvent> CAMERA_SHOOT = register("camera_shoot");
	public static final RegistryObject<SoundEvent> CAMERA_SHUTTER = register("camera_shutter");
	public static final RegistryObject<SoundEvent> NEEDLE_SWEEP = register("needle_sweep");
	public static final RegistryObject<SoundEvent> SIMPLE_BELL = register("simple_bell");
	public static final RegistryObject<SoundEvent> CRAFTING_SPELL = register("crafting_spell");
	public static final RegistryObject<SoundEvent> ORIN_NYAA = register("orin_nyaa");
	public static final RegistryObject<SoundEvent> POWER_UP = register("power_up");
	public static final RegistryObject<SoundEvent> ATTTACK_LONG = register("attack_long");
	public static final RegistryObject<SoundEvent> HORN = register("horn");
	public static final RegistryObject<SoundEvent> WARP = register("warp");
	public static final RegistryObject<SoundEvent> UFO_IDDLE = register("ufo_iddle");
	public static final RegistryObject<SoundEvent> UFO_SPAWN = register("ufo_spawn");
	public static final RegistryObject<SoundEvent> CAUTION = register("caution");
	public static final RegistryObject<SoundEvent> WAVE = register("wave");
	public static final RegistryObject<SoundEvent> WIND = register("wind");
	public static final RegistryObject<SoundEvent> PAGE_TURN = register("page_turn");
	public static final RegistryObject<SoundEvent> WING_FLAP = register("wing_flap");
	public static final RegistryObject<SoundEvent> ORA = register("ora");

	private GrimoireSoundEvents() {
	}

	private static RegistryObject<SoundEvent> register(String name) {
		return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryBuild(LibMod.MOD_ID, name)));
	}

	public static void register(IEventBus modBus) {
		SOUNDS.register(modBus);
	}
}
