package slimeknights.tconstruct.common.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import slimeknights.mantle.data.BuiltinRegistryTagProvider;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.tables.TinkerTables;

import java.util.concurrent.CompletableFuture;

public class CreativeTabTagProvider extends BuiltinRegistryTagProvider<CreativeModeTab> {
  public CreativeTabTagProvider(FabricDataOutput packOutput, CompletableFuture<Provider> lookupProvider) {
    super(packOutput, BuiltInRegistries.CREATIVE_MODE_TAB, lookupProvider);
  }

  @Override
  protected void addTags(Provider provider) {
    this.tag(TinkerTags.CreativeTabs.HIDDEN_IN_RECIPE_VIEWERS).add(TinkerTables.tabTables.get(), TinkerFluids.tabFluids.get());
  }
}
