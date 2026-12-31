package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.sugar.Local;

// Lets the items choose their durability bar
@Mixin(ItemRenderer.class)
public abstract class OldItemBarMixin {
  private static final String METHOD = "renderGuiItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V";

  @WrapOperation(method = METHOD, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isDamaged()Z"))
  private boolean tconstruct$barVisible(ItemStack stack, Operation<Boolean> original) {
    return stack.getItem().isBarVisible(stack);
  }

  @WrapOperation(method = METHOD, at = @At(value = "INVOKE", target = "Ljava/lang/Math;round(F)I"))
  private int tconstruct$barWidth(float width, Operation<Integer> original, @Local(argsOnly = true) ItemStack stack) {
    return stack.getItem().getBarWidth(stack);
  }

  @WrapOperation(method = METHOD, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;hsvToRgb(FFF)I"))
  private int tconstruct$barColor(float hue, float saturation, float value, Operation<Integer> original, @Local(argsOnly = true) ItemStack stack) {
    return stack.getItem().getBarColor(stack);
  }
}
*///?}
