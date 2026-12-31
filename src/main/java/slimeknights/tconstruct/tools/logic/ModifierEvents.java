package slimeknights.tconstruct.tools.logic;

import slimeknights.mantle.item.Soulbound;
import com.google.common.collect.Lists;
import com.google.common.collect.Multiset;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import slimeknights.mantle.event.CriticalHitCallback;
import slimeknights.mantle.util.CombatHelper;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.Sounds;
import slimeknights.tconstruct.common.TinkerDamageTypes;
import slimeknights.tconstruct.common.TinkerEffect;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.events.LivingJumpCallback;
import slimeknights.tconstruct.library.events.teleport.TeleportEvent;
import slimeknights.tconstruct.library.json.predicate.TinkerPredicate;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.entity.ReusableProjectile;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.armor.EffectImmunityModule;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorLevelModule;
import slimeknights.tconstruct.library.modifiers.modules.technical.ArmorStatModule;
import slimeknights.tconstruct.library.tools.capability.EntityModifierCapability;
import slimeknights.tconstruct.library.tools.capability.PersistentDataCapability;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability;
import slimeknights.tconstruct.library.tools.capability.TinkerDataCapability.TinkerDataKey;
import slimeknights.tconstruct.library.tools.capability.TinkerDataKeys;
import slimeknights.tconstruct.library.tools.helper.ArmorUtil;
import slimeknights.tconstruct.library.tools.helper.ModifierLootingHandler;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.SlimeBounceHandler;
import slimeknights.tconstruct.library.utils.TinkerEffectCures;
import slimeknights.tconstruct.shared.TinkerAttributes;
import slimeknights.tconstruct.shared.TinkerEffects;
import slimeknights.tconstruct.tools.data.ModifierIds;
import slimeknights.tconstruct.tools.modifiers.effect.MagneticEffect;
import slimeknights.tconstruct.tools.modules.ranged.RestrictAngleModule;

import java.util.List;

/** Events to implement modifier specific behaviors, such as those defined by {@link TinkerDataKeys}. General hooks will typically be in {@link ToolEvents} */
public class ModifierEvents {
  /** Multiplier for experience drops from events */
  private static final TinkerDataKey<Float> PROJECTILE_EXPERIENCE = TConstruct.createKey("projectile_experience");
  // TODO: move following to TinkerDataKeys?
  /** Volatile data float for amount of experience granted per level. Used by both projectiles and held tools. */
  public static final ResourceLocation EXPERIENCE = TConstruct.getResource("experience");
  /** Volatile data flag making a modifier grant the tool soulbound */
  public static final ResourceLocation SOULBOUND = TConstruct.getResource("soulbound");
  /** Volatile data int for making a modifier on a shield grant reflecting */
  public static final ResourceLocation REFLECTING = TConstruct.getResource("reflecting");

  /** Registers the listeners of events, the other methods are called by our mixins */
  public static void init() {
    CriticalHitCallback.EVENT.register(ModifierEvents::getCriticalMultiplier);
    LivingJumpCallback.EVENT.register(ModifierEvents::onLivingJump);
    TeleportEvent.EVENT.register(event -> {
      if (event.getEntity() instanceof LivingEntity living && preventsTeleport(living)) {
        event.setCanceled(true);
      }
    });
    Soulbound.Check.EVENT.register(ModifierEvents::isSoulbound);
  }

  /** Gets the multiplier for the knockback taken by the entity */
  public static double getKnockbackMultiplier(LivingEntity entity) {
    TinkerDataCapability.Holder data = TinkerDataCapability.getData(entity);
    return entity.getAttributeValue(TinkerAttributes.KNOCKBACK_MULTIPLIER.holder()) + (data != null ? data.get(TinkerDataKeys.KNOCKBACK, 0f) : 0f);
  }

  /** Changes the direction of the knockback taken by the entity, for crystalstrike */
  public static Vec3 getKnockbackDirection(LivingEntity entity, Vec3 direction) {
    TinkerDataCapability.Holder data = TinkerDataCapability.getData(entity);
    int crystalbound = data != null ? data.get(TinkerDataKeys.CRYSTALSTRIKE, 0) : 0;
    return crystalbound > 0 ? RestrictAngleModule.clampDirection(direction, crystalbound, null) : direction;
  }

  /** Reduce fall distance for fall damage */
  public static float reduceFallDistance(LivingEntity entity, float distance) {
    double boost = entity.getAttributeValue(TinkerAttributes.SAFE_FALL_DISTANCE.holder()) + ArmorStatModule.getStat(entity, TinkerDataKeys.JUMP_BOOST);
    return boost != 0 ? (float) Math.max(distance - boost, 0) : distance;
  }

  /** Called on jumping to boost the jump height of the entity */
  private static void onLivingJump(LivingEntity entity) {
    double boost = entity.getAttributeValue(TinkerAttributes.JUMP_BOOST.holder()) + ArmorStatModule.getStat(entity, TinkerDataKeys.JUMP_BOOST);
    if (boost > 0) {
      entity.setDeltaMovement(entity.getDeltaMovement().add(0, boost * 0.1, 0));
    }
  }

  /** Checks if the entity is immune to an effect */
  public static boolean isImmune(LivingEntity entity, MobEffectInstance effect) {
    TinkerDataCapability.Holder data = TinkerDataCapability.getData(entity);
    if (data != null) {
      Multiset<MobEffect> multiset = data.get(EffectImmunityModule.EFFECT_IMMUNITY);
      // only grant immunity if the amount is high enough
      return multiset != null && multiset.count(effect.getEffect().value()) > effect.getAmplifier();
    }
    return false;
  }

  /** Causes more gold armor to drop */
  public static void dropExtraGold(LivingEntity target, DamageSource source) {
    // the attribute belongs to the killer, chrysophilite is gold gain from monsters
    if (source.getEntity() instanceof LivingEntity attacker) {
      float gold = (float) attacker.getAttributeValue(TinkerAttributes.CHRYSOPHILITE.holder());
      if (gold > 0) {
        float extraChance = 0.04f * gold;
        // check each slot for gold
        for (EquipmentSlot slot : EquipmentSlot.values()) {
          ItemStack stack = target.getItemBySlot(slot);
          RandomSource random = target.getRandom();
          // if the stack is gold, and it drops, we get it
          // don't have to worry about checking if it already dropped, the stacks are removed on drop
          if (!stack.isEmpty() && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP) && ArmorUtil.makesPiglinsNeutral(stack) && random.nextFloat() < extraChance) {
            // mobs damage items on drop, its kinda weird
            if (stack.isDamageableItem()) {
              stack.setDamageValue(stack.getMaxDamage() - random.nextInt(1 + random.nextInt(Math.max(stack.getMaxDamage() - 3, 1))));
            }
            // remove stack to prevent further drops
            target.spawnAtLocation(stack);
            target.setItemSlot(slot, ItemStack.EMPTY);
          }
        }
      }
    }
  }

  /** Called when an entity dies, before its drops */
  public static void onLivingDeath(LivingEntity entity, DamageSource source) {
    // if a projectile kills the target, mark the projectile level
    if (source.getDirectEntity() instanceof Projectile projectile) {
      ModifierNBT modifiers = EntityModifierCapability.getOrEmpty(projectile);
      if (!modifiers.isEmpty()) {
        TinkerDataCapability.Holder data = TinkerDataCapability.getData(entity);
        if (data != null) {
          data.put(PROJECTILE_EXPERIENCE, PersistentDataCapability.getData(projectile).getFloat(EXPERIENCE));
        }
      }
    }
  }

  /** Checks if the player keeps an item on death, either by itself or thanks to a soul belt for the hotbar */
  private static boolean isSoulbound(Player player, ItemStack stack) {
    if (ModifierUtil.checkVolatileFlag(stack, SOULBOUND)) {
      return true;
    }
    if (ArmorLevelModule.getLevel(player, TinkerDataKeys.SOUL_BELT) > 0) {
      for (int i = 0; i < Inventory.getSelectionSize(); i++) {
        if (player.getInventory().getItem(i) == stack) {
          return true;
        }
      }
    }
    return false;
  }


  /* Experience */

  /** Gets the multiplier for the experience of blocks broken by the player */
  public static double getBlockExperienceMultiplier(Player player) {
    // directly use modifier for held to ensure the correct hand applies
    // TODO: can we make that datapack configurable?
    return player.getAttributeValue(TinkerAttributes.EXPERIENCE_MULTIPLIER.holder())
           + ModifierUtil.getModifierLevel(player.getMainHandItem(), ModifierIds.experienced) * 0.5f
           + ArmorStatModule.getStat(player, TinkerDataKeys.EXPERIENCE);
  }

  /**
   * Gets the multiplier for the experience dropped by an entity
   * @param entity  Entity dying
   * @param player  Last player that attacked it, null if none
   */
  public static double getEntityExperienceMultiplier(LivingEntity entity, @Nullable Player player) {
    // boost entity experience if they are under the effects of experienced
    double multiplier = 1 + TinkerEffect.getLevel(entity, TinkerEffects.experienced);
    // always add armor boost, unfortunately no good way to stop shield stuff here
    if (player != null) {
      multiplier += player.getAttributeValue(TinkerAttributes.EXPERIENCE_MULTIPLIER.holder()) + ArmorStatModule.getStat(player, TinkerDataKeys.EXPERIENCE);
    }
    // if the target was killed by an experienced arrow, use that level
    TinkerDataCapability.Holder data = TinkerDataCapability.getData(entity);
    Float projectileBoost = data != null ? data.get(PROJECTILE_EXPERIENCE) : null;
    if (projectileBoost != null) {
      multiplier += projectileBoost;
    // no projectile was involved, so boost by held tool
    } else if (player != null) {
      ToolStack tool = Modifier.getHeldTool(player, ModifierLootingHandler.getLootingSlot(player));
      if (tool != null) {
        multiplier += tool.getVolatileData().getFloat(EXPERIENCE);
      }
    }
    return multiplier;
  }

  /** Boosts critical hit damage */
  private static float getCriticalMultiplier(Player player, Entity target, float multiplier) {
    // critical boost is defined where the base value is 150%, setting smaller amounts can reduce the critical damage
    // the multiplier however is defined in terms of adding or subtracting critical, so just treat it as additive
    double criticalBoost = player.getAttributeValue(TinkerAttributes.CRITICAL_DAMAGE.holder()) - TinkerAttributes.CRITICAL_DAMAGE.get().getDefaultValue()
                         + ArmorStatModule.getStat(player, TinkerDataKeys.CRITICAL_DAMAGE);
    // our conditions to be critical are simpler, note becoming critical by itself does not boost attack damage
    if (criticalBoost > 0 && (multiplier > 1 || TinkerPredicate.AIRBORNE.matches(player))) {
      // adds +5% critical hit per level
      return (float) (multiplier + criticalBoost);
    }
    return multiplier;
  }

  /** Changes the duration of an effect the entity is about to get */
  public static void updateEffectDuration(LivingEntity entity, MobEffectInstance effect) {
    // effects nothing cures are internal effects, so their duration is left alone
    if (!effect.isInfiniteDuration() && TinkerEffectCures.isCurable(effect)) {
      // use two different stats based on whether the effect is beneficial
      boolean beneficial = effect.getEffect().value().isBeneficial();
      double multiplier = entity.getAttributeValue(beneficial ? TinkerAttributes.GOOD_EFFECT_DURATION.holder() : TinkerAttributes.BAD_EFFECT_DURATION.holder())
                        + ArmorStatModule.getStat(entity, beneficial ? TinkerDataKeys.GOOD_EFFECT_DURATION : TinkerDataKeys.BAD_EFFECT_DURATION);
      if (multiplier != 1) {
        effect.duration = Math.max(1, (int) (effect.getDuration() * multiplier));
      }
    }
  }

  /**
   * Called when an entity lands to handle bouncing
   * @return  Multiplier for the fall damage, 0 if the entity bounced and the fall has no other effect
   */
  public static float bounceOnFall(LivingEntity living) {
    // using fall distance as the distance of the fall could be reduced by jump boost
    // the smallest falls are ignored, based on a step height of 0.6 for most entities
    if ((living.fallDistance < 3 && living.getDeltaMovement().y > -0.3) || living.fallDistance <= /*? if >=1.20.5 {*/living.getAttributeValue(Attributes.STEP_HEIGHT)/*?} else {*//*slimeknights.tconstruct.shared.TinkerAttributes.stepHeight(living)*//*?}*/ - 0.1f) {
      return 1;
    }
    // can the entity bounce?
    if (living.getAttributeValue(TinkerAttributes.BOUNCY.holder()) < 1) {
      return 1;
    }
    // reduced fall damage when crouching
    if (living.isSuppressingBounce()) {
      return 0.5f;
    }

    // server players behave differently than non-server players, they have no velocity at this point, so we need to reverse engineer it
    Vec3 motion = living.getDeltaMovement();
    if (living instanceof ServerPlayer) {
      // velocity is lost on server players, but we dont have to defer the bounce
      double gravity = /*? if >=1.20.5 {*/living.getAttributeValue(Attributes.GRAVITY)/*?} else {*//*living.getAttributeValue(slimeknights.tconstruct.shared.TinkerAttributes.GRAVITY.get())*//*?}*/;
      double time = Math.sqrt(living.fallDistance / gravity);
      double velocity = gravity * time;
      living.setDeltaMovement(motion.x / 0.975f, velocity, motion.z / 0.975f);
      living.hurtMarked = true;

      // preserve momentum
      SlimeBounceHandler.addBounceHandler(living);
    } else {
      // for non-players, need to defer the bounce
      // only slow down half as much when bouncing
      float factor = living.fallDistance < 2 ? -0.7f : -0.9f;
      living.setDeltaMovement(motion.x / 0.975f, motion.y * factor, motion.z / 0.975f);
      SlimeBounceHandler.addBounceHandler(living, living.getDeltaMovement());
    }
    // update airborn status
    if (!living.level().isClientSide) {
      living.hasImpulse = true;
      living.setOnGround(false);
    }
    living.playSound(Sounds.SLIMY_BOUNCE.getSound(), 1f, 1f);
    return 0;
  }

  /**
   * Called when a projectile is about to hit something, after the hooks of its modifiers
   * @return  True if we handled the hit
   */
  static boolean projectileImpact(Projectile projectile, HitResult hit) {
    Level level = projectile.level();
    if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity target) {
      // reflecting //
      // handle blacklist for projectiles
      if (!level.isClientSide && !RegistryHelper.contains(TinkerTags.EntityTypes.REFLECTING_BLACKLIST, projectile.getType()) && target != projectile.getOwner() && target.isUsingItem()) {
        ItemStack stack = target.getUseItem();
        // living entity must be using one of our shields
        if (stack.is(TinkerTags.Items.SHIELDS)) {
          ToolStack tool = ToolStack.from(stack);
          // make sure we actually have the modifier
          int reflectingTime = tool.getVolatileData().getInt(REFLECTING);
          if (reflectingTime > 0) {
            ModifierEntry activeModifier = GeneralInteractionModifierHook.getActiveModifier(tool);
            if (activeModifier != ModifierEntry.EMPTY) {
              GeneralInteractionModifierHook hook = activeModifier.getHook(ModifierHooks.GENERAL_INTERACT);
              int time = hook.getUseDuration(tool, activeModifier) - target.getUseItemRemainingTicks();
              // must be blocking, started blocking within the last 2*level seconds, and be within the block angle
              if (hook.getUseAction(tool, activeModifier) == UseAnim.BLOCK
                && (time >= 5 && time < reflectingTime)
                && InteractionHandler.canBlock(target, projectile.position(), tool)) {

                // time to actually reflect, this code is strongly based on code from the Parry mod
                // take ownership of the projectile so it counts as a player kill, except in the case of fishing bobbers
                if (!RegistryHelper.contains(TinkerTags.EntityTypes.REFLECTING_PRESERVE_OWNER, projectile.getType())) {
                  // arrows are dumb and mutate their pickup status when owner is set, so disagree and set it back
                  if (projectile instanceof AbstractArrow arrow) {
                    Pickup pickup = arrow.pickup;
                    arrow.setOwner(target);
                    arrow.pickup = pickup;
                  } else {
                    projectile.setOwner(target);
                  }
                  projectile.leftOwner = true;
                }

                Vec3 reboundAngle = target.getLookAngle();
                // use the shield accuracy and velocity stats when reflecting
                float velocity = ConditionalStatModifierHook.getModifiedStat(tool, target, ToolStats.VELOCITY) * 1.1f;
                projectile.shoot(reboundAngle.x, reboundAngle.y, reboundAngle.z, velocity, ModifierUtil.getInaccuracy(tool, target));
                if (projectile instanceof AbstractHurtingProjectile hurting) {
                          //? if >=1.21 {
                          hurting.accelerationPower = 0.1;
                          //?} else {
                          /*                  hurting.xPower = reboundAngle.x * 0.1;
                  hurting.yPower = reboundAngle.y * 0.1;
                  hurting.zPower = reboundAngle.z * 0.1;
                          *///?}
                }
                if (target.getType() == EntityType.PLAYER) {
                  TinkerNetwork.getInstance().sendVanillaPacket(new ClientboundSetEntityMotionPacket(projectile), target);
                }
                level.playSound(null, target.blockPosition(), SoundEvents.SHIELD_BLOCK/*? if >=1.21.5 {*//*.value()*//*?}*/, SoundSource.PLAYERS, 1.0F, 1.5F + level.random.nextFloat() * 0.4F);
                // damage the shield, and stop using it if needed
                if (ToolDamageUtil.damageAnimated(tool, 3, target, target.getUsedItemHand())) {
                  target.stopUsingItem();
                  projectile.playSound(SoundEvents.SHIELD_BREAK/*? if >=1.21.5 {*//*.value()*//*?}*/, 0.8F, 0.8F + projectile.level().random.nextFloat() * 0.4F);
                }
                // skip the hit
                return true;
              }
            }
          }
        }
      }

      // enderference //
      // TODO: this is a lot of code to make enderference work. A mixin would likely be better and provide better compatability
      // endermen are hardcoded to not take arrow damage, so disagree by reimplementing arrow damage right here
      // blacklist lets us not run on tridents or thrown tools. Former does not work with enderference, latter does so internally
      EntityType<?> projectileType = projectile.getType();
      if (TinkerEffects.needsEnderferenceOverride(target) && !projectileType.is(TinkerTags.EntityTypes.ENDERFERENCE_ARROW_BLACKLIST) && projectile instanceof AbstractArrow arrow) {
        // first, give up if we reached pierce capacity, and ensure list are created
        int pierce = arrow.getPierceLevel();
        if (pierce > 0) {
          if (arrow.piercingIgnoreEntityIds == null) {
            arrow.piercingIgnoreEntityIds = new IntOpenHashSet(5);
          }
          if (arrow.piercedAndKilledEntities == null) {
            arrow.piercedAndKilledEntities = Lists.newArrayListWithCapacity(5);
          }
          if (arrow.piercingIgnoreEntityIds.size() >= pierce + 1) {
            ReusableProjectile.discard(projectile);
            return true;
          }
          arrow.piercingIgnoreEntityIds.add(target.getId());
        }

        // calculate damage, bonus on crit
        int damage = Mth.ceil(Mth.clamp(arrow.getDeltaMovement().length() * arrow/*? if >=1.21.5 {*//*.baseDamage*//*?} else {*/.getBaseDamage()/*?}*/, 0.0D, Integer.MAX_VALUE));
        if (arrow.isCritArrow()) {
          damage = (int) Math.min(target.getRandom().nextInt(damage / 2 + 2) + (long) damage, Integer.MAX_VALUE);
        }

        // create damage source, don't use projectile sources as that makes endermen ignore it
        Entity owner = arrow.getOwner();
        DamageSource damageSource = CombatHelper.damageSource(TinkerDamageTypes.MELEE_ARROW, projectile, owner);
        LivingEntity livingOwner = ModifierUtil.asLiving(owner);
        if (livingOwner != null) {
          livingOwner.setLastHurtMob(target);
        }

        // handle fire
        int remainingFire = target.getRemainingFireTicks();
        if (arrow.isOnFire()) {
          target.igniteForSeconds(5);
        }

        // hurt the enderman
        if (target.hurt(damageSource, (float) damage)) {
          if (!level.isClientSide && pierce <= 0) {
            target.setArrowCount(target.getArrowCount() + 1);
          }

          // knockback from punch
          //? if >=1.21 {
          arrow.doKnockback(target, damageSource);
          //?} else {
          /*if (arrow./^? if <1.17 {^//^knockback^//^?} else {^/getKnockback()/^?}^/ > 0) {
            double resistance = Math.max(0, 1 - target.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE));
            Vec3 push = arrow.getDeltaMovement().multiply(1, 0, 1).normalize().scale(arrow./^? if <1.17 {^//^knockback^//^?} else {^/getKnockback()/^?}^/ * 0.6 * resistance);
            if (push.lengthSqr() > 0) {
              target.push(push.x, 0.1, push.z);
            }
          }
          *///?}

          if (level instanceof ServerLevel serverLevel && livingOwner != null) {
              EnchantmentHelper.doPostAttackEffects(serverLevel, target, damageSource);
          }

          arrow.doPostHurtEffects(target);

          if (!target.isAlive() && arrow.piercedAndKilledEntities != null) {
            arrow.piercedAndKilledEntities.add(target);
          }

          if (!level.isClientSide && /*? if <1.21.2 {*/arrow.shotFromCrossbow() && /*?}*/owner instanceof ServerPlayer player) {
            if (arrow.piercedAndKilledEntities != null) {
              /*? if >=1.21.2 {*//*CriteriaTriggers.KILLED_BY_ARROW*//*?} else {*/CriteriaTriggers.KILLED_BY_CROSSBOW/*?}*/.trigger(player, arrow.piercedAndKilledEntities/*? if >=1.21.2 {*//*, arrow.getWeaponItem()*//*?}*/);
            } else if (!target.isAlive()) {
              /*? if >=1.21.2 {*//*CriteriaTriggers.KILLED_BY_ARROW*//*?} else {*/CriteriaTriggers.KILLED_BY_CROSSBOW/*?}*/.trigger(player, List.of(target)/*? if >=1.21.2 {*//*, arrow.getWeaponItem()*//*?}*/);
            }
          }

          arrow.playSound(arrow.soundEvent, 1.0F, 1.2F / (target.getRandom().nextFloat() * 0.2F + 0.9F));
          if (pierce <= 0) {
            ReusableProjectile.discard(projectile);
          }
        } else {
          // reset fire and drop the arrow
          target.setRemainingFireTicks(remainingFire);
          arrow.setDeltaMovement(arrow.getDeltaMovement().scale(-0.1D));
          arrow.setYRot(arrow.getYRot() + 180.0F);
          arrow.yRotO += 180.0F;
          if (!level.isClientSide && arrow.getDeltaMovement().lengthSqr() < 1.0E-7D) {
            if (arrow.pickup == AbstractArrow.Pickup.ALLOWED) {
              arrow.spawnAtLocation(arrow.getPickupItem(), 0.1F);
            }

            ReusableProjectile.discard(projectile);
          }
        }
        // skip the hit so the arrow does not bounce
        return true;
      }
    }
    return false;
  }

  /** Checks if enderference prevents the entity from teleporting */
  public static boolean preventsTeleport(LivingEntity living) {
    return living.hasEffect(TinkerEffects.enderference/*? if >=1.20.5 {*/.holder()/*?} else {*//*.get()*//*?}*/);
  }

  /** Called to perform the magnet for armor */
  public static void afterLivingTick(LivingEntity entity) {
    if (!entity.isSpectator() && (entity.tickCount & 1) == 0) {
      int level = ArmorLevelModule.getLevel(entity, TinkerDataKeys.MAGNET);
      if (level > 0) {
        MagneticEffect.applyMagnet(entity, level - 1);
      }
    }
  }
}
