package slimeknights.tconstruct.library.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

/** Runs on both sides when the modifier manager reloads */
@FunctionalInterface
public interface ModifiersLoadedCallback {
  Event<ModifiersLoadedCallback> EVENT = EventFactory.createArrayBacked(ModifiersLoadedCallback.class, listeners -> () -> {
    for (ModifiersLoadedCallback listener : listeners) {
      listener.onModifiersLoaded();
    }
  });

  /** Called on both sides when modifiers reload */
  void onModifiersLoaded();
}
