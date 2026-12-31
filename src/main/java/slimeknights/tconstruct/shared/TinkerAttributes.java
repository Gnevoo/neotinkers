package slimeknights.tconstruct.shared;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import slimeknights.mantle.registration.RegistryEntry;
import slimeknights.mantle.registration.deferred.AttributeDeferredRegister;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerModule;
import slimeknights.tconstruct.common.config.Config;

public final class TinkerAttributes extends TinkerModule {
  private static final AttributeDeferredRegister ATTRIBUTES = new AttributeDeferredRegister(TConstruct.MOD_ID);

  /* Helpers narrowing the mantle register's {@code RegistryEntry<? super Attribute, Attribute>} return to
   * {@code RegistryEntry<Attribute, Attribute>} so the holders implement {@code Holder<Attribute>} (the attribute
   * registry guarantees the registry type is {@link Attribute}). */
  @SuppressWarnings("unchecked")
  private static RegistryEntry<Attribute, Attribute> register(String name, double defaultValue, double min, double max, boolean syncable) {
    return (RegistryEntry<Attribute, Attribute>) ATTRIBUTES.register(name, defaultValue, min, max, syncable);
  }

  @SuppressWarnings("unchecked")
  private static RegistryEntry<Attribute, Attribute> registerPercent(String name, double defaultValue, boolean syncable) {
    return (RegistryEntry<Attribute, Attribute>) ATTRIBUTES.registerPercent(name, defaultValue, syncable);
  }

  @SuppressWarnings("unchecked")
  private static RegistryEntry<Attribute, Attribute> registerMultiplier(String name, boolean syncable) {
    return (RegistryEntry<Attribute, Attribute>) ATTRIBUTES.registerMultiplier(name, syncable);
  }

  // booleans
  /** If true, the entity will bounce. Used to implement slime boots */
  public static final RegistryEntry<Attribute, Attribute> BOUNCY = registerPercent("generic.bouncy", 0f, true);

  // stats
  /** Changes the speed debuff percentage when the player moves while using an item */
  public static final RegistryEntry<Attribute, Attribute> USE_ITEM_SPEED = registerPercent("player.use_item_speed", 0.2f, true);
  /** Changes the speed debuff when the player moves while using an item */
  public static final RegistryEntry<Attribute, Attribute> PROTECTION_CAP = register("generic.protection_cap", 0.8, 0, 0.95f, true);
  /** Percentage boost to critical hits for any airborne attacker, used for {@link slimeknights.tconstruct.tools.data.ModifierIds#dragonborn} */
  public static final RegistryEntry<Attribute, Attribute> CRITICAL_DAMAGE = register("player.critical_damage", 1.5f, 0, 100, false);
  /** Loot bonus for {@link slimeknights.tconstruct.tools.data.ModifierIds#chrysophilite} */
  public static final RegistryEntry<Attribute, Attribute> CHRYSOPHILITE = register("generic.chrysophilite", 0, 0, 100, false);

  // stat bonuses
  /** Bonus jump height in blocks */
  public static final RegistryEntry<Attribute, Attribute> JUMP_BOOST = register("generic.jump_boost", 0, 0, 100, true);
  /** Distance you can safely fall without damage */
  public static final RegistryEntry<Attribute, Attribute> SAFE_FALL_DISTANCE = register("generic.safe_fall_distance", 0, -10, 100, true);
  /** Number of jumps the player may perform, used by the double jump modifier. */
  public static final RegistryEntry<Attribute, Attribute> JUMP_COUNT = register("player.jump_count", 1, 1, 100, true);

  // stat multipliers
  /** Multiplier for knockback this entity takes. Similar to {@link net.minecraft.world.entity.ai.attributes.Attributes#KNOCKBACK_RESISTANCE} but can be used to increase knockback */
  public static final RegistryEntry<Attribute, Attribute> KNOCKBACK_MULTIPLIER = registerMultiplier("generic.knockback_multiplier", true);
  /** Player modifier data key for mining speed multiplier as an additive percentage boost on mining speed. Used for armor haste. */
  public static final RegistryEntry<Attribute, Attribute> MINING_SPEED_MULTIPLIER = registerMultiplier("player.mining_speed_multiplier", true);
  /** Attribute for experience from all sources */
  public static final RegistryEntry<Attribute, Attribute> EXPERIENCE_MULTIPLIER = registerMultiplier("player.experience_multiplier", false);
  /** Percentage boost to damage while crouching, used by {@link slimeknights.tconstruct.tools.data.ModifierIds#shulking} */
  public static final RegistryEntry<Attribute, Attribute> CROUCH_DAMAGE_MULTIPLIER = registerMultiplier("generic.crouch_damage_multiplier", false);
  /** Multiplier for the speed in water */
  public static final RegistryEntry<Attribute, Attribute> SWIM_SPEED = registerMultiplier("generic.swim_speed", true);
  //? if <1.20.5 {
  /*// attributes that Minecraft has on its own since 1.20.5
  /^* Acceleration of falling ^/
  public static final RegistryEntry<Attribute, Attribute> GRAVITY = register("generic.gravity", 0.08, -1, 1, true);
  /^* Height of the blocks that the entity climbs without jumping. Changes from the default are added to the height of the entity ^/
  public static final RegistryEntry<Attribute, Attribute> STEP_HEIGHT = register("generic.step_height", 0.6, 0, 10, true);
  /^* Distance to use and mine blocks. Changes from the default are added to each distance of the game, which are longer in creative ^/
  public static final RegistryEntry<Attribute, Attribute> BLOCK_INTERACTION_RANGE = register("player.block_interaction_range", 4.5, 0, 64, true);
  /^* Distance to use and attack entities. Changes from the default are added to each distance of the game, which are longer in creative ^/
  public static final RegistryEntry<Attribute, Attribute> ENTITY_INTERACTION_RANGE = register("player.entity_interaction_range", 3, 0, 64, true);

  /^* Gets how much the attribute of the entity changed from its default ^/
  public static double getBonus(net.minecraft.world.entity.LivingEntity entity, RegistryEntry<Attribute, Attribute> attribute) {
    return entity.getAttributeValue(attribute.get()) - attribute.get().getDefaultValue();
  }

  /^* Gets the height that the entity can step up, with the attribute ^/
  public static float stepHeight(net.minecraft.world.entity.LivingEntity entity) {
    //? if <1.19.4 {
    /^return Math.max(0, entity.maxUpStep + (float) getBonus(entity, STEP_HEIGHT));
    ^///?} else {
    return entity.maxUpStep();
    //?}
  }
  *///?}
  // effect durations
  /** Percentage boost to positive potion effects */
  public static final RegistryEntry<Attribute, Attribute> GOOD_EFFECT_DURATION = registerMultiplier("generic.good_effect_duration_multiplier", false);
  /** Percentage boost to negative potion effects, used for {@link slimeknights.tconstruct.tools.data.ModifierIds#magicProtection} */
  public static final RegistryEntry<Attribute, Attribute> BAD_EFFECT_DURATION = registerMultiplier("generic.bad_effect_duration_multiplier", false);


  @Override
  protected void setup() {
    // make knockback resistance syncable, as we need that info clientside
    if (Config.COMMON.syncKnockbackResistance.get()) {
      Attributes.KNOCKBACK_RESISTANCE.value().setSyncable(true);
    }
  }
}
