package slimeknights.tconstruct.mixin;

//? if <1.19.4 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.TinkerAttributes;

/^* Applies {@link TinkerAttributes#STEP_HEIGHT} where the entity uses its field ^/
@Mixin(Entity.class)
abstract class LivingEntityStepHeightMixin {
  @ModifyExpressionValue(method = "collide", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/Entity;maxUpStep:F", opcode = Opcodes.GETFIELD))
  private float tconstruct$stepHeight(float original) {
    return (Object) this instanceof LivingEntity living ? TinkerAttributes.stepHeight(living) : original;
  }
}
*///?} elif <1.20.5 {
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
