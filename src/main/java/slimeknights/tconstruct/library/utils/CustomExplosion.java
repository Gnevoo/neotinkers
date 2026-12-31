package slimeknights.tconstruct.library.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/** Helper class for more control over explosions */
public class CustomExplosion extends /*? if >=1.21.2 {*//*net.minecraft.world.level.ServerExplosion*//*?} else {*/Explosion/*?}*/ {
  /** Size of the hollowed out cube determining the number of rays to cast */
  private static final int RAY_COUNT = 16;
  private static final int MAX_RAY = RAY_COUNT - 1;
  /** Default predicate for which entities to match */
  public static final Predicate<Entity> DEFAULT_ENTITY_PREDICATE = entity -> entity != null && entity.isAlive() && !entity.isSpectator();

  /** Maximum damage to deal; setting to 7*2*radius will match the vanilla explosion. */
  protected final float damage;
  /** Entity knockback scale. May be 0 to prevent knockback or negative to reverse knockback */
  protected final float knockback;
  /** Determines which entities are affected by this explosion */
  protected final Predicate<Entity> entityPredicate;
  /** If true, explosion damage bypasses the invulnerability time */
  protected final boolean bypassInvulnerableTime;

  /** Particles vanilla spawns for the destroyed blocks */
  //? if >=1.21.9 {
  /*private static final net.minecraft.util.random.WeightedList<net.minecraft.core.particles.ExplosionParticleInfo> BLOCK_PARTICLES =
    net.minecraft.util.random.WeightedList.<net.minecraft.core.particles.ExplosionParticleInfo>builder()
      .add(new net.minecraft.core.particles.ExplosionParticleInfo(ParticleTypes.POOF, 0.5F, 1.0F))
      .add(new net.minecraft.core.particles.ExplosionParticleInfo(ParticleTypes.SMOKE, 1.0F, 1.0F))
      .build();
  *///?}

  //? if >=1.21.2 {
  /*/^* Center of the explosion ^/
  protected final double x, y, z;
  /^* Blocks to destroy ^/
  protected final List<BlockPos> toBlow = new java.util.ArrayList<>();

  /^* Destroys the blocks, vanilla does it as part of the explosion ^/
  public void finalizeExplosion(boolean spawnParticles) {
    if (interactsWithBlocks()) {
      interactWithBlocks(toBlow);
    }
    if (fire) {
      createFire(toBlow);
    }
  }
  *///?}

  public CustomExplosion(Level level, Vec3 location, float radius, @Nullable Entity sourceEntity, @Nullable Predicate<Entity> entityPredicate, float damage, @Nullable DamageSource damageSource, float knockback, @Nullable ExplosionDamageCalculator damageCalculator, boolean placeFire, Explosion.BlockInteraction blockInteraction, boolean bypassInvulnerableTime) {
    //? if >=1.21.2 {
    /*super((ServerLevel) level, sourceEntity, damageSource, damageCalculator, location, radius, placeFire, blockInteraction);
    this.x = location.x;
    this.y = location.y;
    this.z = location.z;
    *///?} else {
    super(level, sourceEntity, damageSource, damageCalculator, location.x, location.y, location.z, radius, placeFire, blockInteraction/*? if >=1.20.3 {*/,
          ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE/*?}*/);
    //?}
    this.entityPredicate = Objects.requireNonNullElse(entityPredicate, DEFAULT_ENTITY_PREDICATE);
    this.damage = damage;
    this.knockback = knockback;
    this.bypassInvulnerableTime = bypassInvulnerableTime;
  }

  public CustomExplosion(Level level, Vec3 location, float radius, @Nullable Entity sourceEntity, @Nullable Predicate<Entity> entityPredicate, float damage, @Nullable DamageSource damageSource, float knockback, @Nullable ExplosionDamageCalculator damageCalculator, boolean placeFire, Explosion.BlockInteraction blockInteraction) {
    this(level, location, radius, sourceEntity, entityPredicate ,damage, damageSource, knockback, damageCalculator, placeFire, blockInteraction, false);
  }

  //? if <1.19.3 {
  /*protected boolean interactsWithBlocks() {
    return this.blockInteraction != BlockInteraction.KEEP;
  }
  *///?}

  //? if <1.20.3 {
  /*/^* Gets the position of the explosion ^/
  public Vec3 center() {
    return new Vec3(this.x, this.y, this.z);
  }
  *///?}

  @Override
  public /*? if >=1.21.9 {*//*int*//*?} else {*/void/*?}*/ explode() {
    this.level.gameEvent(this.source, GameEvent.EXPLODE, /*? if <1.19 {*//*new net.minecraft.core.BlockPos(center())*//*?} else {*/center()/*?}*/);
    calculateHitBlocks();
    damageAndPushEntities();
    /*? if >=1.21.9 {*//*return toBlow.size();*//*?}*/
  }

  /** Calculates the list of blocks to hit; the actual block damage won't happen until {@link #finalizeExplosion(boolean)} */
  protected void calculateHitBlocks() {
    // optimization: if we are not interacting with blocks, no need to calculate blocks
    if (!interactsWithBlocks() && !fire) {
      return;
    }

    Set<BlockPos> set = new HashSet<>();
    // loop over a hollowed out 16x cube
    for (int rayX = 0; rayX < RAY_COUNT; rayX++) {
      for (int rayY = 0; rayY < RAY_COUNT; rayY++) {
        for (int rayZ = 0; rayZ < RAY_COUNT; rayZ++) {
          if (rayX == 0 || rayX == MAX_RAY || rayY == 0 || rayY == MAX_RAY || rayZ == 0 || rayZ == MAX_RAY) {
            // determine direction to go, then step in 0.3 unit vector increments
            double stepX = rayX * 2.0 / MAX_RAY - 1;
            double stepY = rayY * 2.0 / MAX_RAY - 1;
            double stepZ = rayZ * 2.0 / MAX_RAY - 1;
            double stepScale = 0.3f / Math.sqrt(stepX * stepX + stepY * stepY + stepZ * stepZ);
            stepX *= stepScale;
            stepY *= stepScale;
            stepZ *= stepScale;

            // keep moving in the direction of the ray until we run out of power; means blocks with high blast resistance shield those with less
            double targetX = this.x;
            double targetY = this.y;
            double targetZ = this.z;
            for (float power = this.radius * (0.7f + level.random.nextFloat() * 0.6f); power > 0; power -= 0.225f) {
              BlockPos target = BlockPos.containing(targetX, targetY, targetZ);
              BlockState block = level.getBlockState(target);
              FluidState fluid = level.getFluidState(target);
              if (!level.isInWorldBounds(target)) {
                break;
              }

              // reduce power based on blast resistance
              Optional<Float> resistance = damageCalculator.getBlockExplosionResistance(this, level, target, block, fluid);
              if (resistance.isPresent()) {
                power -= (resistance.get() + 0.3f) * 0.3f;
              }

              // remove block if power is high enough
              // optimization: skip air if not placing fires to save network traffic
              if ((fire || !block.isAir()) && power > 0 && damageCalculator.shouldBlockExplode(this, level, target, block, power)) {
                set.add(target);
              }

              // vanilla difference - we moved the 0.3 multiplier to the original step variables to avoid needing to compute as often
              targetX += stepX;
              targetY += stepY;
              targetZ += stepZ;
            }
          }
        }
      }
    }
    toBlow.addAll(set);
  }

  /** Called to run the logic for damaging and blasting back entities in range */
  protected void damageAndPushEntities() {
    // skip running if we disabled both damage and knockback as there is nothing left to do
    if (damage <= 0 && knockback == 0) {
      return;
    }

    float diameter = this.radius * 2;
    // small behavior change: we filter the list of entities on fetch, instead of while iterating
    List<Entity> list = this.level.getEntities(
      this.source,
      new AABB(Math.floor(this.x - diameter - 1),
               Math.floor(this.y - diameter - 1),
               Math.floor(this.z - diameter - 1),
               Math.floor(this.x + diameter + 1),
               Math.floor(this.y + diameter + 1),
               Math.floor(this.z + diameter + 1)),
      entityPredicate);

    // start pushing entities
    // this logic is for the most part identical to vanilla, except taking better advantage of vec3
    Vec3 center = center();
    for (Entity entity : list) {
      Vec3 dir = entity.position().subtract(center);
      double length = dir.length();
      double distance = length / diameter;
      if (distance <= 1) {
        // non-TNT uses eye height for explosion direction
        if (!(entity instanceof PrimedTnt)) {
          dir = dir.add(0, entity.getEyeY() - entity.getY(), 0);
          length = dir.length();
        }
        // vanilla change: a bit of tolerance on the length check to match normalize
        if (length > 1.0E-4D) {
          double strength = (1 - distance) * getSeenPercent(center, entity);
          // vanilla change: instead of multiplying the damage by 7, we make that a parameter, which can be 0 for no damage
          if (damage > 0) {
            int toDeal = (int) ((strength * strength + strength) / 2 * damage + 1);
            if (bypassInvulnerableTime) {
              ToolAttackUtil.hurtNoInvulnerableTime(entity, this.damageSource, toDeal);
            } else {
              entity.hurt(this.damageSource, toDeal);
            }
          }

          // apply enchantment to reduce knockback
          if (knockback != 0) {
            double adjustedStrength = strength * knockback;
            // 1.21 parity: blast protection's explosion knockback dampening (formerly
            // ProtectionEnchantment.getExplosionKnockbackAfterDampener) is now data-driven via the
            // generic.explosion_knockback_resistance attribute granted by the enchantment, matching vanilla Explosion.
            if (entity instanceof LivingEntity living) {
              //? if >=1.21 {
              adjustedStrength *= 1 - living.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE);
              //?} else {
              /*adjustedStrength = net.minecraft.world.item.enchantment.ProtectionEnchantment.getExplosionKnockbackAfterDampener(living, adjustedStrength);
              *///?}
            }
            Vec3 velocity = dir.scale(adjustedStrength / length);
            //? if >=26.4 {
            /*// same as vanilla, the push of a player is a separate packet
            if (entity.getControllingPassengerOrSelf() instanceof ServerPlayer player) {
              if (!player.isCreative() || !player.getAbilities().flying) {
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundAddEntityMotionPacket(entity.getId(), velocity));
              }
              if (entity.canSimulateMovement()) {
                entity.pushFromExplosion(velocity);
              }
            } else {
              entity.pushFromExplosion(velocity);
            }
            *///?} else {
            entity.setDeltaMovement(entity.getDeltaMovement().add(velocity));
            if (entity instanceof Player player) {
              if (!player.isCreative() || !player.getAbilities().flying) {
                hitPlayers.put(player, velocity);
              }
            }
            //?}
          }
        }
      }
    }
  }

  /** Runs the logic on the server, syncing to the client. Based on {@link ServerLevel#explode(Entity, DamageSource, ExplosionDamageCalculator, double, double, double, float, boolean, ExplosionInteraction)}*/
  public void handleServer() {
    // based on ServerLevel#explode
    if (!level.isClientSide) {
      explode();
      finalizeExplosion(false);
      syncToClient();
    }
  }

  /** Runs the logic on both sides */
  public void doDualSide(Level level, boolean spawnParticles) {
    explode();
    finalizeExplosion(spawnParticles);
  }

  /** Syncs this explosion to the client */
  public void syncToClient() {
    if (!level.isClientSide && level instanceof ServerLevel server) {
      //? if >=1.21.9 {
      /*Vec3 position = center();
      int blockCount = toBlow.size();
      for (ServerPlayer player : server.players()) {
        if (player.distanceToSqr(position) < 4096.0D) {
          player.connection.send(new ClientboundExplodePacket(position, radius(), blockCount, /^? if >=26.4 {^//^
                                                              Optional.of(isSmall() ? ParticleTypes.EXPLOSION : ParticleTypes.EXPLOSION_EMITTER), Optional.of(SoundEvents.GENERIC_EXPLODE)^//^?} else {^/Optional.ofNullable(hitPlayers.get(player)),
                                                              isSmall() ? ParticleTypes.EXPLOSION : ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE/^?}^/, BLOCK_PARTICLES/^? if >=26.3 && <26.4 {^//^, true^//^?}^/));
        }
      }
      *///?} elif >=1.21.2 {
      /*Vec3 position = center();
      for (ServerPlayer player : server.players()) {
        if (player.distanceToSqr(position) < 4096.0D) {
          player.connection.send(new ClientboundExplodePacket(position, Optional.ofNullable(hitPlayers.get(player)),
                                                              isSmall() ? ParticleTypes.EXPLOSION : ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE));
        }
      }
      *///?} else {
      // skip position sync if there are no blocks to be removed
      List<BlockPos> toBlow = interactsWithBlocks() ? getToBlow() : List.of();
      Vec3 position = center();
      for (ServerPlayer player : server.players()) {
        if (player.distanceToSqr(position) < 4096.0D) {
          player.connection.send(new ClientboundExplodePacket(x, y, z, radius, toBlow, hitPlayers.get(player)/*? if >=1.20.3 {*/, getBlockInteraction(),
                                                              ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE/*?}*/));
        }
      }
      //?}
    }
  }
}
