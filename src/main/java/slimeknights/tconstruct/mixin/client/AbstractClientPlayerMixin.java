package slimeknights.tconstruct.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.tools.client.ModifierClientEvents;

/** Implements the modifiers that zoom */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
  @WrapOperation(method = "getFieldOfViewModifier", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;lerp(FFF)F"))
  private float tconstruct$zoom(float scale, float start, float fov, Operation<Float> original) {
    return ModifierClientEvents.handleZoom((AbstractClientPlayer)(Object)this, fov, scale, original.call(scale, start, fov));
  }
}
