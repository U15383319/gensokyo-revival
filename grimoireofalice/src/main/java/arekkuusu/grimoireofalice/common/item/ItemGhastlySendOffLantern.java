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

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/**
 * A lantern sending off the ghosts: lighting one makes its user untouchable for two and a half seconds. Lanterns
 * then need thirty seconds to cool down. See {@link arekkuusu.grimoireofalice.common.event.GeneralEvents}.
 */
public class ItemGhastlySendOffLantern extends Item {

	private static final String TIMER = "timer";

	public ItemGhastlySendOffLantern(Item.Properties properties) {
		super(properties);
	}

	@Override
	public Rarity getRarity(ItemStack stack) {
		return getTimer(stack) <= 0 ? Rarity.RARE : Rarity.COMMON;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		int timer = getTimer(stack);
		if(timer > 0) {
			stack.getOrCreateTag().putInt(TIMER, timer - 1);
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if(getTimer(stack) > 0) {
			return InteractionResultHolder.fail(stack);
		}
		player.getCooldowns().addCooldown(this, 50);
		for(int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack lantern = player.getInventory().getItem(i);
			if(lantern.is(this)) {
				lantern.getOrCreateTag().putInt(TIMER, 600);
			}
		}
		if(!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
	}

	private static int getTimer(ItemStack stack) {
		return stack.getTag() == null ? 0 : stack.getTag().getInt(TIMER);
	}

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return slotChanged || !oldStack.is(newStack.getItem());
	}
}
