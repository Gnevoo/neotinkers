package slimeknights.tconstruct.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import slimeknights.tconstruct.library.client.model.PerspectiveModel;

//? if <1.21.4 {
/** Draws the model of a {@link PerspectiveModel} for the current display */
@Mixin(ItemRenderer.class)
public class ItemRendererMixin {
  @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
  private BakedModel tconstruct$modelForDisplay(BakedModel model, @Local(argsOnly = true) ItemDisplayContext display) {
    return PerspectiveModel.resolve(model, display);
  }
}
//?}
