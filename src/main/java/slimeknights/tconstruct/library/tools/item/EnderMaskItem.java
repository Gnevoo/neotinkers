package slimeknights.tconstruct.library.tools.item;

import net.minecraft.world.item.ItemStack;

/** Helmet that may prevent endermen from getting angry when looked at, as a carved pumpkin does */
public interface EnderMaskItem {
  /** Checks if the stack works as a mask when worn */
  boolean isEnderMask(ItemStack stack);
}
