package slimeknights.tconstruct.mixin.old;

//? if <1.17 {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.compat.old.OldEntity;
import java.util.UUID;

// Entities that freeze: they move slowly, and take damage once they are completely frozen
@Mixin(Entity.class)
public abstract class OldEntityMixin implements OldEntity {
  @Unique
  private static final UUID tconstruct$FROST = UUID.fromString("7d3ec7ab-3c4b-4c67-9d44-0d1f6b6a9f52");
  @Unique
  private int tconstruct$ticksFrozen;

  @Override
  public int getTicksFrozen() {
    return tconstruct$ticksFrozen;
  }

  @Override
  public void setTicksFrozen(int ticks) {
    tconstruct$ticksFrozen = ticks;
  }

  @Override
  public boolean canFreeze() {
    if (!OldEntity.super.canFreeze()) {
      return false;
    }
    if ((Object) this instanceof LivingEntity living) {
      for (EquipmentSlot slot : EquipmentSlot.values()) {
        if (slot.getType() == EquipmentSlot.Type.ARMOR && living.getItemBySlot(slot).getItem() instanceof ArmorItem armor && armor.getMaterial() == ArmorMaterials.LEATHER) {
          return false;
        }
      }
    }
    return true;
  }

  @Inject(method = "baseTick", at = @At("TAIL"))
  private void tconstruct$freeze(CallbackInfo ci) {
    if (tconstruct$ticksFrozen <= 0 || !((Object) this instanceof LivingEntity living) || living.level.isClientSide) {
      return;
    }
    if (isFullyFrozen() && living.tickCount % 40 == 0 && canFreeze()) {
      EntityType<?> type = living.getType();
      boolean hot = type == EntityType.BLAZE || type == EntityType.MAGMA_CUBE || type == EntityType.STRIDER;
      living.hurt(slimeknights.tconstruct.compat.old.OldDamage.FREEZE, hot ? 5 : 1);
    }
    tconstruct$ticksFrozen = Math.max(0, tconstruct$ticksFrozen - 2);
    AttributeInstance speed = living.getAttribute(Attributes.MOVEMENT_SPEED);
    if (speed != null) {
      speed.removeModifier(tconstruct$FROST);
      if (tconstruct$ticksFrozen > 0) {
        double frozen = Math.min(1d, tconstruct$ticksFrozen / (double) getTicksRequiredToFreeze());
        speed.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(tconstruct$FROST, "Frost", -0.05 * frozen, AttributeModifier.Operation.ADDITION));
      }
    }
  }
}
*///?}
