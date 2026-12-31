package slimeknights.tconstruct.tools.modifiers.loot;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import slimeknights.tconstruct.shared.TinkerAttributes;
import slimeknights.tconstruct.tools.TinkerModifiers;

import java.util.Set;

/** Condition to check if the enemy has the chrysophilite modifier */
public class ChrysophiliteLootCondition implements LootItemCondition/*? if >=26.4 {*//*.ContextUser*//*?}*/ {
  public static final ChrysophiliteLootCondition INSTANCE = new ChrysophiliteLootCondition();
  /** Codec for this condition, it has no fields so always returns the singleton */
  public static final MapCodec<ChrysophiliteLootCondition> CODEC = MapCodec.unit(INSTANCE);

  private ChrysophiliteLootCondition() {}

  @Override
  public boolean test(LootContext context) {
    return context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof LivingEntity living && living.getAttributeValue(TinkerAttributes.CHRYSOPHILITE.holder()) >= 1;
  }

  @Override
  public Set<LootContextParam<?>> /*? if >=26.4 {*//*requiredContextParams()*//*?} else {*/getReferencedContextParams()/*?}*/ {
    return ImmutableSet.of(LootContextParams.THIS_ENTITY);
  }

  //? if >=26.4 {
  /*@Override
  public void validate(net.minecraft.world.level.storage.loot.ValidationContext context) {}
  *///?}

  //? if >=26.1 {
  /*@Override
  public MapCodec<ChrysophiliteLootCondition> codec() {
    return CODEC;
  }
  *///?} else {
  @Override
  public LootItemConditionType getType() {
    return TinkerModifiers.chrysophiliteLootCondition.get();
  }
  //?}
}
