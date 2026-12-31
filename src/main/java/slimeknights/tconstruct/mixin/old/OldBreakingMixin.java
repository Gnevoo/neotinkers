package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;

// Keeps breaking the block when only the data of the tool changes
@Mixin(MultiPlayerGameMode.class)
public abstract class OldBreakingMixin {
  @WrapOperation(method = "sameDestroyTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;tagMatches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
  private boolean tconstruct$sameTool(ItemStack current, ItemStack old, Operation<Boolean> original) {
    return original.call(current, old)
      || old.getItem() == current.getItem() && old.getItem() instanceof DurableToolItem tool && !tool.isVisiblyChanged(old, current);
  }
}
*///?}
