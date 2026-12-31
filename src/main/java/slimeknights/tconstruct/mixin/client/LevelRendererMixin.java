package slimeknights.tconstruct.mixin.client;

//? if >=1.21.9 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.tools.client.ToolRenderEvents;

// Shows the extra blocks a tool breaks. Fabric API has no events for this on 1.21.9
@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
  /^? if >=26.2 {^/
  /^@Inject(method = "submitBlockOutline", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/CameraRenderState;pos:Lnet/minecraft/world/phys/Vec3;"))
  private void tconstruct$highlightBlocks(PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, LevelRenderState state, CallbackInfo ci) {
    ToolRenderEvents.renderBlockHighlights((LevelRenderer) (Object) this, matrices, collector);
  }
  ^//^?} else {^/
  @Inject(method = "renderBlockOutline", at = @At(value = "FIELD", target = /^? if >=26.1 {^//^"Lnet/minecraft/client/renderer/state/level/CameraRenderState;pos:Lnet/minecraft/world/phys/Vec3;"^//^?} else {^/"Lnet/minecraft/client/renderer/state/CameraRenderState;pos:Lnet/minecraft/world/phys/Vec3;"/^?}^/))
  private void tconstruct$highlightBlocks(MultiBufferSource.BufferSource buffers, PoseStack matrices, boolean translucent, LevelRenderState state, CallbackInfo ci) {
    ToolRenderEvents.renderBlockHighlights((LevelRenderer) (Object) this, matrices);
  }
  /^?}^/

  /^? if >=26.1 {^/
  /^@Inject(method = "submitBlockDestroyAnimation", at = @At("TAIL"))
  private void tconstruct$damageBlocks(PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, LevelRenderState state, CallbackInfo ci) {
    ToolRenderEvents.renderBlockDamageProgress((LevelRenderer) (Object) this, matrices, collector);
  }
  ^//^?} else {^/
  @Inject(method = "renderBlockDestroyAnimation", at = @At("TAIL"))
  private void tconstruct$damageBlocks(PoseStack matrices, MultiBufferSource.BufferSource buffers, LevelRenderState state, CallbackInfo ci) {
    ToolRenderEvents.renderBlockDamageProgress((LevelRenderer) (Object) this, matrices);
  }
  /^?}^/
}
*///?}
