// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli;

import com.mojang.logging.LogUtils;
import io.github.teamgensouspark.grimoireofpatchouli.anvil.GoPAnvilRecipes;
import io.github.teamgensouspark.grimoireofpatchouli.compat.goa.GoACompat;
import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPBlocks;
import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPItems;
import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPSpellcards;
import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPSubEntities;
import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPTabs;
import io.github.teamgensouspark.grimoireofpatchouli.util.ModCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Patchouli.MOD_ID)
public final class Patchouli {
    public static final String MOD_ID = "grimoireofpatchouli";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Patchouli(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        GoPBlocks.register(modBus);
        GoPItems.register(modBus);
        GoPTabs.register(modBus);
        GoPSubEntities.register(modBus);
        GoPSpellcards.register(modBus);
        ModCompat.GOA.loadedThen(() -> GoACompat.register(modBus));
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(GoPAnvilRecipes::init);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.tryBuild(MOD_ID, path);
    }
}
