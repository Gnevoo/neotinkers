package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AbstractGlassBlock;
import net.minecraft.world.level.block.state.BlockState;

// Glass that stops the light, as the game has since 1.17
public class TintedGlassBlock extends AbstractGlassBlock {
  public TintedGlassBlock(Properties properties) {
    super(properties);
  }

  @Override
  public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
    return false;
  }

  @Override
  public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
    return level.getMaxLightLevel();
  }
}
*///?}
