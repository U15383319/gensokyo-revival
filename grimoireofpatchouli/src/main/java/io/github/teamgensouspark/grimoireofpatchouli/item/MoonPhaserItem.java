// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Locale;

/**
 * Tells the current phase of the moon at night.
 */
public class MoonPhaserItem extends GoPItem {
    /** Moon phases, in the order of {@link Level#getMoonPhase()}. */
    public enum MoonPhase {
        FULL_MOON, WANING_GIBBOUS, LAST_QUARTER, WANING_CRESCENT, NEW_MOON, WAXING_CRESCENT, FIRST_QUARTER,
        WAXING_GIBBOUS;

        public static MoonPhase of(Level level) {
            return values()[Math.floorMod(level.getMoonPhase(), values().length)];
        }

        public Component getName() {
            return Component.translatable("moonphase.grimoireofpatchouli." + name().toLowerCase(Locale.ROOT));
        }
    }

    public MoonPhaserItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && !level.isDay()) {
            player.sendSystemMessage(MoonPhase.of(level).getName());
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
