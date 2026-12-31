package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.tools.logic.ModifierEvents;

/** Prevents ender pearls from teleporting entities with enderference */
@Mixin(ThrownEnderpearl.class)
public class ThrownEnderpearlMixin {
  //? if >=1.21 {
  @ModifyExpressionValue(method = "onHit", at = @At(value = "INVOKE", target = /*? if >=1.21.11 {*//*"Lnet/minecraft/world/entity/projectile/throwableitemprojectile/ThrownEnderpearl;isAllowedToTeleportOwner(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;)Z"*//*?} else {*/"Lnet/minecraft/world/entity/projectile/ThrownEnderpearl;isAllowedToTeleportOwner(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;)Z"/*?}*/))
  private boolean tconstruct$checkEnderference(boolean allowed, @Local Entity owner) {
    return allowed && !(owner instanceof LivingEntity living && ModifierEvents.preventsTeleport(living));
  }
  //?} else {
  /*@org.spongepowered.asm.mixin.injection.Inject(method = "onHit", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ThrownEnderpearl;getOwner()Lnet/minecraft/world/entity/Entity;"))
  private void tconstruct$checkEnderference(net.minecraft.world.phys.HitResult hit, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
    ThrownEnderpearl pearl = (ThrownEnderpearl) (Object) this;
    if (pearl.getOwner() instanceof LivingEntity living && ModifierEvents.preventsTeleport(living)) {
      pearl.discard();
      ci.cancel();
    }
  }
  *///?}
}
