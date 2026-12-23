package slimeknights.tconstruct.library.utils;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Set;

/**
 * Per-instance curative items for {@link MobEffectInstance}.
 * <p>
 * Vanilla removes every effect when milk is drunk or a totem of undying saves the entity. This helper lets an effect
 * instance control which items cure it:
 * <ul>
 *   <li>{@code null}: default behavior, cured by milk unless the effect is an {@link UncurableEffect}.</li>
 *   <li>empty list: nothing cures the effect.</li>
 *   <li>any other list: exactly those items cure it, and milk no longer does.</li>
 * </ul>
 * The cures are stored on the instance by {@code MobEffectInstanceMixin} and saved with the instance's NBT.
 */
public final class TinkerEffectCures {
  private TinkerEffectCures() {}

  /** Duck interface implemented by {@link MobEffectInstance} through a mixin to store the custom cures. */
  public interface CurableEffectInstance {
    /** Gets the custom cures of the instance, null for the default ones. The set is immutable. */
    @Nullable
    Set<Item> tconstruct$getCures();

    /** Sets the custom cures of the instance, null for the default ones. The set is copied. */
    void tconstruct$setCures(@Nullable Set<Item> cures);
  }

  /** Marker for effects that nothing cures by default. */
  public interface UncurableEffect {}

  /**
   * Applies a list of curative items to an effect instance.
   * @param instance  Effect instance to modify
   * @param items     Items allowed to cure the effect, null for the default cures, empty for none
   */
  public static void setCures(MobEffectInstance instance, @Nullable List<Item> items) {
    ((CurableEffectInstance) instance).tconstruct$setCures(items == null ? null : Set.copyOf(items));
  }

  /**
   * Checks if anything can cure the effect.
   * @param instance  Effect instance
   * @return  True if at least one item cures it
   */
  public static boolean isCurable(MobEffectInstance instance) {
    Set<Item> cures = ((CurableEffectInstance) instance).tconstruct$getCures();
    if (cures != null) {
      return !cures.isEmpty();
    }
    return !(instance.getEffect().value() instanceof UncurableEffect);
  }

  /**
   * Checks if the given item cures the effect.
   * @param instance  Effect instance
   * @param item      Item curing the effect
   * @return  True if the item cures the effect
   */
  public static boolean isCuredBy(MobEffectInstance instance, Item item) {
    Set<Item> cures = ((CurableEffectInstance) instance).tconstruct$getCures();
    if (cures != null) {
      return cures.contains(item);
    }
    return item == Items.MILK_BUCKET && !(instance.getEffect().value() instanceof UncurableEffect);
  }

  /**
   * Removes all effects on the entity cured by the given item. Server side only.
   * @param entity  Entity to cure
   * @param item    Item curing the effects
   * @return  True if any effect was removed
   * @see #isCuredBy(MobEffectInstance, Item)
   */
  public static boolean cure(LivingEntity entity, Item item) {
    if (entity.level().isClientSide) {
      return false;
    }
    boolean cured = false;
    for (MobEffectInstance instance : List.copyOf(entity.getActiveEffects())) {
      if (isCuredBy(instance, item)) {
        entity.removeEffect(instance.getEffect());
        cured = true;
      }
    }
    return cured;
  }
}
