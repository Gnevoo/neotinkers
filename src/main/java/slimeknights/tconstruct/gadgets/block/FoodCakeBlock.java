package slimeknights.tconstruct.gadgets.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
//? if >=1.21.2 {
/*import slimeknights.tconstruct.shared.TinkerFood;*/
//?} else if >=1.20.5 {
import net.minecraft.world.food.FoodProperties.PossibleEffect;
//?}
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import slimeknights.tconstruct.fluids.item.ContainerFoodItem;

import java.util.List;

/**
 * Extension of cake that utilizes a food instance for properties
 */
public class FoodCakeBlock extends CakeBlock {
  private final FoodProperties food;
  private final EffectCombination combination;

  public FoodCakeBlock(Properties properties, FoodProperties food, EffectCombination combination) {
    super(properties);
    this.food = food;
    this.combination = combination;
  }

  //? if <1.21.5
  @Override
  //? if >=1.20.5 {
  public void appendHoverText(ItemStack pStack, TooltipContext pContext, List<Component> tooltip, TooltipFlag pFlag) {
  //?} else {
  /*public void appendHoverText(ItemStack pStack, @javax.annotation.Nullable net.minecraft.world.level.BlockGetter pContext, List<Component> tooltip, TooltipFlag pFlag) {
  *///?}
    ContainerFoodItem.addEffectTooltip(/*? if >=1.21.2 {*//*TinkerFood.consumable(food)*//*?} else {*/food/*?}*/, tooltip);
  }

  //? if <1.20.5 {
  /*@Override
  public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
    if (hand == net.minecraft.world.InteractionHand.MAIN_HAND) {
      return this.useWithoutItem(state, world, pos, player, hit);
    }
    return InteractionResult.PASS;
  }
  *///?}

  //? if >=1.20.5 {
  @Override
  //?}
  protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
    InteractionResult result = this.eatSlice(world, pos, state, player);
    if (result.consumesAction()) {
      return result;
    }
    if (world.isClientSide() && player.getMainHandItem().isEmpty()) {
      return InteractionResult.CONSUME;
    }
    return InteractionResult.PASS;
  }

  //? if >=1.21.2 {
  /*/^* Effect with its chance ^/
  private record PossibleEffect(MobEffectInstance effect, float probability) {}

  /^* Gets the effects from the food ^/
  private static java.util.List<PossibleEffect> effects(FoodProperties food) {
    return TinkerFood.consumable(food).onConsumeEffects().stream()
      .filter(effect -> effect instanceof net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect)
      .map(effect -> (net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect) effect)
      .flatMap(status -> status.effects().stream().map(instance -> new PossibleEffect(instance, status.probability())))
      .toList();
  }
  *///?} else if <1.20.5 {
  /*/^* Effect with its chance ^/
  private record PossibleEffect(MobEffectInstance effect, float probability) {}

  /^* Gets the effects from the food ^/
  private static java.util.List<PossibleEffect> effects(FoodProperties food) {
    return food.getEffects().stream().map(pair -> new PossibleEffect(pair.getFirst(), pair.getSecond())).toList();
  }
  *///?}

  /** Checks if the given player has all potion effects from the food */
  private boolean hasAllEffects(Player player) {
    for (PossibleEffect pair : /*? if >=1.21.2 || <1.20.5 {*//*effects(food)*//*?} else {*/food.effects()/*?}*/) {
      MobEffectInstance effect = pair.effect();
      if (effect != null) {
        MobEffectInstance current = player.getEffect(effect.getEffect());
        if (current == null || current.getDuration() < 100) {
          return false;
        }
      }
    }
    return true;
  }

  /** Eats a single slice of cake if possible */
  private InteractionResult eatSlice(LevelAccessor world, BlockPos pos, BlockState state, Player player) {
    if (!player.canEat(false) && !food.canAlwaysEat()) {
      return InteractionResult.PASS;
    }
    // repurpose fast eating, will mean no eating if we have the effect
    if (combination == EffectCombination.BLOCK && hasAllEffects(player)) {
      return InteractionResult.PASS;
    }
    player.awardStat(Stats.EAT_CAKE_SLICE);
    // apply food stats
    //? if >=1.21 {
    player.getFoodData().eat(food);
    //?} elif >=1.20.5 {
    /*player.getFoodData().eat(food.nutrition(), food.nutrition() == 0 ? 0 : food.saturation() / (food.nutrition() * 2f));
    *///?} else {
    /*player.getFoodData().eat(food.getNutrition(), food.getSaturationModifier());
    *///?}
    for (PossibleEffect pair : /*? if >=1.21.2 || <1.20.5 {*//*effects(food)*//*?} else {*/food.effects()/*?}*/) {
      if (!world.isClientSide() && pair.effect() != null && world.getRandom().nextFloat() < pair.probability()) {
        MobEffectInstance effect = new MobEffectInstance(pair.effect());
        // if adding, increase duration by current duration, provided its an exact level match
        if (combination == EffectCombination.ADD) {
          MobEffectInstance current = player.getEffect(effect.getEffect());
          if (current != null && current.getAmplifier() == effect.getAmplifier()) {
            effect.duration += current.getDuration();
          }
        }
        player.addEffect(effect);
      }
    }
    // remove one bite from the cake
    int i = state.getValue(BITES);
    if (i < 6) {
      world.setBlock(pos, state.setValue(BITES, i + 1), 3);
    } else {
      world.removeBlock(pos, false);
    }
    return InteractionResult.SUCCESS;
  }

  public enum EffectCombination {
    /** New effect will update time on existing, like potions */
    SET,
    /** New effect will increase duration of existing */
    ADD,
    /** Cake cannot be eaten if effect is present  */
    BLOCK
  }
}
