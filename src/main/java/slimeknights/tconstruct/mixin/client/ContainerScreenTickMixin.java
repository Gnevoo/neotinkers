package slimeknights.tconstruct.mixin.client;

//? if >=1.17 <1.18 {
/*import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.compat.TickingScreen;

// Tells the screens about the ticks. The method for the subclasses is of 1.17.1 and the same jar works on 1.17
@Mixin(AbstractContainerScreen.class)
public class ContainerScreenTickMixin {
  @Inject(method = "tick", at = @At("TAIL"))
  private void tconstruct$tick(CallbackInfo ci) {
    if (this instanceof TickingScreen screen) {
      screen.onTick();
    }
  }
}
*///?}
