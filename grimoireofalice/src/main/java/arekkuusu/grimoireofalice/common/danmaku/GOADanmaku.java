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

import arekkuusu.grimoireofalice.common.lib.LibMod;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.danmaku.form.Form;
import io.github.teamgensouspark.kekkai.danmaku.form.KekkaiForms;
import io.github.teamgensouspark.kekkai.danmaku.subentity.SubEntityType;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * The forms and sub entities GoA adds to kekkai, and the shots made of them. It was the DanmakuCore compat of
 * 1.12.2, kekkai is always there now.
 */
public final class GOADanmaku {

	private static final DeferredRegister<Form> FORMS = DeferredRegister.create(KekkaiRegistries.FORM_KEY, LibMod.MOD_ID);
	private static final DeferredRegister<SubEntityType> SUB_ENTITIES =
			DeferredRegister.create(KekkaiRegistries.SUB_ENTITY_TYPE_KEY, LibMod.MOD_ID);

	/** Invisible, only its huge explosion particles show. */
	public static final RegistryObject<Form> WIND_FORM = FORMS.register("wind", FormWind::new);

	public static final RegistryObject<SubEntityType> WIND = SUB_ENTITIES.register("wind",
			() -> new SubEntityType(SubEntityWind::new));
	public static final RegistryObject<SubEntityType> SUN = SUB_ENTITIES.register("sun",
			() -> new SubEntityType(SubEntitySunBullet::new));

	private GOADanmaku() {
	}

	public static void register(IEventBus modBus) {
		FORMS.register(modBus);
		SUB_ENTITIES.register(modBus);
	}

	/** Aya's wind, pushes mobs away. */
	public static ShotData wind() {
		return ShotData.defaultShot()
				.setSubEntity(WIND.get())
				.setForm(WIND_FORM.get())
				.setMainColor(LibColor.COLOR_VANILLA_WHITE)
				.setDamage(0F)
				.setSize(1F)
				.setDelay(0)
				.setEnd(50);
	}

	/** A small sun, sets things on fire and bounces off blocks. */
	public static ShotData sun() {
		return ShotData.defaultShot()
				.setSubEntity(SUN.get())
				.setForm(KekkaiForms.BUBBLE.get())
				.setCoreColor(LibColor.COLOR_VANILLA_RED)
				.setEdgeColor(0xFFFFFF)
				.setDamage(0.5F)
				.setSize(1.25F)
				.setDelay(0)
				.setEnd(200);
	}
}
