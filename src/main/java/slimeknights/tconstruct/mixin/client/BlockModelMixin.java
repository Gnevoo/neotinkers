package slimeknights.tconstruct.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.client.model.CustomItemTransforms;

import java.util.EnumMap;
import java.util.Map;

//? if <1.21.4 {
/** Inherits our displays from the parents of a model, vanilla resolves just its own ones */
@Mixin(BlockModel.class)
abstract class BlockModelMixin {
  @ModifyReturnValue(method = "getTransforms", at = @At("RETURN"))
  private ItemTransforms tconstruct$inheritCustom(ItemTransforms original) {
    Map<ItemDisplayContext, ItemTransform> custom = new EnumMap<>(ItemDisplayContext.class);
    for (BlockModel model = (BlockModel) (Object) this; model != null; model = model.parent) {
      ((CustomItemTransforms) model.transforms).tconstruct$getCustomTransforms().forEach(custom::putIfAbsent);
    }
    if (!custom.isEmpty()) {
      ((CustomItemTransforms) (Object) original).tconstruct$setCustomTransforms(custom);
    }
    return original;
  }
}
//?}
