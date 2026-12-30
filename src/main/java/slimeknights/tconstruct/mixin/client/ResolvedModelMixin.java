package slimeknights.tconstruct.mixin.client;

//? if >=1.21.5 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.client.model.CustomItemTransforms;

import java.util.EnumMap;
import java.util.Map;

/^* Inherits our displays from the parents of a model, vanilla resolves just its own ones ^/
@Mixin(ResolvedModel.class)
interface ResolvedModelMixin {
  @ModifyReturnValue(method = "findTopTransforms", at = @At("RETURN"))
  private static ItemTransforms tconstruct$inheritCustom(ItemTransforms original, ResolvedModel top) {
    Map<ItemDisplayContext, ItemTransform> custom = new EnumMap<>(ItemDisplayContext.class);
    for (ResolvedModel model = top; model != null; model = model.parent()) {
      ItemTransforms transforms = model.wrapped().transforms();
      if (transforms != null) {
        ((CustomItemTransforms) (Object) transforms).tconstruct$getCustomTransforms().forEach(custom::putIfAbsent);
      }
    }
    if (!custom.isEmpty()) {
      ((CustomItemTransforms) (Object) original).tconstruct$setCustomTransforms(custom);
    }
    return original;
  }
}
*///?}
