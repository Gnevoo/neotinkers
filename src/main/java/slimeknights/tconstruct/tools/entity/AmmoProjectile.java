package slimeknights.tconstruct.tools.entity;

import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.common.Sounds;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;
import java.util.function.BiFunction;

/** Projectile that is created from a modifiable ammo stack */
public interface AmmoProjectile extends ToolProjectile {
  /**
   * Called when the projectile is created to set initial properties.
   * @param stack    Ammo stack, will be copied
   * @param shooter  Entity shooting the projectile
   * @return  Tool instance for the ammo
   */
  IToolStackView onCreate(ItemStack stack, @Nullable LivingEntity shooter);

  /**
   * Throws one item from the stack, for ammo that can be used without a launcher
   * @param constructor  Creates the projectile for the given shooter
   */
  static <T extends Projectile & AmmoProjectile> InteractionResultHolder<ItemStack> throwAmmo(Level level, Player player, ItemStack stack, BiFunction<Level,LivingEntity,T> constructor) {
    level.playSound(null, player.getX(), player.getY(), player.getZ(), Sounds.SHURIKEN_THROW.getSound(), SoundSource.NEUTRAL, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
    player.getCooldowns().addCooldown(stack.getItem(), 10);
    if (!level.isClientSide()) {
      T projectile = constructor.apply(level, player);
      IToolStackView tool = projectile.onCreate(stack, player);
      float velocity = ConditionalStatModifierHook.getModifiedStat(tool, player, ToolStats.VELOCITY);
      projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, 1.0F);
      level.addFreshEntity(projectile);
    }

    player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
    if (!player.getAbilities().instabuild) {
      stack.shrink(1);
    }
    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
  }
}
