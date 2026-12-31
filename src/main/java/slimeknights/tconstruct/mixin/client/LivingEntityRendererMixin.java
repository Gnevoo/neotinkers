package slimeknights.tconstruct.mixin.client;

//? if >=1.21.4 {
/*import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.world.client.SlimeArmorLayer;

/^* Gets the helmet of slimes for {@link SlimeArmorLayer} ^/
@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {
  @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("RETURN"))
  private void tconstruct$keepHelmet(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
    if (state instanceof SlimeArmorLayer.HelmetHolder holder) {
      holder.tconstruct$setHelmet(entity.getItemBySlot(EquipmentSlot.HEAD));
    }
  }
}
*///?}
