//? if >=26.4 {
/*package slimeknights.tconstruct.shared.command.argument;

import com.mojang.serialization.MapCodec;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

/^* Argument without options that the server sends to the client ^/
public interface TinkerArgument<T> extends SerializableArgument.ContextFree<T> {
  Map<Class<?>,SerializableArgument.Type<?>> TYPES = new HashMap<>();

  /^* Registers the type of an argument. All instances are the same, unlike with a singleton type any of them can be sent ^/
  static <A extends TinkerArgument<?>> void register(ResourceLocation name, A argument) {
    TYPES.put(argument.getClass(), Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, name, new SerializableArgument.Type<>(MapCodec.unit(argument), StreamCodec.of((buffer, value) -> {}, buffer -> argument))));
  }

  @SuppressWarnings("unchecked")
  @Override
  default SerializableArgument.Type<? extends SerializableArgument.ContextFree<T>> type() {
    return (SerializableArgument.Type<? extends SerializableArgument.ContextFree<T>>) TYPES.get(getClass());
  }
}
*///?}
