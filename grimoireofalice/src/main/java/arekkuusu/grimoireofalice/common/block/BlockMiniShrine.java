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
package arekkuusu.grimoireofalice.common.block;

import arekkuusu.grimoireofalice.client.event.AltarPreview;
import arekkuusu.grimoireofalice.common.block.tile.TileMiniShrine;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

/**
 * The crafting altar. Using it with an empty hand crafts, or takes the result. When nothing is crafted it says why.
 * Sneaking and using it with an empty hand shows how to build the altar around it, see {@link AltarLayout}.
 */
public class BlockMiniShrine extends BlockPedestal {

	public BlockMiniShrine(BlockBehaviour.Properties properties) {
		super(Block.box(0, 0, 0, 16, 14, 16), properties);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@SuppressWarnings("deprecation")
	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if(hand == InteractionHand.MAIN_HAND && level.getBlockEntity(pos) instanceof TileMiniShrine tile
				&& player.getItemInHand(hand).isEmpty()) {
			if(player.isShiftKeyDown()) {
				if(level.isClientSide) {
					DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AltarPreview.toggle(pos));
				}
			} else if(!level.isClientSide) {
				if(tile.hasItemStack()) {
					tile.handleItemTransfer(player, hand);
				} else {
					Component problem = tile.craft();
					if(problem != null) {
						player.displayClientMessage(problem.copy().withStyle(ChatFormatting.GOLD), true);
					}
				}
			}
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		return InteractionResult.PASS;
	}

	@Nullable
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new TileMiniShrine(pos, state);
	}
}
