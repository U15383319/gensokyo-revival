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
package arekkuusu.grimoireofalice.common.event;

import arekkuusu.grimoireofalice.api.items.GoheiMode;
import arekkuusu.grimoireofalice.common.core.handler.ConfigHandler;
import arekkuusu.grimoireofalice.common.item.ItemHakureiGohei;
import arekkuusu.grimoireofalice.common.item.ModItems;
import arekkuusu.grimoireofalice.common.lib.LibMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The item effects that need events: protections, the mochi hammer's kill count, and a few drops.
 */
@Mod.EventBusSubscriber(modid = LibMod.MOD_ID)
public final class GeneralEvents {

	public static final String LUNATIC = "Lunatic";

	private GeneralEvents() {
	}

	/** Every kill with the mochi hammer changes its look, up to 90. */
	@SubscribeEvent
	public static void onLivingDeath(LivingDeathEvent event) {
		if(event.getSource().getEntity() instanceof Player player && !player.level().isClientSide) {
			ItemStack held = player.getMainHandItem().is(ModItems.MOCHI_HAMMER.get()) ? player.getMainHandItem() : player.getOffhandItem();
			if(held.is(ModItems.MOCHI_HAMMER.get())) {
				CompoundTag tag = held.getOrCreateTag();
				tag.putInt(LUNATIC, tag.getInt(LUNATIC) + 1);
			}
		}
	}

	private static boolean isShimenawaProof(Player player, DamageSource source) {
		return player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.KANAKO_SHIMENAWA.get())
				&& (source.is(DamageTypeTags.IS_PROJECTILE) && !isMagic(source) || source.is(DamageTypeTags.IS_EXPLOSION));
	}

	private static boolean isMagic(DamageSource source) {
		return source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC);
	}

	@SubscribeEvent
	public static void onLivingAttacked(LivingAttackEvent event) {
		if(event.getEntity() instanceof Player player) {
			if(player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.KANAKO_SHIMENAWA.get())) {
				if(isShimenawaProof(player, event.getSource())) {
					event.setCanceled(true);
				}
				return;
			}
			if(isUsingItem(player, ModItems.NIMBLE_FABRIC.get())
					|| event.getSource().is(DamageTypes.FALL) && isGoheiMode(player, GoheiMode.PASSIVE)) {
				event.setCanceled(true);
			}
		}
	}

	@SubscribeEvent
	public static void onLivingHurt(LivingHurtEvent event) {
		LivingEntity entity = event.getEntity();
		if(entity instanceof Player player) {
			if(isUsingItem(player, ModItems.NIMBLE_FABRIC.get())
					|| event.getSource().is(DamageTypes.FALL) && isGoheiMode(player, GoheiMode.PASSIVE)
					|| player.getCooldowns().isOnCooldown(ModItems.SEND_OFF_LANTERN.get())) {
				event.setCanceled(true);
				return;
			}
			// A substitute jizo takes the hit instead
			for(int i = 0; i < player.getInventory().getContainerSize(); i++) {
				ItemStack stack = player.getInventory().getItem(i);
				if(stack.is(ModItems.SUBSTITUTE_JIZO.get())) {
					stack.shrink(1);
					player.playSound(SoundEvents.GRASS_BREAK, 0.5F, player.getRandom().nextFloat() * 0.1F + 0.9F);
					event.setCanceled(true);
					return;
				}
			}
			if(isShimenawaProof(player, event.getSource())) {
				event.setCanceled(true);
			}
		} else if(entity instanceof EnderDragon && event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
			int rarity = ConfigHandler.DRAGON_SCALE_RARITY.get();
			if(rarity > 0 && entity.getRandom().nextInt(rarity) == 0) {
				entity.spawnAtLocation(ModItems.DRAGON_SCALE.get());
			}
		}
	}

	@SubscribeEvent
	public static void onLivingDrops(LivingDropsEvent event) {
		LivingEntity entity = event.getEntity();
		if(entity instanceof EnderDragon && ConfigHandler.SWORD_OF_KUSANAGI.get()) {
			event.getDrops().add(createDrop(ModItems.SWORD_OF_KUSANAGI.get(), entity));
		} else if(entity instanceof Chicken && entity.getRandom().nextInt(200) == 1) {
			event.getDrops().add(createDrop(ModItems.SWALLOW_EGG.get(), entity));
		}
	}

	private static ItemEntity createDrop(Item item, LivingEntity entity) {
		return new ItemEntity(entity.level(), entity.getBlockX() + 0.5, entity.getBlockY() + 0.5, entity.getBlockZ() + 0.5,
				new ItemStack(item));
	}

	private static boolean isUsingItem(LivingEntity entity, Item item) {
		return entity.isUsingItem() && entity.getUseItem().is(item);
	}

	/** If any Hakurei gohei in the inventory is in that mode. */
	private static boolean isGoheiMode(Player player, GoheiMode mode) {
		for(ItemStack stack : player.getInventory().items) {
			if(stack.is(ModItems.HAKUREI_GOHEI.get()) && ItemHakureiGohei.getMode(stack) == mode) {
				return true;
			}
		}
		return false;
	}
}
