// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.item;

import io.github.teamgensouspark.grimoireofpatchouli.util.GoPTooltips;
import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * An item with a tooltip from the language file, and optionally the Touhou character it belongs to.
 */
public class GoPItem extends Item {
    @Nullable
    private final TouhouCharacter character;

    public GoPItem(Properties properties) {
        this(properties, null);
    }

    public GoPItem(Properties properties, @Nullable TouhouCharacter character) {
        super(properties);
        this.character = character;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (character != null) {
            GoPTooltips.appendUser(character, tooltip);
        }
        GoPTooltips.append(getDescriptionId(), tooltip);
    }
}
