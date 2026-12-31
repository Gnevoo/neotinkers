package slimeknights.tconstruct.mixin.client;

//? if >=1.17 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.model.PiglinHeadModel;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.world.level.block.SkullBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.world.TinkerHeadType;
import slimeknights.tconstruct.world.client.SkullModelHelper;

import java.util.HashMap;
import java.util.Map;

/** Adds the model for each of our skull types to the skull block entity renderer */
@Mixin(SkullBlockRenderer.class)
abstract class SkullBlockRendererMixin {
  //? if >=1.21.4 {
  /*@ModifyReturnValue(method = "createModel", at = @At("RETURN"))
  private static SkullModelBase tconstruct$addSkullModels(SkullModelBase model, EntityModelSet modelSet, SkullBlock.Type type) {
    if (type instanceof TinkerHeadType head) {
      ModelLayerLocation layer = SkullModelHelper.HEAD_LAYERS.get(head);
      return head.isPiglin() ? new PiglinHeadModel(modelSet.bakeLayer(layer)) : new SkullModel(modelSet.bakeLayer(layer));
    }
    return model;
  }
  *///?} else {
  @ModifyReturnValue(method = "createSkullRenderers", at = @At("RETURN"))
  private static Map<SkullBlock.Type, SkullModelBase> tconstruct$addSkullModels(Map<SkullBlock.Type, SkullModelBase> models, EntityModelSet modelSet) {
    Map<SkullBlock.Type, SkullModelBase> result = new HashMap<>(models);
    for (TinkerHeadType type : TinkerHeadType.values()) {
      ModelLayerLocation layer = SkullModelHelper.HEAD_LAYERS.get(type);
      result.put(type, type.isPiglin() ? new PiglinHeadModel(modelSet.bakeLayer(layer)) : new SkullModel(modelSet.bakeLayer(layer)));
    }
    return result;
  }
  //?}
}
//?}
