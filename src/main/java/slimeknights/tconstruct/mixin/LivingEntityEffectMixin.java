package slimeknights.tconstruct.mixin;

//? if <1.20.5 {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.shared.effect.ReturningEffect;

// 1.20.4: LivingEntity#onEffectAdded(MobEffectInstance, Entity) is the counterpart of the 1.20.5 MobEffect#onEffectAdded(LivingEntity, int)
@Mixin(LivingEntity.class)
public abstract class LivingEntityEffectMixin {
  @Inject(method = "onEffectAdded", at = @At("RETURN"))
  private void tconstruct$onEffectAdded(MobEffectInstance instance, /^? if >=1.17 {^/Entity source, /^?}^/CallbackInfo ci) {
    if (instance.getEffect() instanceof ReturningEffect effect) {
      effect.onEffectAdded((LivingEntity)(Object)this, instance.getAmplifier());
    }
  }
}
*///?}
