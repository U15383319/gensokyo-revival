/*
 * This class was created by <ArekkuusuJerii>. It's distributed as
 * part of the Grimoire Of Alice Mod. Get the Source Code in github:
 * https://github.com/ArekkuusuJerii/Grimoire-Of-Alice
 *
 * Grimoire Of Alice is Open Source and distributed under the
 * Grimoire Of Alice license: https://github.com/ArekkuusuJerii/Grimoire-Of-Alice/blob/master/LICENSE.md
 *
 * Altered by TeamGensouSpark (2026): ported to Minecraft 1.20.1 and kekkai 2. See NOTICE.
 */
package arekkuusu.grimoireofalice.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Miko's sword hears the desires of everyone around. Its owner can charge it to list the creatures nearby: the
 * shorter the charge, the wider it listens.
 */
public class ItemSacredToyosatomimi extends ItemSwordOwner {

	public ItemSacredToyosatomimi(Item.Properties properties) {
		super(ModMaterials.STRONG_GOLD, properties);
		noRepair().enchantability(0);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		float yaw = (float) Math.toRadians(attacker.getYRot());
		target.setDeltaMovement(-Mth.sin(yaw), target.getDeltaMovement().y, Mth.cos(yaw));
		return true;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
		if(level.isClientSide || !(entity instanceof Player player)) {
			return;
		}
		int timeUsed = getUseDuration(stack) - timeLeft;
		if(timeUsed > 50) {
			return;
		}
		if(isOwner(stack, player)) {
			List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(timeUsed),
					e -> e != player);
			if(!list.isEmpty()) {
				Component line = Component.literal("- - - - - - - - - - - - - - - - - - - - - - - - -").withStyle(ChatFormatting.GOLD);
				player.sendSystemMessage(line);
				list.forEach(mob -> player.sendSystemMessage(Component.literal("- ").append(mob.getName())
						.withStyle(getColorForEntity(mob))
						.append(Component.literal(" : {" + mob.getBlockX() + ", " + mob.getBlockY() + ", " + mob.getBlockZ() + "}")
								.withStyle(ChatFormatting.RESET, ChatFormatting.ITALIC))));
				player.sendSystemMessage(line);
			} else {
				player.sendSystemMessage(Component.translatable("item.toyosatomimi.empty").withStyle(ChatFormatting.GOLD));
			}
		} else {
			ItemHints.hint(player, "not_owner");
		}
		player.getCooldowns().addCooldown(this, timeLeft);
		stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
	}

	private static ChatFormatting getColorForEntity(LivingEntity entity) {
		if(entity instanceof Enemy) {
			return ChatFormatting.DARK_RED;
		} else if(entity instanceof Animal) {
			return ChatFormatting.GOLD;
		} else if(entity instanceof WaterAnimal) {
			return ChatFormatting.DARK_AQUA;
		}
		return ChatFormatting.DARK_GRAY;
	}

	/** Holding it to the end hears the widest, 1.12.2 did nothing then. */
	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		releaseUsing(stack, level, entity, 0);
		return stack;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.BOW;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 50;
	}
}
