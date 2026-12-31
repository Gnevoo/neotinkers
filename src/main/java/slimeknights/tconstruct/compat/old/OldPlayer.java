package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

// Methods that the player has since 1.17
public interface OldPlayer {
  private Player self() {
    return (Player) this;
  }
  default Inventory getInventory() {
    return self().inventory;
  }

  default Abilities getAbilities() {
    return self().abilities;
  }

  default boolean isScoping() {
    return false;
  }
}
*///?}
