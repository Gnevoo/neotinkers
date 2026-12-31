package slimeknights.tconstruct.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.helper.ToolHarvestLogic;

/** Lets our tools break blocks on their own. The priority makes it run after the events of Fabric, so other mods can prevent it. */
@Mixin(value = ServerPlayerGameMode.class, priority = 1500)
public class ServerPlayerGameModeMixin {
  @Shadow @Final
  protected ServerPlayer player;

  //? if >=1.20.3 {
  @Inject(method = "destroyBlock", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;playerWillDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/level/block/state/BlockState;"))
  //?} else {
  /*@Inject(method = "destroyBlock", cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;playerWillDestroy(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/player/Player;)V"))
  *///?}
  private void tconstruct$breakWithTool(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
    if (ToolHarvestLogic.handleBlockBreak(player, pos)) {
      cir.setReturnValue(true);
    }
  }
}
