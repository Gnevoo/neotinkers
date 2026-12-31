package slimeknights.tconstruct.library.utils.attachment;

//? if <1.20.3 {
/*import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/^*
 * Stores data on entities. It is saved in the same place as the data attachments of Fabric API, so worlds keep it when
 * they are opened in a newer version.
 ^/
public class EntityAttachments {
  private static final String KEY = "fabric:attachments";

  private EntityAttachments() {}

  /^* Implemented by all entities ^/
  public interface Holder {
    /^* Gets the data, null if there is none yet ^/
    @Nullable
    Map<AttachmentType<?>,Object> tconstruct$getAttachments();

    void tconstruct$setAttachments(@Nullable Map<AttachmentType<?>,Object> attachments);
  }

  /^* Registers the event that copies the data to the player that respawns ^/
  public static void init() {
    ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> copy(oldPlayer, newPlayer, !alive));
  }

  /^* Copies the data to the entity that replaces another ^/
  public static void copy(Entity from, Entity to, boolean death) {
    Map<AttachmentType<?>,Object> attachments = ((Holder) from).tconstruct$getAttachments();
    if (attachments != null) {
      attachments.forEach((type, value) -> {
        if (!death || type.copyOnDeath()) {
          getOrCreateMap(to).put(type, value);
        }
      });
    }
  }

  private static Map<AttachmentType<?>,Object> getOrCreateMap(Entity entity) {
    Holder holder = (Holder) entity;
    Map<AttachmentType<?>,Object> attachments = holder.tconstruct$getAttachments();
    if (attachments == null) {
      attachments = new IdentityHashMap<>();
      holder.tconstruct$setAttachments(attachments);
    }
    return attachments;
  }

  @Nullable
  @SuppressWarnings("unchecked")
  public static <A> A getAttached(Entity entity, AttachmentType<A> type) {
    Map<AttachmentType<?>,Object> attachments = ((Holder) entity).tconstruct$getAttachments();
    return attachments == null ? null : (A) attachments.get(type);
  }

  public static boolean hasAttached(Entity entity, AttachmentType<?> type) {
    return getAttached(entity, type) != null;
  }

  public static <A> A getAttachedOrCreate(Entity entity, AttachmentType<A> type) {
    return getAttachedOrCreate(entity, type, Objects.requireNonNull(type.initializer()));
  }

  public static <A> A getAttachedOrCreate(Entity entity, AttachmentType<A> type, Supplier<A> initializer) {
    A value = getAttached(entity, type);
    if (value == null) {
      value = initializer.get();
      getOrCreateMap(entity).put(type, value);
    }
    return value;
  }

  public static void removeAttached(Entity entity, AttachmentType<?> type) {
    Map<AttachmentType<?>,Object> attachments = ((Holder) entity).tconstruct$getAttachments();
    if (attachments != null) {
      attachments.remove(type);
    }
  }

  /^* Adds the data to what Fabric API saved, if it did ^/
  public static void save(Entity entity, CompoundTag nbt) {
    Map<AttachmentType<?>,Object> attachments = ((Holder) entity).tconstruct$getAttachments();
    if (attachments == null) {
      return;
    }
    CompoundTag saved = nbt.getCompound(KEY);
    attachments.forEach((type, value) -> save(type, value, saved));
    if (!saved.isEmpty()) {
      nbt.put(KEY, saved);
    }
  }

  @SuppressWarnings("unchecked")
  private static <A> void save(AttachmentType<A> type, Object value, CompoundTag saved) {
    Codec<A> codec = type.codec();
    if (codec != null) {
      codec.encodeStart(NbtOps.INSTANCE, (A) value)
           .resultOrPartial(error -> TConstruct.LOG.warn("Could not save {}: {}", type.id(), error))
           .ifPresent(tag -> saved.put(type.id().toString(), tag));
    }
  }

  /^* Replaces the saved data of the entity ^/
  public static void load(Entity entity, CompoundTag nbt) {
    Map<AttachmentType<?>,Object> attachments = new IdentityHashMap<>();
    if (nbt.contains(KEY, Tag.TAG_COMPOUND)) {
      CompoundTag saved = nbt.getCompound(KEY);
      for (String key : saved.getAllKeys()) {
        ResourceLocation id = ResourceLocation.tryParse(key);
        AttachmentType<?> type = id == null ? null : AttachmentRegistry.get(id);
        // the rest belongs to other mods
        if (type != null && type.codec() != null) {
          type.codec().parse(NbtOps.INSTANCE, saved.get(key))
              .resultOrPartial(error -> TConstruct.LOG.warn("Could not load {}: {}", key, error))
              .ifPresent(value -> attachments.put(type, value));
        }
      }
    }
    // data that is not saved stays
    Map<AttachmentType<?>,Object> old = ((Holder) entity).tconstruct$getAttachments();
    if (old != null) {
      old.forEach((type, value) -> {
        if (type.codec() == null) {
          attachments.put(type, value);
        }
      });
    }
    ((Holder) entity).tconstruct$setAttachments(attachments.isEmpty() ? null : attachments);
  }
}
*///?}
