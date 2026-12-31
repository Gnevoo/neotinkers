package slimeknights.tconstruct.smeltery.block.component;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public class SearedTintedGlassBlock extends SearedGlassBlock {
  public SearedTintedGlassBlock(Properties properties) {
    super(properties);
  }

  //? if >=26.1 {
  /*@Override
  public boolean propagatesSkylightDown(BlockState state) {
    return false;
  }

  @Override
  protected int getLightDampening(BlockState state) {
    return 15;
  }
  *///?} else {
  @Override
  public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
    return false;
  }

  @Override
  public int getLightBlock(BlockState state/*? if <1.21.2 {*/, BlockGetter world, BlockPos pos/*?}*/) {
    return /*? if >=1.21.2 {*//*15*//*?} else {*/world.getMaxLightLevel()/*?}*/;
  }
  //?}
}
