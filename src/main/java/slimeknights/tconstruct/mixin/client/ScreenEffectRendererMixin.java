package slimeknights.tconstruct.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.client.TransparentOverlay;

/** Replaces the vanilla view blocking overlay for blocks using the transparent overlay, see {@link TransparentOverlay#render(Minecraft, BlockState, Player, PoseStack)} */
@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
  //? if >=26.2 {
  /*/^? if >=26.3 {^/
  /^@WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;submitBlockSprite(Lnet/minecraft/resources/Identifier;FFFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"))
  private void tconstruct$renderBlockOverlay(net.minecraft.resources.Identifier atlas, float u0, float v0, float u1, float v1, PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector collector, int color, Operation<Void> original) {
    if (!TransparentOverlay.submit(collector, poseStack)) {
      original.call(atlas, u0, v0, u1, v1, poseStack, collector, color);
    }
  }
  ^//^?} else {^/
  @WrapOperation(method = "submit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;submitBlockSprite(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"))
  private void tconstruct$renderBlockOverlay(TextureAtlasSprite texture, PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector collector, int color, Operation<Void> original) {
    if (!TransparentOverlay.submit(collector, poseStack)) {
      original.call(texture, poseStack, collector, color);
    }
  }
  /^?}^/
  *///?} else {
  @WrapOperation(
    method = "renderScreenEffect",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderTex("/*? if <1.17 {*//* + "Lnet/minecraft/client/Minecraft;"*//*?}*/ + "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lcom/mojang/blaze3d/vertex/PoseStack;"/*? if >=1.21.4 {*//* + "Lnet/minecraft/client/renderer/MultiBufferSource;"*//*?} else {*//*?}*/ + ")V")
  )
  private /*? if <1.21.6 {*/static /*?}*/void tconstruct$renderBlockOverlay(/*? if <1.17 {*//*Minecraft client, *//*?}*/TextureAtlasSprite texture, PoseStack poseStack, /*? if >=1.21.4 {*//*net.minecraft.client.renderer.MultiBufferSource buffer, *//*?} else {*//*?}*/Operation<Void> original, /*? if <1.21.6 {*/@Local(argsOnly = true) Minecraft minecraft, /*?}*/@Local Player player, @Local BlockState blockState) {
    if (!TransparentOverlay.render(/*? if >=1.21.6 {*//*Minecraft.getInstance()*//*?} else {*/minecraft/*?}*/, blockState, player, poseStack/*? if >=1.21.5 {*//*, buffer*//*?}*/)) {
      original.call(/*? if <1.17 {*//*client, *//*?}*/texture, poseStack/*? if >=1.21.4 {*//*, buffer*//*?} else {*//*?}*/);
    }
  }
  //?}
}
