package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

// Methods that the inventory has since 1.17
public interface OldInventory {
  private Inventory self() {
    return (Inventory) this;
  }
  default void placeItemBackInInventory(ItemStack stack) {
    self().placeItemBackInInventory(self().player.level, stack);
  }
}
*///?}
