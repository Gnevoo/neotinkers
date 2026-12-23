package slimeknights.tconstruct.common.data.tags;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.Instruments;
import slimeknights.tconstruct.common.TinkerTags;

import java.util.concurrent.CompletableFuture;

public class InstrumentTagProvider extends FabricTagProvider<Instrument> {
  public InstrumentTagProvider(FabricDataOutput output, CompletableFuture<Provider> provider) {
    super(output, Registries.INSTRUMENT, provider);
  }

  @Override
  protected void addTags(Provider pProvider) {
    this.getOrCreateTagBuilder(TinkerTags.Instruments.VARIANT_HORNS).add(
      Instruments.PONDER_GOAT_HORN, Instruments.SING_GOAT_HORN, Instruments.SEEK_GOAT_HORN, Instruments.FEEL_GOAT_HORN,
      Instruments.ADMIRE_GOAT_HORN, Instruments.CALL_GOAT_HORN, Instruments.YEARN_GOAT_HORN, Instruments.DREAM_GOAT_HORN
    );
  }
}
