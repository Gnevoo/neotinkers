package slimeknights.tconstruct.common.data;

import slimeknights.tconstruct.common.data.loot.BlockLootTableProvider;
import slimeknights.tconstruct.common.TinkerModule;
import net.minecraft.core.HolderLookup;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import slimeknights.tconstruct.common.data.AdvancementsProvider;
import slimeknights.tconstruct.common.data.ConfigurationDataProvider;
import slimeknights.tconstruct.common.data.DamageTypeProvider;
import slimeknights.tconstruct.common.data.advancement.FunctionProvider;
import slimeknights.tconstruct.common.data.loot.GlobalLootModifiersProvider;
import slimeknights.tconstruct.common.data.loot.LootTableInjectionProvider;
import slimeknights.tconstruct.common.data.loot.TConstructLootTableProvider;
import slimeknights.tconstruct.common.data.tags.BiomeTagProvider;
import slimeknights.tconstruct.common.data.tags.BlockEntityTypeTagProvider;
import slimeknights.tconstruct.common.data.tags.BlockTagProvider;
import slimeknights.tconstruct.common.data.tags.CreativeTabTagProvider;
import slimeknights.tconstruct.common.data.tags.DamageTypeTagProvider;
import slimeknights.tconstruct.common.data.tags.EnchantmentTagProvider;
import slimeknights.tconstruct.common.data.tags.EntityTypeTagProvider;
import slimeknights.tconstruct.common.data.tags.FluidTagProvider;
import slimeknights.tconstruct.common.data.tags.InstrumentTagProvider;
import slimeknights.tconstruct.common.data.tags.ItemTagProvider;
import slimeknights.tconstruct.common.data.tags.MenuTypeTagProvider;
import slimeknights.tconstruct.common.data.tags.PotionTagProvider;
import slimeknights.tconstruct.tools.data.material.TrimMaterialProvider;
import slimeknights.tconstruct.world.data.WorldgenProvider;
import slimeknights.tconstruct.TConstruct;

/** Generates our resources and data packs */
public class TinkerDataGenerator implements DataGeneratorEntrypoint {
  @Override
  public void buildRegistry(RegistrySetBuilder builder) {
    DamageTypeProvider.register(builder);
    WorldgenProvider.register(builder);
    TrimMaterialProvider.register(builder);
  }

  @Override
  public void onInitializeDataGenerator(FabricDataGenerator generator) {
    FabricDataGenerator.Pack pack = generator.createPack();
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new DatapackRegistryProvider(output, registries));

    // tags
    BlockTagProvider blockTags = pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new BlockTagProvider(output, registries));
    pack.addProvider((output, registries) -> new ItemTagProvider(output, registries, blockTags));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new FluidTagProvider(output, registries));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new EntityTypeTagProvider(output, registries));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new BlockEntityTypeTagProvider(output, registries));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new BiomeTagProvider(output, registries));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new EnchantmentTagProvider(output, registries));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new MenuTypeTagProvider(output, registries));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new PotionTagProvider(output, registries));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new CreativeTabTagProvider(output, registries));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new InstrumentTagProvider(output, registries));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new DamageTypeTagProvider(output, registries));

    // loot and advancements
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new AdvancementsProvider(output, registries));
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new BlockLootTableProvider(output, registries));
    pack.addProvider((FabricDataGenerator.Pack.Factory<TConstructLootTableProvider>) TConstructLootTableProvider::new);
    pack.addProvider((FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) -> new GlobalLootModifiersProvider(output, registries));
    pack.addProvider((FabricDataGenerator.Pack.Factory<LootTableInjectionProvider>) LootTableInjectionProvider::new);
    pack.addProvider((FabricDataGenerator.Pack.Factory<ConfigurationDataProvider>) ConfigurationDataProvider::new);
    pack.addProvider((FabricDataGenerator.Pack.Factory<FunctionProvider>) FunctionProvider::new);

    TinkerModule.generateAll(TConstruct.getModules(), pack);
  }
}
