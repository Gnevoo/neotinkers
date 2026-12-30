package slimeknights.tconstruct.mixin;

//? if <1.20.5 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.TinkerAttributes;

/^* Applies {@link TinkerAttributes#GRAVITY} the way Minecraft does with its own attribute since 1.20.5 ^/
@Mixin(LivingEntity.class)
abstract class LivingEntityGravityMixin {
  @ModifyExpressionValue(method = "travel", at = @At(value = "CONSTANT", args = "doubleValue=0.08"))
  private double tconstruct$gravity(double gravity) {
    return ((LivingEntity) (Object) this).getAttributeValue(TinkerAttributes.GRAVITY.get());
  }

  @ModifyExpressionValue(method = "travel", at = @At(value = "CONSTANT", args = "doubleValue=0.01"))
  private double tconstruct$slowFalling(double gravity) {
    return Math.min(gravity, ((LivingEntity) (Object) this).getAttributeValue(TinkerAttributes.GRAVITY.get()));
  }
}
*///?}
