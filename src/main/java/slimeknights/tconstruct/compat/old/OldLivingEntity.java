package slimeknights.tconstruct.compat.old;

//? if <1.17 {
/*import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

// Methods that the living entities have since 1.17
public interface OldLivingEntity {
  private LivingEntity self() {
    return (LivingEntity) this;
  }
  default boolean addEffect(MobEffectInstance effect, Entity source) {
    return self().addEffect(effect);
  }

  default boolean shouldDiscardFriction() {
    return false;
  }
}
*///?}
