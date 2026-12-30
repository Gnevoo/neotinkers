package slimeknights.tconstruct.mixin;

import org.spongepowered.asm.mixin.injection.Constant;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.item.IModifiable;

/** Keeps dropped indestructible tools from being destroyed or despawning */
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
  @Shadow
  public abstract ItemStack getItem();

  /** Checks if the item is indestructible */
  private boolean tconstruct$isIndestructible() {
    ItemStack stack = getItem();
    return stack.getItem() instanceof IModifiable && ModifierUtil.checkVolatileFlag(stack, IModifiable.INDESTRUCTIBLE_ENTITY);
  }

  @ModifyConstant(method = "tick", constant = @Constant(intValue = 6000))
  private int tconstruct$neverDespawn(int lifetime) {
    return tconstruct$isIndestructible() ? Integer.MAX_VALUE : lifetime;
  }

  @Inject(method = "fireImmune", at = @At("HEAD"), cancellable = true)
  private void tconstruct$fireImmune(CallbackInfoReturnable<Boolean> cir) {
    if (tconstruct$isIndestructible()) {
      cir.setReturnValue(true);
    }
  }

  @Inject(method = /*? if >=1.21.2 {*//*"hurtServer"*//*?} else {*/"hurt"/*?}*/, at = @At("HEAD"), cancellable = true)
  private void tconstruct$hurt(/*? if >=1.21.2 {*//*net.minecraft.server.level.ServerLevel level, *//*?}*/DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
    // the void still destroys it
    if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && tconstruct$isIndestructible()) {
      cir.setReturnValue(false);
    }
  }
}
