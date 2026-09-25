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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.Tags;

/**
 * Eiki's rod. One strike takes a quarter of the target's health, then it has to be inked again with black dye.
 * Using it on a creature reads out its health.
 */
public class ItemRodOfRemorse extends Item {

	private static final String USED = "IsUsed";

	public ItemRodOfRemorse(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if(isUsed(stack)) {
			if(player.getAbilities().instabuild) {
				setUsed(stack, false);
				return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
			}
			for(int i = 0; i < player.getInventory().getContainerSize(); i++) {
				ItemStack dye = player.getInventory().getItem(i);
				if(!dye.isEmpty() && dye.is(Tags.Items.DYES_BLACK)) {
					dye.shrink(1);
					setUsed(stack, false);
					return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
				}
			}
		}
		return InteractionResultHolder.pass(stack);
	}

	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {
		return false;
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if(!isUsed(stack) && target.getHealth() > 1) {
			target.setHealth(target.getHealth() * 0.75F);
			if(target.getLastDamageSource() != null) {
				target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 4));
			}
			setUsed(stack, true);
		}
		return false;
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		if(!player.level().isClientSide) {
			player.sendSystemMessage(Component.literal("- ").withStyle(ChatFormatting.YELLOW)
					.append(Component.translatable("item.rodofremorse.entityHealthUsage"))
					.append(": " + target.getHealth()));
		}
		return InteractionResult.sidedSuccess(player.level().isClientSide);
	}

	private static void setUsed(ItemStack stack, boolean used) {
		stack.getOrCreateTag().putBoolean(USED, used);
	}

	public static boolean isUsed(ItemStack stack) {
		return stack.getTag() != null && stack.getTag().getBoolean(USED);
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
