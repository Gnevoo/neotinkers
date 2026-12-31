package slimeknights.tconstruct.mixin;

//? if >=26.1 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.crafting.FireworkStarRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.world.TinkerWorld;

// Our heads shape firework stars like the ones of Minecraft
@Mixin(FireworkStarRecipe.class)
abstract class FireworkStarRecipeMixin {
  @ModifyReturnValue(method = "findShape", at = @At("RETURN"))
  private FireworkExplosion.Shape tconstruct$headShape(FireworkExplosion.Shape original, ItemStack stack) {
    if (original == null && stack.getItem() instanceof BlockItem item && TinkerWorld.headItems.contains(item)) {
      return FireworkExplosion.Shape.CREEPER;
    }
    return original;
  }
}
*///?}
