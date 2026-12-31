package slimeknights.tconstruct.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;

/** Our tools are only repaired in the tinker station */
@Mixin(RepairItemRecipe.class)
public abstract class RepairItemRecipeMixin {
  //? if >=1.20.5 {
  @Inject(method = "canCombine", at = @At("HEAD"), cancellable = true)
  private static void tconstruct$canCombine(ItemStack first, ItemStack second, CallbackInfoReturnable<Boolean> cir) {
    if (first.getItem() instanceof DurableToolItem) {
      cir.setReturnValue(false);
    }
  }
  //?} else {
  /*@com.llamalad7.mixinextras.injector.ModifyReturnValue(method = "matches(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/world/level/Level;)Z", at = @At("RETURN"))
  private boolean tconstruct$matches(boolean original, net.minecraft.world.inventory.CraftingContainer container, net.minecraft.world.level.Level level) {
    return original && java.util.stream.IntStream.range(0, container.getContainerSize()).noneMatch(slot -> container.getItem(slot).getItem() instanceof DurableToolItem);
  }
  *///?}
}
