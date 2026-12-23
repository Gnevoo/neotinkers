package slimeknights.tconstruct.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import slimeknights.tconstruct.shared.DefaultEntityAttributes;

/** Gives our attributes to all living entities */
@Mixin(DefaultAttributes.class)
abstract class DefaultAttributesMixin {
  @ModifyReturnValue(method = "getSupplier", at = @At("RETURN"))
  private static AttributeSupplier tconstruct$addAttributes(AttributeSupplier original, EntityType<? extends LivingEntity> type) {
    return original == null ? null : DefaultEntityAttributes.extend(type, original);
  }
}
