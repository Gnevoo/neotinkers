//? if >=26.3 {
/*package slimeknights.tconstruct.mixin;

import net.minecraft.server.ReloadableServerRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.common.recipe.RecipeCacheInvalidator;

/^* Recipes are read with the rest of the reloadable registries, before any reload listener ^/
@Mixin(ReloadableServerRegistries.class)
public class ReloadableRegistriesMixin {
  @Inject(method = "reload", at = @At("HEAD"))
  private static void tconstruct$beforeRecipes(CallbackInfoReturnable<?> cir) {
    RecipeCacheInvalidator.beforeRecipes();
  }
}
*///?}
