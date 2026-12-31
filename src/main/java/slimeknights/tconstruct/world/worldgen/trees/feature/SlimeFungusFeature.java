package slimeknights.tconstruct.world.worldgen.trees.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.HugeFungusConfiguration;
import net.minecraft.world.level.levelgen.feature.HugeFungusFeature;
import slimeknights.tconstruct.world.worldgen.trees.config.SlimeFungusConfig;

public class SlimeFungusFeature extends HugeFungusFeature {
  public SlimeFungusFeature(Codec<HugeFungusConfiguration> codec) {
    super(codec);
  }

  //? if <1.17 {
  /*@Override
  public boolean place(WorldGenLevel level, net.minecraft.world.level.chunk.ChunkGenerator generator, RandomSource random, BlockPos origin, HugeFungusConfiguration config) {
    return place(new FeaturePlaceContext<>(level, generator, random, origin, config));
  }
  *///?}

  //? if >=1.17
  @Override
  public boolean place(FeaturePlaceContext<HugeFungusConfiguration> context) {
    if (!(context.config() instanceof SlimeFungusConfig config)) {
      return super.place(/*? if <1.17 {*//*context.level(), context.chunkGenerator(), context.random(), context.origin(), context.config()*//*?} else {*/context/*?}*/);
    }
    // must be on the right ground
    WorldGenLevel level = context.level();
    BlockPos pos = context.origin();
    if (!level.getBlockState(pos.below()).is(config.getGroundTag())) {
      return false;
    }
    // ensure not too tall
    RandomSource random = context.random();
    int height = Mth.nextInt(random, 4, 13);
    if (random.nextInt(12) == 0) {
      height *= 2;
    }
    if (!config.planted && pos.getY() + height + 1 >= context.chunkGenerator().getGenDepth()) {
      return false;
    }
    // actual generation
    boolean flag = !config.planted && random.nextFloat() < 0.06F;
    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 4);
    //? if <1.20 {
    /*this.placeSlimeStem(level, random, config, pos, height, flag);
    this.placeSlimeHat(level, random, config, pos, height, flag);
    *///?} else {
    this.placeStem(level, random, config, pos, height, flag);
    this.placeHat(level, random, config, pos, height, flag);
    //?}
    return true;
  }

  //? if <1.20 {
  /*private static boolean isReplaceable(WorldGenLevel level, SlimeFungusConfig config, BlockPos pos, boolean allowPlants) {
    if (config.replaceableBlocks.test(level, pos)) {
      return true;
    }
    return level.isStateAtPosition(pos, state -> {
      net.minecraft.world.level.material.Material material = state.getMaterial();
      return state.canBeReplaced() || allowPlants && material == net.minecraft.world.level.material.Material.PLANT;
    });
  }

  private void placeSlimeStem(WorldGenLevel level, RandomSource random, SlimeFungusConfig config, BlockPos pos, int height, boolean huge) {
    BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
    net.minecraft.world.level.block.state.BlockState stemState = config.stemState;
    int radius = huge ? 1 : 0;
    for (int x = -radius; x <= radius; x++) {
      for (int z = -radius; z <= radius; z++) {
        boolean corner = huge && Mth.abs(x) == radius && Mth.abs(z) == radius;
        for (int y = 0; y < height; y++) {
          mutable.setWithOffset(pos, x, y, z);
          if (isReplaceable(level, config, mutable, true)) {
            if (config.planted) {
              if (!level.getBlockState(mutable.below()).isAir()) {
                level.destroyBlock(mutable, true);
              }
              level.setBlock(mutable, stemState, 3);
            } else if (corner) {
              if (random.nextFloat() < 0.1F) {
                this.setBlock(level, mutable, stemState);
              }
            } else {
              this.setBlock(level, mutable, stemState);
            }
          }
        }
      }
    }
  }

  private void placeSlimeHat(WorldGenLevel level, RandomSource random, SlimeFungusConfig config, BlockPos pos, int height, boolean huge) {
    BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
    int hatHeight = Math.min(random.nextInt(1 + height / 3) + 5, height);
    int hatStart = height - hatHeight;
    for (int y = hatStart; y <= height; y++) {
      int radius = y < height - random.nextInt(3) ? 2 : 1;
      if (hatHeight > 8 && y < hatStart + 4) {
        radius = 3;
      }
      if (huge) {
        radius++;
      }
      for (int x = -radius; x <= radius; x++) {
        for (int z = -radius; z <= radius; z++) {
          boolean edgeX = x == -radius || x == radius;
          boolean edgeZ = z == -radius || z == radius;
          boolean inside = !edgeX && !edgeZ && y != height;
          boolean corner = edgeX && edgeZ;
          boolean lower = y < hatStart + 3;
          mutable.setWithOffset(pos, x, y, z);
          if (isReplaceable(level, config, mutable, false)) {
            if (config.planted && !level.getBlockState(mutable.below()).isAir()) {
              level.destroyBlock(mutable, true);
            }
            if (lower) {
              if (!inside) {
                if (level.getBlockState(mutable.below()).is(config.hatState.getBlock()) || random.nextFloat() < 0.15F) {
                  this.setBlock(level, mutable, config.hatState);
                }
              }
            } else {
              float decorChance = inside ? 0.1F : (corner ? 0.01F : 5.0E-4F);
              float hatChance = inside ? 0.2F : (corner ? 0.7F : 0.98F);
              if (random.nextFloat() < decorChance) {
                this.setBlock(level, mutable, config.decorState);
              } else if (random.nextFloat() < hatChance) {
                this.setBlock(level, mutable, config.hatState);
              }
            }
          }
        }
      }
    }
  }
  *///?}
}
