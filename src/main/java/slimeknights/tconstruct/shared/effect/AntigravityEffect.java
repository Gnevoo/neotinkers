package slimeknights.tconstruct.shared.effect;

import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import lombok.ToString;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.library.events.LivingJumpCallback;
import slimeknights.tconstruct.shared.TinkerAttributes;

import java.util.function.IntFunction;

/** Logic for handling the antigravity effect */
public class AntigravityEffect extends TinkerEffect {
  /** Map of previous tick velocities for affected entities. Working under the assumption there are not many anti-gravity entities */
  private final Int2ObjectMap<LastVelocity> LAST_VELOCITY = new Int2ObjectArrayMap<>();
  /** Cached constructor as we call this every tick */
  private final IntFunction<LastVelocity> CONSTRUCTOR = i -> new LastVelocity();

  public AntigravityEffect() {
    super(MobEffectCategory.HARMFUL, 0xff970d, true);
    this.addAttributeModifier(Attributes.GRAVITY, TConstruct.getResource("effect.antigravity"), -2, Operation.ADD_MULTIPLIED_TOTAL);
    LivingJumpCallback.EVENT.register(this::onLivingJump);
  }

  /** Holder for this effect, used for self-checks */
  private /*? if >=1.20.5 {*/Holder<MobEffect>/*?} else {*//*MobEffect*//*?}*/ selfHolder() {
    return /*? if >=1.20.5 {*/BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this)/*?} else {*//*this*//*?}*/;
  }

  @Override
  public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
    return true;
  }

  /** Tracks the last velocity for the entity */
  @ToString
  private static class LastVelocity {
    private double lastTick = 0;
    private double twoTicks = 0;

    /** Updates the last velocity */
    void update(double current) {
      twoTicks = lastTick;
      lastTick = current;
    }
  }

  /** Handles movement while under anti-gravity */
  //? if >=1.20.5 {
  @Override
  public boolean applyEffectTick(LivingEntity living, int amplifier) {
  //?} else {
  /*@Override
  public void applyEffectTick(LivingEntity living, int amplifier) {
  *///?}
    // ensure we are actually under the effects of antigrav, might have a double negative
    if (living.getAttributeValue(Attributes.GRAVITY) < 0) {
      Level level = living.level();
      if (!living.level().isClientSide) {
        // 6100 meters is when it starts becoming hard to breathe, assuming world height is 320
        // really just need some arbitrarily big number to start damaging entities so you don't get entities falling up forever
        if (living.getY() > level.getMaxBuildHeight() + 5780) {
          living.hurt(/*? if <1.19.4 {*//*net.minecraft.world.damagesource.DamageSource.OUT_OF_WORLD*//*?} elif <1.20 {*//*level.damageSources().outOfWorld()*//*?} else {*/level.damageSources().fellOutOfWorld()/*?}*/, 4.0F);
        }
      }

      LastVelocity lastVelocity = LAST_VELOCITY.computeIfAbsent(living.getId(), CONSTRUCTOR);
      if (living.verticalCollision && !living.verticalCollisionBelow) {
        if (lastVelocity.twoTicks > 0.1f) {
          Vec3 velocity = living.getDeltaMovement();
          living.setDeltaMovement(velocity.x, lastVelocity.twoTicks, velocity.z);
          BlockPos above = BlockPos.containing(living.getX(), living.getBoundingBox().maxY + 0.1, living.getZ());
          BlockState hit = level.getBlockState(above);
          float height = (float)(lastVelocity.twoTicks * 10 - 3 - living.getAttributeValue(TinkerAttributes.SAFE_FALL_DISTANCE.holder()) - TinkerEffect.getLevel(living, /*? if >=1.21.5 {*//*MobEffects.JUMP_BOOST*//*?} else {*/MobEffects.JUMP/*?}*/));
          if (height > 0.0F) {
            hit.getBlock().fallOn(level, /*? if >=1.17 {*/hit, /*?}*/above, living, height);
          }
          //? if >=26.2 {
          /*float bounce = living.isSuppressingBounce() ? 0 : hit.getBlock().getBounceRestitution();
          living.setDeltaMovement(velocity.x, -lastVelocity.twoTicks * bounce, velocity.z);
          *///?} else {
          hit.getBlock().updateEntityAfterFallOn(level, living);
          //?}
        }
        lastVelocity.update(0);
      } else {
        lastVelocity.update(living.getDeltaMovement().y);
      }

      // handle falling up ladders
      Vec3 velocity = living.getDeltaMovement();
      double y = velocity.y;
      if (living.onClimbable()) {
        // moving forwards or jumping means climb
        if (living.horizontalCollision || living.jumping) {
          y = -0.2;
        }
        // shift means stop moving
        else if (y > 0 && living.isSuppressingSlidingDownLadder() && living instanceof Player) {
          y = 0;
          // otherwise slow descent
        } else if (y > 0.15f) {
          y = 0.15f;
        }
      }
      // handle friction
      float friction = 1f;
      if (living.verticalCollision && !living.verticalCollisionBelow && !living.shouldDiscardFriction()) {
        BlockPos above = BlockPos.containing(living.getX(), living.getBoundingBox().maxY + 0.1, living.getZ());
        friction = level.getBlockState(above).getBlock().getFriction();
      }
      // update speed based on ladders and friction
      living.setDeltaMovement(velocity.x * friction, y, velocity.z * friction);
    }
    //? if >=1.20.5 {
    return true;
    //?}
  }

  // TODO(neoport): 1.21 removeAttributeModifiers(AttributeMap) no longer receives the entity, so the
  // per-entity LAST_VELOCITY tracker can no longer be cleared on effect removal. Stale entries are
  // harmless (re-populated via computeIfAbsent) but no longer pruned here.

  /** Handles making the player jump down instead of up */
  private void onLivingJump(LivingEntity entity) {
    // handles jumping down instead of up
    if (entity.hasEffect(selfHolder()) && entity.getAttributeValue(Attributes.GRAVITY) < 0) {
      Vec3 movement = entity.getDeltaMovement();
      entity.setDeltaMovement(movement.x, -movement.y, movement.z);
    }
  }

  /** Called by controls to jump when the player is affected by negative gravity */
  public boolean antigravityJump(Player player) {
    // must be on the ground, not swimming, not on a ladder, and have antigravity to jump
    // jump reversal is handled in ModifierEvents to ensure ordering between that and the attribute boost
    if (player.verticalCollision && !player.verticalCollisionBelow && !/*? if >=1.21.5 {*//*player.isInWater()*//*?} else {*/player.isInWaterOrBubble()/*?}*/
      && player.hasEffect(selfHolder()) && player.getAttributeValue(Attributes.GRAVITY) < 0 && !player.onClimbable()) {
      player.jumpFromGround();
      return true;
    }
    return false;
  }
}
