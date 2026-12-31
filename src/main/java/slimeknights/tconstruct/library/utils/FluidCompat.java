package slimeknights.tconstruct.library.utils;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;

/** Helpers for the changes to fluids in newer versions of Minecraft */
public final class FluidCompat {
  private FluidCompat() {}

  /** Gets the bucket of a fluid, air if it has none */
  public static Item getBucket(Fluid fluid) {
    //? if >=26.4 {
    /*return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(fluid.getBucket());
    *///?} else {
    return fluid.getBucket();
    //?}
  }
}
