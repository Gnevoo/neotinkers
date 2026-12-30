package slimeknights.tconstruct.mixin;

import net.minecraft.world.entity.projectile.Projectile;
//? if >=1.20.5 {
import net.minecraft.world.entity.projectile.ProjectileDeflection;
//?}
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.tools.logic.ToolEvents;

/** Runs the hooks of the modifiers of a projectile before it hits */
@Mixin(Projectile.class)
public class ProjectileMixin {
  //? if >=1.20.5 {
  @Inject(method = "hitTargetOrDeflectSelf", at = @At("HEAD"), cancellable = true)
  private void tconstruct$beforeHit(HitResult hit, CallbackInfoReturnable<ProjectileDeflection> cir) {
    if (ToolEvents.onProjectileImpact((Projectile) (Object) this, hit)) {
      cir.setReturnValue(ProjectileDeflection.NONE);
    }
  }
  //?} else {
  /*@Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
  private void tconstruct$beforeHit(HitResult hit, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
    if (ToolEvents.onProjectileImpact((Projectile) (Object) this, hit)) {
      ci.cancel();
    }
  }
  *///?}
}
