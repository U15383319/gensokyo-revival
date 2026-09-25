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
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A rope that connects around corners like stairs do.
 */
public class BlockShimenawa extends HorizontalDirectionalBlock {

	public static final EnumProperty<Half> HALF = BlockStateProperties.HALF;
	public static final EnumProperty<StairsShape> SHAPE = BlockStateProperties.STAIRS_SHAPE;
	private static final VoxelShape BOTTOM_AABB = Block.box(0, 0, 0, 16, 9.6, 16);
	private static final VoxelShape TOP_AABB = Block.box(0, 6.4, 0, 16, 16, 16);

	public BlockShimenawa(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(HALF, Half.BOTTOM)
				.setValue(SHAPE, StairsShape.STRAIGHT));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HALF, SHAPE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction face = context.getClickedFace();
		double hitY = context.getClickLocation().y - context.getClickedPos().getY();
		BlockState state = defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection())
				.setValue(HALF, face != Direction.DOWN && (face == Direction.UP || hitY <= 0.5D) ? Half.BOTTOM : Half.TOP);
		return state.setValue(SHAPE, getRopeShape(state, context.getLevel(), context.getClickedPos()));
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
								  BlockPos pos, BlockPos neighborPos) {
		return direction.getAxis().isHorizontal() ? state.setValue(SHAPE, getRopeShape(state, level, pos)) : state;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(HALF) == Half.TOP ? TOP_AABB : BOTTOM_AABB;
	}

	private static StairsShape getRopeShape(BlockState state, BlockGetter level, BlockPos pos) {
		Direction facing = state.getValue(FACING);
		BlockState front = level.getBlockState(pos.relative(facing));
		if(isBlockRope(front) && state.getValue(HALF) == front.getValue(HALF)) {
			Direction frontFacing = front.getValue(FACING);
			if(frontFacing.getAxis() != facing.getAxis() && isDifferentRope(state, level, pos, frontFacing.getOpposite())) {
				return frontFacing == facing.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
			}
		}
		BlockState back = level.getBlockState(pos.relative(facing.getOpposite()));
		if(isBlockRope(back) && state.getValue(HALF) == back.getValue(HALF)) {
			Direction backFacing = back.getValue(FACING);
			if(backFacing.getAxis() != facing.getAxis() && isDifferentRope(state, level, pos, backFacing)) {
				return backFacing == facing.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
			}
		}
		return StairsShape.STRAIGHT;
	}

	private static boolean isDifferentRope(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		BlockState other = level.getBlockState(pos.relative(direction));
		return !isBlockRope(other)
				|| other.getValue(FACING) != state.getValue(FACING)
				|| other.getValue(HALF) != state.getValue(HALF);
	}

	public static boolean isBlockRope(BlockState state) {
		return state.getBlock() instanceof BlockShimenawa;
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		Direction facing = state.getValue(FACING);
		StairsShape shape = state.getValue(SHAPE);
		boolean flips = switch(mirror) {
			case LEFT_RIGHT -> facing.getAxis() == Direction.Axis.Z;
			case FRONT_BACK -> facing.getAxis() == Direction.Axis.X;
			default -> false;
		};
		if(!flips) {
			return super.mirror(state, mirror);
		}
		BlockState rotated = state.rotate(Rotation.CLOCKWISE_180);
		return switch(shape) {
			case OUTER_LEFT -> rotated.setValue(SHAPE, StairsShape.OUTER_RIGHT);
			case OUTER_RIGHT -> rotated.setValue(SHAPE, StairsShape.OUTER_LEFT);
			case INNER_RIGHT -> rotated.setValue(SHAPE, StairsShape.INNER_LEFT);
			case INNER_LEFT -> rotated.setValue(SHAPE, StairsShape.INNER_RIGHT);
			default -> rotated;
		};
	}
}
