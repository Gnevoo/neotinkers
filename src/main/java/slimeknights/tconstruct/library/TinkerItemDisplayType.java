package slimeknights.tconstruct.library;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Locale;

/**
 * Displays that we add to {@link net.minecraft.world.item.ItemDisplayContext}.
 * Read while that enum initializes, so this class must not use it. Everything else should use {@link TinkerItemDisplays}.
 */
@Getter
@RequiredArgsConstructor
public enum TinkerItemDisplayType {
  MELTER(false),
  TABLE(false),
  CASTING_TABLE(true),
  CASTING_BASIN(false),
  FLUID_CANNON(true),
  THROWN(true);

  /** If true, models that do not define this display use the one for item frames, otherwise they are not transformed */
  private final boolean fallbackToFixed;

  /** Name of the display in models */
  public String getSerializedName() {
    return "tconstruct:" + name().toLowerCase(Locale.ROOT);
  }

  /** Name of the constant in {@link net.minecraft.world.item.ItemDisplayContext} */
  public String getConstantName() {
    //? if <1.19.4 {
    /*// the displays have no other name there, Mantle reads it from the constant
    return "TCONSTRUCT:" + name();
    *///?} else {
    return "TCONSTRUCT_" + name();
    //?}
  }
}
