package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

// The part that we use of the class that the game has since 1.17
public final class BuddingAmethystBlock {
  private BuddingAmethystBlock() {}

  public static boolean canClusterGrowAtState(BlockState state) {
    return state.isAir() || state.getBlock() == Blocks.WATER && state.getFluidState().getType() == Fluids.WATER;
  }
}
*///?}
