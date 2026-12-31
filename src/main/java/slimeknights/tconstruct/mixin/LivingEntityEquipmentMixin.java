package slimeknights.tconstruct.mixin;

//? if <1.19.3 {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.tools.logic.EquipmentChangeWatcher;

import java.util.Map;

// Tells the modifiers about changes in the equipment, the Fabric API has an event since the last ones of 1.19.2
@Mixin(LivingEntity.class)
abstract class LivingEntityEquipmentMixin {
  @Inject(method = "collectEquipmentChanges", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", remap = false))
  private void tconstruct$equipmentChange(CallbackInfoReturnable<Map<EquipmentSlot, ItemStack>> cir, @Local EquipmentSlot slot, @Local(ordinal = 0) ItemStack previous, @Local(ordinal = 1) ItemStack current) {
    EquipmentChangeWatcher.runModifierHooks((LivingEntity)(Object)this, slot, previous, current);
  }
}
*///?}
