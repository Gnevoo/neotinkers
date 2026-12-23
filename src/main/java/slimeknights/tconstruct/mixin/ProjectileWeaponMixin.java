package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.modifiers.hook.ranged.BowAmmoModifierHook;

/** Lets our ballistas use their own ammo */
@Mixin({Player.class, Monster.class})
public class ProjectileWeaponMixin {
  @ModifyReturnValue(method = "getProjectile", at = @At("RETURN"))
  private ItemStack tconstruct$getBallistaAmmo(ItemStack ammo, ItemStack weapon) {
    return BowAmmoModifierHook.getBallistaAmmo((LivingEntity) (Object) this, weapon, ammo);
  }
}
