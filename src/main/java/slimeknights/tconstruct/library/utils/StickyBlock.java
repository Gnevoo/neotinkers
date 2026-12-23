package slimeknights.tconstruct.library.utils;

import net.minecraft.world.level.block.state.BlockState;

/** Block that decides which blocks it drags along when a piston moves it. Vanilla only does this for slime and honey blocks. */
public interface StickyBlock {
  /** If true, the block drags its neighbors along. If false, it can only be dragged by other sticky blocks. */
  default boolean isSticky(BlockState state) {
    return true;
  }

  /** Checks if this block accepts sticking to the other block. Both blocks must accept to move together. */
  boolean canStickTo(BlockState state, BlockState other);
}
