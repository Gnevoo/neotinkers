package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.synth.ImprovedNoise;
import net.minecraft.world.level.material.Fluids;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

// Hollow stone with crystals inside, which the game has since 1.17.
// Every block gets a value that is larger the closer it is to some random points, and the value chooses the layer
public class GeodeFeature extends Feature<GeodeConfig> {
  private static final Set<Block> INVALID = Set.of(Blocks.BEDROCK, Blocks.WATER, Blocks.LAVA, Blocks.ICE, Blocks.PACKED_ICE, Blocks.BLUE_ICE);
  private static final Set<Block> KEEP = Set.of(Blocks.BEDROCK, Blocks.SPAWNER, Blocks.CHEST, Blocks.END_PORTAL_FRAME);

  public GeodeFeature() {
    super(GeodeConfig.CODEC);
  }

  private record Point(BlockPos pos, int offset) {}

  private static double closeness(BlockPos pos, List<Point> points, double noise) {
    double sum = 0;
    for (Point point : points) {
      sum += Mth.fastInvSqrt(pos.distSqr(point.pos) + point.offset) + noise;
    }
    return sum;
  }

  @Override
  public boolean place(WorldGenLevel level, ChunkGenerator generator, Random random, BlockPos origin, GeodeConfig config) {
    int count = config.points().sample(random);
    List<Point> points = new ArrayList<>();
    int invalid = 0;
    for (int i = 0; i < count; i++) {
      BlockPos pos = origin.offset(config.wallDistance().sample(random), config.wallDistance().sample(random), config.wallDistance().sample(random));
      BlockState state = level.getBlockState(pos);
      if ((state.isAir() || INVALID.contains(state.getBlock())) && ++invalid > config.maxInvalid()) {
        return false;
      }
      points.add(new Point(pos, config.pointOffset().sample(random)));
    }

    double spread = (double) count / config.wallDistance().max();
    double filling = 1 / Math.sqrt(config.layers().filling());
    double inner = 1 / Math.sqrt(config.layers().inner() + spread);
    double middle = 1 / Math.sqrt(config.layers().middle() + spread);
    double outer = 1 / Math.sqrt(config.layers().outer() + spread);
    double crackSize = 1 / Math.sqrt(config.crack().size() + random.nextDouble() / 2 + (count > 3 ? spread : 0));
    List<Point> crack = new ArrayList<>();
    if (random.nextFloat() < config.crack().chance()) {
      // column at one of the corners
      int far = count * 2 + 1;
      int x = random.nextBoolean() ? far : 0;
      int z = random.nextBoolean() ? far : 0;
      for (int y : new int[] {7, 5, 1}) {
        crack.add(new Point(origin.offset(x, y, z), config.crack().offset()));
      }
    }

    ImprovedNoise noise = new ImprovedNoise(random);
    List<BlockPos> growing = new ArrayList<>();
    int min = config.minOffset(), max = config.maxOffset();
    for (BlockPos pos : BlockPos.betweenClosed(origin.offset(min, min, min), origin.offset(max, max, max))) {
      double bump = noise.noise(pos.getX(), pos.getY() + 0.5, pos.getZ(), 0, 0) * config.noise();
      double value = closeness(pos, points, bump);
      if (value < outer) {
        continue;
      }
      if (!crack.isEmpty() && value < filling && closeness(pos, crack, bump) >= crackSize) {
        set(level, pos, Blocks.AIR.defaultBlockState());
        for (Direction side : Direction.values()) {
          BlockPos near = pos.relative(side);
          if (!level.getFluidState(near).isEmpty()) {
            level.getLiquidTicks().scheduleTick(near, level.getFluidState(near).getType(), 0);
          }
        }
      } else if (value >= filling) {
        set(level, pos, config.blocks().filling().getState(random, pos));
      } else if (value >= inner) {
        boolean alternate = random.nextFloat() < config.alternateChance();
        set(level, pos, (alternate ? config.blocks().alternate() : config.blocks().inner()).getState(random, pos));
        if ((alternate || !config.needsAlternate()) && random.nextFloat() < config.potentialChance()) {
          growing.add(pos.immutable());
        }
      } else if (value >= middle) {
        set(level, pos, config.blocks().middle().getState(random, pos));
      } else {
        set(level, pos, config.blocks().outer().getState(random, pos));
      }
    }

    List<BlockState> buds = config.blocks().buds();
    for (BlockPos pos : growing) {
      BlockState bud = buds.get(random.nextInt(buds.size()));
      for (Direction side : Direction.values()) {
        BlockPos target = pos.relative(side);
        BlockState current = level.getBlockState(target);
        if (BuddingAmethystBlock.canClusterGrowAtState(current)) {
          set(level, target, bud.setValue(BlockStateProperties.FACING, side).setValue(BlockStateProperties.WATERLOGGED, current.getFluidState().getType() == Fluids.WATER));
          break;
        }
      }
    }
    return true;
  }

  private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
    if (!KEEP.contains(level.getBlockState(pos).getBlock())) {
      level.setBlock(pos, state, 2);
    }
  }
}
*///?}
