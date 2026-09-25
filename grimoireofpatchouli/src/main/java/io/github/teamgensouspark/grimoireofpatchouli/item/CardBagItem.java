// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.item;

import io.github.teamgensouspark.kekkai.item.ItemSpellcard;
import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Gives a random spellcard of any mod when used.
 */
public class CardBagItem extends GoPItem {
    public CardBagItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            List<Spellcard> spellcards = List.copyOf(KekkaiRegistries.SPELLCARDS.get().getValues());
            if (spellcards.isEmpty()) {
                return InteractionResultHolder.fail(stack);
            }
            Spellcard spellcard = spellcards.get(level.random.nextInt(spellcards.size()));
            ItemStack card = ItemSpellcard.createStack(spellcard);
            if (!player.getInventory().add(card)) {
                player.drop(card, false);
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
