package slimeknights.tconstruct.compat;

//? if <1.18.2 {
/*import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import slimeknights.mantle.compat.tag.TagKey;

// The common tags that our code uses, which the Fabric API has since 1.18.2
public final class ConventionalItemTags {
  private ConventionalItemTags() {}

  public static final TagKey<Item> DYES = tag("dyes");

  private static TagKey<Item> tag(String name) {
    return TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("c", name));
  }
}
*///?}
