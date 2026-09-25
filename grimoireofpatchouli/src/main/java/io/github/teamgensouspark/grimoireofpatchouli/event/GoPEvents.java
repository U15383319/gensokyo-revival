// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.event;

import io.github.teamgensouspark.grimoireofpatchouli.Patchouli;
import io.github.teamgensouspark.grimoireofpatchouli.block.SpellcardStageBlock;
import io.github.teamgensouspark.grimoireofpatchouli.registry.GoPItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Patchouli.MOD_ID)
public final class GoPEvents {
    /** Chance for any mob to drop a spellcard bag. Bosses always drop one. */
    public static final float CARD_BAG_CHANCE = 0.01F;

    private GoPEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity living = event.getEntity();
        if (event.isCanceled() || living.level().isClientSide) {
            return;
        }
        boolean isBoss = living.getType().is(Tags.EntityTypes.BOSSES);
        if (isBoss || living.getRandom().nextFloat() < CARD_BAG_CHANCE) {
            living.spawnAtLocation(new ItemStack(GoPItems.CARD_BAG.get()));
        }
    }

    /** Removes the invisible armor stands of spellcard stages once their spellcard is over. */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof ArmorStand stand) || stand.level().isClientSide) {
            return;
        }
        CompoundTag data = stand.getPersistentData();
        if (!data.contains(SpellcardStageBlock.LIFESPAN_KEY)) {
            return;
        }
        int lifespan = data.getInt(SpellcardStageBlock.LIFESPAN_KEY);
        if (lifespan <= 0) {
            stand.discard();
        } else {
            data.putInt(SpellcardStageBlock.LIFESPAN_KEY, lifespan - 1);
        }
    }
}
