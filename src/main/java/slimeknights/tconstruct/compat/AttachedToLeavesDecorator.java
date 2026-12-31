package slimeknights.tconstruct.compat;

//? if <1.19 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import slimeknights.tconstruct.world.TinkerStructures;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.BiConsumer;

// Places blocks next to the leaves, as the decorator of 1.19
public class AttachedToLeavesDecorator extends TreeDecorator {
  public static final Codec<AttachedToLeavesDecorator> CODEC = RecordCodecBuilder.create(inst -> inst.group(
    Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(decorator -> decorator.probability),
    Codec.intRange(0, 16).fieldOf("exclusion_radius_xz").forGetter(decorator -> decorator.exclusionXZ),
    Codec.intRange(0, 16).fieldOf("exclusion_radius_y").forGetter(decorator -> decorator.exclusionY),
    BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(decorator -> decorator.block),
    Codec.intRange(1, 16).fieldOf("required_empty_blocks").forGetter(decorator -> decorator.emptyBlocks),
    /^? if <1.17 {^//^net.minecraft.util.StringRepresentable.fromEnum(Direction::values, Direction::byName).listOf()^//^?} else {^/ExtraCodecs.nonEmptyList(Direction.CODEC.listOf())/^?}^/.fieldOf("directions").forGetter(decorator -> decorator.directions)
  ).apply(inst, AttachedToLeavesDecorator::new));

  private final float probability;
  private final int exclusionXZ;
  private final int exclusionY;
  private final BlockStateProvider block;
  private final int emptyBlocks;
  private final List<Direction> directions;

  public AttachedToLeavesDecorator(float probability, int exclusionXZ, int exclusionY, BlockStateProvider block, int emptyBlocks, List<Direction> directions) {
    this.probability = probability;
    this.exclusionXZ = exclusionXZ;
    this.exclusionY = exclusionY;
    this.block = block;
    this.emptyBlocks = emptyBlocks;
    this.directions = directions;
  }

  @Override
  protected TreeDecoratorType<?> type() {
    return TinkerStructures.attachedToLeaves.get();
  }

  /^? if <1.17 {^//^@Override
  public void place(net.minecraft.world.level.WorldGenLevel level, Random random, List<BlockPos> logs, List<BlockPos> leaves, java.util.Set<BlockPos> placed, net.minecraft.world.level.levelgen.structure.BoundingBox bounds) {
    place(level, (pos, state) -> setBlock(level, pos, state, placed, bounds), random, logs, leaves);
  }
  ^//^?} else {^/@Override/^?}^/
  public void place(LevelSimulatedReader level, BiConsumer<BlockPos,BlockState> placer, Random random, List<BlockPos> logs, List<BlockPos> leaves) {
    Set<BlockPos> excluded = new HashSet<>();
    List<BlockPos> shuffled = new ArrayList<>(leaves);
    Collections.shuffle(shuffled, random);
    for (BlockPos leaf : shuffled) {
      Direction direction = directions.get(random.nextInt(directions.size()));
      BlockPos pos = leaf.relative(direction);
      if (!excluded.contains(pos) && random.nextFloat() < probability && isEmpty(level, leaf, direction)) {
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-exclusionXZ, -exclusionY, -exclusionXZ), pos.offset(exclusionXZ, exclusionY, exclusionXZ))) {
          excluded.add(near.immutable());
        }
        placer.accept(pos, block.getState(random, pos));
      }
    }
  }

  private boolean isEmpty(LevelSimulatedReader level, BlockPos leaf, Direction direction) {
    for (int i = 1; i <= emptyBlocks; i++) {
      if (!Feature.isAir(level, leaf.relative(direction, i))) {
        return false;
      }
    }
    return true;
  }
}
*///?}
