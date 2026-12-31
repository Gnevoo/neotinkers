package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

// Methods that the menus have since 1.17
public interface OldMenu {
  private AbstractContainerMenu self() {
    return (AbstractContainerMenu) this;
  }
  // the player had the stack at the cursor
  private Inventory inventory() {
    for (Slot slot : self().slots) {
      if (slot.container instanceof Inventory inventory) {
        return inventory;
      }
    }
    return null;
  }

  default ItemStack getCarried() {
    Inventory inventory = inventory();
    return inventory == null ? ItemStack.EMPTY : inventory.getCarried();
  }

  default void setCarried(ItemStack stack) {
    Inventory inventory = inventory();
    if (inventory != null) {
      inventory.setCarried(stack);
    }
  }

  default void suppressRemoteUpdates() {}

  default void resumeRemoteUpdates() {}
}
*///?}
