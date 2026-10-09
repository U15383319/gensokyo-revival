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

import arekkuusu.grimoireofalice.common.core.helper.MiscHelper;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Satori's open eye makes monsters around glow. Closed, it is Koishi's: the wearer becomes invisible, and monsters
 * nearby are blinded and forget about the wearer. Sneak and use to open or close it.
 */
public class ItemThirdEye extends ItemBaseArmor {

	private static final String CLOSED = "eye";

	public ItemThirdEye(Item.Properties properties) {
		super(ModMaterials.Armor.CHAIN, ArmorItem.Type.CHESTPLATE, "satori_eye", properties);
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		if(level.isClientSide) {
			return;
		}
		if(isClosed(stack)) {
			if(!player.isShiftKeyDown()) {
				applyEffectNearby(level, player, new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
				player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 10, 0));
				level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(20D), mob -> mob.getTarget() == player)
						.forEach(mob -> mob.setTarget(null));
			}
		} else {
			applyEffectNearby(level, player, new MobEffectInstance(MobEffects.GLOWING, 20, 0));
		}
	}

	private static void applyEffectNearby(Level level, Player player, MobEffectInstance effect) {
		MiscHelper.enemiesIn(level, player.getBoundingBox().inflate(20D))
				.forEach(mob -> mob.addEffect(new MobEffectInstance(effect)));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		if(!player.isShiftKeyDown()) {
			return super.use(level, player, hand);
		}
		ItemStack stack = player.getItemInHand(hand);
		player.playSound(SoundEvents.SLIME_SQUISH, 1F, 1F);
		stack.getOrCreateTag().putBoolean(CLOSED, !isClosed(stack));
		stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	public static boolean isClosed(ItemStack stack) {
		return stack.getTag() != null && stack.getTag().getBoolean(CLOSED);
	}

	@Nullable
	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
		return armorTexture(isClosed(stack) ? "koishi_eye" : "satori_eye");
	}

	@Override
	public boolean isRepairable(ItemStack stack) {
		return false;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
