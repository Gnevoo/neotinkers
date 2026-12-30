package slimeknights.tconstruct.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.TinkerItemDisplayType;
import slimeknights.tconstruct.library.TinkerItemDisplays;
import slimeknights.tconstruct.library.client.model.CustomItemTransforms;

import java.util.Map;

/** Transforms items for our displays */
@Mixin(ItemTransforms.class)
abstract class ItemTransformsMixin implements CustomItemTransforms {
  @Shadow @Final /*? if >=1.21.4 {*//*private*//*?} else {*/public/*?}*/ ItemTransform fixed;

  @Unique
  private Map<ItemDisplayContext, ItemTransform> tconstruct$custom = Map.of();

  //? if <1.21.4 {
  @Inject(method = "<init>(Lnet/minecraft/client/renderer/block/model/ItemTransforms;)V", at = @At("RETURN"))
  private void tconstruct$copyCustom(ItemTransforms original, CallbackInfo info) {
    tconstruct$custom = ((CustomItemTransforms) (Object) original).tconstruct$getCustomTransforms();
  }
  //?}

  @ModifyReturnValue(method = "getTransform", at = @At("RETURN"))
  private ItemTransform tconstruct$getCustom(ItemTransform original, ItemDisplayContext context) {
    TinkerItemDisplayType type = TinkerItemDisplays.getType(context);
    if (type == null) {
      return original;
    }
    return tconstruct$custom.getOrDefault(context, type.isFallbackToFixed() ? fixed : original);
  }

  @Override
  public Map<ItemDisplayContext, ItemTransform> tconstruct$getCustomTransforms() {
    return tconstruct$custom;
  }

  @Override
  public void tconstruct$setCustomTransforms(Map<ItemDisplayContext, ItemTransform> transforms) {
    tconstruct$custom = transforms;
  }
}
