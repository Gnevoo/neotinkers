package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Tells the item that it was destroyed
@Mixin(ItemEntity.class)
public abstract class OldItemEntityMixin {
  @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/ItemEntity;remove()V"))
  private void tconstruct$destroyed(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
    ItemEntity self = (ItemEntity) (Object) this;
    self.getItem().getItem().onDestroyed(self);
  }
}
*///?}
