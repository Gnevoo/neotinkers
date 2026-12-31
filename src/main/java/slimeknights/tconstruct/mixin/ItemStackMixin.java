package slimeknights.tconstruct.mixin;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import slimeknights.tconstruct.tools.item.DragonScaleItem;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;

/** Makes our tools read the properties that vanilla has in components from the tool data */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
  @Shadow
  public abstract Item getItem();

  /** Gets this stack */
  private ItemStack tconstruct$self() {
    return (ItemStack)(Object)this;
  }

  //? if >=26.1 {
  /*// the game has it in an interface since this version, there is nothing to inject into
  public int getMaxStackSize() {
    ItemStack self = tconstruct$self();
    return getItem() instanceof DurableToolItem tool ? tool.getMaxStackSize(self) : self.getOrDefault(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, 1);
  }
  *///?} else {
  @Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
  private void tconstruct$getMaxStackSize(CallbackInfoReturnable<Integer> cir) {
    if (getItem() instanceof DurableToolItem tool) {
      cir.setReturnValue(tool.getMaxStackSize(tconstruct$self()));
    }
    /*? if <1.20.5 {*/
    /*else if (getItem() instanceof slimeknights.tconstruct.smeltery.item.TankItem tank) {
      cir.setReturnValue(tank.getMaxStackSize(tconstruct$self()));
    }
    *//*?}*/
  }
  //?}

  @Inject(method = "getMaxDamage", at = @At("HEAD"), cancellable = true)
  private void tconstruct$getMaxDamage(CallbackInfoReturnable<Integer> cir) {
    if (getItem() instanceof DurableToolItem tool) {
      cir.setReturnValue(tool.getMaxDamage(tconstruct$self()));
    }
  }

  @Inject(method = "getDamageValue", at = @At("HEAD"), cancellable = true)
  private void tconstruct$getDamageValue(CallbackInfoReturnable<Integer> cir) {
    if (getItem() instanceof DurableToolItem tool) {
      cir.setReturnValue(tool.getDamage(tconstruct$self()));
    }
  }

  @Inject(method = "setDamageValue", at = @At("HEAD"), cancellable = true)
  private void tconstruct$setDamageValue(int damage, CallbackInfo ci) {
    if (getItem() instanceof DurableToolItem tool) {
      tool.setDamage(tconstruct$self(), damage);
      ci.cancel();
    }
  }

  //? if >=1.21 {
  @Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V", at = @At("HEAD"), cancellable = true)
  private void tconstruct$hurtAndBreak(int amount, LivingEntity entity, EquipmentSlot slot, CallbackInfo ci) {
    // vanilla forgets the entity if it is not a player, while modifiers need it
    if (getItem() instanceof DurableToolItem tool) {
      if (amount > 0 && !entity.level().isClientSide && !entity.hasInfiniteMaterials() && tool.damageTool(tconstruct$self(), amount, entity)) {
        entity.onEquippedItemBroken(/*? if >=26.3 {*//*tconstruct$self()*//*?} else {*/getItem()/*?}*/, slot);
      }
      ci.cancel();
    }
  }

  @Inject(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
  private void tconstruct$hurtAndBreak(int amount, ServerLevel level, @Nullable ServerPlayer player, Consumer<Item> onBreak, CallbackInfo ci) {
    if (getItem() instanceof DurableToolItem tool) {
      if (amount > 0 && (player == null || !player.hasInfiniteMaterials()) && tool.damageTool(tconstruct$self(), amount, player)) {
        onBreak.accept(getItem());
      }
      ci.cancel();
    }
  }
  //?} elif >=1.20.5 {
  /*@Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V", at = @At("HEAD"), cancellable = true)
  private void tconstruct$hurtAndBreak(int amount, LivingEntity entity, EquipmentSlot slot, CallbackInfo ci) {
    if (getItem() instanceof DurableToolItem tool) {
      if (amount > 0 && !entity.level().isClientSide && !entity.hasInfiniteMaterials() && tool.damageTool(tconstruct$self(), amount, entity)) {
        entity.onEquippedItemBroken(getItem(), slot);
      }
      ci.cancel();
    }
  }

  @Inject(method = "hurtAndBreak(ILnet/minecraft/util/RandomSource;Lnet/minecraft/server/level/ServerPlayer;Ljava/lang/Runnable;)V", at = @At("HEAD"), cancellable = true)
  private void tconstruct$hurtAndBreak(int amount, /^? if <1.19 {^//^java.util.Random^//^?} else {^/net.minecraft.util.RandomSource/^?}^/ random, @Nullable ServerPlayer player, Runnable onBreak, CallbackInfo ci) {
    if (getItem() instanceof DurableToolItem tool) {
      if (amount > 0 && (player == null || !player.hasInfiniteMaterials()) && tool.damageTool(tconstruct$self(), amount, player)) {
        onBreak.run();
      }
      ci.cancel();
    }
  }
  *///?} else {
  /*@Inject(method = "isDamageableItem", at = @At("HEAD"), cancellable = true)
  private void tconstruct$isDamageableItem(CallbackInfoReturnable<Boolean> cir) {
    if (getItem() instanceof DurableToolItem tool) {
      ItemStack self = tconstruct$self();
      net.minecraft.nbt.CompoundTag tag = self.getTag();
      cir.setReturnValue(!self.isEmpty() && (tag == null || !tag.getBoolean("Unbreakable")));
    }
  }

  @Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V", at = @At("HEAD"), cancellable = true)
  private <T extends LivingEntity> void tconstruct$hurtAndBreak(int amount, T entity, Consumer<T> onBreak, CallbackInfo ci) {
    if (getItem() instanceof DurableToolItem tool) {
      if (amount > 0 && !entity.level().isClientSide && (!(entity instanceof net.minecraft.world.entity.player.Player player) || !player.getAbilities().instabuild) && tool.damageTool(tconstruct$self(), amount, entity)) {
        onBreak.accept(entity);
      }
      ci.cancel();
    }
  }

  @Inject(method = /^? if <1.19 {^//^"hurt(ILjava/util/Random;Lnet/minecraft/server/level/ServerPlayer;)Z"^//^?} else {^/"hurt(ILnet/minecraft/util/RandomSource;Lnet/minecraft/server/level/ServerPlayer;)Z"/^?}^/, at = @At("HEAD"), cancellable = true)
  private void tconstruct$hurt(int amount, /^? if <1.19 {^//^java.util.Random^//^?} else {^/net.minecraft.util.RandomSource/^?}^/ random, @Nullable ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
    if (getItem() instanceof DurableToolItem tool) {
      cir.setReturnValue(amount > 0 && (player == null || !player.getAbilities().instabuild) && tool.damageTool(tconstruct$self(), amount, player));
    }
  }
  *///?}

  //? if >=1.21.2 {
  /*@ModifyExpressionValue(method = {
    "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
    "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V"
  }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
  private Object tconstruct$attributes(Object original) {
    return original instanceof ItemAttributeModifiers modifiers && modifiers.modifiers().isEmpty() && getItem() instanceof DurableToolItem tool
      ? tool.getDefaultAttributeModifiers(tconstruct$self()) : original;
  }
  *///?} elif >=1.20.5 {
  @ModifyExpressionValue(method = {
    //? if >=1.21 {
    "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
    //?}
    "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V"
  }, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getDefaultAttributeModifiers()Lnet/minecraft/world/item/component/ItemAttributeModifiers;"))
  private ItemAttributeModifiers tconstruct$attributes(ItemAttributeModifiers original) {
    return getItem() instanceof DurableToolItem tool ? tool.getDefaultAttributeModifiers(tconstruct$self()) : original;
  }
  //?}

  //? if >=1.20.5 {
  /** Makes dropped dragon scales survive explosions */
  @ModifyReturnValue(method = "canBeHurtBy", at = @At("RETURN"))
  private boolean tconstruct$explosionImmune(boolean original, DamageSource source) {
    return original && !(getItem() instanceof DragonScaleItem && source.is(DamageTypeTags.IS_EXPLOSION));
  }
  //?}

  //? if >=1.21.9 {
  /*@Inject(method = {
    /^? if >=26.1 {^//^"<init>(Lnet/minecraft/core/Holder;ILnet/minecraft/core/component/PatchedDataComponentMap;)V",^//^?} else {^/"<init>(Lnet/minecraft/world/level/ItemLike;ILnet/minecraft/core/component/PatchedDataComponentMap;)V",/^?}^/
    "applyComponents(Lnet/minecraft/core/component/DataComponentMap;)V",
    "applyComponents(Lnet/minecraft/core/component/DataComponentPatch;)V",
    "applyComponentsAndValidate"
  }, at = @At("TAIL"))
  private void tconstruct$verifyComponents(CallbackInfo ci) {
    ((slimeknights.tconstruct.library.tools.item.LoadedItem) getItem()).verifyComponentsAfterLoad(tconstruct$self());
  }
  *///?}
}
