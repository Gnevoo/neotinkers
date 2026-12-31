package slimeknights.tconstruct.world.block;

import net.minecraft.core.Direction;
//? if >=1.19 {
import net.minecraft.world.level.block.MangroveRootsBlock;
//?} else {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
*///?}
import net.minecraft.world.level.block.state.BlockState;

//? if >=1.19 {
public class SlimeRootsBlock extends MangroveRootsBlock {
  public SlimeRootsBlock(Properties props) {
    super(props);
  }

  @Override
  public boolean skipRendering(BlockState state, BlockState neighbor, Direction side) {
    return neighbor.is(this) && side.getAxis() == Direction.Axis.Y;
  }
}
//?} else {
/*// vanilla has no mangrove roots before 1.19, so replicate MangroveRootsBlock with our own waterlogged property
public class SlimeRootsBlock extends Block implements SimpleWaterloggedBlock {
  public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

  public SlimeRootsBlock(Properties props) {
    super(props);
    this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, Boolean.FALSE));
  }

  @Override
  public boolean skipRendering(BlockState state, BlockState neighbor, Direction side) {
    return neighbor.is(this) && side.getAxis() == Direction.Axis.Y;
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
    boolean flag = fluidstate.getType() == Fluids.WATER;
    return super.getStateForPlacement(context).setValue(WATERLOGGED, flag);
  }

  @Override
  public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
    if (state.getValue(WATERLOGGED)) {
      level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
    }
    return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
  }

  @SuppressWarnings("deprecation")
  @Override
  public FluidState getFluidState(BlockState state) {
    return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
    builder.add(WATERLOGGED);
  }
}
*///?}
