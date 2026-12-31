package slimeknights.tconstruct.world.worldgen.trees;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import slimeknights.tconstruct.world.TinkerStructures;
//? if <1.19 {
/*import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import java.util.List;
import java.util.function.BiConsumer;
*///?}

/**
 * Recreation of {@link net.minecraft.world.level.levelgen.feature.treedecorators.LeaveVineDecorator} with variable vine type.
 */
@SuppressWarnings("deprecation")
@RequiredArgsConstructor
public class LeaveVineDecorator extends TreeDecorator {
  public static final MapCodec<LeaveVineDecorator> CODEC = RecordCodecBuilder.mapCodec(inst ->
    inst.group(
      BuiltInRegistries.BLOCK.byNameCodec().fieldOf("vines").forGetter(d -> d.vines),
      Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(d -> d.probability)
    ).apply(inst, LeaveVineDecorator::new));

  private final Block vines;
  private final float probability;

  @Override
  protected TreeDecoratorType<?> type() {
    return TinkerStructures.leaveVineDecorator.get();
  }

  //? if >=1.19 {
  @Override
  public void place(TreeDecorator.Context context) {
    RandomSource random = context.random();
    context.leaves().forEach((pos) -> {
      for (Direction direction : Plane.HORIZONTAL) {
        if (random.nextFloat() < this.probability) {
          BlockPos offset = pos.relative(direction);
          if (context.isAir(offset)) {
            addHangingVine(offset, VineBlock.getPropertyForFace(direction.getOpposite()), context);
          }
        }
      }
    });
  }

  /** Places vines at the given position */
  private void placeVine(BlockPos pos, BooleanProperty property, TreeDecorator.Context context) {
    context.setBlock(pos, vines.defaultBlockState().setValue(property, Boolean.TRUE));
  }

  /** Adds a hanging vine around the given position */
  private void addHangingVine(BlockPos pos, BooleanProperty property, TreeDecorator.Context context) {
    placeVine(pos, property, context);
    int i = 4;

    for(BlockPos target = pos.below(); context.isAir(target) && i > 0; --i) {
      placeVine(target, property, context);
      target = target.below();
    }
  }
  //?} else {
  /*/^? if <1.17 {^//^@Override
  public void place(net.minecraft.world.level.WorldGenLevel level, RandomSource random, List<BlockPos> logs, List<BlockPos> leaves, java.util.Set<BlockPos> placed, net.minecraft.world.level.levelgen.structure.BoundingBox bounds) {
    place(level, (pos, state) -> setBlock(level, pos, state, placed, bounds), random, logs, leaves);
  }
  ^//^?} else {^/@Override/^?}^/
  public void place(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> placer, RandomSource random, List<BlockPos> logPositions, List<BlockPos> leafPositions) {
    leafPositions.forEach(pos -> {
      for (Direction direction : Plane.HORIZONTAL) {
        if (random.nextFloat() < this.probability) {
          BlockPos offset = pos.relative(direction);
          if (Feature.isAir(level, offset)) {
            addHangingVine(level, offset, VineBlock.getPropertyForFace(direction.getOpposite()), placer);
          }
        }
      }
    });
  }

  /^ Places vines at the given position ^/
  private void placeVine(BlockPos pos, BooleanProperty property, BiConsumer<BlockPos, BlockState> placer) {
    placer.accept(pos, vines.defaultBlockState().setValue(property, Boolean.TRUE));
  }

  /^ Adds a hanging vine around the given position ^/
  private void addHangingVine(LevelSimulatedReader level, BlockPos pos, BooleanProperty property, BiConsumer<BlockPos, BlockState> placer) {
    placeVine(pos, property, placer);
    int i = 4;

    for (BlockPos target = pos.below(); Feature.isAir(level, target) && i > 0; --i) {
      placeVine(target, property, placer);
      target = target.below();
    }
  }
  *///?}
}
