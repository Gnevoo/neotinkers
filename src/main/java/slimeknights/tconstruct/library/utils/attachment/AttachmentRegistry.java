package slimeknights.tconstruct.library.utils.attachment;

//? if <1.20.3 {
/*import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/^* Creates data for {@link EntityAttachments}, with the same methods as the registry of Fabric API ^/
public class AttachmentRegistry {
  private static final Map<ResourceLocation,AttachmentType<?>> TYPES = new ConcurrentHashMap<>();

  private AttachmentRegistry() {}

  /^* Data that is not saved ^/
  public static <A> AttachmentType<A> create(ResourceLocation id) {
    return AttachmentRegistry.<A>builder().buildAndRegister(id);
  }

  /^* Data that is not saved, with a default value ^/
  public static <A> AttachmentType<A> createDefaulted(ResourceLocation id, Supplier<A> initializer) {
    return AttachmentRegistry.<A>builder().initializer(initializer).buildAndRegister(id);
  }

  /^* Data that is saved with the entity ^/
  public static <A> AttachmentType<A> createPersistent(ResourceLocation id, Codec<A> codec) {
    return AttachmentRegistry.<A>builder().persistent(codec).buildAndRegister(id);
  }

  public static <A> Builder<A> builder() {
    return new Builder<>();
  }

  /^* Gets the type with the given name, null if it is not ours ^/
  @Nullable
  static AttachmentType<?> get(ResourceLocation id) {
    return TYPES.get(id);
  }

  public static class Builder<A> {
    @Nullable
    private Supplier<A> initializer;
    @Nullable
    private Codec<A> codec;
    private boolean copyOnDeath = false;

    public Builder<A> initializer(Supplier<A> initializer) {
      this.initializer = initializer;
      return this;
    }

    public Builder<A> persistent(Codec<A> codec) {
      this.codec = codec;
      return this;
    }

    public Builder<A> copyOnDeath() {
      this.copyOnDeath = true;
      return this;
    }

    public AttachmentType<A> buildAndRegister(ResourceLocation id) {
      AttachmentType<A> type = new AttachmentType<>(id, initializer, codec, copyOnDeath);
      TYPES.put(id, type);
      return type;
    }
  }
}
*///?}
