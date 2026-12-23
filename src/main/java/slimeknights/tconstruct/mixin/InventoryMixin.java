package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;

/** Prevents picking a block from replacing our tools in the hotbar, same as enchanted items */
@Mixin(Inventory.class)
public abstract class InventoryMixin {
  @WrapOperation(method = "getSuitableHotbarSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEnchanted()Z"))
  private boolean tconstruct$keepTools(ItemStack stack, Operation<Boolean> original) {
    return stack.getItem() instanceof DurableToolItem || original.call(stack);
  }
}
