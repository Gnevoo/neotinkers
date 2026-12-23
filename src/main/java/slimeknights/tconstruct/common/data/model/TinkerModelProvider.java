package slimeknights.tconstruct.common.data.model;

import net.minecraft.world.level.block.Block;
import com.google.gson.JsonElement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.models.blockstates.BlockStateGenerator;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.data.GenericDataProvider;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Generates the Tinkers block states and models written by {@link TinkerBlockStateProvider} and {@link TinkerItemModelProvider}.
 * Unlike vanilla's model provider, it writes only the files it is asked for, as most of our blocks have hand written block states.
 */
public class TinkerModelProvider implements DataProvider {
  private final PackOutput.PathProvider blockStatePathProvider;
  private final PackOutput.PathProvider modelPathProvider;

  public TinkerModelProvider(PackOutput output) {
    this.blockStatePathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "blockstates");
    this.modelPathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models");
  }

  @Override
  public CompletableFuture<?> run(CachedOutput cache) {
    Map<ResourceLocation,Supplier<JsonElement>> models = new HashMap<>();
    Map<Block,BlockStateGenerator> blockStates = new HashMap<>();
    BiConsumer<ResourceLocation,Supplier<JsonElement>> modelOutput = (id, json) -> {
      if (models.put(id, json) != null) {
        throw new IllegalStateException("Duplicate model definition for " + id);
      }
    };
    Consumer<BlockStateGenerator> blockStateOutput = generator -> {
      if (blockStates.put(generator.getBlock(), generator) != null) {
        throw new IllegalStateException("Duplicate blockstate definition for " + generator.getBlock());
      }
    };
    new TinkerBlockStateProvider(blockStateOutput, modelOutput).registerStatesAndModels();
    new TinkerItemModelProvider(modelOutput).registerModels();
    return CompletableFuture.allOf(
      GenericDataProvider.allOf(blockStates.entrySet().stream().map(entry ->
        DataProvider.saveStable(cache, entry.getValue().get(), this.blockStatePathProvider.json(BuiltInRegistries.BLOCK.getKey(entry.getKey()))))),
      GenericDataProvider.allOf(models.entrySet().stream().map(entry ->
        DataProvider.saveStable(cache, entry.getValue().get(), this.modelPathProvider.json(entry.getKey())))));
  }

  @Override
  public String getName() {
    return "Tinkers Model Provider";
  }
}
