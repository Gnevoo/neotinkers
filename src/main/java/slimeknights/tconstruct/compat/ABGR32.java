package slimeknights.tconstruct.compat;

//? if <1.19.4 {
/*// Colors with blue and red swapped, as those of the images. The game has this class since 1.19.4
public final class ABGR32 {
  private ABGR32() {}

  public static int alpha(int color) {
    return color >>> 24;
  }

  public static int red(int color) {
    return color & 0xFF;
  }

  public static int green(int color) {
    return color >> 8 & 0xFF;
  }

  public static int blue(int color) {
    return color >> 16 & 0xFF;
  }

  public static int color(int alpha, int blue, int green, int red) {
    return alpha << 24 | blue << 16 | green << 8 | red;
  }
}
*///?}
