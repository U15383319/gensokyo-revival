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
package arekkuusu.grimoireofalice.common.inventory;

import io.github.teamgensouspark.kekkai.item.KekkaiItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.network.NetworkHooks;

import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * The screen of an item with an inventory, held in a hand. This was {@code HatContainer} and
 * {@code SpellCardContainer}, which only differed in their slots.
 */
public class ItemInventoryMenu extends AbstractContainerMenu {

	private final Kind kind;
	private final InteractionHand hand;
	private final ItemStack stack;

	public ItemInventoryMenu(Kind kind, int id, Inventory playerInv, InteractionHand hand) {
		super(kind.type.get(), id);
		this.kind = kind;
		this.hand = hand;
		this.stack = playerInv.player.getItemInHand(hand);
		ItemInventory inventory = kind.inventory(stack);
		for(int i = 0; i < kind.slots; i++) {
			addSlot(new SlotItemHandler(inventory, i, kind.x + i * 20, 30));
		}
		for(int i = 0; i < 3; ++i) {
			for(int j = 0; j < 9; ++j) {
				addSlot(new Slot(playerInv, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
			}
		}
		for(int i = 0; i < 9; ++i) {
			if(playerInv.getItem(i) == stack) {
				addSlot(new SlotLocked(playerInv, i, 8 + i * 18, 142));
			} else {
				addSlot(new Slot(playerInv, i, 8 + i * 18, 142));
			}
		}
	}

	public static void open(ServerPlayer player, Kind kind, InteractionHand hand) {
		NetworkHooks.openScreen(player, new SimpleMenuProvider((id, inv, p) -> new ItemInventoryMenu(kind, id, inv, hand),
				Component.translatable(kind.title)), buf -> buf.writeEnum(hand));
	}

	public Kind getKind() {
		return kind;
	}

	@Override
	public boolean stillValid(Player player) {
		return player.getItemInHand(hand) == stack;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = slots.get(slotIndex);
		if(slot.hasItem()) {
			ItemStack slotStack = slot.getItem();
			result = slotStack.copy();
			if(slotIndex < kind.slots) {
				if(!moveItemStackTo(slotStack, kind.slots, kind.slots + 36, true)) {
					return ItemStack.EMPTY;
				}
			} else if(!moveItemStackTo(slotStack, 0, kind.slots, false)) {
				return ItemStack.EMPTY;
			}
			if(slotStack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
			if(slotStack.getCount() == result.getCount()) {
				return ItemStack.EMPTY;
			}
			slot.onTake(player, slotStack);
		}
		return result;
	}

	/** The slot of the item whose inventory is open, so it cannot be moved away. */
	private static class SlotLocked extends Slot {

		SlotLocked(Container inv, int index, int x, int y) {
			super(inv, index, x, y);
		}

		@Override
		public boolean mayPickup(Player player) {
			return false;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return false;
		}
	}

	public enum Kind {
		/** Anything that is not a container itself. */
		HAT(ModMenus.MARISA_HAT, 3, 60, "hat", "grimoire.gui.hat.name",
				stack -> stack.getItem().canFitInsideContainerItems() && !stack.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent()),
		/** Only spellcards. */
		POUCH(ModMenus.SPELLCARD_POUCH, 8, 10, "pouch", "grimoire.gui.pouch.name",
				stack -> stack.is(KekkaiItems.SPELLCARD.get()));

		private final Supplier<? extends MenuType<ItemInventoryMenu>> type;
		public final int slots;
		private final int x;
		public final String texture;
		private final String title;
		private final Predicate<ItemStack> filter;

		Kind(Supplier<? extends MenuType<ItemInventoryMenu>> type, int slots, int x, String texture, String title,
			 Predicate<ItemStack> filter) {
			this.type = type;
			this.slots = slots;
			this.x = x;
			this.texture = texture;
			this.title = title;
			this.filter = filter;
		}

		public ItemInventory inventory(ItemStack stack) {
			return new ItemInventory(stack, slots, filter);
		}
	}
}
