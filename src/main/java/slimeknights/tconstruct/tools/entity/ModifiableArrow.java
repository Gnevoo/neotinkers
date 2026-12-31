package slimeknights.tconstruct.tools.entity;

import slimeknights.tconstruct.library.tools.item.IModifiable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.entity.ProjectileWithKnockback;
import slimeknights.tconstruct.library.modifiers.entity.ReusableProjectile;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ScheduledProjectileTaskModifierHook;
import slimeknights.tconstruct.library.tools.capability.EntityModifierCapability;
import slimeknights.tconstruct.library.tools.capability.PersistentDataCapability;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.LegacyData;
import slimeknights.tconstruct.library.utils.Schedule;
import slimeknights.tconstruct.tools.TinkerTools;
//? if >=1.21.6 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import slimeknights.tconstruct.library.utils.EntityData;
*///?}

import javax.annotation.Nullable;

/** Arrow with material variants */
public class ModifiableArrow extends AbstractArrow implements AmmoProjectile, ReusableProjectile, ProjectileWithKnockback {
  /** Key to sync the stack to the client */
  protected static final EntityDataAccessor<ItemStack> STACK = SynchedEntityData.defineId(ModifiableArrow.class, EntityDataSerializers.ITEM_STACK);
  /** Movement speed in water */
  protected static final EntityDataAccessor<Float> WATER_INERTIA = SynchedEntityData.defineId(ModifiableArrow.class, EntityDataSerializers.FLOAT);

  private ItemStack stack = ItemStack.EMPTY;
  private IToolStackView tool = null;
  private boolean reclaim = false;
  private boolean dealtDamage = false;
  /** Extra knockback applied by the punch modifier, scaled like vanilla arrow knockback */
  private float knockback = 0;
  /** Tasks queued by modifiers */
  private Schedule tasks = Schedule.EMPTY;

  public ModifiableArrow(EntityType<? extends AbstractArrow> type, Level level) {
    //? if >=1.20.5 || <1.20.3 {
    super(type, level);
    //?} else {
    /*super(type, level, new ItemStack(TinkerTools.arrow));
    *///?}
  }

  public ModifiableArrow(Level level, double pX, double pY, double pZ) {
    //? if >=1.21 {
    super(TinkerTools.materialArrow.get(), pX, pY, pZ, level, ItemStack.EMPTY, null);
    //?} elif >=1.20.3 {
    /*super(TinkerTools.materialArrow.get(), pX, pY, pZ, level, ItemStack.EMPTY);
    *///?} else {
    /*super(TinkerTools.materialArrow.get(), pX, pY, pZ, level);
    *///?}
  }

  public ModifiableArrow(Level level, LivingEntity shooter) {
    this(level, shooter, null);
  }

  /**
   * Creates an arrow fired by the given shooter
   * @param weapon  Weapon firing the arrow. Passed on to vanilla so the weapon's enchantment effects, such as flame, apply to this arrow.
   */
  public ModifiableArrow(Level level, LivingEntity shooter, @Nullable ItemStack weapon) {
    //? if >=1.21 {
    super(TinkerTools.materialArrow.get(), shooter, level, ItemStack.EMPTY, weapon == null || weapon.isEmpty() ? null : weapon);
    //?} elif >=1.20.3 {
    /*super(TinkerTools.materialArrow.get(), shooter, level, ItemStack.EMPTY);
    *///?} else {
    /*super(TinkerTools.materialArrow.get(), shooter, level);
    *///?}
  }


  /* Stack */

  //? if >=1.20.5 {
  @Override
  //?}
  protected ItemStack getDefaultPickupItem() {
    // vanilla calls this from a field initializer in AbstractArrow, before our own fields are set, so stack can still be null (#33).
    // vanilla also saves this stack and cannot save an empty one, so fall back to a plain arrow until we have a real stack
    return stack == null || stack.isEmpty() ? new ItemStack(TinkerTools.arrow) : stack.copy();
  }

  @Override
  public ItemStack getPickupItem() {
    return stack == null ? ItemStack.EMPTY : stack.copy();
  }

  /** Updates the stack on the arrow */
  private void setStack(ItemStack stack) {
    this.stack = stack;
    this.entityData.set(STACK, stack);
    this.reclaim = ModifierUtil.checkVolatileFlag(stack, IModifiable.INDESTRUCTIBLE_ENTITY);
    // keep vanilla's pickup stack in sync, it is what vanilla saves and copies on dimension changes (#33)
    //? if >=1.20.5 {
    this.setPickupItemStack(getDefaultPickupItem());
    //?} elif >=1.20.3 {
    /*this.pickupItemStack = getDefaultPickupItem();
    *///?}
  }

  /** Gets the tool instance, ensuring its created */
  private IToolStackView getTool() {
    if (tool == null) {
      tool = ToolStack.from(stack);
    }
    return tool;
  }

  @Override
  public IToolStackView onCreate(ItemStack stack, @Nullable LivingEntity shooter) {
    stack = stack.copyWithCount(1);
    setStack(stack);
    // initialize arrow stats
    IToolStackView tool = getTool();
    EntityModifierCapability.getCapability(this).addModifiers(tool.getModifiers());
    setBaseDamage(ConditionalStatModifierHook.getModifiedStat(tool, shooter, ToolStats.PROJECTILE_DAMAGE));
    this.entityData.set(WATER_INERTIA, ConditionalStatModifierHook.getModifiedStat(tool, shooter, ToolStats.WATER_INERTIA));
    return tool;
  }

  /** @see ThrownShuriken#shoot(double, double, double, float, float)  */
  @Override
  public void shoot(double pX, double pY, double pZ, float velocity, float inaccuracy) {
    if (!stack.isEmpty()) {
      IToolStackView tool = getTool();
      // apply accuracy, no need to compute this earlier nor store it
      LivingEntity shooter = ModifierUtil.asLiving(getOwner());
      velocity *= ConditionalStatModifierHook.getModifiedStat(tool, shooter, ToolStats.VELOCITY);
      inaccuracy *= ModifierUtil.getInaccuracy(tool, shooter);

      // shoot with new information
      super.shoot(pX, pY, pZ, velocity, inaccuracy);

      // run modifier hooks from the arrow's perspective
      ModDataNBT arrowData = PersistentDataCapability.getData(this);
      for (ModifierEntry entry : tool.getModifiers()) {
        entry.getHook(ModifierHooks.PROJECTILE_SHOT).onProjectileShoot(tool, entry, shooter, stack, this, this, arrowData, true);
      }

      // schedule tasks
      this.tasks = ScheduledProjectileTaskModifierHook.createSchedule(tool, stack, this, this, arrowData);
    } else {
      super.shoot(pX, pY, pZ, velocity, inaccuracy);
    }
  }

  @Override
  public void tick() {
    super.tick();
    // check if any tasks are ready
    if (!tasks.isEmpty() && !stack.isEmpty()) {
      ScheduledProjectileTaskModifierHook.checkSchedule(getTool(), stack, this, this, tasks);
    }
  }

  /* Stats */

  @Override
  protected float getWaterInertia() {
    return entityData.get(WATER_INERTIA);
  }

  // need to replace some setters with adders so vanilla bows work with our logic

  @Override
  public void addKnockback(float amount) {
    this.knockback += amount;
  }

  //? if >=1.21 {
  @Override
  public void doKnockback(LivingEntity entity, DamageSource damageSource) {
    // run vanilla enchantment-driven knockback first
    super.doKnockback(entity, damageSource);
  //?} else {
  /*@Override
  public void doPostHurtEffects(LivingEntity entity) {
    super.doPostHurtEffects(entity);
  *///?}
    // then apply our modifier knockback on top, scaled like vanilla arrow knockback (see AbstractArrow#doKnockback)
    if (knockback > 0 && this.level() instanceof ServerLevel) {
      double resistance = Math.max(0, 1 - entity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
      Vec3 push = this.getDeltaMovement().multiply(1, 0, 1).normalize().scale(knockback * 0.6 * resistance);
      if (push.lengthSqr() > 0) {
        entity.push(push.x, 0.1, push.z);
      }
    }
  }

  @Override
  public void setPierceLevel(byte pierceLevel) {
    super.setPierceLevel((byte) (getPierceLevel() + pierceLevel));
  }


  /* Despawn */

  @Override
  public boolean isReusable() {
    return reclaim;
  }

  @Override
  public void tickDespawn() {
    // if we can pick up the arrows, don't despawn with worldbound
    if (pickup != Pickup.ALLOWED || !reclaim) {
      super.tickDespawn();
    }
  }

  private enum CaptureDiscard { NOT_CAPTURING,  CAPTURING,  DISCARDED }
  private CaptureDiscard captureDiscard = CaptureDiscard.NOT_CAPTURING;

  @Override
  protected void onHitEntity(EntityHitResult result) {
    if (reclaim) {
      // prevent the entity from being discarded for a bit
      captureDiscard = CaptureDiscard.CAPTURING;
    }

    super.onHitEntity(result);

    // if we tried to discard it, back off the movement and mark it to prevent further damage
    if (captureDiscard == CaptureDiscard.DISCARDED) {
      dealtDamage = true;
      setDeltaMovement(getDeltaMovement().multiply(-0.01, -0.1, -0.01));
    }
    captureDiscard = CaptureDiscard.NOT_CAPTURING;
  }

  @Override
  public void remove(/*? if >=1.17 {*/RemovalReason reason/*?}*/) {
    // capturing is used for worldbound to keep the ammo around after hit
    // however, there is a single case where we don't want to stick around, and that is when we failed to hit a target and the movement is now too small
    if (/*? if >=1.17 {*/reason == RemovalReason.DISCARDED && /*?}*/captureDiscard != CaptureDiscard.NOT_CAPTURING && getDeltaMovement().lengthSqr() >= 1.0E-7D) {
      captureDiscard = CaptureDiscard.DISCARDED;
    } else {
      super.remove(/*? if >=1.17 {*/reason/*?}*/);
    }
  }

  @Override
  @Nullable
  protected EntityHitResult findHitEntity(Vec3 pStartVec, Vec3 pEndVec) {
    return this.dealtDamage ? null : super.findHitEntity(pStartVec, pEndVec);
  }


  /* Client */

  //? if >=1.20.5 {
  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(STACK, ItemStack.EMPTY);
    builder.define(WATER_INERTIA, 0.6f);
  }
  //?} else {
  /*@Override
  protected void defineSynchedData() {
    super.defineSynchedData();
    this.entityData.define(STACK, ItemStack.EMPTY);
    this.entityData.define(WATER_INERTIA, 0.6f);
  }
  *///?}

  @Override
  public ItemStack getDisplayTool() {
    return this.entityData.get(STACK);
  }

  @Override
  public Component getDisplayName() {
    return getDisplayTool().getDisplayName();
  }


  /* NBT */
  private static final String KEY_STACK = "stack";
  private static final String KEY_WATER_INERTIA = "water_inertia";
  private static final String KEY_DEALT_DAMAGE = "dealt_damage";
  private static final String KEY_KNOCKBACK = "knockback";
  private static final String KEY_TASKS = "tasks";

  //? if >=1.21.6 {
  /*@Override
  public void addAdditionalSaveData(ValueOutput output) {
    super.addAdditionalSaveData(output);
    CompoundTag tag = new CompoundTag();
    writeData(tag);
    EntityData.write(output, tag);
  }

  @Override
  public void readAdditionalSaveData(ValueInput input) {
    super.readAdditionalSaveData(input);
    readData(EntityData.read(input));
  }
  *///?} else {
  @Override
  public void addAdditionalSaveData(CompoundTag tag) {
    super.addAdditionalSaveData(tag);
    writeData(tag);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag tag) {
    super.readAdditionalSaveData(tag);
    readData(tag);
  }
  //?}

  private void writeData(CompoundTag tag) {
    tag.put(KEY_STACK, /*? if >=1.21.6 {*//*slimeknights.mantle.util.NbtCompat.save(this.registryAccess(), this.stack, new CompoundTag())*//*?} elif >=1.21.5 {*//*this.stack.save(this.registryAccess())*//*?} elif >=1.20.5 {*/this.stack.saveOptional(this.registryAccess())/*?} else {*//*this.stack.saveOptional(this.level().registryAccess())*//*?}*/);
    tag.putFloat(KEY_WATER_INERTIA, this.entityData.get(WATER_INERTIA));
    tag.putBoolean(KEY_DEALT_DAMAGE, dealtDamage);
    tag.putFloat(KEY_KNOCKBACK, knockback);
    if (!this.tasks.isEmpty()) {
      tag.put(KEY_TASKS, this.tasks.serialize());
    }
  }

  private void readData(CompoundTag tag) {
    if (tag.contains(KEY_STACK, CompoundTag.TAG_COMPOUND)) {
      setStack(LegacyData.parseItem(/*? if >=1.20.5 {*/this.registryAccess()/*?} else {*//*this.level().registryAccess()*//*?}*/, tag.getCompound(KEY_STACK)));
    }
    this.entityData.set(WATER_INERTIA, tag.getFloat(KEY_WATER_INERTIA));
    this.dealtDamage = tag.getBoolean(KEY_DEALT_DAMAGE);
    this.knockback = tag.getFloat(KEY_KNOCKBACK);
    if (tag.contains(KEY_TASKS, CompoundTag.TAG_LIST)) {
      this.tasks = Schedule.deserialize(tag.getList(KEY_TASKS, CompoundTag.TAG_COMPOUND));
    }
  }
}
