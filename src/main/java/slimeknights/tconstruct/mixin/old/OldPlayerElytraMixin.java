package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;

// Starts flying with a chestplate that has wings
@Mixin(Player.class)
public abstract class OldPlayerElytraMixin {
  @Inject(method = "tryToStartFallFlying", at = @At("HEAD"), cancellable = true)
  private void tconstruct$startFlying(CallbackInfoReturnable<Boolean> cir) {
    Player self = (Player) (Object) this;
    if (!self.isOnGround() && !self.isFallFlying() && !self.isInWater() && !self.hasEffect(MobEffects.LEVITATION) && ModifiableArmorItem.useElytra(self, false)) {
      self.startFallFlying();
      cir.setReturnValue(true);
    }
  }
}
*///?}
