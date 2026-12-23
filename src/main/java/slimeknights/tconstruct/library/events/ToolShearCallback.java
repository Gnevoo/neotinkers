package slimeknights.tconstruct.library.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Called when a kama or scythe tries to shear an entity */
@FunctionalInterface
public interface ToolShearCallback {
  Event<ToolShearCallback> EVENT = EventFactory.createArrayBacked(ToolShearCallback.class, listeners -> (stack, tool, level, player, target, fortune) -> {
    for (ToolShearCallback listener : listeners) {
      TriState result = listener.onShear(stack, tool, level, player, target, fortune);
      if (result != TriState.DEFAULT) {
        return result;
      }
    }
    return TriState.DEFAULT;
  });

  /**
   * Called when a kama or scythe tries to shear an entity
   * @param stack    Item stack being used
   * @param tool     Tool being used
   * @param level    Level the shear happens in
   * @param player   Player shearing
   * @param target   Entity being sheared
   * @param fortune  Fortune level to apply to the sheared entity
   * @return  {@link TriState#TRUE} if you handled the shearing yourself, {@link TriState#FALSE} if the entity cannot be sheared, or {@link TriState#DEFAULT} to pass to vanilla logic
   */
  TriState onShear(ItemStack stack, IToolStackView tool, Level level, Player player, Entity target, int fortune);
}
