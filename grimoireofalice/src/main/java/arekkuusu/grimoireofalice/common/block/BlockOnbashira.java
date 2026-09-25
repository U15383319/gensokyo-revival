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

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import java.util.Locale;

/**
 * The piece used to be computed only for rendering, now it is kept up to date in the state.
 */
public class BlockOnbashira extends Block {

	public static final EnumProperty<OnbashiraPiece> PIECE = EnumProperty.create("piece", OnbashiraPiece.class);

	public BlockOnbashira(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(PIECE, OnbashiraPiece.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(PIECE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(PIECE, getPiece(context.getLevel(), context.getClickedPos()));
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
								  BlockPos pos, BlockPos neighborPos) {
		return direction.getAxis() == Direction.Axis.Y ? state.setValue(PIECE, getPiece(level, pos)) : state;
	}

	private OnbashiraPiece getPiece(BlockGetter level, BlockPos pos) {
		boolean up = level.getBlockState(pos.above()).is(this);
		boolean down = level.getBlockState(pos.below()).is(this);
		if(up && down) {
			return OnbashiraPiece.MIDDLE;
		} else if(up) {
			return OnbashiraPiece.LOWER;
		} else if(down) {
			return OnbashiraPiece.TOP;
		} else {
			return OnbashiraPiece.NONE;
		}
	}

	public enum OnbashiraPiece implements StringRepresentable {
		LOWER,
		MIDDLE,
		TOP,
		NONE;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}
}
