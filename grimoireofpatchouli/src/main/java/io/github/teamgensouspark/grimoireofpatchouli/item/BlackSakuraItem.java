// Grimoire of Patchouli, licensed under the GNU General Public License v3. See LICENSE.
// Copyright (C) 2023-2026 H2Sxxa, TeamGensouSpark
package io.github.teamgensouspark.grimoireofpatchouli.item;

import io.github.teamgensouspark.grimoireofpatchouli.util.GoPTooltips;
import io.github.teamgensouspark.kekkai.character.TouhouCharacter;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuCreationHelper;
import io.github.teamgensouspark.kekkai.danmaku.DanmakuTemplate;
import io.github.teamgensouspark.kekkai.danmaku.subentity.KekkaiSubEntities;
import io.github.teamgensouspark.kekkai.lib.AtomColors;
import io.github.teamgensouspark.kekkai.lib.LibShotData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Youmu's two swords forged into one, with the youkai power of the Saigyou Ayakashi. Burns the undead, fires a fan
 * of fire shots when used while sneaking, and dashes forward when charged and released.
 */
public class BlackSakuraItem extends SwordItem {
    /** Unbreakable, like DanmakuCore's touhou tools material. */
    public static final Tier TOUHOU_TOOLS = new Tier() {
        @Override
        public int getUses() {
            return 0;
        }

        @Override
        public float getSpeed() {
            return 1F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 10F;
        }

        @Override
        public int getLevel() {
            return 4;
        }

        @Override
        public int getEnchantmentValue() {
            return 0;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.EMPTY;
        }
    };

    private static final int MAX_CHARGE = 30;

    public BlackSakuraItem(Properties properties) {
        super(TOUHOU_TOOLS, 3, -2.4F, properties);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof Monster monster && monster.getMobType() == MobType.UNDEAD) {
            monster.setSecondsOnFire(3);
            monster.setHealth(monster.getHealth() * 0.95F);
        }
        return super.onLeftClickEntity(stack, player, entity);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                DanmakuCreationHelper.createWideShot(DanmakuTemplate.builder()
                        .setUser(player)
                        .setShot(LibShotData.SHOT_FIRE.setMainColor(AtomColors.ATOM_COLOR_WHITE)
                                .setSubEntity(KekkaiSubEntities.FIRE.get())
                                .setDamage(4))
                        .setMovementData(1.4)
                        .build(), 5, 40F, 10F, 1.3);
            }
            player.getCooldowns().addCooldown(this, 180);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player) || !player.onGround()) {
            return;
        }
        int timeUsed = Math.min(getUseDuration(stack) - timeLeft, MAX_CHARGE);
        double speed = timeUsed * 0.3;
        double yaw = Math.toRadians(player.getYRot());
        player.setDeltaMovement(new Vec3(-Math.sin(yaw) * speed, player.getDeltaMovement().y, Math.cos(yaw) * speed));
        // Player movement is decided by the client, so it has to be told about the push
        player.hurtMarked = true;
        if (!player.getAbilities().instabuild) {
            player.causeFoodExhaustion(1.5F);
        }
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 7000;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        GoPTooltips.appendUser(TouhouCharacter.YOUMU_KONPAKU, tooltip);
        GoPTooltips.append(getDescriptionId(), tooltip);
    }
}
