package slimeknights.tconstruct.common.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.alchemy.Potion;
import slimeknights.mantle.data.BuiltinRegistryTagProvider;
import slimeknights.tconstruct.common.TinkerTags;

import java.util.concurrent.CompletableFuture;

public class PotionTagProvider extends BuiltinRegistryTagProvider<Potion> {
  @SuppressWarnings("deprecation")
  public PotionTagProvider(FabricDataOutput packOutput, CompletableFuture<Provider> lookupProvider) {
    super(packOutput, BuiltInRegistries.POTION, lookupProvider);
  }

  @Override
  protected void addTags(Provider provider) {
    tag(TinkerTags.Potions.HIDDEN_FLUID).addOptional(TinkerTags.HIDDEN_FROM_RECIPE_VIEWERS);
  }

  @Override
  public String getName() {
    return "Neo Tinkers' Potion Tags";
  }
}
