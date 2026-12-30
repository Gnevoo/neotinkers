package slimeknights.tconstruct.shared;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
//? if >=1.21.2 {
/*import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
*///?} else {
import net.minecraft.world.food.FoodProperties.Builder;
//?}
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.shared.block.SlimeType;
import slimeknights.tconstruct.world.block.FoliageType;

import java.util.function.Supplier;

@SuppressWarnings("WeakerAccess")
public final class TinkerFood {
  private TinkerFood() {}

  //? if >=1.21.2 {
  /*/^* Way to eat each food. Since Minecraft 1.21.2 the effects are not part of the food; different foods may be equal, so compare by identity ^/
  private static final java.util.Map<FoodProperties, Consumable> CONSUMABLES = new java.util.IdentityHashMap<>();

  /^* Gets the effects and the speed for eating the given food ^/
  public static Consumable consumable(FoodProperties food) {
    return CONSUMABLES.getOrDefault(food, Consumables.DEFAULT_FOOD);
  }

  /^* Builder for a food along with its effects ^/
  private static class Builder extends FoodProperties.Builder {
    private final Consumable.Builder consumable = Consumables.defaultFood();

    @Override
    public Builder nutrition(int nutrition) {
      super.nutrition(nutrition);
      return this;
    }

    @Override
    public Builder saturationModifier(float saturation) {
      super.saturationModifier(saturation);
      return this;
    }

    @Override
    public Builder alwaysEdible() {
      super.alwaysEdible();
      return this;
    }

    /^* Adds an effect with the given chance ^/
    public Builder effect(MobEffectInstance effect, float probability) {
      consumable.onConsume(new ApplyStatusEffectsConsumeEffect(effect, probability));
      return this;
    }

    /^* Makes eating take half the time ^/
    public Builder fast() {
      consumable.consumeSeconds(0.8f);
      return this;
    }

    @Override
    public FoodProperties build() {
      FoodProperties food = super.build();
      CONSUMABLES.put(food, consumable.build());
      return food;
    }
  }
  *///?}

  /** Wraps a registered TConstruct effect as a holder for use in {@link MobEffectInstance} */
  private static /*? if >=1.20.5 {*/Holder<MobEffect>/*?} else {*//*MobEffect*//*?}*/ holder(Supplier<? extends TinkerEffect> effect) {
    return /*? if >=1.20.5 {*/BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect.get())/*?} else {*//*effect.get()*//*?}*/;
  }

  /** Bacon. What more is there to say? */
  public static final FoodProperties BACON = (new Builder()).nutrition(4).saturationModifier(0.6F).build();

  /** Cheese is used for both the block and the ingot, eating the block returns 3 ingots */
  public static final FoodProperties CHEESE = (new Builder()).nutrition(3).saturationModifier(0.4F).build();

  /** For the modifier */
  public static final FoodProperties JEWELED_APPLE = (new Builder()).nutrition(4).saturationModifier(1.2F).effect(new MobEffectInstance(/*? if >=1.21.5 {*//*MobEffects.HASTE*//*?} else {*/MobEffects.DIG_SPEED/*?}*/, 1200, 0), 1.0F).effect(new MobEffectInstance(/*? if >=1.21.5 {*//*MobEffects.RESISTANCE*//*?} else {*/MobEffects.DAMAGE_RESISTANCE/*?}*/, 2400, 0), 1.0F).alwaysEdible().build();

  /* Cake block is set up to take food as a parameter */
  public static final FoodProperties EARTH_CAKE = new Builder().nutrition(1).saturationModifier(0.3f).alwaysEdible().effect(new MobEffectInstance(holder(TinkerEffects.bouncy),      30 * 20, 0), 1.0f).build();
  public static final FoodProperties SKY_CAKE   = new Builder().nutrition(1).saturationModifier(0.2f).alwaysEdible().effect(new MobEffectInstance(holder(TinkerEffects.doubleJump),  30 * 20, 0), 1.0f).build();
  public static final FoodProperties ICHOR_CAKE = new Builder().nutrition(1).saturationModifier(0.3f).alwaysEdible().effect(new MobEffectInstance(holder(TinkerEffects.antigravity), 30 * 20, 0), 1.0f).build();
  public static final FoodProperties ENDER_CAKE = new Builder().nutrition(1).saturationModifier(0.4f).alwaysEdible().effect(new MobEffectInstance(holder(TinkerEffects.returning),   30 * 20, 0), 1.0f).fast().build();
  public static final FoodProperties MAGMA_CAKE = new Builder().nutrition(2).saturationModifier(0.2f).alwaysEdible().effect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,      30 * 20, 0), 1.0f).build();
  // regen is 50 ticks per half heart, so this heals 3 per slice
  public static final FoodProperties BLOOD_CAKE = new Builder().nutrition(2).saturationModifier(0.2f).alwaysEdible().effect(new MobEffectInstance(MobEffects.REGENERATION, 3 * 50, 0), 1.0f).build();

  public static final FoodProperties EARTH_BOTTLE = new Builder().alwaysEdible().effect(new MobEffectInstance(holder(TinkerEffects.experienced),  120 * 20), 1.0f).effect(new MobEffectInstance(/*? if >=1.21.5 {*//*MobEffects.SLOWNESS*//*?} else {*/MobEffects.MOVEMENT_SLOWDOWN/*?}*/, 120 * 20, 1), 1.0f).build();
  public static final FoodProperties SKY_BOTTLE   = new Builder().alwaysEdible().effect(new MobEffectInstance(holder(TinkerEffects.ricochet),     120 * 20), 1.0f).effect(new MobEffectInstance(/*? if >=1.21.5 {*//*MobEffects.SLOWNESS*//*?} else {*/MobEffects.MOVEMENT_SLOWDOWN/*?}*/, 120 * 20, 1), 1.0f).build();
  public static final FoodProperties ICHOR_BOTTLE = new Builder().alwaysEdible().effect(new MobEffectInstance(MobEffects.LEVITATION,             10 * 20), 1.0f).effect(new MobEffectInstance(/*? if >=1.21.5 {*//*MobEffects.SLOWNESS*//*?} else {*/MobEffects.MOVEMENT_SLOWDOWN/*?}*/,  10 * 20, 1), 1.0f).build();
  public static final FoodProperties ENDER_BOTTLE = new Builder().alwaysEdible().effect(new MobEffectInstance(holder(TinkerEffects.enderference),  60 * 20), 1.0f).effect(new MobEffectInstance(/*? if >=1.21.5 {*//*MobEffects.SLOWNESS*//*?} else {*/MobEffects.MOVEMENT_SLOWDOWN/*?}*/,  60 * 20, 1), 1.0f).build();
  // 250 is 10 poison damage
  public static final FoodProperties VENOM_BOTTLE = new Builder().alwaysEdible().effect(new MobEffectInstance(/*? if >=1.21.5 {*//*MobEffects.STRENGTH*//*?} else {*/MobEffects.DAMAGE_BOOST/*?}*/, 30 * 20), 1.0f).effect(new MobEffectInstance(MobEffects.POISON, 250), 1.0f).build();
  /** @deprecated no longer used */
  @Deprecated(forRemoval = true)
  public static final FoodProperties MAGMA_BOTTLE = new Builder().alwaysEdible().build();

  public static final FoodProperties MEAT_SOUP = new Builder().nutrition(8).saturationModifier(0.6f).build();

  /**
   * Gets the cake for the given slime type
   * @param slime  Slime type
   * @return  Cake food
   */
  public static FoodProperties getCake(FoliageType slime) {
    return switch (slime) {
      default -> EARTH_CAKE;
      case SKY -> SKY_CAKE;
      case ICHOR -> ICHOR_CAKE;
      case BLOOD -> BLOOD_CAKE;
      case ENDER -> ENDER_CAKE;
    };
  }

  /**
   * Gets the cake for the given slime type
   * @param slime  Slime type
   * @return  Cake food
   */
  public static FoodProperties getBottle(SlimeType slime) {
    return switch (slime) {
      default -> EARTH_BOTTLE;
      case SKY -> SKY_BOTTLE;
      case ICHOR -> ICHOR_BOTTLE;
      case ENDER -> ENDER_BOTTLE;
    };
  }
}
