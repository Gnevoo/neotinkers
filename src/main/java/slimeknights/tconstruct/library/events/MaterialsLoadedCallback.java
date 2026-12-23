package slimeknights.tconstruct.library.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

/** Runs on both sides when the material registry reloads */
@FunctionalInterface
public interface MaterialsLoadedCallback {
  Event<MaterialsLoadedCallback> EVENT = EventFactory.createArrayBacked(MaterialsLoadedCallback.class, listeners -> () -> {
    for (MaterialsLoadedCallback listener : listeners) {
      listener.onMaterialsLoaded();
    }
  });

  /** Called on both sides when the material registry reloads */
  void onMaterialsLoaded();
}
