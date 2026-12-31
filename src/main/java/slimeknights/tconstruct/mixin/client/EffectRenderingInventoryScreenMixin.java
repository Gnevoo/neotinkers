package slimeknights.tconstruct.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
/*? if >=1.21.2 {*//*import net.minecraft.client.gui.screens.inventory.EffectsInInventory;*//*?} else {*/import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;/*?}*/
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.common.TinkerEffect;

import java.util.Collection;

/** Hides effects that should not show in the inventory effect display */
@Mixin(/*? if >=1.21.2 {*//*EffectsInInventory.class*//*?} else {*/EffectRenderingInventoryScreen.class/*?}*/)
abstract class EffectRenderingInventoryScreenMixin {
  @ModifyExpressionValue(method = /*? if >=26.1 {*//*"extractRenderState"*//*?} elif >=1.21.11 {*//*"render"*//*?} else {*/"renderEffects"/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getActiveEffects()Ljava/util/Collection;"))
  private Collection<MobEffectInstance> tconstruct$filterHidden(Collection<MobEffectInstance> original) {
    return TinkerEffect.removeHiddenInInventory(original);
  }
}
