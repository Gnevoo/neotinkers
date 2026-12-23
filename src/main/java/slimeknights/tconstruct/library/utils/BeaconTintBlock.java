package slimeknights.tconstruct.library.utils;

import net.minecraft.world.level.block.BeaconBeamBlock;

/** Block that tints the beacon beam with any color, vanilla is limited to the dye colors */
public interface BeaconTintBlock extends BeaconBeamBlock {
  /** Color for the beam in ARGB */
  int getBeaconColor();
}
