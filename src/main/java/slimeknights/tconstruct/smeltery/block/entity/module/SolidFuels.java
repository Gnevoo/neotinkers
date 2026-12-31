package slimeknights.tconstruct.smeltery.block.entity.module;

//? if <1.21.2
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/** Helpers for items that burn in the heater */
public final class SolidFuels {
  private SolidFuels() {}

  /** Gets the time the item burns in ticks, 0 if it is not a fuel. The level is needed since Minecraft 1.21.2 */
  public static int getBurnTime(ItemLike item, @Nullable Level level) {
    //? if >=1.21.2 {
    /*return level == null ? 0 : level.fuelValues().burnDuration(new net.minecraft.world.item.ItemStack(item));
    *///?} else {
    Integer burnTime = FuelRegistry.INSTANCE.get(item);
    return burnTime == null ? 0 : burnTime;
    //?}
  }
}
