package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.mantle.item.action.ToolActions;

/** The hook is removed when its owner does not hold the vanilla fishing rod, which makes ours count as one */
@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
  @ModifyExpressionValue(method = "shouldStopFishing", at = {
    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"),
    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getOffhandItem()Lnet/minecraft/world/item/ItemStack;")
  })
  private ItemStack tconstruct$fishingRods(ItemStack held) {
    return ToolActions.FISHING_ROD_CAST.canPerform(held) ? new ItemStack(Items.FISHING_ROD) : held;
  }
}
