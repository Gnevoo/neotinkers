package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Our hook is created without a player when the client receives it
@Mixin(FishingHook.class)
public abstract class OldFishingHookMixin {
  @WrapWithCondition(method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;II)V",
    at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;fishing:Lnet/minecraft/world/entity/projectile/FishingHook;"))
  private boolean tconstruct$hasPlayer(Player player, FishingHook hook) {
    return player != null;
  }
}
*///?}
