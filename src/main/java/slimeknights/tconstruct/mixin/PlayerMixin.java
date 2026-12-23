package slimeknights.tconstruct.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.tools.logic.InteractionHandler;

/** Replaces the attack of players when they use our tools or armor, no matter what starts the attack */
@Mixin(Player.class)
public class PlayerMixin {
  @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
  private void tconstruct$attack(Entity target, CallbackInfo ci) {
    if (InteractionHandler.attackEntity((Player) (Object) this, target)) {
      ci.cancel();
    }
  }
}
