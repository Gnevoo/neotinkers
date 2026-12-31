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
  private Holder<ConfiguredFeature<?, ?>> feature;

  protected abstract ResourceKey<ConfiguredFeature<?, ?>> getKey(RandomSource random);

  @Override
  public boolean growTree(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random) {
    this.feature = level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY).getHolder(getKey(random)).orElse(null);
    try {
      return super.growTree(level, generator, pos, state, random);
    } finally {
      this.feature = null;
    }
  }

  @Nullable
  @Override
  protected Holder<? extends ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {
    return this.feature;
  }
}
*///?}
