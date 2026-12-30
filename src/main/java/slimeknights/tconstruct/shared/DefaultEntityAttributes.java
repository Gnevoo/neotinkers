package slimeknights.tconstruct.shared;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import slimeknights.mantle.registration.RegistryEntry;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Adds our attributes to the defaults of every living entity, including those of other mods no matter when they are registered */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DefaultEntityAttributes {
  /** Attributes added to all entities */
  private static final List<RegistryEntry<Attribute, Attribute>> GENERAL = List.of(
    TinkerAttributes.BOUNCY, TinkerAttributes.PROTECTION_CAP, TinkerAttributes.CHRYSOPHILITE,
    TinkerAttributes.JUMP_BOOST, TinkerAttributes.SAFE_FALL_DISTANCE,
    TinkerAttributes.CROUCH_DAMAGE_MULTIPLIER, TinkerAttributes.KNOCKBACK_MULTIPLIER, TinkerAttributes.SWIM_SPEED,
    TinkerAttributes.GOOD_EFFECT_DURATION, TinkerAttributes.BAD_EFFECT_DURATION/*? if <1.20.5 {*//*, TinkerAttributes.GRAVITY, TinkerAttributes.STEP_HEIGHT*//*?}*/);
  /** Attributes added just to players */
  private static final List<RegistryEntry<Attribute, Attribute>> PLAYER = List.of(
    TinkerAttributes.USE_ITEM_SPEED, TinkerAttributes.CRITICAL_DAMAGE, TinkerAttributes.MINING_SPEED_MULTIPLIER,
    TinkerAttributes.EXPERIENCE_MULTIPLIER, TinkerAttributes.JUMP_COUNT/*? if <1.20.5 {*//*, TinkerAttributes.BLOCK_INTERACTION_RANGE, TinkerAttributes.ENTITY_INTERACTION_RANGE*//*?}*/);

  private static final Map<EntityType<?>, Extended> CACHE = new ConcurrentHashMap<>();

  /** Gets the given defaults of an entity type along with our attributes */
  public static AttributeSupplier extend(EntityType<? extends LivingEntity> type, AttributeSupplier original) {
    // the defaults of a type may be replaced by mods that load later
    return CACHE.compute(type, (key, cached) -> cached != null && cached.original == original ? cached : new Extended(original, build(key, original))).result;
  }

  private static AttributeSupplier build(EntityType<?> type, AttributeSupplier original) {
    AttributeSupplier.Builder ours = AttributeSupplier.builder();
    GENERAL.forEach(attribute -> ours.add(/*? if >=1.20.5 {*/attribute.holder()/*?} else {*//*attribute.get()*//*?}*/));
    if (type == EntityType.PLAYER) {
      PLAYER.forEach(attribute -> ours.add(/*? if >=1.20.5 {*/attribute.holder()/*?} else {*//*attribute.get()*//*?}*/));
      //? if <1.21 {
      /*// only mobs have it in vanilla, later versions add it to players as well
      ours.add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_KNOCKBACK);
      *///?}
    }
    Map</*? if >=1.20.5 {*/Holder<Attribute>/*?} else {*//*Attribute*//*?}*/, AttributeInstance> instances = new HashMap<>(ours.build().instances);
    // defaults that the entity chose itself win over ours
    instances.putAll(original.instances);
    return new AttributeSupplier(Map.copyOf(instances));
  }

  private record Extended(AttributeSupplier original, AttributeSupplier result) {}
}
