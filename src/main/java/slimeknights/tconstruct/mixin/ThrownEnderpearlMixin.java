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
  @ModifyExpressionValue(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ThrownEnderpearl;isAllowedToTeleportOwner(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;)Z"))
  private boolean tconstruct$checkEnderference(boolean allowed, @Local Entity owner) {
    return allowed && !(owner instanceof LivingEntity living && ModifierEvents.preventsTeleport(living));
  }
}
