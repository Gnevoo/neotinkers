package slimeknights.tconstruct.mixin;

//? if <1.20.5 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.TinkerAttributes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;

/^* Lets the server accept mining blocks within {@link TinkerAttributes#BLOCK_INTERACTION_RANGE} ^/
@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeReachMixin {
  @Shadow @Final
  protected ServerPlayer player;

  @ModifyExpressionValue(method = "handleBlockBreakAction", at = /^? if <1.19 {^//^@At(value = "CONSTANT", args = "doubleValue=36.0")^//^?} else {^/@At(value = "FIELD", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;MAX_INTERACTION_DISTANCE:D")/^?}^/)
  private double tconstruct$blockRange(double original) {
    double range = Math.sqrt(original) + TinkerAttributes.getBonus(this.player, TinkerAttributes.BLOCK_INTERACTION_RANGE);
    return range * range;
  }
}
*///?}
