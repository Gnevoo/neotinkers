package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.tools.logic.ToolEvents;

/** Lets our tools change the damage after armor and enchantments. Players have their own copy of the method. */
@Mixin({LivingEntity.class, Player.class})
public class ReducedDamageMixin {
  // each class calls the method on itself, so only one of the targets is found in each. Targets need the class to be translated in the final jar
  @ModifyExpressionValue(method = "actuallyHurt", at = {
    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"),
    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F")
  })
  private float tconstruct$modifyReducedDamage(float damage, /*? if >=1.21.2 {*//*net.minecraft.server.level.ServerLevel level, *//*?}*/DamageSource source) {
    return ToolEvents.livingDamage((LivingEntity) (Object) this, source, damage);
  }
}
