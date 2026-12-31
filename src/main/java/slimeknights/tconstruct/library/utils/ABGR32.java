package slimeknights.tconstruct.library.utils;

//? if >=1.21.2 {
/*/^* Colors in the order that images store them, vanilla has no methods for it since 1.21.2 ^/
public final class ABGR32 {
  private ABGR32() {}

  public static int alpha(int color) {
    return color >>> 24;
  }

  public static int blue(int color) {
    return color >> 16 & 255;
  }

  public static int green(int color) {
    return color >> 8 & 255;
  }

  public static int red(int color) {
    return color & 255;
  }

  /^* Creates a color of its parts ^/
  public static int color(int alpha, int blue, int green, int red) {
    return alpha << 24 | blue << 16 | green << 8 | red;
  }
}
*///?}
