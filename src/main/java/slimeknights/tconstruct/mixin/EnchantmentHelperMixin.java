package slimeknights.tconstruct.mixin;

import net.minecraft.core.registries.BuiltInRegistries;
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
  private static void tconstruct$getLevel(Holder<Enchantment> enchantment, /*? if >=26.1 {*//*net.minecraft.world.item.ItemInstance instance*//*?} else {*/ItemStack stack/*?}*/, CallbackInfoReturnable<Integer> cir) {
  //?} else {
  /*private static void tconstruct$getLevel(Enchantment enchantment, ItemStack stack, CallbackInfoReturnable<Integer> cir) {
  *///?}
    if (/*? if >=26.1 {*//*instance instanceof ItemStack stack && *//*?}*/stack.getItem() instanceof DurableToolItem tool) {
      //? if >=1.21 {
      cir.setReturnValue(tool.getEnchantmentLevel(stack, enchantment));
      //?} else {
      /*cir.setReturnValue(tool.getEnchantmentLevel(stack, BuiltInRegistries.ENCHANTMENT.wrapAsHolder(enchantment)));
      *///?}
    }
  }

  //? if >=1.21 {
  @ModifyExpressionValue(method = {
    "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V",
    "hasTag"
  }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
  private static Object tconstruct$getEnchantments(Object original, @Local(argsOnly = true) ItemStack stack) {
    return stack.getItem() instanceof DurableToolItem tool ? tool.getAllEnchantments(stack) : original;
  }
  //?} elif >=1.20.5 {
  /*@ModifyExpressionValue(method = "runIterationOnItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
  private static Object tconstruct$getEnchantments(Object original, @Local(argsOnly = true) ItemStack stack) {
    return stack.getItem() instanceof DurableToolItem tool ? tool.getAllEnchantments(stack) : original;
  }
  *///?} else {
  /*@ModifyExpressionValue(method = "runIterationOnItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getEnchantmentTags()Lnet/minecraft/nbt/ListTag;"))
  private static net.minecraft.nbt.ListTag tconstruct$getEnchantments(net.minecraft.nbt.ListTag original, @Local(argsOnly = true) ItemStack stack) {
    if (stack.getItem() instanceof DurableToolItem tool) {
      net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
      for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Holder<Enchantment>> entry : tool.getAllEnchantments(stack).entrySet()) {
        list.add(/^? if <1.18 {^//^tconstruct$store(net.minecraft.core.Registry.ENCHANTMENT.getKey(entry.getKey().value()), entry.getIntValue())^//^?} else {^/EnchantmentHelper.storeEnchantment(EnchantmentHelper.getEnchantmentId(entry.getKey().value()), entry.getIntValue())/^?}^/);
      }
      return list;
    }
    return original;
  }

  /^? if <1.18 {^//^private static net.minecraft.nbt.CompoundTag tconstruct$store(net.minecraft.resources.ResourceLocation id, int level) {
    net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
    tag.putString("id", String.valueOf(id));
    tag.putShort("lvl", (short) level);
    return tag;
  }
  ^//^?}^/
  *///?}

  //? if >=1.21 {
  @ModifyExpressionValue(
    method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"))
  private static Object tconstruct$getEquippedEnchantments(Object original, @Local(argsOnly = true) ItemStack stack) {
    return stack.getItem() instanceof DurableToolItem tool ? tool.getAllEnchantments(stack) : original;
  }
  //?}
}
