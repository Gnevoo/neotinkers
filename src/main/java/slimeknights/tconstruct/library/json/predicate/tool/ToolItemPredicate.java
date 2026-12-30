package slimeknights.tconstruct.library.json.predicate.tool;

//? if <1.20.5 {
/*import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import net.minecraft.advancements.critereon.ItemPredicate;

import javax.annotation.Nullable;

/^* Part of {@link ItemPredicate} that keeps our predicate, as it only has a list of them since 1.20.5. The format is the same as there. ^/
public interface ToolItemPredicate {
  String KEY = "predicates";

  /^* Gets the predicate for the tool, null if there is none ^/
  @Nullable
  ToolStackItemPredicate tconstruct$getTool();

  /^* Sets the predicate for the tool. Only call this on new predicates ^/
  void tconstruct$setTool(@Nullable ToolStackItemPredicate predicate);

  /^* Extends the codec of the item predicate to handle ours ^/
  static Codec<ItemPredicate> wrap(Codec<ItemPredicate> original) {
    return new Codec<>() {
      @Override
      public <T> DataResult<Pair<ItemPredicate,T>> decode(DynamicOps<T> ops, T input) {
        return original.decode(ops, input).flatMap(result -> {
          T predicates = ops.get(input, KEY).result().orElse(null);
          if (predicates == null) {
            return DataResult.success(result);
          }
          return ops.getMap(predicates).flatMap(map -> {
            String unknown = map.entries().map(entry -> ops.getStringValue(entry.getFirst()).result().orElse("")).filter(key -> !key.equals(ToolStackItemPredicate.ID.toString())).findFirst().orElse(null);
            if (unknown != null) {
              return DataResult.error(() -> "Unknown item predicate " + unknown);
            }
            T tool = map.get(ToolStackItemPredicate.ID.toString());
            if (tool == null) {
              return DataResult.success(result);
            }
            return ToolStackItemPredicate.CODEC.parse(ops, tool).map(predicate -> {
              ((ToolItemPredicate)(Object)result.getFirst()).tconstruct$setTool(predicate);
              return result;
            });
          });
        });
      }

      @Override
      public <T> DataResult<T> encode(ItemPredicate predicate, DynamicOps<T> ops, T prefix) {
        ToolStackItemPredicate tool = ((ToolItemPredicate)(Object)predicate).tconstruct$getTool();
        DataResult<T> result = original.encode(predicate, ops, prefix);
        if (tool == null) {
          return result;
        }
        return result.flatMap(map -> ToolStackItemPredicate.CODEC.encodeStart(ops, tool)
          .flatMap(value -> ops.mergeToMap(map, ops.createString(KEY), ops.createMap(java.util.Map.of(ops.createString(ToolStackItemPredicate.ID.toString()), value)))));
      }
    };
  }
}
*///?}
