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
  @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/DyeColor;getTextureDiffuseColor()I"))
  private static int tconstruct$beamColor(int original, @Local(ordinal = 1) BlockState state) {
    return state.getBlock() instanceof BeaconTintBlock block ? block.getBeaconColor() : original;
  }
}
