package slimeknights.tconstruct.mixin.client;

//? if >=1.21.4 && <1.21.5 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.client.model.CustomItemTransforms;

import java.util.EnumMap;
import java.util.Map;

/^* Inherits our displays from the parents of a model, vanilla resolves just its own ones ^/
@Mixin(UnbakedModel.class)
interface UnbakedModelMixin {
  @ModifyReturnValue(method = "getTopTransforms", at = @At("RETURN"))
  private static ItemTransforms tconstruct$inheritCustom(ItemTransforms original, UnbakedModel top) {
    Map<ItemDisplayContext, ItemTransform> custom = new EnumMap<>(ItemDisplayContext.class);
    for (UnbakedModel model = top; model != null; model = model.getParent()) {
      ItemTransforms transforms = model.getTransforms();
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
