package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import slimeknights.tconstruct.shared.TinkerAttributes;

/** Applies {@link TinkerAttributes#SWIM_SPEED} */
@Mixin(LivingEntity.class)
abstract class LivingEntitySwimMixin {
  /** The first call is the movement in water */
  @ModifyArg(method = /*? if >=1.21.11 {*//*"travelInWater"*//*?} elif >=1.21.2 {*//*"travelInFluid"*//*?} else {*/"travel"/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V", ordinal = 0), index = 0)
  private float tconstruct$swimFaster(float speed) {
    return speed * (float) ((LivingEntity) (Object) this).getAttributeValue(TinkerAttributes.SWIM_SPEED.holder());
  }

  @ModifyExpressionValue(method = "jumpInLiquid", at = @At(value = "CONSTANT", args = "doubleValue=0.03999999910593033"))
  private double tconstruct$swimUpFaster(double speed) {
    return speed * ((LivingEntity) (Object) this).getAttributeValue(TinkerAttributes.SWIM_SPEED.holder());
  }
}
