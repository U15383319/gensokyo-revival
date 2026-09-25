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

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * A sword that belongs to whoever made it, or first held it.
 */
public class ItemSwordOwner extends ItemBaseSword {

	public static final String OWNER_TAG = "GrimoireOwner";

	public ItemSwordOwner(Tier tier, Item.Properties properties) {
		super(tier, properties);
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

	@Nullable
	public static UUID getOwnerUUID(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		return tag != null && tag.hasUUID(OWNER_TAG) ? tag.getUUID(OWNER_TAG) : null;
	}

	public static boolean isOwner(ItemStack stack, Player player) {
		return player.getUUID().equals(getOwnerUUID(stack));
	}
}
