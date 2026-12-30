package slimeknights.tconstruct.smeltery.block.component;

import slimeknights.tconstruct.library.utils.PathTypeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathType;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryComponentBlockEntity;

import javax.annotation.Nullable;

public class SearedBlock extends Block implements EntityBlock, PathTypeBlock {
  public static final BooleanProperty IN_STRUCTURE = BooleanProperty.create("in_structure");
  public static final StateArgumentPredicate<EntityType<?>> VALID_SPAWN = (s, r, p, e) -> !s.hasProperty(SearedBlock.IN_STRUCTURE) || !s.getValue(SearedBlock.IN_STRUCTURE);

  protected final boolean requiredBlockEntity;
  public SearedBlock(Properties properties, boolean requiredBlockEntity) {
    super(properties);
    this.requiredBlockEntity = requiredBlockEntity;
    this.registerDefaultState(this.defaultBlockState().setValue(IN_STRUCTURE, false));
  }

  @Override
  protected void createBlockStateDefinition(Builder<Block,BlockState> builder) {
    builder.add(IN_STRUCTURE);
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    if (requiredBlockEntity || state.getValue(IN_STRUCTURE)) {
      return new SmelteryComponentBlockEntity(pos, state);
    }
    return null;
  }

  //? if >=1.21.5 {
  /*@Override
  public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean isMoving) {
    // 1.21.5: block entities are only removed when the block changes, so drop it here when a plain block no longer needs one
    if (!requiredBlockEntity && !state.getValue(IN_STRUCTURE)) {
      world.removeBlockEntity(pos);
    }
  }
  *///?} else {
  @Override
  @Deprecated
  public void onRemove(BlockState oldState, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
    if (requiredBlockEntity || oldState.getValue(IN_STRUCTURE)) {
      // if the block is unchanged, remove the block entity if we no longer have one
      if (newState.is(this)) {
        if (!requiredBlockEntity && !newState.getValue(IN_STRUCTURE)) {
          world.removeBlockEntity(pos);
        }
      } else {
        // block changed, tell the master then ditch the block entity
        if (world.getBlockEntity(pos) instanceof SmelteryComponentBlockEntity te) {
          te.notifyMasterOfChange(pos, newState);
        }
        world.removeBlockEntity(pos);
      }
    }
  }
  //?}

  @Override
  public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
    SmelteryComponentBlockEntity.updateNeighbors(world, pos, state);
  }

  @Override
  @Deprecated
  public boolean triggerEvent(BlockState state, Level worldIn, BlockPos pos, int id, int param) {
    super.triggerEvent(state, worldIn, pos, id, param);
    BlockEntity be = worldIn.getBlockEntity(pos);
    return be != null && be.triggerEvent(id, param);
  }

  @Nullable
  @Override
  public PathType getPathType(BlockState state) {
    return state.getValue(IN_STRUCTURE) ? PathType.DAMAGE_FIRE : null;
  }
}
