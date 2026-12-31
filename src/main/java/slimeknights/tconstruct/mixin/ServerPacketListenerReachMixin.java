package slimeknights.tconstruct.mixin;

//? if <1.20.5 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.TinkerAttributes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Shadow;

/^* Lets the server accept using blocks and entities within the ranges in {@link TinkerAttributes} ^/
@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerPacketListenerReachMixin {
  @Shadow
  public ServerPlayer player;

  @ModifyExpressionValue(method = "handleUseItemOn", at = /^? if <1.19 {^//^@At(value = "CONSTANT", args = "doubleValue=64.0")^//^?} else {^/@At(value = "FIELD", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;MAX_INTERACTION_DISTANCE:D")/^?}^/)
  private double tconstruct$blockRange(double original) {
    double range = Math.sqrt(original) + TinkerAttributes.getBonus(this.player, TinkerAttributes.BLOCK_INTERACTION_RANGE);
    return range * range;
  }

  @ModifyExpressionValue(method = "handleInteract", at = /^? if <1.19 {^//^@At(value = "CONSTANT", args = "doubleValue=36.0")^//^?} else {^/@At(value = "FIELD", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;MAX_INTERACTION_DISTANCE:D")/^?}^/)
  private double tconstruct$entityRange(double original) {
    double range = Math.sqrt(original) + TinkerAttributes.getBonus(this.player, TinkerAttributes.ENTITY_INTERACTION_RANGE);
    return range * range;
  }
}
*///?}
