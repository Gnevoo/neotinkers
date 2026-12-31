package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

// Methods that the slots have since 1.17
public interface OldSlot {
  private Slot self() {
    return (Slot) this;
  }
  default boolean allowModification(Player player) {
    return self().mayPickup(player) && self().mayPlace(self().getItem());
  }
}
*///?}
