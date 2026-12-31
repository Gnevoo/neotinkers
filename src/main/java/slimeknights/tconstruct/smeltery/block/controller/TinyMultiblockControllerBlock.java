package slimeknights.tconstruct.smeltery.block.controller;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.smeltery.block.entity.ITankBlockEntity;

public abstract class TinyMultiblockControllerBlock extends ControllerBlock {
  private static final Component NO_FUEL_TANK = TConstruct.makeTranslation("multiblock", "tiny.no_fuel_tank");

  protected TinyMultiblockControllerBlock(Properties builder) {
    super(builder);
  }


  /*
   * Fuel tank
   */

  /**
   * Checks if the given state is a valid melter fuel source
   * @param state  State instance
   * @return  True if its a valid fuel source
   */
  protected boolean isValidFuelSource(BlockState state) {
    return state.is(TinkerTags.Blocks.FUEL_TANKS);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return super.getStateForPlacement(context)
      .setValue(IN_STRUCTURE, isValidFuelSource(context.getLevel().getBlockState(context.getClickedPos().below())));
  }

  @Deprecated
  @Override
  public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
    if (direction == Direction.DOWN) {
      boolean hasFuel = isValidFuelSource(neighbor);
      state = state.setValue(IN_STRUCTURE, hasFuel);
      if (!hasFuel) {
        state = state.setValue(ACTIVE, false);
      }
    }
    return state;
  }

  //? if <1.20.5 {
  /*@Override
  public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
    if (hand == InteractionHand.MAIN_HAND) {
      return this.useWithoutItem(state, world, pos, player, hit);
    }
    return InteractionResult.PASS;
  }
  *///?}

  //? if >=1.20.5 {
  @Override
  //?}
  protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    if (FluidTransferHelper.interactWithTank(world, pos, player, InteractionHand.MAIN_HAND, hit)) {
      return InteractionResult.SUCCESS;
    }
    //? if >=1.20.5 {
    return super.useWithoutItem(state, world, pos, player, hit);
    //?} else {
    /*return super.use(state, world, pos, player, InteractionHand.MAIN_HAND, hit);
    *///?}
  }

  @Override
  protected boolean displayStatus(Player player, Level world, BlockPos pos, BlockState state) {
    if (!world.isClientSide && !state.getValue(IN_STRUCTURE)) {
      player.displayClientMessage(NO_FUEL_TANK, true);
    }
    return true;
  }

  /**
   * Updates the active state of the controller and of the heater below
   * @param level   Level instance
   * @param pos     Position of the controller
   * @param state   Current controller state
   * @param active  New active state
   */
  public static void setActiveWithHeater(Level level, BlockPos pos, BlockState state, boolean active) {
    if (setActive(level, pos, state, active)) {
      BlockPos down = pos.below();
      BlockState downState = level.getBlockState(down);
      if (downState.is(TinkerTags.Blocks.FUEL_TANKS) && downState.hasProperty(ACTIVE)) {
        setActive(level, down, downState, active);
      }
    }
  }


  /*
   * Display
   */

  @Deprecated
  @Override
  public float getShadeBrightness(BlockState state, BlockGetter worldIn, BlockPos pos) {
    return 1.0F;
  }

  @Override
  public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
    return true;
  }


  /*
   * Comparator
   */

  @Deprecated
  @Override
  public boolean hasAnalogOutputSignal(BlockState state) {
    return true;
  }

  @Deprecated
  @Override
  public int getAnalogOutputSignal(BlockState blockState, Level worldIn, BlockPos pos/*? if >=1.21.9 {*//*, net.minecraft.core.Direction direction*//*?}*/) {
    return ITankBlockEntity.getComparatorInputOverride(worldIn, pos);
  }

}
