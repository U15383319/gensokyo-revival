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

import arekkuusu.grimoireofalice.common.inventory.ItemInventoryMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Marisa's hat. It holds three items, opened by using it while sneaking. Worn, it draws in the items around, and
 * takes up to 5 damage of every hit. When it breaks, what it held falls out.
 */
public class ItemMarisaHat extends ItemBaseArmor implements ISpecialArmor {

	public ItemMarisaHat(Item.Properties properties) {
		super(ModMaterials.Armor.STRONG_LEATHER, ArmorItem.Type.HELMET, "marisa_hat", properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		if(player.isShiftKeyDown()) {
			if(player instanceof ServerPlayer serverPlayer) {
				ItemInventoryMenu.open(serverPlayer, ItemInventoryMenu.Kind.HAT, hand);
			}
			return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
		}
		return super.use(level, player, hand);
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		if(!level.isClientSide && !player.isShiftKeyDown()) {
			level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(5)).forEach(item -> item.playerTouch(player));
		}
	}

	@Override
	public float onWearerHurt(LivingEntity wearer, ItemStack armor, DamageSource source, float damage) {
		float absorbed = Math.min(damage, 5F);
		// Directly, since damageItem blocks the normal armor damage
		armor.setDamageValue(armor.getDamageValue() + (int) Math.max(1, absorbed));
		if(armor.getDamageValue() >= armor.getMaxDamage()) {
			ItemInventoryMenu.Kind.HAT.inventory(armor).removeAll().forEach(stack ->
					wearer.spawnAtLocation(stack));
			wearer.broadcastBreakEvent(getEquipmentSlot());
			armor.shrink(1);
		}
		return damage - absorbed;
	}

	/** The normal armor damage only happens through {@link #onWearerHurt}. */
	@Override
	public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<T> onBroken) {
		return 0;
	}

	@Override
	public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
		return repair.is(ItemTags.WOOL);
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}
}
