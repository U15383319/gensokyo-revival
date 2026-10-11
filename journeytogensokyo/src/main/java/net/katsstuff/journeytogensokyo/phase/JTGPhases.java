/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.phase;

import io.github.teamgensouspark.kekkai.phase.PhaseType;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class JTGPhases {

    private static final DeferredRegister<PhaseType> PHASES =
            DeferredRegister.create(KekkaiRegistries.PHASE_TYPE_KEY, LibMod.MOD_ID);

    public static final RegistryObject<PhaseGenericStageEnemy.Type> STAGE_ENEMY =
            PHASES.register("stage_enemy", PhaseGenericStageEnemy.Type::new);
    public static final RegistryObject<PhaseArrow.Type> SHAPE_ARROW =
            PHASES.register("shape_arrow", PhaseArrow.Type::new);
    public static final RegistryObject<PhaseTengu.Type> TENGU = PHASES.register("tengu", PhaseTengu.Type::new);
    public static final RegistryObject<PhaseHellRaven.Type> HELL_RAVEN =
            PHASES.register("hell_raven", PhaseHellRaven.Type::new);

    private JTGPhases() {
    }

    public static void register(IEventBus modBus) {
        PHASES.register(modBus);
    }
}
