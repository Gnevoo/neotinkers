package slimeknights.tconstruct.library.tools.capability;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.NbtOps;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Codec;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.world.entity.Entity;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Capability to allow an entity to store modifiers, used on projectiles fired from modifiable items.
 */
public class EntityModifierCapability {
  /** Default instance to use with orElse */
  public static final EntityModifiers EMPTY = new EntityModifiers() {
    @Override
    public ModifierNBT getModifiers() {
      return ModifierNBT.EMPTY;
    }

    @Override
    public void setModifiers(ModifierNBT nbt) {}

    @Override
    public void addModifiers(ModifierNBT nbt) {}
  };

  private EntityModifierCapability() {}

  /* Static helpers */

  /** List of predicates to check if the entity supports this capability */
  private static final List<Predicate<Entity>> ENTITY_PREDICATES = new ArrayList<>();

  /** Saved so projectiles keep their modifiers */
  private static final AttachmentType<Storage> ATTACHMENT = AttachmentRegistry.createPersistent(TConstruct.getResource("modifiers"), Storage.CODEC);

  /** Gets the capability for the entity or an empty instance if missing */
  public static EntityModifiers getCapability(Entity entity) {
    // only supported entities may get new data
    if (entity.hasAttached(ATTACHMENT) || supportCapability(entity)) {
      return entity.getAttachedOrCreate(ATTACHMENT, Storage::new);
    }
    return EMPTY;
  }

  /** Gets the data or an empty instance if missing */
  public static ModifierNBT getOrEmpty(Entity entity) {
    Storage storage = entity.getAttached(ATTACHMENT);
    return storage != null ? storage.getModifiers() : ModifierNBT.EMPTY;
  }

  /** Checks if the given entity supports this capability */
  public static boolean supportCapability(Entity entity) {
    for (Predicate<Entity> entityPredicate : ENTITY_PREDICATES) {
      if (entityPredicate.test(entity)) {
        return true;
      }
    }
    return false;
  }

  /** Registers a predicate of entites that need this capability */
  public static void registerEntityPredicate(Predicate<Entity> predicate) {
    ENTITY_PREDICATES.add(predicate);
  }

  /** Modifiers of an entity */
  private static class Storage implements EntityModifiers {
    private static final Codec<Storage> CODEC = Codec.PASSTHROUGH.xmap(
      dynamic -> new Storage(ModifierNBT.readFromNBT(dynamic.convert(NbtOps.INSTANCE).getValue())),
      storage -> new Dynamic<>(NbtOps.INSTANCE, storage.modifiers.serializeToNBT()));

    @Getter @Setter
    private ModifierNBT modifiers;

    private Storage(ModifierNBT modifiers) {
      this.modifiers = modifiers;
    }

    private Storage() {
      this(ModifierNBT.EMPTY);
    }
  }

  /** Interface for callers to use */
  public interface EntityModifiers {
    /** Gets the stored modifiers */
    ModifierNBT getModifiers();

    /** Sets the stored modifiers */
    void setModifiers(ModifierNBT nbt);

    /** Adds additional modifiers to the stored modifiers */
    default void addModifiers(ModifierNBT nbt) {
      ModifierNBT existing = getModifiers();
      if (existing.isEmpty()) {
        setModifiers(nbt);
      } else {
        setModifiers(ModifierNBT.builder().add(existing).add(nbt).build());
      }
    }
  }
}
