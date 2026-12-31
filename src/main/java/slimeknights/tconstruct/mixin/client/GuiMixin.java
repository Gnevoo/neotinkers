package slimeknights.tconstruct.mixin.client;

import slimeknights.tconstruct.tools.client.ModifierClientEvents;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
//? if >=1.21 {
import net.minecraft.client.DeltaTracker;
//?}
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.tools.client.HelmetChargingOverlay;
import slimeknights.tconstruct.tools.modifiers.effect.HelmetChargingEffect;

import java.util.Collection;
import java.util.List;

/** Draws the charge of the helmet over the icon of its effect, and hides effects that should not show in the HUD */
@Mixin(Gui.class)
public class GuiMixin {
  @ModifyExpressionValue(method = /*? if >=26.1 {*//*"extractEffects"*//*?} else {*/"renderEffects"/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getActiveEffects()Ljava/util/Collection;"))
  private Collection<MobEffectInstance> tconstruct$filterHidden(Collection<MobEffectInstance> original) {
    return TinkerEffect.removeHidden(original);
  }

  //? if >=1.21.6 {
  /*@Inject(method = /^? if >=26.1 {^//^"extractEffects"^//^?} else {^/"renderEffects"/^?}^/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(" + /^? if >=26.4 {^//^"Lnet/minecraft/client/gui/GuiPipeline;"^//^?} else {^/"Lcom/mojang/blaze3d/pipeline/RenderPipeline;"/^?}^/ + "Lnet/minecraft/resources/ResourceLocation;IIIII)V", shift = At.Shift.AFTER))
  private void tconstruct$renderHelmetCharge(GuiGraphics graphics, /^? if <26.4 {^/DeltaTracker delta, /^?}^/CallbackInfo ci, @Local MobEffectInstance effect, @Local(ordinal = 2) int x, @Local(ordinal = 3) int y) {
    if (effect.getEffect().value() instanceof HelmetChargingEffect) {
      HelmetChargingOverlay.render(graphics, effect.getDuration(), x + 3, y + 3);
    }
  }
  *///?} else {
  @Inject(method = "renderEffects", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", shift = At.Shift.AFTER))
  //? if >=1.21 {
  private void tconstruct$renderHelmetCharge(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci, @Local MobEffectInstance effect, @Local List<Runnable> icons, @Local(ordinal = 2) int x, @Local(ordinal = 3) int y) {
  //?} elif >=1.20.5 {
  /*private void tconstruct$renderHelmetCharge(GuiGraphics graphics, float delta, CallbackInfo ci, @Local MobEffectInstance effect, @Local List<Runnable> icons, @Local(ordinal = 2) int x, @Local(ordinal = 3) int y) {
  *///?} elif >=1.20 {
  /*private void tconstruct$renderHelmetCharge(GuiGraphics graphics, CallbackInfo ci, @Local MobEffectInstance effect, @Local List<Runnable> icons, @Local(ordinal = 2) int x, @Local(ordinal = 3) int y) {
  *///?} else {
  /*private void tconstruct$renderHelmetCharge(com.mojang.blaze3d.vertex.PoseStack poseStack, CallbackInfo ci, @Local MobEffectInstance effect, @Local List<Runnable> icons, @Local(ordinal = 2) int x, @Local(ordinal = 3) int y) {
    GuiGraphics graphics = new GuiGraphics(poseStack);
  *///?}
    if (effect.getEffect().value() instanceof HelmetChargingEffect) {
      icons.add(() -> HelmetChargingOverlay.render(graphics, effect.getDuration(), x + 3, y + 3));
    }
  }
  //?}

  //? if >=1.21 {
  @Inject(method = /*? if >=26.1 {*//*"extractItemHotbar"*//*?} else {*/"renderItemHotbar"/*?}*/, at = @At("TAIL"))
  private void tconstruct$renderHotbar(GuiGraphics graphics, /*? if <26.4 {*/DeltaTracker delta, /*?}*/CallbackInfo ci) {
    ModifierClientEvents.renderHotbar(graphics, /*? if >=26.4 {*//*net.minecraft.client.Minecraft.getInstance().getDeltaTracker()*//*?} else {*/delta/*?}*/);
  }
  //?} elif >=1.20.5 {
  /*@Inject(method = "renderItemHotbar", at = @At("TAIL"))
  private void tconstruct$renderHotbar(GuiGraphics graphics, float delta, CallbackInfo ci) {
    ModifierClientEvents.renderHotbar(graphics, delta);
  }
  *///?} elif >=1.20 {
  /*@Inject(method = "renderHotbar", at = @At("TAIL"))
  private void tconstruct$renderHotbar(float delta, GuiGraphics graphics, CallbackInfo ci) {
    ModifierClientEvents.renderHotbar(graphics, delta);
  }
  *///?} else {
  /*@Inject(method = "renderHotbar", at = @At("TAIL"))
  private void tconstruct$renderHotbar(float delta, com.mojang.blaze3d.vertex.PoseStack poseStack, CallbackInfo ci) {
    ModifierClientEvents.renderHotbar(new GuiGraphics(poseStack), delta);
  }
  *///?}
}
