package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;

// Keeps flying with a chestplate that has wings
@Mixin(LivingEntity.class)
public abstract class OldElytraMixin {
  @Inject(method = "updateFallFlying", at = @At("HEAD"), cancellable = true)
  private void tconstruct$keepFlying(CallbackInfo ci) {
    LivingEntity self = (LivingEntity) (Object) this;
    if (self.isFallFlying() && !self.isOnGround() && !self.isPassenger() && !self.hasEffect(MobEffects.LEVITATION) && ModifiableArmorItem.useElytra(self, true)) {
      ci.cancel();
    }
  }
}
*///?}
