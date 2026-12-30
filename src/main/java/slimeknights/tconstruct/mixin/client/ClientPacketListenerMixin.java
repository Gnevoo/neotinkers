//? if <1.21.2 {
package slimeknights.tconstruct.mixin.client;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.common.recipe.RecipeCacheInvalidator;

/** Invalidates the client recipe caches when the server sends updated recipes, see {@link RecipeCacheInvalidator#reload(boolean)} */
@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
  @Inject(method = "handleUpdateRecipes", at = @At("TAIL"))
  private void tconstruct$reloadRecipeCaches(ClientboundUpdateRecipesPacket packet, CallbackInfo ci) {
    RecipeCacheInvalidator.reload(true);
  }
}
//?}
