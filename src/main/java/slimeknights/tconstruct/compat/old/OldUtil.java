package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

// Helpers of the game since 1.17
public final class OldUtil {
  private OldUtil() {}

  private record Pair<A, B>(A first, B second) {}

  public static <T, R> Function<T,R> memoize(Function<T,R> function) {
    Map<T,R> cache = new ConcurrentHashMap<>();
    return key -> cache.computeIfAbsent(key, function);
  }

  public static <A, B, R> BiFunction<A,B,R> memoize(BiFunction<A,B,R> function) {
    Map<Pair<A,B>,R> cache = new ConcurrentHashMap<>();
    return (first, second) -> cache.computeIfAbsent(new Pair<>(first, second), key -> function.apply(key.first(), key.second()));
  }

  // Drops what a container had when its item is destroyed
  public static void onContainerDestroyed(ItemEntity entity, Stream<ItemStack> contents) {
    if (!entity.level.isClientSide) {
      contents.forEach(stack -> entity.level.addFreshEntity(new ItemEntity(entity.level, entity.getX(), entity.getY(), entity.getZ(), stack)));
    }
  }
}
*///?}
