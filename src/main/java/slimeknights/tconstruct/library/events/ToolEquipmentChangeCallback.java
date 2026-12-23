package slimeknights.tconstruct.library.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import slimeknights.tconstruct.library.tools.context.EquipmentChangeContext;

/** Called at the end of {@link EquipmentChangeContext}, with parsed Tinker Tools for all armor, on both the server and the client */
@FunctionalInterface
public interface ToolEquipmentChangeCallback {
  Event<ToolEquipmentChangeCallback> EVENT = EventFactory.createArrayBacked(ToolEquipmentChangeCallback.class, listeners -> context -> {
    for (ToolEquipmentChangeCallback listener : listeners) {
      listener.onEquipmentChange(context);
    }
  });

  /**
   * Called when the equipment of an entity changed
   * @param context  Equipment change context, with parsed Tinker Tools for all armor
   */
  void onEquipmentChange(EquipmentChangeContext context);
}
