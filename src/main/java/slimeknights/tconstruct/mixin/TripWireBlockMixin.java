package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.TripWireBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.item.action.ToolActions;

/** Lets tools other than the vanilla shears cut the string without setting off the trap */
@Mixin(TripWireBlock.class)
public abstract class TripWireBlockMixin {
  @ModifyExpressionValue(method = "playerWillDestroy", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"))
  private ItemStack tconstruct$shears(ItemStack held) {
    return ToolActions.SHEARS_DISARM.canPerform(held) ? new ItemStack(Items.SHEARS) : held;
  }
}
