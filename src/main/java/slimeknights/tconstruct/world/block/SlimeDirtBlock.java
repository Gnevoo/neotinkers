package slimeknights.tconstruct.world.block;

import net.minecraft.world.level.block.Block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** Dirt that supports any plant, see {@link slimeknights.tconstruct.mixin.BushBlockMixin} */
public class SlimeDirtBlock extends Block {

  public SlimeDirtBlock(Properties properties) {
    super(properties);
  }
}
