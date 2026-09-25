// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.registry;

import io.github.teamgensouspark.grimoireofpatchouli.Patchouli;
import io.github.teamgensouspark.grimoireofpatchouli.danmaku.DreamSealSubEntity;
import io.github.teamgensouspark.grimoireofpatchouli.danmaku.MasterSparkSubEntity;
import io.github.teamgensouspark.kekkai.danmaku.subentity.SubEntityType;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class GoPSubEntities {
    private static final DeferredRegister<SubEntityType> SUB_ENTITIES =
            DeferredRegister.create(KekkaiRegistries.SUB_ENTITY_TYPE_KEY, Patchouli.MOD_ID);

    public static final RegistryObject<SubEntityType> DREAM_SEAL = SUB_ENTITIES.register("dreamseal_subentity",
            () -> new SubEntityType(DreamSealSubEntity::new));
    public static final RegistryObject<SubEntityType> MASTER_SPARK = SUB_ENTITIES.register("master_spark_subentity",
            () -> new SubEntityType(MasterSparkSubEntity::new));

    private GoPSubEntities() {
    }

    public static void register(IEventBus modBus) {
        SUB_ENTITIES.register(modBus);
    }
}
