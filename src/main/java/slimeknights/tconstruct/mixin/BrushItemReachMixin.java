package slimeknights.tconstruct.mixin;

//? if <1.20.5 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.TinkerAttributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;

/^* Lets brushes reach blocks within {@link TinkerAttributes#BLOCK_INTERACTION_RANGE} ^/
@Mixin(BrushItem.class)
abstract class BrushItemReachMixin {
  @ModifyExpressionValue(method = "calculateHitResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getPickRange(Z)F"))
  private float tconstruct$blockRange(float original, Player player) {
    return original + (float)TinkerAttributes.getBonus(player, TinkerAttributes.BLOCK_INTERACTION_RANGE);
  }
}
*///?}
