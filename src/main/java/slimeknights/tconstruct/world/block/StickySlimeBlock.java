package slimeknights.tconstruct.world.block;

import slimeknights.tconstruct.library.utils.StickyBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SlimeBlock;

import java.util.function.BiPredicate;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class StickySlimeBlock extends SlimeBlock implements StickyBlock {

  private final BiPredicate<BlockState, BlockState> stickyPredicate;
  public StickySlimeBlock(Properties properties, BiPredicate<BlockState, BlockState> stickyPredicate) {
    super(properties);
    this.stickyPredicate = stickyPredicate;
  }

  @Override
  public boolean canStickTo(BlockState state, BlockState other) {
    return stickyPredicate.test(state, other);
  }
}
