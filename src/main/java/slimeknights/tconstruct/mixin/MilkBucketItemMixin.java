package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
//? if >=1.21.2 {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
*///?} else
import net.minecraft.world.item.MilkBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.utils.TinkerEffectCures;
import slimeknights.tconstruct.tools.modifiers.traits.skull.StrongBonesModifier;

/** Makes the milk bucket only cure the effects its cures allow, see {@link TinkerEffectCures}. */
@Mixin(/*? if >=1.21.2 {*//*ClearAllStatusEffectsConsumeEffect.class*//*?} else {*/MilkBucketItem.class/*?}*/)
public abstract class MilkBucketItemMixin {
  @WrapOperation(method = /*? if >=1.21.2 {*//*"apply"*//*?} else {*/"finishUsingItem"/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z"))
  private boolean tconstruct$cureWithMilk(LivingEntity entity, Operation<Boolean> original/*? if >=1.21.2 {*//*, @Local(argsOnly = true) ItemStack stack*//*?}*/) {
    //? if >=1.21.2 {
    /*// the totem keeps the effects nothing can cure
    if (stack.has(net.minecraft.core.component.DataComponents.DEATH_PROTECTION)) {
      boolean removed = false;
      for (net.minecraft.world.effect.MobEffectInstance instance : java.util.List.copyOf(entity.getActiveEffects())) {
        if (TinkerEffectCures.isCurable(instance)) {
          removed |= entity.removeEffect(instance.getEffect());
        }
      }
      return removed;
    }
    if (!stack.is(Items.MILK_BUCKET)) {
      return original.call(entity);
    }
    *///?}
    boolean cured = TinkerEffectCures.cure(entity, Items.MILK_BUCKET);
    StrongBonesModifier.onDrinkMilk(entity);
    return cured;
  }
}
