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

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * Eirin's syringe injects a random effect, and leaves its target with half a heart.
 */
public class ItemSyringe extends ItemBaseSword {

	public ItemSyringe(Item.Properties properties) {
		super(ModMaterials.WEAK_MATERIAL, properties);
		enchantability(0);
	}

	private static void doPotionEffect(LivingEntity target) {
		if(!target.level().isClientSide && target.getActiveEffects().size() < 5) {
			Optional<Holder.Reference<MobEffect>> effect = BuiltInRegistries.MOB_EFFECT.getRandom(target.getRandom());
			effect.ifPresent(e -> target.addEffect(new MobEffectInstance(e.value(), 1200, 0)));
			target.setHealth(0.5F);
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
		doPotionEffect(player);
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity user) {
		stack.hurtAndBreak(2, user, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
		doPotionEffect(target);
		return true;
	}
}
