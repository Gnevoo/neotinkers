package slimeknights.tconstruct.shared.block;

import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.common.TinkerTags;

public class WaxedPlatformBlock extends PlatformBlock {
  public WaxedPlatformBlock(Properties prop) {
    super(prop);
  }

  @Override
  protected boolean verticalConnect(BlockState state) {
    return state.is(TinkerTags.Blocks.COPPER_PLATFORMS);
  }
}
