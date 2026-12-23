package slimeknights.tconstruct.library.tools.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Item with its own logic to attack entities */
public interface EntityAttackItem {
  /**
   * Called on both sides when a player attacks an entity with the item in the main hand
   * @return  True to skip the vanilla attack
   */
  boolean onLeftClickEntity(ItemStack stack, Player player, Entity target);
}
