package slimeknights.tconstruct.smeltery.block.controller;

import slimeknights.tconstruct.library.utils.PathTypeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathType;
import slimeknights.mantle.block.InventoryBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedBlock;

import javax.annotation.Nullable;

/** Shared logic for all multiblock structure controllers */
public abstract class ControllerBlock extends InventoryBlock implements PathTypeBlock {
  public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
  public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
  public static final BooleanProperty IN_STRUCTURE = SearedBlock.IN_STRUCTURE;
  protected ControllerBlock(Properties builder) {
    super(builder);
    this.registerDefaultState(this.defaultBlockState().setValue(ACTIVE, false).setValue(IN_STRUCTURE, false));
  }


  /*
   * Block state
   */

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING, ACTIVE, IN_STRUCTURE);
  }

  @Nullable
  @Override
  public PathType getPathType(BlockState state) {
    return state.getValue(IN_STRUCTURE) ? PathType.DAMAGE_FIRE : null;
  }


  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
  }

  @Deprecated
  @Override
  public BlockState rotate(BlockState state, Rotation rotation) {
    return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
  }

  @Deprecated
  @Override
  public BlockState mirror(BlockState state, Mirror mirror) {
    return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
  }

  /**
   * Updates the active state of the given block
   * @param level   Level instance
   * @param pos     Position of the block
   * @param state   Current state, must have the active property
   * @param active  New active state
   * @return  True if the state changed
   */
  public static boolean setActive(Level level, BlockPos pos, BlockState state, boolean active) {
    if (state.getValue(ACTIVE) == active) {
      return false;
    }
    level.setBlockAndUpdate(pos, state.setValue(ACTIVE, active));
    return true;
  }


  /*
   * Tile Entity interaction
   */

  /** @return True if the GUI can be opened */
  protected boolean canOpenGui(BlockState state) {
    return state.getValue(IN_STRUCTURE);
  }

  /** Displays the multiblock's status, typically an error that it cannot form */
  protected boolean displayStatus(Player player, Level world, BlockPos pos, BlockState state) {
    return false;
  }

  @Override
  protected boolean openGui(Player player, Level world, BlockPos pos) {
    BlockState state = world.getBlockState(pos);
    if (state.getBlock() == this) {
      if (canOpenGui(state)) {
        return super.openGui(player, world, pos);
      } else {
        return displayStatus(player, world, pos, state);
      }
    }
    return false;
  }


  /*
   * Particles
   */

  /**
   * Spawns fire particles at a random spot on the front of the block if its active
   * @param world      World instance
   * @param state      Block state
   * @param pos        Block position
   * @param rand       Random instance
   * @param minHeight  Lowest spot for the particle, in pixels
   * @param maxHeight  Highest spot for the particle, in pixels
   * @param particle   Particle to draw
   */
  protected void spawnFrontFire(Level world, BlockState state, BlockPos pos, RandomSource rand, float minHeight, float maxHeight, ParticleOptions particle) {
    if (state.getValue(ACTIVE)) {
      double y = pos.getY() + (minHeight + rand.nextFloat() * (maxHeight - minHeight)) / 16F;
      double side = rand.nextDouble() * 0.6D - 0.3D;
      spawnFireParticles(world, state, pos.getX() + 0.5D, y, pos.getZ() + 0.5D, 0.52D, side, particle);
    }
  }

  /**
   * Spawns fire particles at the given location
   * @param world     World instance
   * @param state     Block state
   * @param x         Block X position
   * @param y         Block Y position
   * @param z         Block Z position
   * @param front     Block front
   * @param side      Block side offset
   * @param particle  Particle to draw
   */
  protected void spawnFireParticles(LevelAccessor world, BlockState state, double x, double y, double z, double front, double side, ParticleOptions particle) {
    switch (state.getValue(FACING)) {
      case WEST -> {
        world.addParticle(ParticleTypes.SMOKE, x - front, y, z + side, 0.0D, 0.0D, 0.0D);
        world.addParticle(particle, x - front, y, z + side, 0.0D, 0.0D, 0.0D);
      }
      case EAST -> {
        world.addParticle(ParticleTypes.SMOKE, x + front, y, z + side, 0.0D, 0.0D, 0.0D);
        world.addParticle(particle, x + front, y, z + side, 0.0D, 0.0D, 0.0D);
      }
      case NORTH -> {
        world.addParticle(ParticleTypes.SMOKE, x + side, y, z - front, 0.0D, 0.0D, 0.0D);
        world.addParticle(particle, x + side, y, z - front, 0.0D, 0.0D, 0.0D);
      }
      case SOUTH -> {
        world.addParticle(ParticleTypes.SMOKE, x + side, y, z + front, 0.0D, 0.0D, 0.0D);
        world.addParticle(particle, x + side, y, z + front, 0.0D, 0.0D, 0.0D);
      }
    }
  }
}
