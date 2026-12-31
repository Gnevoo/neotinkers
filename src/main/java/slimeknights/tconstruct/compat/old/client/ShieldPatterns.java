package slimeknights.tconstruct.compat.old.client;

//? if <1.17 {
/*import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.entity.BannerPattern;

import java.util.EnumMap;
import java.util.Map;

// Textures of the patterns in the shields
public final class ShieldPatterns {
  private ShieldPatterns() {}

  public static final Map<BannerPattern,Material> MATERIALS = new EnumMap<>(BannerPattern.class);
  static {
    for (BannerPattern pattern : BannerPattern.values()) {
      MATERIALS.put(pattern, new Material(Sheets.SHIELD_SHEET, pattern.location(false)));
    }
  }
}
*///?}
