package slimeknights.tconstruct.world.worldgen.trees;

import net.minecraft.world.level.block.grower.TreeGrower;
//? if >=26.3 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
*///?}
//? if <1.20.3 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
*///?}
import slimeknights.tconstruct.world.TinkerStructures;
import slimeknights.tconstruct.world.block.FoliageType;

import java.util.Optional;

/**
 * Factory producing the vanilla {@link TreeGrower} for each slime foliage type.
 * In 1.21 {@link TreeGrower} is final and codec backed, so we build instances instead of subclassing the old grower.
 */
public final class SlimeTree {
  private SlimeTree() {}

  /** Tree grower for each foliage type, keyed by name so the vanilla codec can resolve it */
  //? if >=26.4 {
  /*public static final TreeGrower EARTH = simple(TinkerStructures.earthSlimeTree);
  public static final TreeGrower SKY = simple(TinkerStructures.skySlimeTree);
  // ender picks the tall variant 85% of the time
  public static final TreeGrower ENDER = new TreeGrower(
    net.minecraft.util.random.WeightedList.<ResourceKey<ConfiguredFeature<?,?>>>builder().add(TinkerStructures.enderSlimeTree, 15).add(TinkerStructures.enderSlimeTreeTall, 85).build(),
    net.minecraft.util.random.WeightedList.of(), net.minecraft.util.random.WeightedList.of(), TinkerStructures.enderSlimeTree);

  /^* Creates a grower for a single tree ^/
  private static TreeGrower simple(ResourceKey<ConfiguredFeature<?,?>> tree) {
    return new TreeGrower(net.minecraft.util.random.WeightedList.of(tree), net.minecraft.util.random.WeightedList.of(), net.minecraft.util.random.WeightedList.of(), tree);
  }
  *///?} elif >=26.3 {
  /*public static final TreeGrower EARTH = simple("tconstruct:earth_slime", TinkerStructures.earthSlimeTree);
  public static final TreeGrower SKY = simple("tconstruct:sky_slime", TinkerStructures.skySlimeTree);
  // ender picks the tall variant 85% of the time
  public static final TreeGrower ENDER = new TreeGrower("tconstruct:ender_slime",
    net.minecraft.util.random.WeightedList.<ResourceKey<ConfiguredFeature<?,?>>>builder().add(TinkerStructures.enderSlimeTree, 15).add(TinkerStructures.enderSlimeTreeTall, 85).build(),
    net.minecraft.util.random.WeightedList.of(), net.minecraft.util.random.WeightedList.of(), TinkerStructures.enderSlimeTree);

  /^* Creates a grower for a single tree ^/
  private static TreeGrower simple(String name, ResourceKey<ConfiguredFeature<?,?>> tree) {
    return new TreeGrower(name, net.minecraft.util.random.WeightedList.of(tree), net.minecraft.util.random.WeightedList.of(), net.minecraft.util.random.WeightedList.of(), tree);
  }
  *///?} elif >=1.20.3 {
  public static final TreeGrower EARTH = new TreeGrower("tconstruct:earth_slime", Optional.empty(), Optional.of(TinkerStructures.earthSlimeTree), Optional.empty());
  public static final TreeGrower SKY = new TreeGrower("tconstruct:sky_slime", Optional.empty(), Optional.of(TinkerStructures.skySlimeTree), Optional.empty());
  // ender picks the tall variant 85% of the time, modeled with the secondary tree chance
  public static final TreeGrower ENDER = new TreeGrower("tconstruct:ender_slime", 0.85f, Optional.empty(), Optional.empty(), Optional.of(TinkerStructures.enderSlimeTree), Optional.of(TinkerStructures.enderSlimeTreeTall), Optional.empty(), Optional.empty());
  //?} elif <1.19.3 {
  /*public static final AbstractTreeGrower EARTH = new KeyedTreeGrower() {
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getKey(RandomSource random) {
      return TinkerStructures.earthSlimeTree;
    }
  };
  public static final AbstractTreeGrower SKY = new KeyedTreeGrower() {
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getKey(RandomSource random) {
      return TinkerStructures.skySlimeTree;
    }
  };
  // ender picks the tall variant 85% of the time
  public static final AbstractTreeGrower ENDER = new KeyedTreeGrower() {
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getKey(RandomSource random) {
      return random.nextFloat() < 0.85F ? TinkerStructures.enderSlimeTreeTall : TinkerStructures.enderSlimeTree;
    }
  };
  *///?} else {
  /*public static final AbstractTreeGrower EARTH = new AbstractTreeGrower() {
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {
      return TinkerStructures.earthSlimeTree;
    }
  };
  public static final AbstractTreeGrower SKY = new AbstractTreeGrower() {
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {
      return TinkerStructures.skySlimeTree;
    }
  };
  // ender picks the tall variant 85% of the time
  public static final AbstractTreeGrower ENDER = new AbstractTreeGrower() {
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {
      return random.nextFloat() < 0.85F ? TinkerStructures.enderSlimeTreeTall : TinkerStructures.enderSlimeTree;
    }
  };
  *///?}

  /** Gets the tree grower for the given foliage type */
  //? if >=1.20.3 {
  public static TreeGrower create(FoliageType foliageType) {
  //?} else {
  /*public static AbstractTreeGrower create(FoliageType foliageType) {
  *///?}
    return switch (foliageType) {
      case EARTH -> EARTH;
      case SKY -> SKY;
      case ENDER -> ENDER;
      // nether types grow via SlimeFungusBlock, not a sapling grower, but keep a fallback
      case BLOOD, ICHOR -> EARTH;
    };
  }
}
