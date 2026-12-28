package slimeknights.tconstruct.library.events.teleport;

import net.minecraft.world.entity.Entity;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;

/**
 * Event fired when an entity teleports via {@link slimeknights.tconstruct.tools.modules.armor.EnderclearanceModule}
 * @deprecated replacing with {@link ModifierTeleportEvent} in the future.
 */
@SuppressWarnings("DeprecatedIsStillUsed")
@Deprecated
public class EnderclearanceTeleportEvent extends ModifierTeleportEvent {
  public EnderclearanceTeleportEvent(Entity entity, double targetX, double targetY, double targetZ, ModifierEntry modifier) {
    super(entity, targetX, targetY, targetZ, modifier);
  }
}
