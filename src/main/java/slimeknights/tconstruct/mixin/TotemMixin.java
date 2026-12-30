//? if <1.21.2 {
package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.utils.TinkerEffectCures;

import java.util.List;

/** The totem of undying keeps the effects nothing can cure, see {@link TinkerEffectCures}. */
@Mixin(LivingEntity.class)
public abstract class TotemMixin {
  @WrapOperation(method = "checkTotemDeathProtection", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z"))
  private boolean tconstruct$totemCure(LivingEntity entity, Operation<Boolean> original) {
    for (MobEffectInstance instance : List.copyOf(entity.getActiveEffects())) {
      if (TinkerEffectCures.isCurable(instance)) {
        entity.removeEffect(instance.getEffect());
      }
    }
    return false;
  }
}
//?}
