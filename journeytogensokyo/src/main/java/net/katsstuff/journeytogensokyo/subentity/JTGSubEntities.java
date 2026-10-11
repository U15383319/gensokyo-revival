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
package net.katsstuff.journeytogensokyo.subentity;

import io.github.teamgensouspark.kekkai.danmaku.subentity.SubEntityType;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.katsstuff.journeytogensokyo.lib.LibMod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class JTGSubEntities {

    private static final DeferredRegister<SubEntityType> SUB_ENTITIES =
            DeferredRegister.create(KekkaiRegistries.SUB_ENTITY_TYPE_KEY, LibMod.MOD_ID);

    public static final RegistryObject<SubEntityType> DELAYED_HOMING = SUB_ENTITIES.register("delayed_homing",
            () -> new SubEntityType(SubEntityDelayedHoming::new));
    public static final RegistryObject<SubEntityType> DELAYED_ROTATE = SUB_ENTITIES.register("delayed_rotate",
            () -> new SubEntityType(SubEntityDelayedRotate::new));

    private JTGSubEntities() {
    }

    public static void register(IEventBus modBus) {
        SUB_ENTITIES.register(modBus);
    }
}
