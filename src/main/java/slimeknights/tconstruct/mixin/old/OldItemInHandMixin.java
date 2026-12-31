package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;

// Does not swing the tools when only their data changes
@Mixin(ItemInHandRenderer.class)
public abstract class OldItemInHandMixin {
  @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
  private boolean tconstruct$sameTool(ItemStack old, ItemStack current, Operation<Boolean> original) {
    return original.call(old, current)
      || old.getItem() == current.getItem() && old.getItem() instanceof DurableToolItem tool && !tool.isVisiblyChanged(old, current);
  }
}
*///?}
