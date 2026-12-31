package slimeknights.tconstruct.smeltery.block.controller;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.util.BlockEntityHelper;
import slimeknights.tconstruct.library.utils.Util;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.entity.controller.AlloyerBlockEntity;

import javax.annotation.Nullable;

public class AlloyerBlock extends TinyMultiblockControllerBlock {
  public AlloyerBlock(Properties builder) {
    super(builder);
  }

  @Nullable
  @Override
  public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
    return new AlloyerBlockEntity(pPos, pState);
  }

  @Nullable
  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> wanted) {
    return pLevel.isClientSide ? null : BlockEntityHelper.castTicker(wanted, TinkerSmeltery.alloyer.get(), AlloyerBlockEntity.SERVER_TICKER);
  }

  @Override
  public void neighborChanged(BlockState state, Level world, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {
    //? if >=1.21.2 {
    /*// the neighbor that changed is not known, so refresh them all
    if (world.getBlockEntity(pos) instanceof AlloyerBlockEntity te) {
      for (Direction side : Direction.values()) {
        te.neighborChanged(side);
      }
    }
    *///?} else {
    Direction direction = Util.directionFromOffset(pos, fromPos);
    if (direction != Direction.DOWN && world.getBlockEntity(pos) instanceof AlloyerBlockEntity te) {
      te.neighborChanged(direction);
    }
    //?}
  }

  @Override
  public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource rand) {
    spawnFrontFire(world, state, pos, rand, 0, 4, ParticleTypes.SOUL_FIRE_FLAME);
  }
}
