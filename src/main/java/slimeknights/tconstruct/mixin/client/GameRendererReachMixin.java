package slimeknights.tconstruct.mixin.client;

//? if <1.20.5 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.TinkerAttributes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/^* Lets the player point at entities within {@link TinkerAttributes#ENTITY_INTERACTION_RANGE} ^/
@Mixin(GameRenderer.class)
abstract class GameRendererReachMixin {
  @Shadow @Final
  Minecraft minecraft;

  @Unique
  private double tconstruct$entityBonus() {
    return this.minecraft.player == null ? 0 : TinkerAttributes.getBonus(this.minecraft.player, TinkerAttributes.ENTITY_INTERACTION_RANGE);
  }

  /^* Squared distance in survival ^/
  @ModifyExpressionValue(method = "pick(F)V", at = @At(value = "CONSTANT", args = "doubleValue=9.0"))
  private double tconstruct$survivalRange(double original) {
    double range = Math.sqrt(original) + tconstruct$entityBonus();
    return range * range;
  }

  /^* Distance in creative ^/
  @ModifyExpressionValue(method = "pick(F)V", at = @At(value = "CONSTANT", args = "doubleValue=6.0"))
  private double tconstruct$creativeRange(double original) {
    return original + tconstruct$entityBonus();
  }
}
*///?}
