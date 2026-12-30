package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;

/** Reports the enchantments that modifiers give to our tools to the gameplay logic */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
  @Inject(method = "getItemEnchantmentLevel", at = @At("HEAD"), cancellable = true)
  //? if >=1.21 {
  private static void tconstruct$getLevel(Holder<Enchantment> enchantment, ItemStack stack, CallbackInfoReturnable<Integer> cir) {
  //?} else {
  /*private static void tconstruct$getLevel(Enchantment enchantment, ItemStack stack, CallbackInfoReturnable<Integer> cir) {
  *///?}
    if (stack.getItem() instanceof DurableToolItem tool) {
      //? if >=1.21 {
      cir.setReturnValue(tool.getEnchantmentLevel(stack, enchantment));
      //?} else {
      /*cir.setReturnValue(tool.getEnchantmentLevel(stack, enchantment.builtInRegistryHolder()));
      *///?}
    }
  }

  @ModifyExpressionValue(method = {
    //? if >=1.21 {
    "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V",
    "hasTag"
    //?} else {
    /*"runIterationOnItem"
    *///?}
  }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
  private static Object tconstruct$getEnchantments(Object original, @Local(argsOnly = true) ItemStack stack) {
    return stack.getItem() instanceof DurableToolItem tool ? tool.getAllEnchantments(stack) : original;
  }

  //? if >=1.21 {
  @ModifyExpressionValue(
    method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"))
  private static Object tconstruct$getEquippedEnchantments(Object original, @Local(argsOnly = true) ItemStack stack) {
    return stack.getItem() instanceof DurableToolItem tool ? tool.getAllEnchantments(stack) : original;
  }
  //?}
}
