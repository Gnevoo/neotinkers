package slimeknights.tconstruct.world;

import slimeknights.mantle.registration.deferred.SynchronizedDeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import org.apache.logging.log4j.Logger;
import slimeknights.mantle.registration.RegistryEntry;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerModule;
import slimeknights.tconstruct.library.utils.Util;
import slimeknights.tconstruct.world.worldgen.islands.IslandPiece;
import slimeknights.tconstruct.world.worldgen.islands.IslandStructure;
import slimeknights.tconstruct.world.worldgen.trees.ExtraRootVariantPlacer;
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
  private static final SynchronizedDeferredRegister<StructureType<?>> STRUCTURE_TYPE = SynchronizedDeferredRegister.create(Registries.STRUCTURE_TYPE, TConstruct.MOD_ID);
  private static final SynchronizedDeferredRegister<StructurePieceType> STRUCTURE_PIECE = SynchronizedDeferredRegister.create(Registries.STRUCTURE_PIECE, TConstruct.MOD_ID);
  private static final SynchronizedDeferredRegister<TreeDecoratorType<?>> TREE_DECORATORS = SynchronizedDeferredRegister.create(Registries.TREE_DECORATOR_TYPE, TConstruct.MOD_ID);
  private static final SynchronizedDeferredRegister<RootPlacerType<?>> ROOT_PLACERS = SynchronizedDeferredRegister.create(Registries.ROOT_PLACER_TYPE, TConstruct.MOD_ID);


  /*
   * Misc
   */
  public static final RegistryEntry<TreeDecoratorType<?>, TreeDecoratorType<LeaveVineDecorator>> leaveVineDecorator = TREE_DECORATORS.register("leave_vines", () -> new TreeDecoratorType<>(LeaveVineDecorator.CODEC/*? if <1.20.5 {*//*.codec()*//*?}*/));
  public static final RegistryEntry<RootPlacerType<?>, RootPlacerType<ExtraRootVariantPlacer>> extraRootVariantPlacer = ROOT_PLACERS.register("extra_root_variants", () -> new RootPlacerType<>(ExtraRootVariantPlacer.CODEC/*? if <1.20.5 {*//*.codec()*//*?}*/));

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
  public static final RegistryEntry<StructureType<?>, StructureType<IslandStructure>> island = STRUCTURE_TYPE.register("island", () -> () -> IslandStructure.CODEC/*? if <1.20.5 {*//*.codec()*//*?}*/);


  // island structures - TODO 1.21: rename to better match placement?
  public static final ResourceKey<Structure> earthSlimeIsland = key(Registries.STRUCTURE, "earth_slime_island");
  public static final ResourceKey<Structure> skySlimeIsland = key(Registries.STRUCTURE, "sky_slime_island");
  public static final ResourceKey<Structure> oceanSkyslimeIsland = key(Registries.STRUCTURE, "ocean_skyslime_island");
  public static final ResourceKey<Structure> clayIsland = key(Registries.STRUCTURE, "clay_island");
  public static final ResourceKey<Structure> bloodIsland = key(Registries.STRUCTURE, "blood_island");
  public static final ResourceKey<Structure> endSlimeIsland = key(Registries.STRUCTURE, "end_slime_island");

  // island structure sets
  public static final ResourceKey<StructureSet> overworldOceanIsland = key(Registries.STRUCTURE_SET, "overworld_ocean_island");
  public static final ResourceKey<StructureSet> overworldSkyIsland = key(Registries.STRUCTURE_SET, "overworld_sky_island");
  public static final ResourceKey<StructureSet> netherOceanIsland = key(Registries.STRUCTURE_SET, "nether_ocean_island");
  public static final ResourceKey<StructureSet> endSkyIsland = key(Registries.STRUCTURE_SET, "end_sky_island");


  //? if >=1.20.5 && <1.21.2 {
  @Override
  protected void generateData(FabricDataGenerator.Pack pack) {
    pack.addProvider((FabricDataOutput output) -> new StructureRepalleter(output));
  }
  //?}
}
