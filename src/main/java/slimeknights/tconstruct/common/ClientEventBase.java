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
  //? if >=26.1 {
  /*/^* Color of a block, the world and position are null outside of the world ^/
  @FunctionalInterface
  public interface BlockColor {
    int getColor(net.minecraft.world.level.block.state.BlockState state, @javax.annotation.Nullable net.minecraft.client.renderer.block.BlockAndTintGetter world, @javax.annotation.Nullable net.minecraft.core.BlockPos pos, int index);
  }

  /^* Registers the color of the first tint index of the blocks ^/
  public static void registerBlockColor(BlockColor color, Block... blocks) {
    net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(java.util.List.of(new net.minecraft.client.color.block.BlockTintSource() {
      @Override
      public int color(net.minecraft.world.level.block.state.BlockState state) {
        return color.getColor(state, null, null, 0);
      }

      @Override
      public int colorInWorld(net.minecraft.world.level.block.state.BlockState state, net.minecraft.client.renderer.block.BlockAndTintGetter world, net.minecraft.core.BlockPos pos) {
        return color.getColor(state, world, pos, 0);
      }
    }), blocks);
  }

  /^* Gets the color of the block outside of the world ^/
  private static int getBlockColor(Block block, int index) {
    net.minecraft.client.color.block.BlockTintSource source = Minecraft.getInstance().getBlockColors().getTintSource(block.defaultBlockState(), index);
    return source == null ? -1 : source.color(block.defaultBlockState());
  }

  *///?}
  /**
   * Registers an item color for the given block whose color matches the block's color
   * @param block  Block to register
   */
  protected static void registerBlockItemColorAlias(Block block) {
    ColorProviderRegistry.ITEM.register((stack, index) -> /*? if >=26.1 {*//*getBlockColor(block, index)*//*?} else {*/Minecraft.getInstance().getBlockColors().getColor(block.defaultBlockState(), null, null, index)/*?}*/, block);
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
