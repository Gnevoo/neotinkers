package slimeknights.tconstruct.mixin.client;

//? if <1.20.5 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.TinkerAttributes;

/^* Lets the player point at blocks within {@link TinkerAttributes#BLOCK_INTERACTION_RANGE} ^/
@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {
  @Shadow @Final
  private Minecraft minecraft;

  @ModifyReturnValue(method = "getPickRange", at = @At("RETURN"))
  private float tconstruct$blockRange(float original) {
    return this.minecraft.player == null ? original : original + (float)TinkerAttributes.getBonus(this.minecraft.player, TinkerAttributes.BLOCK_INTERACTION_RANGE);
  }
}
*///?}
