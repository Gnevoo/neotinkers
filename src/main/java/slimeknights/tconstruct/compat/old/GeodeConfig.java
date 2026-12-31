package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import java.util.List;

// Shape and blocks of a geode, with the format that the files have since 1.17
public record GeodeConfig(Blocks blocks, Layers layers, Crack crack, double potentialChance, double alternateChance, boolean needsAlternate,
                          IntProvider wallDistance, IntProvider points, IntProvider pointOffset, int minOffset, int maxOffset, double noise, int maxInvalid) implements FeatureConfiguration {
  public static final Codec<GeodeConfig> CODEC = RecordCodecBuilder.create(inst -> inst.group(
    Blocks.CODEC.fieldOf("blocks").forGetter(GeodeConfig::blocks),
    Layers.CODEC.fieldOf("layers").forGetter(GeodeConfig::layers),
    Crack.CODEC.fieldOf("crack").forGetter(GeodeConfig::crack),
    Codec.DOUBLE.fieldOf("use_potential_placements_chance").forGetter(GeodeConfig::potentialChance),
    Codec.DOUBLE.fieldOf("use_alternate_layer0_chance").forGetter(GeodeConfig::alternateChance),
    Codec.BOOL.fieldOf("placements_require_layer0_alternate").forGetter(GeodeConfig::needsAlternate),
    IntProvider.CODEC.fieldOf("outer_wall_distance").forGetter(GeodeConfig::wallDistance),
    IntProvider.CODEC.fieldOf("distribution_points").forGetter(GeodeConfig::points),
    IntProvider.CODEC.fieldOf("point_offset").forGetter(GeodeConfig::pointOffset),
    Codec.INT.fieldOf("min_gen_offset").forGetter(GeodeConfig::minOffset),
    Codec.INT.fieldOf("max_gen_offset").forGetter(GeodeConfig::maxOffset),
    Codec.DOUBLE.fieldOf("noise_multiplier").forGetter(GeodeConfig::noise),
    Codec.INT.fieldOf("invalid_blocks_threshold").forGetter(GeodeConfig::maxInvalid)
  ).apply(inst, GeodeConfig::new));

  // From the inside to the outside. The buds grow in the alternate blocks
  public record Blocks(BlockStateProvider filling, BlockStateProvider inner, BlockStateProvider alternate, BlockStateProvider middle, BlockStateProvider outer, List<BlockState> buds) {
    public static final Codec<Blocks> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      BlockStateProvider.CODEC.fieldOf("filling_provider").forGetter(Blocks::filling),
      BlockStateProvider.CODEC.fieldOf("inner_layer_provider").forGetter(Blocks::inner),
      BlockStateProvider.CODEC.fieldOf("alternate_inner_layer_provider").forGetter(Blocks::alternate),
      BlockStateProvider.CODEC.fieldOf("middle_layer_provider").forGetter(Blocks::middle),
      BlockStateProvider.CODEC.fieldOf("outer_layer_provider").forGetter(Blocks::outer),
      BlockState.CODEC.listOf().fieldOf("inner_placements").forGetter(Blocks::buds)
    ).apply(inst, Blocks::new));
  }

  public record Layers(double filling, double inner, double middle, double outer) {
    public static final Codec<Layers> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      Codec.DOUBLE.fieldOf("filling").forGetter(Layers::filling),
      Codec.DOUBLE.fieldOf("inner_layer").forGetter(Layers::inner),
      Codec.DOUBLE.fieldOf("middle_layer").forGetter(Layers::middle),
      Codec.DOUBLE.fieldOf("outer_layer").forGetter(Layers::outer)
    ).apply(inst, Layers::new));
  }

  public record Crack(double chance, double size, int offset) {
    public static final Codec<Crack> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      Codec.DOUBLE.fieldOf("generate_crack_chance").forGetter(Crack::chance),
      Codec.DOUBLE.fieldOf("base_crack_size").forGetter(Crack::size),
      Codec.INT.fieldOf("crack_point_offset").forGetter(Crack::offset)
    ).apply(inst, Crack::new));
  }
}
*///?}
