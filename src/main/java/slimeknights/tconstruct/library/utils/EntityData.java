package slimeknights.tconstruct.library.utils;

//? if >=1.21.6 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/^* Reads and writes the data of entities, which save to value outputs since 1.21.6, using compound tags ^/
public final class EntityData {
  /^* Reads and writes all keys of a compound tag at the root of the value ^/
  private static final MapCodec<CompoundTag> TAG_CODEC = MapCodec.assumeMapUnsafe(CompoundTag.CODEC);

  private EntityData() {}

  /^* Writes all keys of the tag at the root of the output ^/
  public static void write(ValueOutput output, CompoundTag tag) {
    output.store(TAG_CODEC, tag);
  }

  /^* Reads all keys at the root of the input into a compound tag, returning an empty tag if there are none ^/
  public static CompoundTag read(ValueInput input) {
    return input.read(TAG_CODEC).orElseGet(CompoundTag::new);
  }
}
*///?}
