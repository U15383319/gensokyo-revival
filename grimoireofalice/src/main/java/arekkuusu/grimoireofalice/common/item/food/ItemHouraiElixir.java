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
package arekkuusu.grimoireofalice.common.item.food;

import arekkuusu.grimoireofalice.common.core.capability.AliceCapabilities;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The Hourai elixir. Each sip hurts a lot, and raises the drinker's Hourai level, see
 * {@link arekkuusu.grimoireofalice.common.event.HouraiEvents}. It holds two sips, and can always be drunk. It does
 * not feed, like in 1.12.2.
 */
public class ItemHouraiElixir extends Item {

	private static final List<MobEffect> EFFECTS = List.of(MobEffects.HUNGER, MobEffects.BLINDNESS, MobEffects.DIG_SLOWDOWN,
			MobEffects.CONFUSION, MobEffects.WITHER, MobEffects.WEAKNESS, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.POISON);

	public ItemHouraiElixir(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(player.getItemInHand(hand));
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if(entity instanceof Player player) {
			RandomSource rand = player.getRandom();
			player.playSound(SoundEvents.PLAYER_BURP, 0.5F, rand.nextFloat() * 0.1F + 0.9F);
			player.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 0.5F, rand.nextFloat() * 0.1F + 0.9F);
			if(!level.isClientSide) {
				EFFECTS.forEach(effect -> player.addEffect(new MobEffectInstance(effect, 100, 0)));
				setPlayerElixir(player);
				stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
			}
		}
		return stack;
	}

	private static void setPlayerElixir(Player player) {
		AliceCapabilities.hourai(player).ifPresent(capability -> {
			byte level = capability.getHouraiLevel();
			player.sendSystemMessage(Component.translatable("item.hourai.level_" + Math.min(level, 3))
					.withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
			if(level < capability.getMaxHouraiLevel()) {
				capability.setHouraiLevel((byte) (level + 1));
			}
		});
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.DRINK;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 32;
	}
}
