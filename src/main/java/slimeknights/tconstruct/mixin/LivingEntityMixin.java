package slimeknights.tconstruct.mixin;

import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.tools.item.DurableToolItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.events.LivingJumpCallback;
import slimeknights.tconstruct.library.utils.SlimeBounceHandler;
import slimeknights.tconstruct.tools.logic.DoubleJumpHandler;
import slimeknights.tconstruct.tools.logic.InteractionHandler;
import slimeknights.tconstruct.tools.logic.ModifierEvents;
import slimeknights.tconstruct.tools.logic.ToolEvents;
import slimeknights.tconstruct.world.WorldEvents;

import javax.annotation.Nullable;

/** Calls the logic of our tools, armor, effects and heads. The priority makes damage changes run after the events of Fabric, so other mods can prevent the damage first. */
@Mixin(value = LivingEntity.class, priority = 1500)
public abstract class LivingEntityMixin {
  @Shadow @Nullable
  protected /*? if >=1.21.5 {*//*net.minecraft.world.entity.EntityReference<Player>*//*?} else {*/Player/*?}*/ lastHurtByPlayer;

  /** This entity as its real type */
  private LivingEntity tconstruct$self() {
    return (LivingEntity) (Object) this;
  }


  /* Damage */

  @Inject(method = /*? if >=1.21.2 {*//*"hurtServer"*//*?} else {*/"hurt"/*?}*/, cancellable = true, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z", ordinal = 0))
  private void tconstruct$modifyDamage(/*? if >=1.21.2 {*//*net.minecraft.server.level.ServerLevel level, DamageSource source, float damage*//*?} else {*/DamageSource source, float damage/*?}*/, CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) LocalFloatRef amount) {
    if (ToolEvents.livingAttack(tconstruct$self(), source, damage)) {
      cir.setReturnValue(false);
      return;
    }
    float newDamage = ToolEvents.modifyDamage(tconstruct$self(), source, damage);
    if (damage > 0 && newDamage <= 0) {
      cir.setReturnValue(false);
    } else {
      amount.set(newDamage);
    }
  }

  //? if >=1.21.5 {
  /*@Shadow @Nullable
  public abstract ItemStack getItemBlockingWith();

  @Shadow
  protected abstract void blockUsingItem(ServerLevel level, LivingEntity attacker/^? if >=26.3 {^//^, DamageSource source, float damage, boolean fully^//^?} elif >=26.2 {^//^, DamageSource source, float damage^//^?}^/);

  /^* Our tools block when a modifier starts it, not by having a component ^/
  @Inject(method = "getItemBlockingWith", at = @At("HEAD"), cancellable = true)
  private void tconstruct$blockWithTools(CallbackInfoReturnable<ItemStack> cir) {
    LivingEntity self = tconstruct$self();
    ItemStack stack = self.getUseItem();
    if (self.isUsingItem() && stack.is(slimeknights.tconstruct.common.TinkerTags.Items.MODIFIABLE)) {
      boolean blocking = stack.getUseAnimation() == net.minecraft.world.item.ItemUseAnimation.BLOCK && stack.getUseDuration(self) - self.getUseItemRemainingTicks() >= 5;
      cir.setReturnValue(blocking ? stack : null);
    }
  }

  /^* Our shields may block just a part of the damage ^/
  @Inject(method = "applyItemBlocking", at = @At("HEAD"), cancellable = true)
  private void tconstruct$blockWithShield(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable</^? if >=26.4 {^//^java.util.Optional<Float>^//^?} else {^/Float/^?}^/> cir) {
    ItemStack stack = getItemBlockingWith();
    if (damage <= 0 || stack == null || !stack.is(slimeknights.tconstruct.common.TinkerTags.Items.MODIFIABLE)) {
      return;
    }
    LivingEntity self = tconstruct$self();
    if (!InteractionHandler.canShieldBlockSource(self, source) || !InteractionHandler.canShieldBlock(self, source)) {
      cir.setReturnValue(/^? if >=26.4 {^//^java.util.Optional.empty()^//^?} else {^/0f/^?}^/);
      return;
    }
    float blocked = InteractionHandler.blockWithShield(self, damage);
    if (!source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE) && source.getDirectEntity() instanceof LivingEntity attacker) {
      blockUsingItem(level, attacker/^? if >=26.3 {^//^, source, damage, blocked >= damage^//^?} elif >=26.2 {^//^, source, damage^//^?}^/);
    }
    cir.setReturnValue(/^? if >=26.4 {^//^blocked > 0 ? java.util.Optional.of(blocked) : java.util.Optional.empty()^//^?} else {^/Math.max(0, blocked)/^?}^/);
  }

  /^* Plays the sound of the vanilla shield, only used after blocking ^/
  @ModifyExpressionValue(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"))
  private Object tconstruct$getBlockSound(Object original) {
    return original == null ? InteractionHandler.getBlocksAttacks(tconstruct$self().getUseItem()) : original;
  }
  *///?} else {
  //? if >=1.21.2 {
  /*/^* Vanilla only blocks with its own shield class, whatever the animation of the item is ^/
  @WrapOperation(method = "isDamageSourceBlocked", constant = @org.spongepowered.asm.mixin.injection.Constant(classValue = net.minecraft.world.item.ShieldItem.class))
  private boolean tconstruct$isShield(Object item, Operation<Boolean> original) {
    return original.call(item) || item instanceof slimeknights.tconstruct.library.tools.item.IModifiable;
  }
  *///?}

  @ModifyExpressionValue(method = /*? if >=1.21.2 {*//*"hurtServer"*//*?} else {*/"hurt"/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isDamageSourceBlocked(Lnet/minecraft/world/damagesource/DamageSource;)Z"))
  private boolean tconstruct$checkBlockAngle(boolean blocked, /*? if >=1.21.2 {*//*net.minecraft.server.level.ServerLevel level, *//*?}*/DamageSource source) {
    return blocked && InteractionHandler.canShieldBlock(tconstruct$self(), source);
  }

  @WrapOperation(method = /*? if >=1.21.2 {*//*"hurtServer"*//*?} else {*/"hurt"/*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurtCurrentlyUsedShield(F)V"))
  private void tconstruct$blockWithShield(LivingEntity entity, float damage, Operation<Void> original, @Share("unblocked") LocalFloatRef unblocked) {
    float blocked = InteractionHandler.blockWithShield(entity, damage);
    if (blocked < 0) {
      // not our shield
      original.call(entity, damage);
    } else {
      unblocked.set(damage - blocked);
    }
  }

  /** Our shields may block just a part of the damage. Vanilla sets the damage to 0 when blocking, so this gives back the rest. */
  //? if <1.19.4 {
  /*@Inject(method = "hurt", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;animationSpeed:F", opcode = Opcodes.PUTFIELD))
  *///?} else {
  @Inject(method = /*? if >=1.21.2 {*//*"hurtServer"*//*?} else {*/"hurt"/*?}*/, at = @At(value = "FIELD", target = "Lnet/minecraft/tags/DamageTypeTags;IS_FREEZING:Lnet/minecraft/tags/TagKey;", opcode = Opcodes.GETSTATIC))
  //?}
  private void tconstruct$takeUnblockedDamage(/*? if >=1.21.2 {*//*net.minecraft.server.level.ServerLevel level, DamageSource source, float damage*//*?} else {*/DamageSource source, float damage/*?}*/, CallbackInfoReturnable<Boolean> cir, @Share("unblocked") LocalFloatRef unblocked, @Local(argsOnly = true) LocalFloatRef amount, @Local(ordinal = 0) LocalBooleanRef fullyBlocked, @Local(ordinal = 2) LocalFloatRef blockedAmount) {
    if (unblocked.get() > 0) {
      amount.set(unblocked.get());
      blockedAmount.set(blockedAmount.get() - unblocked.get());
      fullyBlocked.set(false);
    }
  }
  //?}

  //? if <1.17 {
  /*@Inject(method = "knockback", at = @At("HEAD"))
  private void tconstruct$modifyKnockback(float strength, double x, double z, CallbackInfo ci, @Local(argsOnly = true) LocalFloatRef strengthRef, @Local(argsOnly = true, ordinal = 0) LocalDoubleRef xRef, @Local(argsOnly = true, ordinal = 1) LocalDoubleRef zRef) {
    strengthRef.set((float)(strength * ModifierEvents.getKnockbackMultiplier(tconstruct$self())));
  *///?} else {
  @Inject(method = /*? if >=26.2 {*//*"knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V"*//*?} else {*/"knockback"/*?}*/, at = @At("HEAD"))
  private void tconstruct$modifyKnockback(double strength, double x, double z, /*? if >=26.2 {*//*DamageSource source, float damage, boolean blocked, *//*?}*/CallbackInfo ci, @Local(argsOnly = true, ordinal = 0) LocalDoubleRef strengthRef, @Local(argsOnly = true, ordinal = 1) LocalDoubleRef xRef, @Local(argsOnly = true, ordinal = 2) LocalDoubleRef zRef) {
    strengthRef.set(strength * ModifierEvents.getKnockbackMultiplier(tconstruct$self()));
  //?}
    Vec3 direction = ModifierEvents.getKnockbackDirection(tconstruct$self(), new Vec3(x, 0, z));
    xRef.set(direction.x);
    zRef.set(direction.z);
  }


  /* Movement */

  @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
  private void tconstruct$onFall(/*? if >=1.21.5 {*//*double distance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) LocalDoubleRef distanceRef, @Local(argsOnly = true) LocalFloatRef multiplierRef*//*?} else {*/float distance, float multiplier, /*? if >=1.17 {*/DamageSource source, /*?}*/CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true, ordinal = 0) LocalFloatRef distanceRef, @Local(argsOnly = true, ordinal = 1) LocalFloatRef multiplierRef/*?}*/) {
    DoubleJumpHandler.onLand(tconstruct$self());
    distanceRef.set(ModifierEvents.reduceFallDistance(tconstruct$self(), /*? if >=1.21.5 {*//*(float) *//*?}*/distance));
    float bounce = ModifierEvents.bounceOnFall(tconstruct$self());
    if (bounce == 0) {
      cir.setReturnValue(false);
    } else {
      multiplierRef.set(multiplier * bounce);
    }
  }

  @Inject(method = "jumpFromGround", at = @At("TAIL"))
  private void tconstruct$onJump(CallbackInfo ci) {
    LivingJumpCallback.EVENT.invoker().onJump(tconstruct$self());
  }

  /** Teleport of endermen and chorus fruit, among others */
  //? if >=26.3 {
  /*@Inject(method = "randomTeleport(DDDZLjava/util/function/Predicate;)Z", at = @At("HEAD"), cancellable = true)
  private void tconstruct$preventTeleport(double x, double y, double z, boolean broadcast, java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState> forbidden, CallbackInfoReturnable<Boolean> cir) {
  *///?} else {
  @Inject(method = "randomTeleport", at = @At("HEAD"), cancellable = true)
  private void tconstruct$preventTeleport(double x, double y, double z, boolean broadcast, CallbackInfoReturnable<Boolean> cir) {
  //?}
    if (ModifierEvents.preventsTeleport(tconstruct$self())) {
      cir.setReturnValue(false);
    }
  }

  @Inject(method = "tick", at = @At("HEAD"))
  private void tconstruct$beforeTick(CallbackInfo ci) {
    ToolEvents.livingWalk(tconstruct$self());
    SlimeBounceHandler.onLivingTick(tconstruct$self());
  }

  @Inject(method = "tick", at = @At("TAIL"))
  private void tconstruct$afterTick(CallbackInfo ci) {
    ModifierEvents.afterLivingTick(tconstruct$self());
  }

  @ModifyReturnValue(method = "getVisibilityPercent", at = @At("RETURN"))
  private double tconstruct$modifyVisibility(double original, /*? if >=26.3 {*//*net.minecraft.server.level.ServerLevel level, *//*?}*/@Nullable Entity lookingEntity) {
    return original * ToolEvents.getVisibilityMultiplier(tconstruct$self(), lookingEntity) * WorldEvents.getVisibilityMultiplier(tconstruct$self(), lookingEntity);
  }


  /* Effects */

  @ModifyReturnValue(method = "canBeAffected", at = @At("RETURN"))
  private boolean tconstruct$checkImmunity(boolean original, MobEffectInstance effect) {
    return original && !ModifierEvents.isImmune(tconstruct$self(), effect);
  }

  @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;"/*? if >=1.17 {*/ + "Lnet/minecraft/world/entity/Entity;"/*?}*/ + ")Z", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
  private void tconstruct$updateEffectDuration(MobEffectInstance effect, /*? if >=1.17 {*/@Nullable Entity source, /*?}*/CallbackInfoReturnable<Boolean> cir) {
    ModifierEvents.updateEffectDuration(tconstruct$self(), effect);
  }


  /* Death */

  @Inject(method = "die", at = @At("HEAD"))
  private void tconstruct$onDeath(DamageSource source, CallbackInfo ci) {
    ModifierEvents.onLivingDeath(tconstruct$self(), source);
  }

  //? if >=1.21 {
  @Inject(method = "dropAllDeathLoot", at = @At(value = "INVOKE", target = /*? if >=1.21.2 {*//*"Lnet/minecraft/world/entity/LivingEntity;dropExperience(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)V"*//*?} else {*/"Lnet/minecraft/world/entity/LivingEntity;dropExperience(Lnet/minecraft/world/entity/Entity;)V"/*?}*/))
  private void tconstruct$dropExtraLoot(ServerLevel level, DamageSource source, CallbackInfo ci) {
  //?} else {
  /*@Inject(method = "dropAllDeathLoot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;dropExperience()V"))
  private void tconstruct$dropExtraLoot(DamageSource source, CallbackInfo ci) {
  *///?}
    ModifierEvents.dropExtraGold(tconstruct$self(), source);
    WorldEvents.dropHead(tconstruct$self(), source);
  }

  //? if >=1.21 {
  @ModifyExpressionValue(method = "dropExperience", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getExperienceReward(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)I"))
  //?} else {
  /*@ModifyExpressionValue(method = "dropExperience", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getExperienceReward(" + /^? if <1.19 {^//^"Lnet/minecraft/world/entity/player/Player;"^//^?} else {^/""/^?}^/ + ")I"))
  *///?}
  private int tconstruct$boostExperience(int experience) {
    return (int) (experience * ModifierEvents.getEntityExperienceMultiplier(tconstruct$self(), /*? if >=1.21.5 {*//*net.minecraft.world.entity.EntityReference.get(lastHurtByPlayer, tconstruct$self().level(), Player.class)*//*?} else {*/lastHurtByPlayer/*?}*/));
  }

  @Inject(method = "updatingUsingItem", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;useItem:Lnet/minecraft/world/item/ItemStack;", opcode = Opcodes.PUTFIELD))
  private void tconstruct$replaceUsedStack(CallbackInfo ci) {
    LivingEntity self = (LivingEntity)(Object)this;
    ItemStack old = self.getUseItem();
    if (old.getItem() instanceof DurableToolItem tool && old != self.getItemInHand(self.getUsedItemHand())) {
      tool.onReplacedWhileUsing(old);
    }
  }

  @Inject(method = "stopUsingItem", at = @At("HEAD"))
  private void tconstruct$stopUsingItem(CallbackInfo ci) {
    LivingEntity self = (LivingEntity)(Object)this;
    if (self.isUsingItem() && self.getUseItem().getItem() instanceof DurableToolItem tool) {
      tool.onStopUsing(self.getUseItem(), self, self.getUseItemRemainingTicks());
    }
  }

  //? if >=1.21.5 {
  /*@Inject(method = "getSecondsToDisableBlocking", at = @At("HEAD"), cancellable = true)
  private void tconstruct$canDisableShield(CallbackInfoReturnable<Float> cir) {
    ItemStack weapon = ((LivingEntity)(Object)this).getWeaponItem();
    if (weapon.getItem() instanceof DurableToolItem tool) {
      cir.setReturnValue(tool.canDisableShield(weapon) ? 5f : 0f);
    }
  }
  *///?} elif >=1.19 {
  @Inject(method = "canDisableShield", at = @At("HEAD"), cancellable = true)
  private void tconstruct$canDisableShield(CallbackInfoReturnable<Boolean> cir) {
    //? if >=1.21 {
    ItemStack weapon = ((LivingEntity)(Object)this).getWeaponItem();
    //?} else {
    /*ItemStack weapon = ((LivingEntity)(Object)this).getMainHandItem();
    *///?}
    if (weapon.getItem() instanceof DurableToolItem tool) {
      cir.setReturnValue(tool.canDisableShield(weapon));
    }
  }
  //?}
}
