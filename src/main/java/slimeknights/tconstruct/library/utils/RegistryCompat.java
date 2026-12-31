package slimeknights.tconstruct.library.utils;

//? if <1.21 {
/*import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;

import java.util.List;
import java.util.function.Consumer;

/^* Later methods of {@link RegistryEntryAddedCallback} ^/
public final class RegistryCompat {
  private RegistryCompat() {}

  /^* Runs the consumer for the entries in the registry, and for the ones that are added later ^/
  public static <T> void allEntries(Registry<T> registry, Consumer<Holder.Reference<T>> consumer) {
    RegistryEntryAddedCallback.event(registry).register((rawId, id, value) -> registry.getHolder(id).ifPresent(consumer));
    List.copyOf(registry.holders().toList()).forEach(consumer);
  }
}
*///?}
