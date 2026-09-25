// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.client;

import io.github.teamgensouspark.kekkai.Kekkai;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.item.ItemDanmaku;
import io.github.teamgensouspark.kekkai.item.ItemSpellcard;
import io.github.teamgensouspark.kekkai.item.KekkaiItems;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Picks the model of danmaku and spellcard items from their NBT: {@code <ns>:item/danmaku/variant/<path>} for
 * variants, {@code <ns>:item/danmaku/form/<path>} for custom danmaku, and {@code <ns>:item/spellcard/<path>} for
 * spellcards. Other mods get models for their own entries by shipping models at those paths.
 */
@Mod.EventBusSubscriber(modid = Kekkai.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ItemModels {
    private static final Set<ResourceLocation> REGISTERED = new HashSet<>();

    private ItemModels() {
    }

    private static void registerIfPresent(ModelEvent.RegisterAdditional event, @Nullable ResourceLocation model) {
        if (model == null) {
            return;
        }
        ResourceLocation file = ResourceLocation.tryBuild(model.getNamespace(), "models/" + model.getPath() + ".json");
        if (file != null && Minecraft.getInstance().getResourceManager().getResource(file).isPresent()) {
            event.register(model);
            REGISTERED.add(model);
        }
    }

    private static ResourceLocation modelOf(ResourceLocation id, String folder) {
        return ResourceLocation.tryBuild(id.getNamespace(), folder + id.getPath());
    }

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        REGISTERED.clear();
        KekkaiRegistries.DANMAKU_VARIANTS.get().getKeys()
                .forEach(id -> registerIfPresent(event, modelOf(id, "item/danmaku/variant/")));
        KekkaiRegistries.FORMS.get().getKeys()
                .forEach(id -> registerIfPresent(event, modelOf(id, "item/danmaku/form/")));
        KekkaiRegistries.SPELLCARDS.get().getKeys()
                .forEach(id -> registerIfPresent(event, modelOf(id, "item/spellcard/")));
    }

    @SubscribeEvent
    public static void wrapModels(ModelEvent.ModifyBakingResult event) {
        Map<ResourceLocation, BakedModel> models = event.getModels();
        wrap(models, KekkaiItems.DANMAKU.getId(), ItemDanmaku::getModelLocation);
        wrap(models, KekkaiItems.SPELLCARD.getId(), ItemSpellcard::getModelLocation);
    }

    private static void wrap(Map<ResourceLocation, BakedModel> models, ResourceLocation itemId,
                             Function<ItemStack, ResourceLocation> selector) {
        ModelResourceLocation location = new ModelResourceLocation(itemId, "inventory");
        BakedModel original = models.get(location);
        if (original != null) {
            models.put(location, new SelectingModel(original, models, selector));
        }
    }

    private static final class SelectingModel extends BakedModelWrapper<BakedModel> {
        private final ItemOverrides overrides;

        SelectingModel(BakedModel original, Map<ResourceLocation, BakedModel> models,
                       Function<ItemStack, ResourceLocation> selector) {
            super(original);
            this.overrides = new ItemOverrides() {
                @Override
                public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level,
                                          @Nullable LivingEntity entity, int seed) {
                    ResourceLocation wanted = selector.apply(stack);
                    BakedModel chosen = REGISTERED.contains(wanted) ? models.get(wanted) : null;
                    if (chosen == null) {
                        return original.getOverrides().resolve(original, stack, level, entity, seed);
                    }
                    return chosen.getOverrides().resolve(chosen, stack, level, entity, seed);
                }
            };
        }

        @Override
        public ItemOverrides getOverrides() {
            return overrides;
        }
    }

    /** Tints danmaku items: layer 0 with the edge color, layer 1 with the core color. */
    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (stack.getTagElement(ShotData.NBT_SHOT_DATA) == null) {
                return 0xFFFFFFFF;
            }
            ShotData shot = ShotData.fromItemStack(stack);
            return 0xFF000000 | (tintIndex == 0 ? shot.edgeColor() : shot.coreColor());
        }, KekkaiItems.DANMAKU.get());
    }
}
