package slimeknights.tconstruct.mixin;

//? if >=1.17 {
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;

/** Implements boots other than the leather ones */
@Mixin(PowderSnowBlock.class)
public abstract class PowderSnowBlockMixin {
  @Inject(method = "canEntityWalkOnPowderSnow", at = @At("HEAD"), cancellable = true)
  private static void tconstruct$snowBoots(Entity entity, CallbackInfoReturnable<Boolean> cir) {
    if (entity instanceof LivingEntity living) {
      ItemStack boots = living.getItemBySlot(EquipmentSlot.FEET);
      if (boots.getItem() instanceof ModifiableArmorItem armor && armor.canWalkOnPowderedSnow(boots)) {
        cir.setReturnValue(true);
      }
    }
  }
}
//?}
