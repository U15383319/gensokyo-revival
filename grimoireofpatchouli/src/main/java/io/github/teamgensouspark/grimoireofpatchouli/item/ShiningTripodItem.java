// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.item;

import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.lib.AtomColors;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Megumu's tripod, without a camera but very bright. Fires a laser of a random color.
 */
public class ShiningTripodItem extends GoPItem {
    public ShiningTripodItem(Properties properties) {
        super(properties, TouhouCharacter.MEGUMU_IIZUNAMARU);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            DanmakuManager.get(level).spawn(DanmakuTemplate.builder()
                    .setUser(player)
                    .setShot(LibShotData.SHOT_LASER.setMainColor(AtomColors.randomColor()))
                    .build());
            player.getCooldowns().addCooldown(this, 10);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
