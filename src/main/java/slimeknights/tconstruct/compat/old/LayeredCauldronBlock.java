package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

// The cauldrons with water were the same block as the empty ones
public final class LayeredCauldronBlock {
  private LayeredCauldronBlock() {}

  public static final IntegerProperty LEVEL = CauldronBlock.LEVEL;

  public static void lowerFillLevel(BlockState state, Level level, BlockPos pos) {
    ((CauldronBlock) state.getBlock()).setWaterLevel(level, pos, state, state.getValue(LEVEL) - 1);
  }
}
*///?}
