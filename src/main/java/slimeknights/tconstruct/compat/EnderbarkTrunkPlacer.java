package slimeknights.tconstruct.compat;

//? if <1.19 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
/^? if >=1.18.2 {^/import net.minecraft.core.RegistryCodecs;/^?}^/
import net.minecraft.tags.FluidTags;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import slimeknights.tconstruct.world.TinkerStructures;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

// The trunk and the roots of the enderbark trees, made as the mangroves of 1.19. The trees had no roots before, so the trunk places them
public class EnderbarkTrunkPlacer extends TrunkPlacer {
  private static final Codec<HolderSet<Block>> BLOCKS = RegistryCodecs.homogeneousList(Registry.BLOCK_REGISTRY);
  public static final Codec<EnderbarkTrunkPlacer> CODEC = RecordCodecBuilder.create(inst -> trunkPlacerParts(inst).and(inst.group(
    IntProvider.POSITIVE_CODEC.fieldOf("extra_branch_steps").forGetter(placer -> placer.branchSteps),
    Codec.floatRange(0.0F, 1.0F).fieldOf("place_branch_per_log_probability").forGetter(placer -> placer.branchChance),
    IntProvider.NON_NEGATIVE_CODEC.fieldOf("extra_branch_length").forGetter(placer -> placer.branchLength),
    BLOCKS.fieldOf("can_grow_through").forGetter(placer -> placer.canGrowThrough),
    Roots.CODEC.fieldOf("root_placer").forGetter(placer -> placer.roots)
  )).apply(inst, EnderbarkTrunkPlacer::new));

  private final IntProvider branchSteps;
  private final float branchChance;
  private final IntProvider branchLength;
  private final HolderSet<Block> canGrowThrough;
  private final Roots roots;

  public EnderbarkTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, IntProvider branchSteps, float branchChance, IntProvider branchLength, HolderSet<Block> canGrowThrough, Roots roots) {
    super(baseHeight, heightRandA, heightRandB);
    this.branchSteps = branchSteps;
    this.branchChance = branchChance;
    this.branchLength = branchLength;
    this.canGrowThrough = canGrowThrough;
    this.roots = roots;
  }

  @Override
  protected TrunkPlacerType<?> type() {
    return TinkerStructures.enderbarkTrunkPlacer.get();
  }

  /^? if <1.17 {^//^@Override
  public List<FoliageAttachment> placeTrunk(net.minecraft.world.level.LevelSimulatedRW level, Random random, int height, BlockPos ground, java.util.Set<BlockPos> logs, net.minecraft.world.level.levelgen.structure.BoundingBox bounds, TreeConfiguration config) {
    return placeTrunk(level, (pos, state) -> {
      setBlock(level, pos, state, bounds);
      logs.add(pos.immutable());
    }, random, height, ground, config);
  }
  ^//^?} else {^/@Override/^?}^/
  public List<FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos,BlockState> placer, Random random, int height, BlockPos ground, TreeConfiguration config) {
    List<FoliageAttachment> foliage = new ArrayList<>();
    BlockPos origin = ground.above(roots.offset.sample(random));
    // without place for the roots there is no tree
    if (!roots.place(level, placer, random, ground, origin)) {
      return foliage;
    }
    for (int i = 0; i < height; i++) {
      BlockPos pos = origin.above(i);
      if (placeTrunkLog(level, placer, random, pos, config) && i < height - 1 && random.nextFloat() < branchChance) {
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int length = branchLength.sample(random);
        int start = Math.max(0, length - branchLength.sample(random) - 1);
        placeBranch(level, placer, random, height, config, foliage, pos, direction, start, branchSteps.sample(random));
      }
      if (i == height - 1) {
        foliage.add(new FoliageAttachment(pos.above(), 0, false));
      }
    }
    return foliage;
  }

  private void placeBranch(LevelSimulatedReader level, BiConsumer<BlockPos,BlockState> placer, Random random, int height, TreeConfiguration config, List<FoliageAttachment> foliage, BlockPos log, Direction direction, int start, int steps) {
    int top = log.getY() + start;
    int x = log.getX();
    int z = log.getZ();
    for (int i = start; i < height && steps > 0; i++, steps--) {
      if (i >= 1) {
        x += direction.getStepX();
        z += direction.getStepZ();
        top = log.getY() + i;
        BlockPos pos = new BlockPos(x, top, z);
        if (placeTrunkLog(level, placer, random, pos, config)) {
          top++;
        }
        foliage.add(new FoliageAttachment(pos, 0, false));
      }
    }
    if (top - log.getY() > 1) {
      BlockPos pos = new BlockPos(x, top, z);
      foliage.add(new FoliageAttachment(pos, 0, false));
      foliage.add(new FoliageAttachment(pos.below(2), 0, false));
    }
  }

  private boolean placeTrunkLog(LevelSimulatedReader level, BiConsumer<BlockPos,BlockState> placer, Random random, BlockPos pos, TreeConfiguration config) {
    if (TreeFeature.validTreePos(level, pos) || level.isStateAtPosition(pos, state -> state.is(canGrowThrough))) {
      placer.accept(pos, config.trunkProvider.getState(random, pos));
      return true;
    }
    return false;
  }

  // Roots that replace some blocks
  public record Variant(HolderSet<Block> matches, BlockStateProvider state) {
    public static final Codec<Variant> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      BLOCKS.fieldOf("matches").forGetter(Variant::matches),
      BlockStateProvider.CODEC.fieldOf("state_provider").forGetter(Variant::state)
    ).apply(inst, Variant::new));
  }

  // Shape of the roots
  public record Placement(HolderSet<Block> canGrowThrough, HolderSet<Block> muddyRootsIn, BlockStateProvider muddyRoots, int maxWidth, int maxLength, float skewChance) {
    public static final Codec<Placement> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      BLOCKS.fieldOf("can_grow_through").forGetter(Placement::canGrowThrough),
      BLOCKS.fieldOf("muddy_roots_in").forGetter(Placement::muddyRootsIn),
      BlockStateProvider.CODEC.fieldOf("muddy_roots_provider").forGetter(Placement::muddyRoots),
      Codec.intRange(1, 12).fieldOf("max_root_width").forGetter(Placement::maxWidth),
      Codec.intRange(1, 64).fieldOf("max_root_length").forGetter(Placement::maxLength),
      Codec.floatRange(0.0F, 1.0F).fieldOf("random_skew_chance").forGetter(Placement::skewChance)
    ).apply(inst, Placement::new));
  }

  // Everything about the roots
  public record Roots(IntProvider offset, BlockStateProvider root, Placement placement, List<Variant> variants) {
    public static final Codec<Roots> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      IntProvider.CODEC.fieldOf("trunk_offset_y").forGetter(Roots::offset),
      BlockStateProvider.CODEC.fieldOf("root_provider").forGetter(Roots::root),
      Placement.CODEC.fieldOf("mangrove_root_placement").forGetter(Roots::placement),
      Variant.CODEC.listOf().fieldOf("root_variants").forGetter(Roots::variants)
    ).apply(inst, Roots::new));

    private boolean canPlace(LevelSimulatedReader level, BlockPos pos) {
      return TreeFeature.validTreePos(level, pos) || level.isStateAtPosition(pos, state -> state.is(placement.canGrowThrough));
    }

    // Places the roots below the trunk, returns false if they do not reach the ground
    private boolean place(LevelSimulatedReader level, BiConsumer<BlockPos,BlockState> placer, Random random, BlockPos ground, BlockPos origin) {
      for (BlockPos pos = ground; pos.getY() < origin.getY(); pos = pos.above()) {
        if (!canPlace(level, pos)) {
          return false;
        }
      }
      List<BlockPos> positions = new ArrayList<>();
      positions.add(origin.below());
      for (Direction direction : Direction.Plane.HORIZONTAL) {
        BlockPos start = origin.relative(direction);
        List<BlockPos> side = new ArrayList<>();
        if (!simulate(level, random, start, direction, origin, side, 0)) {
          return false;
        }
        positions.addAll(side);
        positions.add(start);
      }
      positions.forEach(pos -> placeRoot(level, placer, random, pos));
      return true;
    }

    private boolean simulate(LevelSimulatedReader level, Random random, BlockPos pos, Direction direction, BlockPos origin, List<BlockPos> positions, int length) {
      if (length == placement.maxLength || positions.size() > placement.maxLength) {
        return false;
      }
      for (BlockPos next : nextPositions(pos, direction, random, origin)) {
        if (canPlace(level, next)) {
          positions.add(next);
          if (!simulate(level, random, next, direction, origin, positions, length + 1)) {
            return false;
          }
        }
      }
      return true;
    }

    private List<BlockPos> nextPositions(BlockPos pos, Direction direction, Random random, BlockPos origin) {
      BlockPos below = pos.below();
      BlockPos side = pos.relative(direction);
      int distance = pos.distManhattan(origin);
      if (distance > placement.maxWidth - 3 && distance <= placement.maxWidth) {
        return random.nextFloat() < placement.skewChance ? List.of(below, side.below()) : List.of(below);
      }
      if (distance > placement.maxWidth || random.nextFloat() < placement.skewChance) {
        return List.of(below);
      }
      return random.nextBoolean() ? List.of(side) : List.of(below);
    }

    private void placeRoot(LevelSimulatedReader level, BiConsumer<BlockPos,BlockState> placer, Random random, BlockPos pos) {
      BlockStateProvider provider = null;
      for (Variant variant : variants) {
        if (level.isStateAtPosition(pos, state -> state.is(variant.matches))) {
          provider = variant.state;
          break;
        }
      }
      if (provider == null && level.isStateAtPosition(pos, state -> state.is(placement.muddyRootsIn))) {
        provider = placement.muddyRoots;
      }
      if (provider == null && canPlace(level, pos)) {
        provider = root;
      }
      if (provider != null) {
        BlockState state = provider.getState(random, pos);
        if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
          state = state.setValue(BlockStateProperties.WATERLOGGED, /^? if <1.17 {^//^level.isStateAtPosition(pos, current -> current.getFluidState().is(FluidTags.WATER))^//^?} else {^/level.isFluidAtPosition(pos, fluid -> fluid.is(FluidTags.WATER))/^?}^/);
        }
        placer.accept(pos, state);
      }
    }
  }
}
*///?}
