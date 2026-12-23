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
  @ModifyExpressionValue(method = "actuallyHurt", at = @At(value = "INVOKE", target = "getDamageAfterMagicAbsorb(Lnet/minecraft/world/damagesource/DamageSource;F)F"))
  private float tconstruct$modifyReducedDamage(float damage, DamageSource source) {
    return ToolEvents.livingDamage((LivingEntity) (Object) this, source, damage);
  }
}
