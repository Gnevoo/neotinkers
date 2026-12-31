package slimeknights.tconstruct.library.utils;

//? if >=1.20.5 {
import net.fabricmc.fabric.api.tag.convention.v2.TagUtil;
//?}
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

/** Conventional tags for the items of each dye color, includes the dyes from other mods */
public final class DyeTags {
  private static final Map<DyeColor,TagKey<Item>> TAGS = new EnumMap<>(DyeColor.class);
  static {
    for (DyeColor color : DyeColor.values()) {
      TAGS.put(color, TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(/*? if >=1.20.5 {*/TagUtil.C_TAG_NAMESPACE/*?} else {*//*"c"*//*?}*/, "dyes/" + color.getSerializedName())));
    }
  }

  private DyeTags() {}

  /** Gets the tag with all dyes of the color */
  public static TagKey<Item> get(DyeColor color) {
    return TAGS.get(color);
  }

  /** Gets the color of the dye, null if the stack is not a dye */
  @Nullable
  public static DyeColor getColor(ItemStack stack) {
    //? if >=26.1 {
    /*DyeColor color = stack.get(net.minecraft.core.component.DataComponents.DYE);
    if (color != null) {
      return color;
    }
    *///?} else {
    if (stack.getItem() instanceof DyeItem dye) {
      return dye.getDyeColor();
    }
    //?}
    for (Map.Entry<DyeColor,TagKey<Item>> entry : TAGS.entrySet()) {
      if (stack.is(entry.getValue())) {
        return entry.getKey();
      }
    }
    return null;
  }
}
