package slimeknights.tconstruct.tools.modifiers.loot;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount.BinomialWithBonusCount;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount.Formula;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount.OreDrops;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount.UniformBonusCount;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import slimeknights.tconstruct.shared.TinkerAttributes;
import slimeknights.tconstruct.tools.TinkerModifiers;

import java.util.List;
import java.util.Set;

/** Loot modifier to boost drops based on teh chrysophilite amount */
public class ChrysophiliteBonusFunction extends LootItemConditionalFunction/*? if >=26.4 {*//*.ContextUser*//*?}*/ {
  /** Codec for the {@link Formula} dispatch, reuses the package-private codec in {@link ApplyBonusCount} (widened via access transformer) */
  //? if >=1.20.2 {
  static final MapCodec<Formula> FORMULA_CODEC = ApplyBonusCount.FORMULA_CODEC;
  //?} else {
  /*static final MapCodec<Formula> FORMULA_CODEC = RecordCodecBuilder.<com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceLocation,com.google.gson.JsonElement>>mapCodec(inst -> inst.group(
    net.minecraft.resources.ResourceLocation.CODEC.fieldOf("formula").forGetter(com.mojang.datafixers.util.Pair::getFirst),
    net.minecraft.util.ExtraCodecs.JSON.optionalFieldOf("parameters", new com.google.gson.JsonObject()).forGetter(com.mojang.datafixers.util.Pair::getSecond)
  ).apply(inst, com.mojang.datafixers.util.Pair::of)).flatXmap(pair -> {
    ApplyBonusCount.FormulaDeserializer deserializer = ApplyBonusCount.FORMULAS.get(pair.getFirst());
    if (deserializer == null) {
      return com.mojang.serialization.DataResult.error(() -> "Invalid formula id: " + pair.getFirst());
    }
    try {
      // vanilla does not use the context in any formula
      return com.mojang.serialization.DataResult.success(deserializer.deserialize(pair.getSecond().getAsJsonObject(), null));
    } catch (RuntimeException e) {
      return com.mojang.serialization.DataResult.error(e::getMessage);
    }
  }, formula -> {
    com.google.gson.JsonObject parameters = new com.google.gson.JsonObject();
    formula.serializeParams(parameters, null);
    return com.mojang.serialization.DataResult.success(com.mojang.datafixers.util.Pair.of(formula.getType(), parameters));
  });
  *///?}

  /** Codec for this function */
  public static final MapCodec<ChrysophiliteBonusFunction> CODEC = RecordCodecBuilder.mapCodec(inst -> commonFields(inst).and(inst.group(
    FORMULA_CODEC.forGetter(f -> f.formula),
    Codec.BOOL.optionalFieldOf("include_base", true).forGetter(f -> f.includeBase)
  )).apply(inst, ChrysophiliteBonusFunction::new));

  /** Formula to apply */
  private final Formula formula;
  /** If true, the includes the helmet in the level, if false level is just gold pieces */
  private final boolean includeBase;
  protected ChrysophiliteBonusFunction(List<LootItemCondition> conditions, Formula formula, boolean includeBase) {
    super(conditions/*? if <1.20.2 {*//*.toArray(new LootItemCondition[0])*//*?}*/);
    this.formula = formula;
    this.includeBase = includeBase;
  }

  /** Creates a generic builder */
  public static Builder<?> builder(Formula formula, boolean includeBase) {
    return simpleBuilder(conditions -> new ChrysophiliteBonusFunction(/*? if >=1.20.2 {*/conditions/*?} else {*//*List.of(conditions)*//*?}*/, formula, includeBase));
  }

  /** Creates a builder for the binomial with bonus formula */
  public static Builder<?> binomialWithBonusCount(float probability, int extra, boolean includeBase) {
    return builder(new BinomialWithBonusCount(extra, probability), includeBase);
  }

  /** Creates a builder for the ore drops formula */
  public static Builder<?> oreDrops(boolean includeBase) {
    return builder(new OreDrops(), includeBase);
  }

  /** Creates a builder for the uniform bonus count */
  public static Builder<?> uniformBonusCount(int bonusMultiplier, boolean includeBase) {
    return builder(new UniformBonusCount(bonusMultiplier), includeBase);
  }

  @Override
  protected ItemStack run(ItemStack stack, LootContext context) {
    if (context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof LivingEntity entity) {
      int level = (int) entity.getAttributeValue(TinkerAttributes.CHRYSOPHILITE.holder());
      if (!includeBase) {
        level--;
      }
      if (level > 0) {
        stack.setCount(formula.calculateNewCount(context.getRandom(), stack.getCount(), level));
      }
    }
    return stack;
  }

  @Override
  public Set<LootContextParam<?>> /*? if >=26.4 {*//*getRequiredParams()*//*?} else {*/getReferencedContextParams()/*?}*/ {
    return ImmutableSet.of(LootContextParams.THIS_ENTITY);
  }

  //? if >=26.1 {
  /*@Override
  public MapCodec<ChrysophiliteBonusFunction> codec() {
    return CODEC;
  }
  *///?} else {
  @Override
  public LootItemFunctionType<ChrysophiliteBonusFunction> getType() {
    return TinkerModifiers.chrysophiliteBonusFunction.get();
  }
  //?}
}
