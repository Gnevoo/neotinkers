package slimeknights.tconstruct.library.utils;

//? if <1.21 {
/*import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/^* Later methods of {@link EnchantmentHelper} for versions where enchantments are code instead of data ^/
public final class EnchantmentCompat {
  private EnchantmentCompat() {}

  /^* Runs the effects of the enchantments of both sides after an attack ^/
  public static void doPostAttackEffects(ServerLevel level, Entity target, DamageSource source) {
    if (source.getEntity() instanceof LivingEntity attacker) {
      if (target instanceof LivingEntity living) {
        EnchantmentHelper.doPostHurtEffects(living, attacker);
      }
      EnchantmentHelper.doPostDamageEffects(attacker, target);
    }
  }

  /^* Gets the protection of the worn armor against the damage ^/
  public static int getDamageProtection(ServerLevel level, LivingEntity entity, DamageSource source) {
    return net.minecraft.world.item.enchantment.EnchantmentHelper
      .getDamageProtection(entity.getArmorSlots(), source);
  }
}
*///?}
