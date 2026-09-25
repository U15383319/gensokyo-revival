// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2018 Katrix
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.item;

import io.github.teamgensouspark.kekkai.registry.KekkaiRegistries;
import io.github.teamgensouspark.kekkai.spellcard.KekkaiSpellcards;
import io.github.teamgensouspark.kekkai.spellcard.Spellcard;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * An item holding a spellcard. Right click while looking at a target to declare it.
 */
public class ItemSpellcard extends Item {
    private static final String NBT_SPELLCARD = "spellcard";

    public ItemSpellcard(Properties properties) {
        super(properties);
    }

    public static Spellcard getSpellcard(ItemStack stack) {
        String id = stack.getTag() == null ? "" : stack.getTag().getString(NBT_SPELLCARD);
        ResourceLocation location = ResourceLocation.tryParse(id);
        Spellcard spellcard = location == null ? null : KekkaiRegistries.SPELLCARDS.get().getValue(location);
        return spellcard == null ? KekkaiSpellcards.DELUSION_OF_ENLIGHTENMENT.get() : spellcard;
    }

    public static ItemStack createStack(Spellcard spellcard) {
        ItemStack stack = new ItemStack(KekkaiItems.SPELLCARD.get());
        stack.getOrCreateTag().putString(NBT_SPELLCARD, spellcard.getRegistryName().toString());
        return stack;
    }

    /** The model of a stack, {@code <namespace>:item/spellcard/<path>} of the spellcard. */
    public static ResourceLocation getModelLocation(ItemStack stack) {
        ResourceLocation id = getSpellcard(stack).getRegistryName();
        return ResourceLocation.tryBuild(id.getNamespace(), "item/spellcard/" + id.getPath());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        return getSpellcard(stack).create(player, true).isPresent()
                ? InteractionResultHolder.success(stack)
                : InteractionResultHolder.fail(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.kekkai.spellcard.named", getSpellcard(stack).getName());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        Spellcard spellcard = getSpellcard(stack);
        tooltip.add(Component.translatable("item.kekkai.spellcard.level", spellcard.level())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.kekkai.spellcard.user", spellcard.touhouUser().getDisplayName())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.kekkai.spellcard.remove_time", spellcard.removeTime())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.kekkai.spellcard.end_time", spellcard.endTime())
                .withStyle(ChatFormatting.GRAY));
    }
}
