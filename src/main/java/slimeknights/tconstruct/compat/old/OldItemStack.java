package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.compat.tag.TagKey;

// Methods that the stacks have since 1.17
public interface OldItemStack {
  private ItemStack self() {
    return (ItemStack) this;
  }
  default boolean is(Item item) {
    return self().getItem() == item;
  }

  default boolean is(TagKey<Item> tag) {
    return tag.contains(self().getItem());
  }
}
*///?}
