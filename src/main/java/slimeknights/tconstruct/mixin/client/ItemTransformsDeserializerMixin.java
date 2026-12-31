package slimeknights.tconstruct.mixin.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.TinkerItemDisplays;
import slimeknights.tconstruct.library.client.model.CustomItemTransforms;

import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Map;

/** Reads our displays from the {@code display} object of models */
@Mixin(ItemTransforms.Deserializer.class)
abstract class ItemTransformsDeserializerMixin {
  @ModifyReturnValue(method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/ItemTransforms;", at = @At("RETURN"))
  private ItemTransforms tconstruct$readCustom(ItemTransforms original, JsonElement element, Type type, JsonDeserializationContext context) {
    JsonObject json = element.getAsJsonObject();
    Map<ItemDisplayContext, ItemTransform> custom = new EnumMap<>(ItemDisplayContext.class);
    for (ItemDisplayContext display : ItemDisplayContext.values()) {
      if (TinkerItemDisplays.getType(display) != null && json.has(/*? if <1.19.4 {*//*TinkerItemDisplays.getType(display).getSerializedName()*//*?} else {*/display.getSerializedName()/*?}*/)) {
        custom.put(display, context.deserialize(json.get(/*? if <1.19.4 {*//*TinkerItemDisplays.getType(display).getSerializedName()*//*?} else {*/display.getSerializedName()/*?}*/), ItemTransform.class));
      }
    }
    if (!custom.isEmpty()) {
      ((CustomItemTransforms) (Object) original).tconstruct$setCustomTransforms(custom);
    }
    return original;
  }
}
