package slimeknights.tconstruct.library.events.teleport;

import net.minecraft.world.entity.Entity;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;

/**
 * Event fired when an entity teleports using {@link slimeknights.tconstruct.tools.modifiers.traits.general.EnderportingModifier}
 * @deprecated replacing with {@link ModifierTeleportEvent} in the future.
 */
@SuppressWarnings("DeprecatedIsStillUsed")
@Deprecated
public class EnderportingTeleportEvent extends ModifierTeleportEvent {
  public EnderportingTeleportEvent(Entity entity, double targetX, double targetY, double targetZ, ModifierEntry modifier) {
    super(entity, targetX, targetY, targetZ, modifier);
  }
}
