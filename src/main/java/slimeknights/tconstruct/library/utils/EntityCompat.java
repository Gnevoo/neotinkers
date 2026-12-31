//? if >=1.21.2 {
/*package slimeknights.tconstruct.library.utils;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Optional;

/^* Entity methods that need more context since Minecraft 1.21.2 ^/
public final class EntityCompat {
  private EntityCompat() {}

  /^* Drops an item at the entity, does nothing on the client ^/
  @Nullable
  public static ItemEntity spawnAtLocation(Entity entity, ItemLike item) {
    return spawnAtLocation(entity, new ItemStack(item));
  }

  /^* Drops an item at the entity, does nothing on the client ^/
  @Nullable
  public static ItemEntity spawnAtLocation(Entity entity, ItemStack stack) {
    return entity.level() instanceof ServerLevel level ? entity
      .spawnAtLocation(level, stack) : null;
  }

  /^* Drops an item at the given height from the entity, does nothing on the client ^/
  @Nullable
  public static ItemEntity spawnAtLocation(Entity entity, ItemStack stack, float height) {
    return entity.level() instanceof ServerLevel level ? entity
      .spawnAtLocation(level, stack, height) : null;
  }

  /^* Gets the translation key for a potion ^/
  public static String potionName(Optional<Holder<Potion>> potion, String prefix) {
    return prefix + potion.map(holder -> holder.value().name()).orElse("empty");
  }

  /^* Creates an entity for an event ^/
  @Nullable
  public static <T extends Entity> T create(EntityType<T> type, Level level) {
    return type.create(level, EntitySpawnReason.EVENT);
  }

  /^? if >=26.2 {^/
  /^// Pushes an entity, the source of the damage only matters to entities that change their knockback
  public static void knockback(net.minecraft.world.entity.LivingEntity living, double strength, double x, double z) {
    living.knockback(strength, x, z, living.damageSources().generic(), 0);
  }
  ^//^?}^/

  /^* Shows the particle of a sweep attack, does nothing on the client ^/
  public static void sweepAttack(net.minecraft.world.entity.player.Player player) {
    if (player.level() instanceof ServerLevel level) {
      double x = -net.minecraft.util.Mth.sin(player.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD);
      double z = net.minecraft.util.Mth.cos(player.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD);
      level.sendParticles(net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK, player.getX() + x, player.getY(0.5), player.getZ() + z, 0, x, 0, z, 0);
    }
  }
}
*///?}
