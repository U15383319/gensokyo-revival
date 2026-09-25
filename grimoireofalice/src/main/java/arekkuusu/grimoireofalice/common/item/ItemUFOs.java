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

import arekkuusu.grimoireofalice.api.sound.GrimoireSoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Pulls items within 10 blocks to the player while held and turned on.
 */
public class ItemUFOs extends Item {

	private static final String ACTIVE = "Active";

	public ItemUFOs(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		player.playSound(GrimoireSoundEvents.UFO_SPAWN.get(), 0.01F, 1F);
		CompoundTag tag = stack.getOrCreateTag();
		tag.putBoolean(ACTIVE, !tag.getBoolean(ACTIVE));
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if(entity instanceof Player player && selected && isActive(stack)) {
			if(player.tickCount % 14 == 0) {
				player.playSound(GrimoireSoundEvents.UFO_IDDLE.get(), 0.01F, 1F);
			}
			if(!level.isClientSide) {
				itemsInRange(level, player);
			}
		}
	}

	private static void itemsInRange(Level level, Player player) {
		for(ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(10D))) {
			if(!hasRoomForStack(item.getItem(), player) && player.distanceToSqr(item) < 1.5D * 1.5D) {
				continue;
			}
			item.setNoPickUpDelay();
			Vec3 look = player.getLookAngle();
			item.setPos(player.getX() + look.x * 0.2D, player.getY() + player.getBbHeight() / 2F, player.getZ() + look.z * 0.2D);
		}
	}

	private static boolean hasRoomForStack(ItemStack item, Player player) {
		return player.getCapability(ForgeCapabilities.ITEM_HANDLER)
				.map(handler -> ItemHandlerHelper.insertItemStacked(handler, item, true).isEmpty())
				.orElse(false);
	}

	public static boolean isActive(ItemStack stack) {
		return stack.getTag() != null && stack.getTag().getBoolean(ACTIVE);
	}
}
