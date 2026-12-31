package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;

// Number between two, with the format that the files have since 1.17
public record IntProvider(int min, int max) {
  private static final Codec<IntProvider> RANGE = RecordCodecBuilder.create(inst -> inst.group(
    Codec.INT.fieldOf("min_inclusive").forGetter(IntProvider::min),
    Codec.INT.fieldOf("max_inclusive").forGetter(IntProvider::max)
  ).apply(inst, IntProvider::new));
  public static final Codec<IntProvider> CODEC = Codec.either(Codec.INT, RANGE.fieldOf("value").codec()).xmap(
    either -> either.map(value -> new IntProvider(value, value), range -> range),
    range -> range.min == range.max ? Either.left(range.min) : Either.right(range));
  public static final Codec<IntProvider> NON_NEGATIVE_CODEC = CODEC;
  public static final Codec<IntProvider> POSITIVE_CODEC = CODEC;

  public int sample(Random random) {
    return min + random.nextInt(max - min + 1);
  }
}
*///?}
