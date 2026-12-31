package slimeknights.tconstruct.compat;

//? if <1.18.2 {
/*import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.structure.v1.FabricStructureBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome.BiomeCategory;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
/^? if >=1.17 <1.18 {^//^import net.minecraft.world.level.levelgen.VerticalAnchor;^//^?}^/
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.world.worldgen.islands.IslandStructure;
import slimeknights.tconstruct.world.worldgen.islands.IslandStructure.Variant;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

// Before 1.18.2 new worlds only have the features and structures that are in the code of the mods.
// Ours come from the same files as in later versions, and the places of the ores and geodes are here
public final class OldWorldgen {
  private static final Map<ResourceLocation,IslandStructure.Config> ISLANDS = new HashMap<>();
  private static final java.util.List<IslandStructure> STRUCTURES = new java.util.ArrayList<>();

  private OldWorldgen() {}

  @Nullable
  public static IslandStructure.Config getIsland(@Nullable ResourceLocation id) {
    return ISLANDS.get(id);
  }

  public static Iterable<IslandStructure> getStructures() {
    return STRUCTURES;
  }

  public static void init() {
    load("feature", ConfiguredFeature.DIRECT_CODEC).forEach((id, feature) -> Registry.register(BuiltinRegistries.CONFIGURED_FEATURE, id, feature));
    ISLANDS.putAll(load("island", IslandStructure.Config.CODEC));

    /^? if <1.17 {^//^place("copper_ore", range("copper_ore", 40, 99).squared().count(20));
    place("cobalt_ore_small", range("cobalt_ore_small", 8, 119).squared().count(5));
    place("cobalt_ore_large", feature("cobalt_ore_large").decorated(net.minecraft.world.level.levelgen.placement.FeatureDecorator.DEPTH_AVERAGE
      .configured(new net.minecraft.world.level.levelgen.placement.DepthAverageConfigation(20, 13))).squared().count(3));
    place("earth_geode", range("earth_geode", 6, 54).squared().chance(256));
    place("sky_geode", range("sky_geode", 16, 54).squared().chance(128));
    place("ichor_geode", range("ichor_geode", 79, 111).squared().chance(52));
    place("ender_geode", range("ender_geode", 16, 64).squared().chance(256));
    ^//^?} elif >=1.18 {^/
    // the same files as in later versions
    readFiles("placed", (id, json) -> {
      ConfiguredFeature<?,?> feature = feature(net.minecraft.util.GsonHelper.getAsString(json.getAsJsonObject(), "feature").replace(TConstruct.MOD_ID + ":", ""));
      var placement = parse(net.minecraft.world.level.levelgen.placement.PlacementModifier.CODEC.listOf(), id, json.getAsJsonObject().get("placement"));
      Registry.register(BuiltinRegistries.PLACED_FEATURE, id, new net.minecraft.world.level.levelgen.placement.PlacedFeature(() -> feature, placement));
    });
    /^?} else {^//^place("cobalt_ore_small", feature("cobalt_ore_small").rangeUniform(VerticalAnchor.aboveBottom(8), VerticalAnchor.belowTop(8)).squared().count(5));
    place("cobalt_ore_large", feature("cobalt_ore_large").rangeTriangle(VerticalAnchor.absolute(8), VerticalAnchor.absolute(32)).squared().count(3));
    place("earth_geode", feature("earth_geode").rangeUniform(VerticalAnchor.aboveBottom(6), VerticalAnchor.aboveBottom(54)).squared().rarity(256));
    place("sky_geode", feature("sky_geode").rangeUniform(VerticalAnchor.aboveBottom(16), VerticalAnchor.aboveBottom(54)).squared().rarity(128));
    place("ichor_geode", feature("ichor_geode").rangeUniform(VerticalAnchor.belowTop(48), VerticalAnchor.belowTop(16)).squared().rarity(52));
    place("ender_geode", feature("ender_geode").rangeUniform(VerticalAnchor.aboveBottom(16), VerticalAnchor.aboveBottom(64)).squared().rarity(256));
    ^//^?}^/

    islands(30, 9,
      new Variant(island("earth_slime_island"), 1, List.of(BiomeCategory.OCEAN)),
      new Variant(island("ocean_skyslime_island"), 1, List.of(BiomeCategory.OCEAN)));
    islands(35, 4,
      new Variant(island("sky_slime_island"), 4, List.of(BiomeCategory.OCEAN, BiomeCategory.BEACH, BiomeCategory.RIVER, BiomeCategory.EXTREME_HILLS, BiomeCategory.MESA, BiomeCategory.TAIGA, BiomeCategory.FOREST)),
      new Variant(island("clay_island"), 1, List.of(BiomeCategory.OCEAN, BiomeCategory.BEACH, BiomeCategory.RIVER, BiomeCategory.EXTREME_HILLS, BiomeCategory.MESA)));
    islands(15, 7, new Variant(island("blood_island"), 1, List.of(BiomeCategory.NETHER)));
    islands(25, 6, new Variant(island("end_slime_island"), 1, List.of(BiomeCategory.THEEND)));
  }

  /^? if <1.17 {^//^// Any height between two
  private static ConfiguredFeature<?,?> range(String name, int min, int max) {
    return feature(name).decorated(net.minecraft.world.level.levelgen.placement.FeatureDecorator.RANGE
      .configured(new net.minecraft.world.level.levelgen.feature.configurations.RangeDecoratorConfiguration(min, min, max + 1)));
  }
  ^//^?}^/

  private static ConfiguredFeature<?,?> feature(String name) {
    ConfiguredFeature<?,?> feature = BuiltinRegistries.CONFIGURED_FEATURE.get(TConstruct.getResource(name));
    if (feature == null) {
      throw new IllegalStateException("Missing feature " + name);
    }
    return feature;
  }

  private static IslandStructure.Config island(String name) {
    IslandStructure.Config island = ISLANDS.get(TConstruct.getResource(name));
    if (island == null) {
      throw new IllegalStateException("Missing island " + name);
    }
    return island;
  }

  /^? if <1.18 {^//^private static void place(String name, ConfiguredFeature<?,?> feature) {
    Registry.register(BuiltinRegistries.CONFIGURED_FEATURE, TConstruct.getResource("placed_" + name), feature);
  }
  ^//^?}^/

  private static void islands(int spacing, int separation, Variant... variants) {
    for (Variant variant : variants) {
      ResourceLocation id = variant.island().id();
      IslandStructure structure = new IslandStructure(variant.island(), List.of(variants));
      STRUCTURES.add(structure);
      FabricStructureBuilder.create(id, structure)
        .step(GenerationStep.Decoration.SURFACE_STRUCTURES)
        .defaultConfig(spacing, separation, variant.island().salt())
        .register();
      ConfiguredStructureFeature<?,?> configured = structure.configured(FeatureConfiguration.NONE);
      Registry.register(BuiltinRegistries.CONFIGURED_STRUCTURE_FEATURE, id, configured);
      ResourceKey<ConfiguredStructureFeature<?,?>> key = ResourceKey.create(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, id);
      // there are no islands next to the dragon
      BiomeModifications.addStructure(BiomeSelectors.categories(variant.biomes().toArray(BiomeCategory[]::new)).and(BiomeSelectors.excludeByKey(Biomes.THE_END)), key);
    }
  }

  private static <T> Map<ResourceLocation,T> load(String folder, Codec<T> codec) {
    Map<ResourceLocation,T> loaded = new HashMap<>();
    readFiles(folder, (id, json) -> loaded.put(id, parse(codec, id, json)));
    return loaded;
  }

  private static <T> T parse(Codec<T> codec, ResourceLocation id, JsonElement json) {
    return codec.parse(JsonOps.INSTANCE, json).getOrThrow(false, error -> TConstruct.LOG.error("Wrong world generation {}: {}", id, error));
  }

  // Reads the files of the mod, which the data packs do not load
  private static void readFiles(String folder, java.util.function.BiConsumer<ResourceLocation,JsonElement> consumer) {
    Path root = FabricLoader.getInstance().getModContainer(TConstruct.MOD_ID).orElseThrow().findPath("data/tconstruct/old_worldgen/" + folder).orElseThrow();
    try (Stream<Path> files = Files.list(root)) {
      for (Path file : (Iterable<Path>) files.sorted()::iterator) {
        try (Reader reader = Files.newBufferedReader(file)) {
          consumer.accept(TConstruct.getResource(file.getFileName().toString().replace(".json", "")), new JsonParser().parse(reader));
        }
      }
    } catch (IOException e) {
      throw new IllegalStateException("Failed to read the world generation of the mod", e);
    }
  }
}
*///?}
