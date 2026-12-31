package slimeknights.tconstruct.mixin;

//? if <1.20.3 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.utils.attachment.EntityAttachments;

/^* Keeps the data of {@link EntityAttachments} when a mob turns into another ^/
@Mixin(Mob.class)
abstract class MobConversionMixin {
  @ModifyReturnValue(method = "convertTo", at = @At("RETURN"))
  private <T extends Mob> T tconstruct$copyAttachments(T converted) {
    if (converted != null) {
      EntityAttachments.copy((Mob) (Object) this, converted, true);
    }
    return converted;
  }
}
*///?}
