package slimeknights.tconstruct.world;

import slimeknights.mantle.registration.deferred.SynchronizedDeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
//? if >=1.19 {
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
//?} else {
/*import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
*///?}
//? if >=1.18.2 {
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
//?} else {
/*import net.minecraft.world.level.levelgen.feature.StructurePieceType;
*///?}
import org.apache.logging.log4j.Logger;
import slimeknights.mantle.registration.RegistryEntry;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerModule;
import slimeknights.tconstruct.library.utils.Util;
import slimeknights.tconstruct.world.worldgen.islands.IslandPiece;
import slimeknights.tconstruct.world.worldgen.islands.IslandStructure;
//? if >=1.19 {
import slimeknights.tconstruct.world.worldgen.trees.ExtraRootVariantPlacer;
//?}
import slimeknights.tconstruct.world.worldgen.trees.LeaveVineDecorator;
import slimeknights.tconstruct.world.worldgen.trees.config.SlimeFungusConfig;
import slimeknights.tconstruct.world.worldgen.trees.config.SlimeTreeConfig;
import slimeknights.tconstruct.world.worldgen.trees.feature.SlimeFungusFeature;
import slimeknights.tconstruct.world.worldgen.trees.feature.SlimeTreeFeature;
//? if >=1.20.5 && <1.21.2 {
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import slimeknights.tconstruct.world.data.StructureRepalleter;
//?}

/**
 * Contains any logic relevant to structure generation, including trees and islands
 */
@SuppressWarnings("unused")
public final class TinkerStructures extends TinkerModule {
  static final Logger log = Util.getLogger("tinker_structures");
  //? if >=26.3 {
  /*private static final SynchronizedDeferredRegister<com.mojang.serialization.MapCodec<? extends Feature>> FEATURES = SynchronizedDeferredRegister.create(Registries.FEATURE_TYPE, TConstruct.MOD_ID);
  *///?} else {
  private static final SynchronizedDeferredRegister<Feature<?>> FEATURES = SynchronizedDeferredRegister.create(Registries.FEATURE, TConstruct.MOD_ID);
  //?}
  //? if >=1.19 {
  private static final SynchronizedDeferredRegister<StructureType<?>> STRUCTURE_TYPE = SynchronizedDeferredRegister.create(Registries.STRUCTURE_TYPE, TConstruct.MOD_ID);
  //?} else {
  /*private static final SynchronizedDeferredRegister<StructureFeature<?>> STRUCTURE_FEATURE = SynchronizedDeferredRegister.create(Registry.STRUCTURE_FEATURE_REGISTRY, TConstruct.MOD_ID);
  private static final SynchronizedDeferredRegister<net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType<?>> TRUNK_PLACERS = SynchronizedDeferredRegister.create(Registry.TRUNK_PLACER_TYPE_REGISTRY, TConstruct.MOD_ID);
  *///?}
  private static final SynchronizedDeferredRegister<StructurePieceType> STRUCTURE_PIECE = SynchronizedDeferredRegister.create(/*? if <1.18.2 {*//*Registry.STRUCTURE_PIECE_REGISTRY*//*?} else {*/Registries.STRUCTURE_PIECE/*?}*/, TConstruct.MOD_ID);
  private static final SynchronizedDeferredRegister<TreeDecoratorType<?>> TREE_DECORATORS = SynchronizedDeferredRegister.create(Registries.TREE_DECORATOR_TYPE, TConstruct.MOD_ID);
  //? if >=1.19 {
  private static final SynchronizedDeferredRegister<RootPlacerType<?>> ROOT_PLACERS = SynchronizedDeferredRegister.create(Registries.ROOT_PLACER_TYPE, TConstruct.MOD_ID);
  //?}


  /*
   * Misc
   */
  public static final RegistryEntry<TreeDecoratorType<?>, TreeDecoratorType<LeaveVineDecorator>> leaveVineDecorator = TREE_DECORATORS.register("leave_vines", () -> new TreeDecoratorType<>(LeaveVineDecorator.CODEC/*? if <1.20.5 {*//*.codec()*//*?}*/));
  //? if >=1.19 {
  public static final RegistryEntry<RootPlacerType<?>, RootPlacerType<ExtraRootVariantPlacer>> extraRootVariantPlacer = ROOT_PLACERS.register("extra_root_variants", () -> new RootPlacerType<>(ExtraRootVariantPlacer.CODEC/*? if <1.20.5 {*//*.codec()*//*?}*/));
  //?} else {
  /*public static final RegistryEntry<net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType<?>, net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType<slimeknights.tconstruct.compat.EnderbarkTrunkPlacer>> enderbarkTrunkPlacer = TRUNK_PLACERS.register("enderbark", () -> new net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType<>(slimeknights.tconstruct.compat.EnderbarkTrunkPlacer.CODEC));
  public static final RegistryEntry<TreeDecoratorType<?>, TreeDecoratorType<slimeknights.tconstruct.compat.AttachedToLeavesDecorator>> attachedToLeaves = TREE_DECORATORS.register("attached_to_leaves", () -> new TreeDecoratorType<>(slimeknights.tconstruct.compat.AttachedToLeavesDecorator.CODEC));
  *///?}
  //? if <1.17 {
  /*private static final SynchronizedDeferredRegister<net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<?>> FOLIAGE_PLACERS = SynchronizedDeferredRegister.create(Registry.FOLIAGE_PLACER_TYPE_REGISTRY, TConstruct.MOD_ID);
  private static final SynchronizedDeferredRegister<net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType<?>> STATE_PROVIDERS = SynchronizedDeferredRegister.create(Registry.BLOCK_STATE_PROVIDER_TYPE_REGISTRY, TConstruct.MOD_ID);
  public static final RegistryEntry<net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<?>, net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<slimeknights.tconstruct.compat.old.RandomSpreadFoliagePlacer>> randomSpreadFoliage = FOLIAGE_PLACERS.register("random_spread", () -> new net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<>(slimeknights.tconstruct.compat.old.RandomSpreadFoliagePlacer.CODEC));
  public static final RegistryEntry<net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType<?>, net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType<slimeknights.tconstruct.compat.old.RandomizedIntProvider>> randomizedInt = STATE_PROVIDERS.register("randomized_int", () -> new net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType<>(slimeknights.tconstruct.compat.old.RandomizedIntProvider.CODEC));
  public static final RegistryEntry<Feature<?>, slimeknights.tconstruct.compat.old.GeodeFeature> geode = FEATURES.register("geode", slimeknights.tconstruct.compat.old.GeodeFeature::new);
  *///?}

  /*
   * Features
   */
  //? if >=26.3 {
  /*/^* Overworld variant of slimy trees ^/
  public static final RegistryEntry<com.mojang.serialization.MapCodec<? extends Feature>, com.mojang.serialization.MapCodec<SlimeTreeFeature>> slimeTree = FEATURES.register("slime_tree", () -> SlimeTreeFeature.CODEC);
  /^* Nether variant of slimy trees ^/
  public static final RegistryEntry<com.mojang.serialization.MapCodec<? extends Feature>, com.mojang.serialization.MapCodec<SlimeFungusFeature>> slimeFungus = FEATURES.register("slime_fungus", () -> SlimeFungusFeature.CODEC);
  *///?} else {
  /** Overworld variant of slimy trees */
  public static final RegistryEntry<Feature<?>, SlimeTreeFeature> slimeTree = FEATURES.register("slime_tree", () -> new SlimeTreeFeature(SlimeTreeConfig.CODEC));
  /** Nether variant of slimy trees */
  public static final RegistryEntry<Feature<?>, SlimeFungusFeature> slimeFungus = FEATURES.register("slime_fungus", () -> new SlimeFungusFeature(SlimeFungusConfig.CODEC));
  //?}

  /* Greenheart trees */
  public static final ResourceKey<ConfiguredFeature<?,?>> earthSlimeTree = key(Registries.CONFIGURED_FEATURE, "earth_slime_tree");
  public static final ResourceKey<ConfiguredFeature<?,?>> earthSlimeIslandTree = key(Registries.CONFIGURED_FEATURE, "earth_slime_island_tree");
  /* Skyroot trees */
  public static final ResourceKey<ConfiguredFeature<?,?>> skySlimeTree = key(Registries.CONFIGURED_FEATURE, "sky_slime_tree");
  public static final ResourceKey<ConfiguredFeature<?,?>> skySlimeIslandTree = key(Registries.CONFIGURED_FEATURE, "sky_slime_island_tree");

  /* Enderslime trees */
  public static final ResourceKey<ConfiguredFeature<?,?>> enderSlimeTree = key(Registries.CONFIGURED_FEATURE, "ender_slime_tree");
  public static final ResourceKey<ConfiguredFeature<?,?>> enderSlimeTreeTall = key(Registries.CONFIGURED_FEATURE, "ender_slime_tree_tall");

  /* Bloodshroom trees */
  public static final ResourceKey<ConfiguredFeature<?,?>> bloodSlimeFungus = key(Registries.CONFIGURED_FEATURE, "blood_slime_fungus");
  public static final ResourceKey<ConfiguredFeature<?,?>> bloodSlimeIslandFungus = key(Registries.CONFIGURED_FEATURE, "blood_slime_island_fungus");

  /* Deprecated ichor tree */
  public static final ResourceKey<ConfiguredFeature<?,?>> ichorSlimeFungus = key(Registries.CONFIGURED_FEATURE, "ichor_slime_fungus");

  /*
   * Structures
   */
  public static final RegistryEntry<StructurePieceType, StructurePieceType> islandPiece = STRUCTURE_PIECE.register("island", () -> IslandPiece::new);
  //? if >=1.19 {
  public static final RegistryEntry<StructureType<?>, StructureType<IslandStructure>> island = STRUCTURE_TYPE.register("island", () -> () -> IslandStructure.CODEC/*? if <1.20.5 {*//*.codec()*//*?}*/);


  // island structures - TODO 1.21: rename to better match placement?
  public static final ResourceKey<Structure> earthSlimeIsland = key(Registries.STRUCTURE, "earth_slime_island");
  public static final ResourceKey<Structure> skySlimeIsland = key(Registries.STRUCTURE, "sky_slime_island");
  public static final ResourceKey<Structure> oceanSkyslimeIsland = key(Registries.STRUCTURE, "ocean_skyslime_island");
  public static final ResourceKey<Structure> clayIsland = key(Registries.STRUCTURE, "clay_island");
  public static final ResourceKey<Structure> bloodIsland = key(Registries.STRUCTURE, "blood_island");
  public static final ResourceKey<Structure> endSlimeIsland = key(Registries.STRUCTURE, "end_slime_island");
  //?} elif >=1.18.2 {
  /*public static final RegistryEntry<StructureFeature<?>, IslandStructure> island = STRUCTURE_FEATURE.register("island", IslandStructure::new);


  // island structures
  public static final ResourceKey<ConfiguredStructureFeature<?,?>> earthSlimeIsland = key(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, "earth_slime_island");
  public static final ResourceKey<ConfiguredStructureFeature<?,?>> skySlimeIsland = key(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, "sky_slime_island");
  public static final ResourceKey<ConfiguredStructureFeature<?,?>> oceanSkyslimeIsland = key(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, "ocean_skyslime_island");
  public static final ResourceKey<ConfiguredStructureFeature<?,?>> clayIsland = key(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, "clay_island");
  public static final ResourceKey<ConfiguredStructureFeature<?,?>> bloodIsland = key(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, "blood_island");
  public static final ResourceKey<ConfiguredStructureFeature<?,?>> endSlimeIsland = key(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY, "end_slime_island");
  *///?}

  // island structure sets
  //? if >=1.18.2 {
  public static final ResourceKey<net.minecraft.world.level.levelgen.structure.StructureSet> overworldOceanIsland = key(Registries.STRUCTURE_SET, "overworld_ocean_island");
  public static final ResourceKey<net.minecraft.world.level.levelgen.structure.StructureSet> overworldSkyIsland = key(Registries.STRUCTURE_SET, "overworld_sky_island");
  public static final ResourceKey<net.minecraft.world.level.levelgen.structure.StructureSet> netherOceanIsland = key(Registries.STRUCTURE_SET, "nether_ocean_island");
  public static final ResourceKey<net.minecraft.world.level.levelgen.structure.StructureSet> endSkyIsland = key(Registries.STRUCTURE_SET, "end_sky_island");
  //?}


  //? if >=1.20.5 && <1.21.2 {
  @Override
  protected void generateData(FabricDataGenerator.Pack pack) {
    pack.addProvider((FabricDataOutput output) -> new StructureRepalleter(output));
  }
  //?}
}
