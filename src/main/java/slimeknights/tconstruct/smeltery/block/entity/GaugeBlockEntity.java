package slimeknights.tconstruct.smeltery.block.entity;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;

/** Block entity for obsidian gauges, providing the neighbor fluid storage for rendering */
public class GaugeBlockEntity extends BlockEntity {
  public GaugeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
    /*? if <1.17 {*//*super(type)*//*?} else {*/super(type, pos, state)/*?}*/;
  }

  public GaugeBlockEntity(BlockPos pos, BlockState state) {
    this(TinkerSmeltery.gauge.get(), pos, state);
  }

  /** Gets the neighbor fluid storage. Used mainly for rendering client side */
  public Storage<FluidVariant> getTank() {
    if (level == null) {
      return Storage.empty();
    }
    Direction side = getBlockState().getValue(BlockStateProperties.FACING);
    Storage<FluidVariant> neighbor = FluidStorage.SIDED.find(level, getBlockPos().relative(side.getOpposite()), side);
    return neighbor != null ? neighbor : Storage.empty();
  }
}
