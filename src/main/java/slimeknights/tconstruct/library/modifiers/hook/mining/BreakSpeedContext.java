package slimeknights.tconstruct.library.modifiers.hook.mining;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/**
 * Context for {@link BreakSpeedModifierHook}
 * @param player                 Player breaking the block.
 * @param state                  State being broken. May be {@link net.minecraft.world.level.block.Blocks#AIR} when querying block insensitive break speed.
 * @param pos                    Block position that was hit, will be null when querying speed without a specific position.
 * @param sideHit                Side of the block that was hit. Value is undefined if {@code pos} is {@code null}.
 * @param isEffective            If true, the tool is effective against this block type
 * @param originalSpeed          Mining speed before the modifiers
 * @param miningSpeedMultiplier  Calculated modifier from potion effects such as haste and environment such as water, use for additive bonuses to ensure consistency with the mining speed stat.
 */
public record BreakSpeedContext(Player player, BlockState state, @Nullable BlockPos pos, Direction sideHit, boolean isEffective, float originalSpeed, float miningSpeedMultiplier) {

  /* Helpers */

  /**
   * Gets the mining speed modifier for the current conditions, notably potions and armor enchants.
   * @param entity  Entity to check
   * @return  Mining speed modifier
   */
  public static float getMiningModifier(LivingEntity entity) {
    float modifier = 1.0f;
    // haste effect
    if (MobEffectUtil.hasDigSpeed(entity)) {
      modifier *= 1.0F + (MobEffectUtil.getDigSpeedAmplification(entity) + 1) * 0.2f;
    }
    // mining fatigue
    //? if >=1.21.5 {
    /*MobEffectInstance miningFatigue = entity.getEffect(MobEffects.MINING_FATIGUE);
    *///?} else {
    MobEffectInstance miningFatigue = entity.getEffect(MobEffects.DIG_SLOWDOWN);
    //?}
    if (miningFatigue != null) {
      switch (miningFatigue.getAmplifier()) {
        case 0 -> modifier *= 0.3F;
        case 1 -> modifier *= 0.09F;
        case 2 -> modifier *= 0.0027F;
        default -> modifier *= 8.1E-4F;
      }
    }
    // water
    // 1.21: EnchantmentHelper.hasAquaAffinity was removed; aqua affinity is a data-driven enchantment, so resolve its holder from the registry and check the worn level
    if (entity.isEyeInFluid(FluidTags.WATER) && !hasAquaAffinity(entity)) {
      modifier /= 5.0F;
    }
    if (!entity.onGround()) {
      modifier /= 5.0F;
    }
    return modifier;
  }

  /** {@return true if the entity has the aqua affinity enchantment, resolved from the data-driven enchantment registry} */
  private static boolean hasAquaAffinity(LivingEntity entity) {
    //? if >=1.21 {
    return entity.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
      .get(Enchantments.AQUA_AFFINITY)
      .map(holder -> EnchantmentHelper.getEnchantmentLevel(holder, entity) > 0)
      .orElse(false);
    //?} else {
    /*return EnchantmentHelper.hasAquaAffinity(entity);
    *///?}
  }
}
