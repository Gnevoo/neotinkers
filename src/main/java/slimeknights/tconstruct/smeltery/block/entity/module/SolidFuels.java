package slimeknights.tconstruct.smeltery.block.entity.module;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.level.ItemLike;

/** Helpers for items that burn in the heater */
public final class SolidFuels {
  private SolidFuels() {}

  /** Gets the time the item burns in ticks, 0 if it is not a fuel */
  public static int getBurnTime(ItemLike item) {
    Integer burnTime = FuelRegistry.INSTANCE.get(item);
    return burnTime == null ? 0 : burnTime;
  }
}
