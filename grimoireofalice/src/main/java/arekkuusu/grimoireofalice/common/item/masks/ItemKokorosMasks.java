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
package arekkuusu.grimoireofalice.common.item.masks;

import arekkuusu.grimoireofalice.common.item.ISpecialArmor;
import arekkuusu.grimoireofalice.common.item.ItemBaseArmor;
import arekkuusu.grimoireofalice.common.item.ModMaterials;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * All of Kokoro's masks at once. Only works for the player it belongs to, anyone else sees the mask of hope.
 */
public class ItemKokorosMasks extends ItemBaseArmor implements ISpecialArmor {

	public static final String OWNER_TAG = "GrimoireOwner";

	public ItemKokorosMasks(Item.Properties properties) {
		super(ModMaterials.Armor.STRONG_HIHIIROKANE, ArmorItem.Type.HELMET, "kokoro_masks", properties);
	}

	@Override
	public void onCraftedBy(ItemStack stack, Level level, Player player) {
		stack.getOrCreateTag().putUUID(OWNER_TAG, player.getUUID());
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(selected && entity instanceof Player player) {
			CompoundTag tag = stack.getOrCreateTag();
			if(!tag.hasUUID(OWNER_TAG)) {
				tag.putUUID(OWNER_TAG, player.getUUID());
			}
		}
	}

	public static boolean isOwner(ItemStack stack, Entity entity) {
		CompoundTag tag = stack.getTag();
		return tag != null && tag.hasUUID(OWNER_TAG) && entity.getUUID().equals(tag.getUUID(OWNER_TAG));
	}

	@SuppressWarnings("removal")
	@Override
	public void onArmorTick(ItemStack stack, Level level, Player player) {
		if(!isOwner(stack, player)) {
			return;
		}
		if(player.zza > 0) {
			player.moveRelative(0.085F, new Vec3(0, 0, 2F));
		}
		if(!level.isClientSide) {
			List<MobEffectInstance> bad = player.getActiveEffects().stream()
					.filter(e -> e.getEffect().getCategory() == MobEffectCategory.HARMFUL).toList();
			bad.forEach(e -> player.removeEffect(e.getEffect()));
			player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 0, 3));
			player.addEffect(new MobEffectInstance(MobEffects.JUMP, 0, 4));
			player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 0, 4));
			player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 0, 3));
		}
	}

	/** Absorbs up to 100 damage per hit, like the 1.12.2 armor properties. */
	@Override
	public float onWearerHurt(LivingEntity wearer, ItemStack armor, DamageSource source, float damage) {
		return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? damage : Math.max(0, damage - 100);
	}

	@Override
	public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<T> onBroken) {
		return 0;
	}

	@Nullable
	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
		return armorTexture(isOwner(stack, entity) ? "kokoro_masks" : "mask_of_hope");
	}

	@Override
	public boolean isRepairable(ItemStack stack) {
		return false;
	}

	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
		return false;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}
}
