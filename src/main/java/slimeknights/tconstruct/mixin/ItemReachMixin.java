package slimeknights.tconstruct.mixin;

//? if <1.20.5 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.TinkerAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

/^* Lets items such as buckets reach blocks within {@link TinkerAttributes#BLOCK_INTERACTION_RANGE} ^/
@Mixin(Item.class)
abstract class ItemReachMixin {
  @ModifyExpressionValue(method = "getPlayerPOVHitResult", at = @At(value = "CONSTANT", args = "doubleValue=5.0"))
  private static double tconstruct$blockRange(double original, Level level, Player player, ClipContext.Fluid fluid) {
    return original + TinkerAttributes.getBonus(player, TinkerAttributes.BLOCK_INTERACTION_RANGE);
  }
}
*///?}
