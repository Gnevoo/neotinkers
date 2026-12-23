package slimeknights.tconstruct.common;

import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.registration.object.EnumObject;

import java.util.function.Supplier;

/**
 * Contains helpers to use for registering client events
 */
public abstract class ClientEventBase {
  /**
   * Registers an item color for the given block whose color matches the block's color
   * @param block  Block to register
   */
  protected static void registerBlockItemColorAlias(Block block) {
    ColorProviderRegistry.ITEM.register((stack, index) -> Minecraft.getInstance().getBlockColors().getColor(block.defaultBlockState(), null, null, index), block);
  }

  /**
   * Registers an item color for the given block whose color matches the block's color
   * @param block  Block to register
   */
  protected static void registerBlockItemColorAlias(Supplier<? extends Block> block) {
    registerBlockItemColorAlias(block.get());
  }

  /**
   * Registers item colors for all blocks in the given instance whose colors match the blocks' colors
   * @param blocks  EnumBlock instance
   */
  protected static <B extends Block> void registerBlockItemColorAlias(EnumObject<?,B> blocks) {
    for (B block : blocks.values()) {
      registerBlockItemColorAlias(block);
    }
  }
}
