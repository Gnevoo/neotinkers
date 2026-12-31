package slimeknights.tconstruct.library.modifiers.entity;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;

/** Interface for a projectile with a power getter and setter, used by {@link slimeknights.tconstruct.library.modifiers.modules.combat.ConditionalPowerModule} */
public interface ProjectileWithPower {
  /** Gets the current power */
  float getPower();

  /** Gets the amount of damage this projectile will deal. Used by {@link #getDamage(Projectile)} */
  default float getDamage() {
    return getPower();
  }

  /** Sets the power to the new value */
  void setPower(float power);

  /** Reads the base damage of an arrow. 1.21.5 removed the getter, so read it from the saved data. */
  //? if >=1.21.6 {
  /*static double getBaseDamage(AbstractArrow arrow) {
    net.minecraft.world.level.storage.TagValueOutput output = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, arrow.registryAccess());
    arrow.saveWithoutId(output);
    return output.buildResult().getDoubleOr("damage", 2.0);
  }
  *///?} elif >=1.21.5 {
  /*static double getBaseDamage(AbstractArrow arrow) {
    net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
    arrow.addAdditionalSaveData(tag);
    return tag.getDoubleOr("damage", 2.0);
  }
  *///?}

  /** Scales the given power by the current projectile velocity. */
  static float velocityScale(Projectile projectile, double power) {
    return Mth.ceil(Mth.clamp(power * projectile.getDeltaMovement().length(), 0, Integer.MAX_VALUE));
  }
  
  /** Gets the power for the given projectile */
  static float getDamage(Projectile projectile) {
    if (projectile instanceof ProjectileWithPower withPower) {
      return withPower.getDamage();
    }
    if (projectile instanceof AbstractArrow arrow) {
      //? if >=1.21.5 {
      /*return velocityScale(projectile, ProjectileWithPower.getBaseDamage(arrow));
      *///?} else {
      return velocityScale(projectile, arrow.getBaseDamage());
      //?}
    }
    return 0;
  }
}
