package slimeknights.tconstruct.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.tools.logic.InteractionHandler;

/** Replaces the attack of players when they use our tools or armor, no matter what starts the attack */
@Mixin(Player.class)
public class PlayerMixin {
  @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
  private void tconstruct$attack(Entity target, CallbackInfo ci) {
    if (InteractionHandler.attackEntity((Player) (Object) this, target)) {
      ci.cancel();
    }
  }

  //? if >=1.21.5 {
  /*/^* Lets axes disable our shields ^/
  @com.llamalad7.mixinextras.injector.ModifyExpressionValue(method = "blockUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"))
  private Object tconstruct$disableShield(Object original) {
    return original == null ? InteractionHandler.getBlocksAttacks(((Player) (Object) this).getUseItem()) : original;
  }
  *///?} elif <1.19 {
  /*/^* Lets our tools choose if they disable shields, the game only checks for axes ^/
  @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "blockUsingShield", constant = @org.spongepowered.asm.mixin.injection.Constant(classValue = net.minecraft.world.item.AxeItem.class))
  private boolean tconstruct$canDisableShield(Object item, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> original, net.minecraft.world.entity.LivingEntity attacker) {
    return item instanceof slimeknights.tconstruct.library.tools.item.DurableToolItem tool ? tool.canDisableShield(attacker.getMainHandItem()) : original.call(item);
  }
  *///?}

  //? if <1.21.2 {
  /** The cooldown is always added to the vanilla shield, it must be added to the one in use */
  @org.spongepowered.asm.mixin.injection.ModifyArg(method = "disableShield", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/Item;I)V"))
  private net.minecraft.world.item.Item tconstruct$shieldCooldown(net.minecraft.world.item.Item shield) {
    net.minecraft.world.item.ItemStack using = ((Player) (Object) this).getUseItem();
    return using.getItem() instanceof slimeknights.tconstruct.library.tools.item.DurableToolItem ? using.getItem() : shield;
  }
  //?}
}
