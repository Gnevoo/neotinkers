package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MilkBucketItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.library.utils.TinkerEffectCures;
import slimeknights.tconstruct.tools.modifiers.traits.skull.StrongBonesModifier;

/** Makes the milk bucket only cure the effects its cures allow, see {@link TinkerEffectCures}. */
@Mixin(MilkBucketItem.class)
public abstract class MilkBucketItemMixin {
  @WrapOperation(method = "finishUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z"))
  private boolean tconstruct$cureWithMilk(LivingEntity entity, Operation<Boolean> original) {
    boolean cured = TinkerEffectCures.cure(entity, Items.MILK_BUCKET);
    StrongBonesModifier.onDrinkMilk(entity);
    return cured;
  }
}
