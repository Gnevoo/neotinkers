package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.tools.helper.ArmorUtil;

/** Piglins like our armor when it has gold */
@Mixin(PiglinAi.class)
public class PiglinAiMixin {
  @ModifyReturnValue(method = /*? if >=1.21.2 {*//*"isWearingSafeArmor"*//*?} else {*/"isWearingGold"/*?}*/, at = @At("RETURN"))
  private static boolean tconstruct$isWearingGold(boolean original, LivingEntity entity) {
    if (!original) {
      //? if >=1.21.5 {
      /*for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlotGroup.ARMOR) {
        ItemStack stack = entity.getItemBySlot(slot);
      *///?} else {
      for (ItemStack stack : entity./*? if >=1.20.5 {*/getArmorAndBodyArmorSlots/*?} else {*//*getArmorSlots*//*?}*/()) {
      //?}
        if (ArmorUtil.makesPiglinsNeutral(stack)) {
          return true;
        }
      }
    }
    return original;
  }
}
