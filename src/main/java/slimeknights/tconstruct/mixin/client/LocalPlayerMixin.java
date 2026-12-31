package slimeknights.tconstruct.mixin.client;

/*? if >=1.21.2 {*//*import net.minecraft.client.player.ClientInput;*//*?} else {*/import net.minecraft.client.player.Input;/*?}*/
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.tools.ToolClientEvents;

/** Lets modifiers reduce the slowdown from using items */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
  @Shadow
  public /*? if >=1.21.2 {*//*ClientInput*//*?} else {*/Input/*?}*/ input;

  @Inject(method = "aiStep", at = @At(value = "INVOKE", target = /*? if >=1.21.4 {*//*"Lnet/minecraft/client/player/ClientInput;tick()V"*//*?} elif >=1.21.2 {*//*"Lnet/minecraft/client/player/ClientInput;tick(ZF)V"*//*?} else {*/"Lnet/minecraft/client/player/Input;tick(ZF)V"/*?}*/, shift = At.Shift.AFTER))
  private void tconstruct$useItemSpeed(CallbackInfo ci) {
    ToolClientEvents.handleInput((LocalPlayer)(Object)this, input);
  }
}
