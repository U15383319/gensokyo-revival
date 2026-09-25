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
package arekkuusu.grimoireofalice.common.block.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A block entity holding a single item, placed and taken by hand.
 */
public abstract class TileInventoryBase extends BlockEntity {

	protected final ItemStackHandler handler;
	private final LazyOptional<IItemHandler> handlerOptional;

	public TileInventoryBase(BlockEntityType<?> type, BlockPos pos, BlockState state, int size) {
		super(type, pos, state);
		handler = new ItemStackHandler(size) {
			@Override
			public int getSlotLimit(int slot) {
				return 1;
			}

			@Override
			protected void onContentsChanged(int slot) {
				setChanged();
				if(level != null) {
					level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
				}
			}
		};
		handlerOptional = LazyOptional.of(() -> handler);
	}

	public void handleItemTransfer(Player player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		if(!held.isEmpty()) {
			ItemStack insert = held.copyWithCount(1);
			if(!player.getAbilities().instabuild) {
				held.shrink(1);
			}
			if(hasItemStack()) {
				ItemHandlerHelper.giveItemToPlayer(player, getItemStack());
			}
			setItemStack(insert);
		} else {
			player.setItemInHand(hand, getItemStack());
			setItemStack(ItemStack.EMPTY);
		}
	}

	public boolean hasItemStack() {
		return !getItemStack().isEmpty();
	}

	public ItemStack getItemStack() {
		return handler.getStackInSlot(0);
	}

	public void setItemStack(ItemStack stack) {
		handler.setStackInSlot(0, stack);
	}

	public void destroy() {
		if(level != null && !level.isClientSide) {
			for(int i = 0; i < handler.getSlots(); i++) {
				Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
						handler.getStackInSlot(i));
			}
		}
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		handler.deserializeNBT(tag.getCompound("Inventory"));
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		tag.put("Inventory", handler.serializeNBT());
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
		return cap == ForgeCapabilities.ITEM_HANDLER ? handlerOptional.cast() : super.getCapability(cap, side);
	}

	@Override
	public void invalidateCaps() {
		super.invalidateCaps();
		handlerOptional.invalidate();
	}
}
