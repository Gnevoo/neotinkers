//? if <26.4 {
package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.utils.BeaconTintBlock;

/** Makes the beacon beam support {@link BeaconTintBlock} */
@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin {
  //? if >=1.21 {
  @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DyeColor;getTextureDiffuseColor()I"))
  private static int tconstruct$beamColor(int original, @Local(ordinal = 1) BlockState state) {
    return state.getBlock() instanceof BeaconTintBlock block ? block.getBeaconColor() : original;
  }
  //?} else {
  /*@ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DyeColor;getTextureDiffuseColors()[F"))
  private /^? if >=1.17 {^/static /^?}^/float[] tconstruct$beamColor(float[] original, @Local/^? if >=1.17 {^/(ordinal = 1)/^?}^/ BlockState state) {
    if (state.getBlock() instanceof BeaconTintBlock block) {
      int color = block.getBeaconColor();
      return new float[] {(color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f};
    }
    return original;
  }
  *///?}
}
//?}
