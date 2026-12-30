package slimeknights.tconstruct.mixin;

//? if <1.20.5 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.TinkerAttributes;

/^* Applies {@link TinkerAttributes#STEP_HEIGHT} ^/
@Mixin(LivingEntity.class)
abstract class LivingEntityStepHeightMixin {
  @ModifyReturnValue(method = "maxUpStep", at = @At("RETURN"))
  private float tconstruct$stepHeight(float original) {
    return Math.max(0, original + (float)TinkerAttributes.getBonus((LivingEntity) (Object) this, TinkerAttributes.STEP_HEIGHT));
  }
}
*///?}
