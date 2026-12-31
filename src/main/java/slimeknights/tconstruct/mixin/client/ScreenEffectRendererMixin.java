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
  @WrapOperation(
    method = "renderScreenEffect",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderTex("/*? if <1.17 {*//* + "Lnet/minecraft/client/Minecraft;"*//*?}*/ + "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;Lcom/mojang/blaze3d/vertex/PoseStack;"/*? if >=1.21.4 {*//* + "Lnet/minecraft/client/renderer/MultiBufferSource;"*//*?} else {*//*?}*/ + ")V")
  )
  private static void tconstruct$renderBlockOverlay(/*? if <1.17 {*//*Minecraft client, *//*?}*/TextureAtlasSprite texture, PoseStack poseStack, /*? if >=1.21.4 {*//*net.minecraft.client.renderer.MultiBufferSource buffer, *//*?} else {*//*?}*/Operation<Void> original, @Local(argsOnly = true) Minecraft minecraft, @Local Player player, @Local BlockState blockState) {
    if (!TransparentOverlay.render(minecraft, blockState, player, poseStack/*? if >=1.21.5 {*//*, buffer*//*?}*/)) {
      original.call(/*? if <1.17 {*//*client, *//*?}*/texture, poseStack/*? if >=1.21.4 {*//*, buffer*//*?} else {*//*?}*/);
    }
  }
}
