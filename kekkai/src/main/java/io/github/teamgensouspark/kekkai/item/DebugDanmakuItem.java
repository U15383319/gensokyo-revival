// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (C) 2026 TeamGensouSpark
package io.github.teamgensouspark.kekkai.item;

import io.github.teamgensouspark.kekkai.danmaku.DanmakuManager;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.data.ShotData;
import io.github.teamgensouspark.kekkai.lib.LibColor;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import io.github.teamgensouspark.kekkai.math.Quat;
import io.github.teamgensouspark.kekkai.math.Vector3;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Creative only item used to test danmaku. Fires a ring of spheres, or a fan of talismans while sneaking.
 */
public class DebugDanmakuItem extends Item {
    public DebugDanmakuItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            List<DanmakuTemplate> templates = new ArrayList<>();
            Vector3 forward = Vector3.directionEntity(player);
            Quat orientation = Quat.orientationOf(player);
            Vector3 up = orientation.rotate(Vector3.UP);

            if (player.isShiftKeyDown()) {
                ShotData shot = LibShotData.SHOT_TALISMAN.setSize(0.4F, 0.4F, 0.5F);
                for (int i = -3; i <= 3; i++) {
                    Vector3 dir = forward.rotate(i * 10, up);
                    templates.add(DanmakuTemplate.builder()
                            .setUser(player)
                            .setShot(shot.setEdgeColor(LibColor.randomSaturatedColor()))
                            .setDirection(dir)
                            .setMovementData(0.6)
                            .build());
                }
            } else {
                int amount = 16;
                int[] colors = LibColor.saturatedColors();
                for (int i = 0; i < amount; i++) {
                    // A cone of directions, 20 degrees around where the player is looking
                    Vector3 ringDir = forward.rotate(20, up).rotate(i * 360D / amount, forward);
                    templates.add(DanmakuTemplate.builder()
                            .setUser(player)
                            .setShot(LibShotData.SHOT_MEDIUM.setEdgeColor(colors[i % colors.length]))
                            .setDirection(ringDir)
                            .setMovementData(0.3)
                            .build());
                }
            }

            DanmakuManager.get(level).spawnAll(templates);
            templates.get(0).shot().form().playShotSound(player, templates.get(0).shot());
            player.getCooldowns().addCooldown(this, 4);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
