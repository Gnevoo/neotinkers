package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.UniformInt;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import slimeknights.tconstruct.world.TinkerStructures;
import java.util.Random;
import java.util.Set;

// Leaves at random places around the top, which the game has since 1.17
public class RandomSpreadFoliagePlacer extends FoliagePlacer {
  public static final Codec<RandomSpreadFoliagePlacer> CODEC = RecordCodecBuilder.create(inst -> foliagePlacerParts(inst).and(inst.group(
    Codec.intRange(1, 512).fieldOf("foliage_height").forGetter(placer -> placer.height),
    Codec.intRange(0, 256).fieldOf("leaf_placement_attempts").forGetter(placer -> placer.attempts)
  )).apply(inst, RandomSpreadFoliagePlacer::new));

  private final int height;
  private final int attempts;

  public RandomSpreadFoliagePlacer(UniformInt radius, UniformInt offset, int height, int attempts) {
    super(radius, offset);
    this.height = height;
    this.attempts = attempts;
  }

  @Override
  protected FoliagePlacerType<?> type() {
    return TinkerStructures.randomSpreadFoliage.get();
  }

  @Override
  protected void createFoliage(LevelSimulatedRW level, Random random, TreeConfiguration config, int treeHeight, FoliageAttachment attachment, int foliageHeight, int radius, Set<BlockPos> leaves, int offset, BoundingBox bounds) {
    for (int i = 0; i < attempts; i++) {
      BlockPos pos = attachment.foliagePos().offset(spread(random, radius), spread(random, foliageHeight), spread(random, radius));
      if (TreeFeature.validTreePos(level, pos)) {
        level.setBlock(pos, config.leavesProvider.getState(random, pos), 19);
        bounds.expand(new BoundingBox(pos, pos));
        leaves.add(pos);
      }
    }
  }

  private static int spread(Random random, int size) {
    return random.nextInt(size) - random.nextInt(size);
  }

  @Override
  public int foliageHeight(Random random, int treeHeight, TreeConfiguration config) {
    return height;
  }

  @Override
  protected boolean shouldSkipLocation(Random random, int x, int y, int z, int radius, boolean doubleTrunk) {
    return false;
  }
}
*///?}
