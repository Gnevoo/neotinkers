package slimeknights.tconstruct.mixin;

//? if <1.19.4 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.player.Player;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.TinkerAttributes;

/^* Applies {@link TinkerAttributes#STEP_HEIGHT} to the edges that sneaking players do not leave ^/
@Mixin(Player.class)
abstract class PlayerStepHeightMixin {
  @ModifyExpressionValue(method = {"maybeBackOffFromEdge", "isAboveGround"}, at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;maxUpStep:F", opcode = Opcodes.GETFIELD))
  private float tconstruct$stepHeight(float original) {
    return TinkerAttributes.stepHeight((Player) (Object) this);
  }
}
*///?}
