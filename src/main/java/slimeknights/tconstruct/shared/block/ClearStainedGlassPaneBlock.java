package slimeknights.tconstruct.shared.block;

import net.minecraft.world.item.DyeColor;
import slimeknights.tconstruct.library.utils.BeaconTintBlock;
import slimeknights.tconstruct.shared.block.ClearStainedGlassBlock.GlassColor;


import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ClearStainedGlassPaneBlock extends ClearGlassPaneBlock implements BeaconTintBlock {

  private final GlassColor glassColor;
  public ClearStainedGlassPaneBlock(Properties builder, GlassColor glassColor) {
    super(builder);
    this.glassColor = glassColor;
  }

  //? if >=26.4 {
  /*@Override
  public int getColor() {
    return getBeaconColor();
  }
  *///?} else {
  @Override
  public DyeColor getColor() {
    return this.glassColor.getDye();
  }
  //?}

  @Override
  public int getBeaconColor() {
    return 0xFF000000 | this.glassColor.getColor();
  }
}
