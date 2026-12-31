package slimeknights.tconstruct.world.worldgen.islands;

//? if >=1.19 {
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import slimeknights.mantle.registration.RegistryEntry;
import slimeknights.tconstruct.world.TinkerStructures;
import slimeknights.tconstruct.world.TinkerWorld;
import slimeknights.tconstruct.world.block.FoliageType;

import javax.annotation.Nullable;
import java.util.Optional;

/** Base logic for all island variants */
public class IslandStructure extends Structure {
  public static final MapCodec<IslandStructure> CODEC = RecordCodecBuilder.mapCodec(inst ->
    inst.group(settingsCodec(inst)).and(inst.group(
          IslandPlacement.CODEC.fieldOf("placement").forGetter(s -> s.placement),
          SimpleWeightedRandomList.wrappedCodec(ResourceLocation.CODEC).fieldOf("templates").forGetter(s -> s.templates),
          SimpleWeightedRandomList.wrappedCodec(ConfiguredFeature.CODEC).fieldOf("trees").forGetter(s -> s.trees),
          BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("vines").forGetter(s -> s.vines),
          SimpleWeightedRandomList.wrappedCodec(BuiltInRegistries.BLOCK.byNameCodec()).fieldOf("grasses").forGetter(s -> s.grasses)))
        .apply(inst, IslandStructure::new));

  @Getter
  private final IslandPlacement placement;
  private final SimpleWeightedRandomList<ResourceLocation> templates;
  private final SimpleWeightedRandomList<Holder<ConfiguredFeature<?,?>>> trees;
  private final Optional<Block> vines;
  @Getter
  private final SimpleWeightedRandomList<Block> grasses;

  public IslandStructure(StructureSettings settings, IslandPlacement placement, SimpleWeightedRandomList<ResourceLocation> templates, SimpleWeightedRandomList<Holder<ConfiguredFeature<?,?>>> trees, Optional<Block> vines, SimpleWeightedRandomList<Block> grasses) {
    super(settings);
    this.placement = placement;
    this.templates = templates;
    this.trees = trees;
    this.vines = vines;
    this.grasses = grasses;
  }

  @Override
  public StructureType<?> type() {
    return TinkerStructures.island.get();
  }

  /** Gets the vines for this island */
  @Nullable
  public Block getVines() {
    return vines.orElse(null);
  }

  @Override
  public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
    // get height
    // biome check
//    BlockPos targetPos = context.chunkPos().getMiddleBlockPosition(height);
//    if (!context.validBiome().test(generator.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(targetPos.getX()), QuartPos.fromBlock(targetPos.getY()), QuartPos.fromBlock(targetPos.getZ()), context.randomState().sampler()))) {
//      return Optional.empty();
//    }

    // find variant
    return onTopOfChunkCenter(context, Types.WORLD_SURFACE, builder -> this.generatePieces(builder, context));
  }

  private void generatePieces(StructurePiecesBuilder builder, Structure.GenerationContext context) {
    RandomSource random = context.random();
    Optional<ResourceLocation> template = templates.getRandomValue(random);
    if (template.isPresent()) {
      Rotation rotation = Rotation.getRandom(random);
      int height = placement.getHeight(context.chunkPos(), context.chunkGenerator(), context.heightAccessor(), rotation, random, context.randomState());
      BlockPos targetPos = context.chunkPos().getMiddleBlockPosition(height);
      Mirror mirror = Util.getRandom(Mirror.values(), random);
      builder.addPiece(new IslandPiece(context.structureTemplateManager(), this, template.get(), targetPos, trees.getRandomValue(random).map(Holder::value).orElse(null), rotation, mirror));
    }
  }


  /* Builder */

  /** Creates a builder for a sea based island */
  public static Builder seaBuilder() {
    return new Builder(IslandPlacement.SEA);
  }

  /** Creates a builder for a sky based island */
  public static Builder skyBuilder() {
    return new Builder(IslandPlacement.SKY);
  }

  @SuppressWarnings("UnusedReturnValue")  // its a builder my dude
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  public static class Builder {
    private static final String[] SIZES = new String[] { "0x1x0", "2x2x4", "4x1x6", "8x1x11", "11x1x11" };

    private final IslandPlacement placement;
    private final SimpleWeightedRandomList.Builder<ResourceLocation> templates = SimpleWeightedRandomList.builder();
    private final SimpleWeightedRandomList.Builder<Holder<ConfiguredFeature<?,?>>> trees = SimpleWeightedRandomList.builder();
    private final SimpleWeightedRandomList.Builder<Block> grasses = SimpleWeightedRandomList.builder();
    @Nullable
    @Accessors(fluent = true)
    private Block vines;

    /** Adds the given template to the builder */
    public Builder addTemplate(ResourceLocation template, int weight) {
      this.templates.add(template, weight);
      return this;
    }

    /** Adds the default 5 templates around the given prefix to the builder */
    public Builder addDefaultTemplates(ResourceLocation prefix) {
      for (String size : SIZES) {
        addTemplate(prefix.withSuffix(size), 1);
      }
      return this;
    }

    /** Adds a new tree to the builder with the given weight */
    public Builder addTree(Holder<ConfiguredFeature<?,?>> tree, int weight) {
      trees.add(tree, weight);
      return this;
    }

    /** Adds a new grass type to the builder with the given weight */
    public Builder vines(Block block) {
      this.vines = block;
      return this;
    }

    /** Adds a new grass type to the builder with the given weight */
    public Builder vines(RegistryEntry<Block, ? extends Block> block) {
      return vines(block.get());
    }

    /** Adds a new grass type to the builder with the given weight */
    public Builder addGrass(Block block, int weight) {
      this.grasses.add(block, weight);
      return this;
    }

    /** Adds a new grass type to the builder with the given weight */
    public Builder addGrass(RegistryEntry<Block, ? extends Block> block, int weight) {
      return addGrass(block.get(), weight);
    }

    /** Adds slimy grass of the given type to the builder */
    public Builder addSlimyGrass(FoliageType foliage) {
      addGrass(TinkerWorld.slimeTallGrass.get(foliage), 7);
      addGrass(TinkerWorld.slimeFern.get(foliage), 1);
      return this;
    }

    /** Builds the final config */
    public IslandStructure build(StructureSettings settings) {
      return new IslandStructure(settings, placement, templates.build(), trees.build(), Optional.ofNullable(vines), grasses.build());
    }
  }
}
//?} elif >=1.18.2 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.Random;

/^ Base logic for all island variants on 1.18.2 ^/
public class IslandStructure extends StructureFeature<IslandStructure.Config> {
  public IslandStructure() {
    super(Config.CODEC, PieceGeneratorSupplier.simple(
      context -> hasIsland(context) && context.validBiomeOnTop(Heightmap.Types.WORLD_SURFACE),
      IslandStructure::generatePieces
    ));
  }

  @Override
  public GenerationStep.Decoration step() {
    return GenerationStep.Decoration.SURFACE_STRUCTURES;
  }

  // The sets of structures got a frequency in 1.19, the islands check it the same way
  private static boolean hasIsland(PieceGeneratorSupplier.Context<Config> context) {
    WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0));
    random.setLargeFeatureWithSalt(context.seed(), context.config().salt(), context.chunkPos().x, context.chunkPos().z);
    return random.nextFloat() < context.config().frequency();
  }

  private static void generatePieces(StructurePiecesBuilder builder, PieceGenerator.Context<Config> context) {
    Config config = context.config();
    Random random = context.random();
    Optional<ResourceLocation> template = config.templates().getRandomValue(random);
    if (template.isPresent()) {
      Rotation rotation = Rotation.getRandom(random);
      int height = config.placement().getHeight(context.chunkPos(), context.chunkGenerator(), context.heightAccessor(), rotation, random);
      BlockPos targetPos = context.chunkPos().getMiddleBlockPosition(height);
      Mirror mirror = Util.getRandom(Mirror.values(), random);
      builder.addPiece(new IslandPiece(context.structureManager(), config, template.get(), targetPos, config.trees().getRandomValue(random).map(Holder::value).orElse(null), rotation, mirror));
        /^? if <1.17 {^//^calculateBoundingBox();^//^?}^/
    }
  }

  /^ Configuration for island structures on 1.18.2 ^/
  public record Config(
    IslandPlacement placement,
    SimpleWeightedRandomList<ResourceLocation> templates,
    SimpleWeightedRandomList<Holder<ConfiguredFeature<?,?>>> trees,
    Optional<Block> vines,
    SimpleWeightedRandomList<Block> grasses,
    float frequency,
    int salt
  ) implements FeatureConfiguration {
    public static final Codec<Config> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      IslandPlacement.CODEC.fieldOf("placement").forGetter(Config::placement),
      SimpleWeightedRandomList.wrappedCodec(ResourceLocation.CODEC).fieldOf("templates").forGetter(Config::templates),
      SimpleWeightedRandomList.wrappedCodec(ConfiguredFeature.CODEC).fieldOf("trees").forGetter(Config::trees),
      Registry.BLOCK.byNameCodec().optionalFieldOf("vines").forGetter(Config::vines),
      SimpleWeightedRandomList.wrappedCodec(Registry.BLOCK.byNameCodec()).fieldOf("grasses").forGetter(Config::grasses),
      Codec.floatRange(0.0F, 1.0F).optionalFieldOf("frequency", 1.0F).forGetter(Config::frequency),
      Codec.INT.optionalFieldOf("salt", 0).forGetter(Config::salt)
    ).apply(inst, Config::new));

    /^ Gets the placement type for this island ^/
    public IslandPlacement getPlacement() {
      return placement;
    }

    /^ Gets the vines for this island ^/
    @Nullable
    public Block getVines() {
      return vines.orElse(null);
    }

    /^ Gets the grass variants for this island ^/
    public SimpleWeightedRandomList<Block> getGrasses() {
      return grasses;
    }
  }
}
*///?} elif >=1.18 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/^ One kind of island before 1.18.2. There were no sets of structures, so the ones that share their places choose the same one of them ^/
public class IslandStructure extends StructureFeature<NoneFeatureConfiguration> {
  public IslandStructure(Config island, List<Variant> variants) {
    super(NoneFeatureConfiguration.CODEC, context -> hasIsland(island, variants, context)
      ? Optional.of((builder, generation) -> generatePieces(island, context.registryAccess(), builder, generation))
      : Optional.empty());
  }

  @Override
  public GenerationStep.Decoration step() {
    return GenerationStep.Decoration.SURFACE_STRUCTURES;
  }

  // The sets of structures got a frequency in 1.19, the islands check it the same way
  private static boolean hasIsland(Config island, List<Variant> variants, PieceGeneratorSupplier.Context<NoneFeatureConfiguration> context) {
    WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0));
    random.setLargeFeatureWithSalt(context.seed(), island.salt(), context.chunkPos().x, context.chunkPos().z);
    if (random.nextFloat() >= island.frequency()) {
      return false;
    }
    int x = context.chunkPos().getMiddleBlockX();
    int z = context.chunkPos().getMiddleBlockZ();
    int y = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE, context.heightAccessor());
    Biome biome = context.chunkGenerator().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z));
    return context.validBiome().test(biome) && chooseIsland(variants, biome, random) == island;
  }

  @Nullable
  private static Config chooseIsland(List<Variant> variants, Biome biome, Random random) {
    List<Variant> valid = new ArrayList<>();
    int total = 0;
    for (Variant variant : variants) {
      if (variant.biomes().contains(biome.getBiomeCategory())) {
        valid.add(variant);
        total += variant.weight();
      }
    }
    if (total > 0) {
      int chosen = random.nextInt(total);
      for (Variant variant : valid) {
        chosen -= variant.weight();
        if (chosen < 0) {
          return variant.island();
        }
      }
    }
    return null;
  }

  private static void generatePieces(Config config, RegistryAccess access, StructurePiecesBuilder builder, PieceGenerator.Context<NoneFeatureConfiguration> context) {
    Random random = context.random();
    Optional<ResourceLocation> template = config.templates().getRandomValue(random);
    if (template.isPresent()) {
      Rotation rotation = Rotation.getRandom(random);
      int height = config.placement().getHeight(context.chunkPos(), context.chunkGenerator(), context.heightAccessor(), rotation, random);
      BlockPos targetPos = context.chunkPos().getMiddleBlockPosition(height);
      Mirror mirror = Util.getRandom(Mirror.values(), random);
      builder.addPiece(new IslandPiece(context.structureManager(), config, template.get(), targetPos, config.trees().getRandomValue(random).map(access.registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY)::get).orElse(null), rotation, mirror));
    }
  }

  /^ One of the kinds of island of a place ^/
  public record Variant(Config island, int weight, List<Biome.BiomeCategory> biomes) {}

  /^ Configuration for one kind of island ^/
  public record Config(
    ResourceLocation id,
    IslandPlacement placement,
    SimpleWeightedRandomList<ResourceLocation> templates,
    SimpleWeightedRandomList<ResourceLocation> trees,
    Optional<Block> vines,
    SimpleWeightedRandomList<Block> grasses,
    WeightedRandomList<MobSpawnSettings.SpawnerData> monsters,
    float frequency,
    int salt
  ) {
    public static final Codec<Config> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      ResourceLocation.CODEC.fieldOf("id").forGetter(Config::id),
      IslandPlacement.CODEC.fieldOf("placement").forGetter(Config::placement),
      SimpleWeightedRandomList.wrappedCodec(ResourceLocation.CODEC).fieldOf("templates").forGetter(Config::templates),
      SimpleWeightedRandomList.wrappedCodec(ResourceLocation.CODEC).fieldOf("trees").forGetter(Config::trees),
      Registry.BLOCK.byNameCodec().optionalFieldOf("vines").forGetter(Config::vines),
      SimpleWeightedRandomList.wrappedCodec(Registry.BLOCK.byNameCodec()).fieldOf("grasses").forGetter(Config::grasses),
      WeightedRandomList.codec(MobSpawnSettings.SpawnerData.CODEC).fieldOf("monsters").forGetter(Config::monsters),
      Codec.floatRange(0.0F, 1.0F).fieldOf("frequency").forGetter(Config::frequency),
      Codec.INT.fieldOf("salt").forGetter(Config::salt)
    ).apply(inst, Config::new));

    /^ Gets the placement type for this island ^/
    public IslandPlacement getPlacement() {
      return placement;
    }

    /^ Gets the vines for this island ^/
    @Nullable
    public Block getVines() {
      return vines.orElse(null);
    }

    /^ Gets the grass variants for this island ^/
    public SimpleWeightedRandomList<Block> getGrasses() {
      return grasses;
    }
  }
}
*///?} else {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/^ One kind of island before 1.18.2. There were no sets of structures, so the ones that share their places choose the same one of them ^/
public class IslandStructure extends StructureFeature<NoneFeatureConfiguration> {
  private final Config island;
  private final List<Variant> variants;

  public IslandStructure(Config island, List<Variant> variants) {
    super(NoneFeatureConfiguration.CODEC);
    this.island = island;
    this.variants = variants;
  }

  @Override
  public GenerationStep.Decoration step() {
    return GenerationStep.Decoration.SURFACE_STRUCTURES;
  }

  // The sets of structures got a frequency in 1.19, the islands check it the same way
  @Override
  protected boolean isFeatureChunk(ChunkGenerator generator, BiomeSource source, long seed, WorldgenRandom unused, /^? if <1.17 {^//^int chunkX, int chunkZ, Biome biome, ChunkPos potential, NoneFeatureConfiguration config^//^?} else {^/ChunkPos chunk, Biome biome, ChunkPos potential, NoneFeatureConfiguration config, LevelHeightAccessor level/^?}^/) {
    /^? if <1.17 {^//^ChunkPos chunk = new ChunkPos(chunkX, chunkZ);^//^?}^/
    WorldgenRandom random = new WorldgenRandom();
    random.setLargeFeatureWithSalt(seed, island.salt(), chunk.x, chunk.z);
    return random.nextFloat() < island.frequency() && chooseIsland(biome, random) == island;
  }

  @Override
  public StructureStartFactory<NoneFeatureConfiguration> getStartFactory() {
    return Start::new;
  }

  @Nullable
  private Config chooseIsland(Biome biome, java.util.Random random) {
    List<Variant> valid = new ArrayList<>();
    int total = 0;
    for (Variant variant : variants) {
      if (variant.biomes().contains(biome.getBiomeCategory())) {
        valid.add(variant);
        total += variant.weight();
      }
    }
    if (total > 0) {
      int chosen = random.nextInt(total);
      for (Variant variant : valid) {
        chosen -= variant.weight();
        if (chosen < 0) {
          return variant.island();
        }
      }
    }
    return null;
  }

  /^ One of the kinds of island of a place ^/
  public record Variant(Config island, int weight, List<Biome.BiomeCategory> biomes) {}

  private static class Start extends StructureStart<NoneFeatureConfiguration> {
    private final IslandStructure structure;

    private Start(StructureFeature<NoneFeatureConfiguration> structure, /^? if <1.17 {^//^int chunkX, int chunkZ, net.minecraft.world.level.levelgen.structure.BoundingBox box^//^?} else {^/ChunkPos chunk/^?}^/, int references, long seed) {
      super(structure, /^? if <1.17 {^//^chunkX, chunkZ, box^//^?} else {^/chunk/^?}^/, references, seed);
      this.structure = (IslandStructure) structure;
    }

    @Override
    public void generatePieces(RegistryAccess access, ChunkGenerator generator, StructureManager manager, /^? if <1.17 {^//^int chunkX, int chunkZ, Biome biome, NoneFeatureConfiguration unused^//^?} else {^/ChunkPos chunk, Biome biome, NoneFeatureConfiguration unused, LevelHeightAccessor level/^?}^/) {
      /^? if <1.17 {^//^ChunkPos chunk = new ChunkPos(chunkX, chunkZ);^//^?}^/
      Config config = structure.island;
      Optional<ResourceLocation> template = config.templates().getRandomValue(random);
      if (template.isPresent()) {
        Rotation rotation = Rotation.getRandom(random);
        int height = config.placement().getHeight(chunk, generator, /^? if <1.17 {^//^null^//^?} else {^/level/^?}^/, rotation, random);
        BlockPos targetPos = /^? if <1.17 {^//^new BlockPos(chunk.getMinBlockX() + 8, height, chunk.getMinBlockZ() + 8)^//^?} else {^/chunk.getMiddleBlockPosition(height)/^?}^/;
        Mirror mirror = Util.getRandom(Mirror.values(), random);
        /^? if <1.17 {^//^this.pieces.add^//^?} else {^/addPiece/^?}^/(new IslandPiece(manager, config, template.get(), targetPos, config.trees().getRandomValue(random).map(/^? if <1.17 {^//^net.minecraft.data.BuiltinRegistries.CONFIGURED_FEATURE^//^?} else {^/access.registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY)/^?}^/::get).orElse(null), rotation, mirror));
        /^? if <1.17 {^//^calculateBoundingBox();^//^?}^/
      }
    }
  }

  /^ Configuration for one kind of island ^/
  public record Config(
    ResourceLocation id,
    IslandPlacement placement,
    SimpleWeightedRandomList<ResourceLocation> templates,
    SimpleWeightedRandomList<ResourceLocation> trees,
    Optional<Block> vines,
    SimpleWeightedRandomList<Block> grasses,
    WeightedRandomList<MobSpawnSettings.SpawnerData> monsters,
    float frequency,
    int salt
  ) {
    public static final Codec<Config> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      ResourceLocation.CODEC.fieldOf("id").forGetter(Config::id),
      IslandPlacement.CODEC.fieldOf("placement").forGetter(Config::placement),
      SimpleWeightedRandomList.wrappedCodec(ResourceLocation.CODEC).fieldOf("templates").forGetter(Config::templates),
      SimpleWeightedRandomList.wrappedCodec(ResourceLocation.CODEC).fieldOf("trees").forGetter(Config::trees),
      Registry.BLOCK.optionalFieldOf("vines").forGetter(Config::vines),
      SimpleWeightedRandomList.wrappedCodec(Registry.BLOCK).fieldOf("grasses").forGetter(Config::grasses),
      WeightedRandomList.codec(MobSpawnSettings.SpawnerData.CODEC).fieldOf("monsters").forGetter(Config::monsters),
      Codec.floatRange(0.0F, 1.0F).fieldOf("frequency").forGetter(Config::frequency),
      Codec.INT.fieldOf("salt").forGetter(Config::salt)
    ).apply(inst, Config::new));

    /^ Gets the placement type for this island ^/
    public IslandPlacement getPlacement() {
      return placement;
    }

    /^ Gets the vines for this island ^/
    @Nullable
    public Block getVines() {
      return vines.orElse(null);
    }

    /^ Gets the grass variants for this island ^/
    public SimpleWeightedRandomList<Block> getGrasses() {
      return grasses;
    }
  }
}
*///?}
