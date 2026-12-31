package slimeknights.tconstruct.common;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

/** Effect extension with a few helpers */
public class TinkerEffect extends MobEffect {
  /** If true, effect is visible, false for hidden */
  private final boolean show;
  public TinkerEffect(MobEffectCategory typeIn, boolean show) {
    this(typeIn, 0xffffff, show);
  }

  public TinkerEffect(MobEffectCategory typeIn, int color, boolean show) {
    super(typeIn, color);
    this.show = show;
  }

  // override to change return type
  //? if >=1.21 {
  @Override
  public TinkerEffect addAttributeModifier(Holder<Attribute> pAttribute, ResourceLocation pId, double pAmount, Operation pOperation) {
    super.addAttributeModifier(pAttribute, pId, pAmount, pOperation);
    return this;
  }
  //?} elif >=1.20.5 {
  /*public TinkerEffect addAttributeModifier(Holder<Attribute> pAttribute, ResourceLocation pId, double pAmount, Operation pOperation) {
    super.addAttributeModifier(pAttribute, slimeknights.mantle.util.AttributeIds.uuid(pId).toString(), pAmount, pOperation);
    return this;
  }
  *///?} else {
  /*public TinkerEffect addAttributeModifier(Attribute pAttribute, ResourceLocation pId, double pAmount, Operation pOperation) {
    super.addAttributeModifier(pAttribute, slimeknights.mantle.util.AttributeIds.uuid(pId).toString(), pAmount, pOperation);
    return this;
  }

  public TinkerEffect addAttributeModifier(Holder<Attribute> pAttribute, ResourceLocation pId, double pAmount, Operation pOperation) {
    return addAttributeModifier(pAttribute.value(), pId, pAmount, pOperation);
  }
  *///?}

  /* Visibility */

  /**
   * Checks if this effect is hidden from the HUD and inventory effect displays
   * @return  True if the effect should not be displayed
   */
  public boolean isHidden() {
    return !show;
  }

  /**
   * Checks if this effect is hidden from the inventory effect display. Defaults to {@link #isHidden()}.
   * @return  True if the effect should not be displayed in the inventory
   */
  public boolean isHiddenInInventory() {
    return isHidden();
  }

  /**
   * Removes the effects that are hidden from the given collection
   * @param effects  Active effects
   * @return  List of effects that should be displayed
   */
  public static List<MobEffectInstance> removeHidden(Collection<MobEffectInstance> effects) {
    List<MobEffectInstance> visible = new ArrayList<>(effects.size());
    for (MobEffectInstance instance : effects) {
      if (!(instance.getEffect().value() instanceof TinkerEffect effect) || !effect.isHidden()) {
        visible.add(instance);
      }
    }
    return visible;
  }

  /**
   * Removes the effects hidden from the inventory from the given collection
   * @param effects  Active effects
   * @return  List of effects that should be displayed in the inventory
   */
  public static List<MobEffectInstance> removeHiddenInInventory(Collection<MobEffectInstance> effects) {
    List<MobEffectInstance> visible = new ArrayList<>(effects.size());
    for (MobEffectInstance instance : effects) {
      if (!(instance.getEffect().value() instanceof TinkerEffect effect) || !effect.isHiddenInInventory()) {
        visible.add(instance);
      }
    }
    return visible;
  }

  /* Helpers */

  /**
   * Applies this potion to an entity
   * @param entity    Entity
   * @param duration  Duration
   * @return  Applied instance
   * @deprecated use {@link LivingEntity#addEffect(MobEffectInstance)}
   */
  @Deprecated
  public MobEffectInstance apply(LivingEntity entity, int duration) {
    return this.apply(entity, duration, 0);
  }

  /**
   * Applies this potion to an entity
   * @param entity    Entity
   * @param duration  Duration
   * @param level     Effect level
   * @return  Applied instance
   * @deprecated use {@link LivingEntity#addEffect(MobEffectInstance)}
   */
  @Deprecated
  public MobEffectInstance apply(LivingEntity entity, int duration, int level) {
    return this.apply(entity, duration, level, false);
  }

  /**
   * Applies this potion to an entity
   * @param entity    Entity
   * @param duration  Duration
   * @param amplifier Effect level
   * @param showIcon  If true, shows an icon in the HUD
   * @return  Applied instance
   * @deprecated use {@link LivingEntity#addEffect(MobEffectInstance)}
   */
  @Deprecated
  public MobEffectInstance apply(LivingEntity entity, int duration, int amplifier, boolean showIcon) {
    //? if >=1.20.5 {
    MobEffectInstance effect = new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this), duration, amplifier, false, false, showIcon);
    //?} else {
    /*MobEffectInstance effect = new MobEffectInstance(this, duration, amplifier, false, false, showIcon);
    *///?}
    entity.addEffect(effect);
    return effect;
  }

  /**
   * Gets the level of the effect on the entity starting from 1, or 0 if not active
   * @param entity  Entity to check
   * @return  Level, or 0 if inactive
   */
  public static int getLevel(LivingEntity entity, Holder<MobEffect> effect) {
    return getAmplifier(entity, effect) + 1;
  }

  /**
   * Gets the level of the effect on the entity starting from 1, or 0 if not active
   * @param entity  Entity to check
   * @return  Level, or 0 if inactive
   */
  public static int getLevel(LivingEntity entity, MobEffect effect) {
    return getAmplifier(entity, effect) + 1;
  }

  /**
   * Gets the level of the effect on the entity starting from 1, or 0 if not active
   * @param entity  Entity to check
   * @return  Level, or 0 if inactive
   */
  public static int getLevel(LivingEntity entity, Supplier<? extends MobEffect> effect) {
    return getAmplifier(entity, effect.get()) + 1;
  }

  /**
   * Gets the amplifier of the effect on the entity starting from 0, or -1 if not active
   * @param entity  Entity to check
   * @return  Amplifier, or -1 if inactive
   */
  public static int getAmplifier(LivingEntity entity, Holder<MobEffect> effect) {
    MobEffectInstance instance = entity.getEffect(effect/*? if <1.20.5 {*//*.value()*//*?}*/);
    if (instance != null) {
      return instance.getAmplifier();
    }
    return -1;
  }

  /**
   * Gets the amplifier of the effect on the entity starting from 0, or -1 if not active
   * @param entity  Entity to check
   * @return  Amplifier, or -1 if inactive
   */
  public static int getAmplifier(LivingEntity entity, MobEffect effect) {
    return getAmplifier(entity, BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect));
  }
}
