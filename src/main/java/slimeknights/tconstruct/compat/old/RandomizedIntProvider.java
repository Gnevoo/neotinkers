package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;
import slimeknights.tconstruct.world.TinkerStructures;
import java.util.Random;

// Block with one of its numbers at random, which the game has since 1.17
public class RandomizedIntProvider extends BlockStateProvider {
  public static final Codec<RandomizedIntProvider> CODEC = RecordCodecBuilder.create(inst -> inst.group(
    BlockStateProvider.CODEC.fieldOf("source").forGetter(provider -> provider.source),
    Codec.STRING.fieldOf("property").forGetter(provider -> provider.property),
    IntProvider.CODEC.fieldOf("values").forGetter(provider -> provider.values)
  ).apply(inst, RandomizedIntProvider::new));

  private final BlockStateProvider source;
  private final String property;
  private final IntProvider values;

  public RandomizedIntProvider(BlockStateProvider source, String property, IntProvider values) {
    this.source = source;
    this.property = property;
    this.values = values;
  }

  @Override
  protected BlockStateProviderType<?> type() {
    return TinkerStructures.randomizedInt.get();
  }

  @Override
  public BlockState getState(Random random, BlockPos pos) {
    BlockState state = source.getState(random, pos);
    Property<?> found = state.getBlock().getStateDefinition().getProperty(property);
    return found instanceof IntegerProperty number ? state.setValue(number, values.sample(random)) : state;
  }
}
*///?}
