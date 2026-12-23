package slimeknights.tconstruct.common.data;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Writes the entries of the datapack registries added in {@link TinkerDataGenerator#buildRegistry(net.minecraft.core.RegistrySetBuilder)} */
public class DatapackRegistryProvider extends FabricDynamicRegistryProvider {
  private static final List<ResourceKey<? extends Registry<?>>> REGISTRIES = List.of(
    Registries.DAMAGE_TYPE, Registries.TRIM_MATERIAL,
    Registries.CONFIGURED_FEATURE, Registries.PLACED_FEATURE, Registries.STRUCTURE, Registries.STRUCTURE_SET);

  public DatapackRegistryProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
    super(output, registries);
  }

  @Override
  protected void configure(HolderLookup.Provider registries, Entries entries) {
    for (ResourceKey<? extends Registry<?>> registry : REGISTRIES) {
      addAll(registries, entries, registry);
    }
  }

  /** Adds all our entries of a registry */
  @SuppressWarnings("unchecked")
  private static <T> void addAll(HolderLookup.Provider registries, Entries entries, ResourceKey<? extends Registry<?>> registry) {
    entries.addAll(registries.lookupOrThrow((ResourceKey<? extends Registry<T>>) registry));
  }

  @Override
  public String getName() {
    return "Tinkers' Construct datapack registries";
  }
}
