package slimeknights.tconstruct.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.tools.client.ClientInteractionHandler;

/** Implements the modifiers that react to clicking on air */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
  @Shadow
  @Nullable
  public LocalPlayer player;
  @Shadow
  @Nullable
  public HitResult hitResult;

  @Inject(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 1), cancellable = true)
  private void tconstruct$useOnAir(CallbackInfo ci, @Local InteractionHand hand, @Local ItemStack stack) {
    if (stack.isEmpty() && player != null && (hitResult == null || hitResult.getType() == HitResult.Type.MISS) && ClientInteractionHandler.chestplateToolUse(player, hand)) {
      ci.cancel();
    }
  }

  @Inject(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V", shift = At.Shift.AFTER))
  private void tconstruct$attackAir(/*? if <1.18.2 {*//*CallbackInfo ci*//*?} else {*/CallbackInfoReturnable<Boolean> cir/*?}*/) {
    if (player != null) {
      ClientInteractionHandler.leftClickAir(player);
    }
  }
}
