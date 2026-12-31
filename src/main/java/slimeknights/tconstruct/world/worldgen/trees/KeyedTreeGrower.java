package slimeknights.tconstruct.world.worldgen.trees;

//? if <1.19.3 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import javax.annotation.Nullable;

// Grows trees that are in the data packs, before 1.19.3 the game only grew the ones that are in its code
abstract class KeyedTreeGrower extends AbstractTreeGrower {
  @Nullable
  private /^? if >=1.18.2 {^/Holder<ConfiguredFeature<?, ?>>/^?} else {^//^ConfiguredFeature<?, ?>^//^?}^/ feature;

  protected abstract ResourceKey<ConfiguredFeature<?, ?>> getKey(RandomSource random);

  @Override
  public boolean growTree(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random) {
    this.feature = level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY)/^? if >=1.18.2 {^/.getHolder(getKey(random)).orElse(null)/^?} else {^//^.get(getKey(random))^//^?}^/;
    try {
      return super.growTree(level, generator, pos, state, random);
    } finally {
      this.feature = null;
    }
  }

  @Nullable
  @Override
  /^? if >=1.18.2 {^/protected Holder<? extends ConfiguredFeature<?, ?>>/^?} else {^//^@SuppressWarnings("unchecked") protected ConfiguredFeature<net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration, ?>^//^?}^/ getConfiguredFeature(RandomSource random, boolean hasFlowers) {
    return /^? if <1.18.2 {^//^(ConfiguredFeature<net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration, ?>) ^//^?}^/this.feature;
  }
}
*///?}
