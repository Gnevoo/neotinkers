package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.Random;

// List to choose from, with the format that the files have since 1.17
public record SimpleWeightedRandomList<T>(List<Entry<T>> entries) {
  public record Entry<T>(T data, int weight) {}

  public static <T> Codec<SimpleWeightedRandomList<T>> wrappedCodec(Codec<T> codec) {
    Codec<Entry<T>> entry = RecordCodecBuilder.create(inst -> inst.group(
      codec.fieldOf("data").forGetter(Entry::data),
      Codec.INT.fieldOf("weight").forGetter(Entry::weight)
    ).apply(inst, Entry::new));
    return entry.listOf().xmap(SimpleWeightedRandomList::new, SimpleWeightedRandomList::entries);
  }

  public Optional<T> getRandomValue(Random random) {
    int total = entries.stream().mapToInt(Entry::weight).sum();
    if (total <= 0) {
      return Optional.empty();
    }
    int chosen = random.nextInt(total);
    for (Entry<T> entry : entries) {
      chosen -= entry.weight();
      if (chosen < 0) {
        return Optional.of(entry.data());
      }
    }
    return Optional.empty();
  }
}
*///?}
