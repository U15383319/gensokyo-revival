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

import net.katsstuff.journeytogensokyo.entity.living.EntityFairy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Keeps a fairy near the player who gave it its flower, like a tamed wolf: it flies to them when more than
 * {@code maxDistance} away, and teleports next to them when it can't get there and they are 12 blocks away.
 */
public class FollowFriendGoal extends Goal {
    private final EntityFairy fairy;
    private final double speed;
    private final float minDistance;
    private final float maxDistance;
    @Nullable
    private Player friend;
    private int timeToRecalcPath;
    private float oldWaterCost;

    public FollowFriendGoal(EntityFairy fairy, double speed, float minDistance, float maxDistance) {
        this.fairy = fairy;
        this.speed = speed;
        this.minDistance = minDistance;
        this.maxDistance = maxDistance;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        Player candidate = fairy.getFriend();
        if (candidate == null || candidate.isSpectator() || fairy.distanceToSqr(candidate) < minDistance * minDistance) {
            return false;
        }
        friend = candidate;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return friend != null && !fairy.getNavigation().isDone()
                && fairy.distanceToSqr(friend) > maxDistance * maxDistance;
    }

    @Override
    public void start() {
        timeToRecalcPath = 0;
        oldWaterCost = fairy.getPathfindingMalus(BlockPathTypes.WATER);
        fairy.setPathfindingMalus(BlockPathTypes.WATER, 0F);
    }

    @Override
    public void stop() {
        friend = null;
        fairy.getNavigation().stop();
        fairy.setPathfindingMalus(BlockPathTypes.WATER, oldWaterCost);
    }

    @Override
    public void tick() {
        if (friend == null) {
            return;
        }
        fairy.getLookControl().setLookAt(friend, 10F, fairy.getMaxHeadXRot());
        if (--timeToRecalcPath > 0) {
            return;
        }
        timeToRecalcPath = 10;
        if (!fairy.getNavigation().moveTo(friend, speed) && !fairy.isLeashed() && fairy.distanceToSqr(friend) >= 144D) {
            teleportNearFriend(friend);
        }
    }

    private void teleportNearFriend(Player friend) {
        Level level = fairy.level();
        int x = Mth.floor(friend.getX()) - 2;
        int z = Mth.floor(friend.getZ()) - 2;
        int y = Mth.floor(friend.getBoundingBox().minY);
        for (int dx = 0; dx <= 4; dx++) {
            for (int dz = 0; dz <= 4; dz++) {
                if (dx >= 1 && dz >= 1 && dx <= 3 && dz <= 3) {
                    continue;
                }
                BlockPos air = new BlockPos(x + dx, y, z + dz);
                BlockPos ground = air.below();
                if (level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP) && isEmpty(level, air)
                        && isEmpty(level, air.above())) {
                    fairy.moveTo(x + dx + 0.5, y, z + dz + 0.5, fairy.getYRot(), fairy.getXRot());
                    fairy.getNavigation().stop();
                    return;
                }
            }
        }
    }

    private static boolean isEmpty(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || !state.isCollisionShapeFullBlock(level, pos);
    }
}
