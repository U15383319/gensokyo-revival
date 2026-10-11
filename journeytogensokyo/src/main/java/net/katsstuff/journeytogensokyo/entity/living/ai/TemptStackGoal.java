/*
 * This class was created by <Katrix>. It's distributed as
 * part of the Journey To Gensokyo Mod. Get the Source Code in github:
 * https://github.com/Katrix-/JTG
 *
 * Journey To Gensokyo is Open Source and distributed under the
 * a modifed Botania license: https://github.com/Katrix-/JTG/blob/devDanmakuCore/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2, rewritten in Java. See NOTICE.
 */
package net.katsstuff.journeytogensokyo.entity.living.ai;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.function.Supplier;

/**
 * Follows a player within 10 blocks who holds the item, like vanilla's tempt goal, but the item can change. With
 * {@code scaredByPlayerMovement}, the mob stops when the player turns their head while it is close. Afterwards it
 * waits five seconds before it can be tempted again.
 */
public class TemptStackGoal extends Goal {
    private final PathfinderMob mob;
    private final double speed;
    private final boolean scaredByPlayerMovement;
    private final Supplier<Item> item;
    @Nullable
    private Player player;
    private double pitch;
    private double yaw;
    private int delay;
    private boolean tempted;

    public TemptStackGoal(PathfinderMob mob, double speed, boolean scaredByPlayerMovement, Supplier<Item> item) {
        this.mob = mob;
        this.speed = speed;
        this.scaredByPlayerMovement = scaredByPlayerMovement;
        this.item = item;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public boolean isTempted() {
        return tempted;
    }

    @Override
    public boolean canUse() {
        if (delay > 0) {
            delay--;
            return false;
        }
        player = mob.level().getNearestPlayer(mob, 10D);
        return player != null && (isTempting(player.getMainHandItem()) || isTempting(player.getOffhandItem()));
    }

    private boolean isTempting(ItemStack stack) {
        return !stack.isEmpty() && stack.is(item.get());
    }

    @Override
    public boolean canContinueToUse() {
        if (scaredByPlayerMovement && player != null) {
            if (mob.distanceToSqr(player) < 36D) {
                if (Math.abs(player.getXRot() - pitch) > 5D || Math.abs(player.getYRot() - yaw) > 5D) {
                    return false;
                }
            }
            pitch = player.getXRot();
            yaw = player.getYRot();
        }
        return canUse();
    }

    @Override
    public void start() {
        tempted = true;
        if (player != null) {
            pitch = player.getXRot();
            yaw = player.getYRot();
        }
    }

    @Override
    public void stop() {
        player = null;
        mob.getNavigation().stop();
        delay = 100;
        tempted = false;
    }

    @Override
    public void tick() {
        if (player == null) {
            return;
        }
        mob.getLookControl().setLookAt(player, mob.getMaxHeadYRot() + 20, mob.getMaxHeadXRot());
        if (mob.distanceToSqr(player) < 6.25D) {
            mob.getNavigation().stop();
        } else {
            mob.getNavigation().moveTo(player, speed);
        }
    }
}
