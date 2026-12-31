package slimeknights.tconstruct.world.entity;

import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import slimeknights.tconstruct.TConstruct;
//? if >=1.21.6 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import slimeknights.tconstruct.library.utils.EntityData;
*///?}
import org.jetbrains.annotations.Nullable;

import java.time.LocalDate;
import java.time.temporal.ChronoField;
import java.util.List;

public abstract class ArmoredSlimeEntity extends Slime {
  private static final EntityDataAccessor<Boolean> METAL = SynchedEntityData.defineId(ArmoredSlimeEntity.class, EntityDataSerializers.BOOLEAN);
  public static final String TAG_METAL = "metal";
  public ArmoredSlimeEntity(EntityType<? extends ArmoredSlimeEntity> type, Level world) {
    super(type, world);
    if (!world.isClientSide) {
      tryAddAttribute(Attributes.ARMOR, new AttributeModifier(TConstruct.getResource("small_armor_bonus"), 3, Operation.ADD_MULTIPLIED_TOTAL));
      tryAddAttribute(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(TConstruct.getResource("small_toughness_bonus"), 3, Operation.ADD_MULTIPLIED_TOTAL));
      tryAddAttribute(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(TConstruct.getResource("small_resistence_bonus"), 3, Operation.ADD_MULTIPLIED_TOTAL));
    }
    this.entityData.set(METAL, false);
  }

  @SuppressWarnings("unchecked")
  @Override
  public EntityType<? extends ArmoredSlimeEntity> getType() {
    return (EntityType<? extends ArmoredSlimeEntity>)super.getType();
  }

  //? if >=1.20.5 {
  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(METAL, false);
  }
  //?} else {
  /*@Override
  protected void defineSynchedData() {
    super.defineSynchedData();
    this.entityData.define(METAL, false);
  }
  *///?}

  @Override
  public void setSize(int size, boolean health) {
    super.setSize(size, health);
    AttributeInstance instance = getAttribute(Attributes.ARMOR);
    if (instance != null) {
      instance.setBaseValue(isMetal() ? size : 0);
    }
  }

  /** Sets this slime to have a metal core */
  protected void setMetal(boolean metal) {
    this.entityData.set(METAL, metal);
    AttributeInstance instance = getAttribute(Attributes.ARMOR);
    if (instance != null) {
      instance.setBaseValue(metal ? getSize() : 0);
    }
  }

  /** Returns true if the slime has a metal core */
  public boolean isMetal() {
    return this.entityData.get(METAL);
  }

  /** Adds an attribute if possible */
  private void tryAddAttribute(/*? if >=1.20.5 {*/Holder<Attribute>/*?} else {*//*Attribute*//*?}*/ attribute, AttributeModifier modifier) {
    AttributeInstance instance = getAttribute(attribute);
    if (instance != null) {
      instance.addTransientModifier(modifier);
    }
  }

  @Nullable
  @Override
  //? if >=1.20.5 {
  public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance difficulty, MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData) {
    SpawnGroupData spawnData = super.finalizeSpawn(pLevel, difficulty, pReason, pSpawnData);
  //?} else {
  /*public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance difficulty, MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData, @Nullable CompoundTag dataTag) {
    SpawnGroupData spawnData = super.finalizeSpawn(pLevel, difficulty, pReason, pSpawnData, dataTag);
  *///?}
    this.setCanPickUpLoot(this.random.nextFloat() < (0.55f * difficulty.getSpecialMultiplier()));

    this.populateDefaultEquipmentSlots(/*? if >=1.19 {*/random, /*?}*/difficulty);

    // pumpkins on halloween
    if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
      LocalDate localdate = LocalDate.now();
      if (localdate.get(ChronoField.MONTH_OF_YEAR) == 10 && localdate.get(ChronoField.DAY_OF_MONTH) == 31 && this.random.nextFloat() < 0.25F) {
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(this.random.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.CARVED_PUMPKIN));
//? if >=1.21.5 {
/*this.setDropChance(EquipmentSlot.HEAD, 0.0F);*///?} else {
        this.armorDropChances[EquipmentSlot.HEAD.getIndex()] = 0.0F;
        //?}
      }
    }

    return spawnData;
  }

  @Override
  protected abstract void populateDefaultEquipmentSlots(/*? if >=1.19 {*/RandomSource random, /*?}*/DifficultyInstance difficulty);

  @Override
  //? if >=1.21 {
  protected void populateDefaultEquipmentEnchantments(ServerLevelAccessor level, RandomSource random, DifficultyInstance difficulty) {
  //?} else {
  /*protected void populateDefaultEquipmentEnchantments(/^? if >=1.19 {^/RandomSource random, /^?}^/DifficultyInstance difficulty) {
  *///?}
    // no-op, unused
  }

  //? if <1.21.5 {
  @Override
  //?}
  // LivingEntity removed getArmorSlots in 1.21.5; kept as a plain helper for the armor on the head
  public Iterable<ItemStack> getArmorSlots() {
    return List.of(getItemBySlot(EquipmentSlot.HEAD));
  }

  @Override
  public boolean canHoldItem(ItemStack stack) {
    // only pick up items that go in the head slot, don't have a renderer for other slots
    return getEquipmentSlotForItem(stack) == EquipmentSlot.HEAD;
  }

  @Override
  //? if >=1.21 {
  protected void dropCustomDeathLoot(ServerLevel serverLevel, DamageSource source, boolean recentlyHit) {
  //?} else {
  /*protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
  *///?}
    ItemStack stack = this.getItemBySlot(EquipmentSlot.HEAD);
    float slotChance = /*? if >=1.21.5 {*//*this.getDropChances().byEquipment(EquipmentSlot.HEAD)*//*?} else {*/this.getEquipmentDropChance(EquipmentSlot.HEAD)/*?}*/;
    // items do not always drop if a large slime, increases chance of inheritance
    // small slimes always drop, no losing gear
    if (slotChance > 0.25f && getSize() > 1) {
      slotChance = 0.25f;
    }
    boolean alwaysDrop = slotChance > 1.0F;
    if (!stack.isEmpty() && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP) && (recentlyHit || alwaysDrop)) {
      if (this.random.nextFloat() < slotChance) {
        if (!alwaysDrop && stack.isDamageableItem()) {
          int max = stack.getMaxDamage();
          stack.setDamageValue(max - this.random.nextInt(1 + this.random.nextInt(Math.max(max - 3, 1))));
        }
        this.spawnAtLocation(stack);
        this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
      }
    }
  }

  @SuppressWarnings("IntegerDivisionInFloatingPointContext")
  @Override
  public void remove(/*? if >=1.17 {*/Entity.RemovalReason reason/*?}*/) {
    // on death, split into multiple slimes, and let them inherit armor if it did not drop
    int size = this.getSize();
    Level level = /*? if <1.20 {*//*getCommandSenderWorld()*//*?} else {*/level()/*?}*/;
    if (!level.isClientSide && size > 1 && this.isDeadOrDying()) {
      Component name = this.getCustomName();
      boolean noAi = this.isNoAi();
      boolean invulnerable = this.isInvulnerable();
      float offset = size / 4.0F;
      int newSize = size / 2;
      int count = 2 + this.random.nextInt(3);
      // determine which child will receive the helmet
      ItemStack helmet = getItemBySlot(EquipmentSlot.HEAD);
      boolean metal = isMetal();
      int helmetIndex = -1;
      if (!helmet.isEmpty()) {
        helmetIndex = this.random.nextInt(count);
      }

      // spawn all children
      float dropChance = /*? if >=1.21.5 {*//*this.getDropChances().byEquipment(EquipmentSlot.HEAD)*//*?} else {*/getEquipmentDropChance(EquipmentSlot.HEAD)/*?}*/;
      for(int i = 0; i < count; ++i) {
        float x = ((i % 2) - 0.5F) * offset;
        float z = ((i / 2) - 0.5F) * offset;
        ArmoredSlimeEntity slime = this.getType().create(level);
        assert slime != null;
        if (this.isPersistenceRequired()) {
          slime.setPersistenceRequired();
        }
        slime.setCustomName(name);
        slime.setNoAi(noAi);
        slime./*? if >=26.3 {*//*setPermanentlyInvulnerable*//*?} else {*/setInvulnerable/*?}*/(invulnerable);
        slime.setSize(newSize, true);
        if (metal) {
          slime.setMetal(metal);
        }
        if (i == helmetIndex) {
          slime.setItemSlot(EquipmentSlot.HEAD, helmet.copy());
          setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        } else if (dropChance < 1 && random.nextFloat() < 0.25) {
          slime.setItemSlot(EquipmentSlot.HEAD, helmet.copy());
        }
        slime./*? if >=1.21.5 {*//*snapTo*//*?} else {*/moveTo/*?}*/(this.getX() + x, this.getY() + 0.5D, this.getZ() + z, this.random.nextFloat() * 360.0F, 0.0F);
        level.addFreshEntity(slime);
      }
    }

    //? if <1.17 {
    /*this.removed = true;
    *///?} else {
    // calling supper does the split reason again, but we need to transfer armor
    // from LivingEntity
    if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) {
      //? if >=1.21 {
      this.triggerOnDeathMobEffects(/*? if >=1.21.2 {*//*(net.minecraft.server.level.ServerLevel) level(), reason*//*?} else {*/reason/*?}*/);
      //?} else if >=1.20.5 {
      /*this.getActiveEffects().forEach(effect -> effect.onMobRemoved(this, reason));
      *///?}
    }
    // from Entity
    this.setRemoved(reason);
    // from LivingEntity
    //? if <1.19.4 {
    /*for (net.minecraft.world.entity.ai.memory.MemoryModuleType<?> memory : this.brain.getMemories().keySet()) {
      this.brain.eraseMemory(memory);
    }
    *///?} else {
    this.brain.clearMemories();
    //?}
    //?}
  }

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
    tag.putBoolean(TAG_METAL, this.isMetal());
  }

  private void readData(CompoundTag tag) {
    this.setMetal(tag.getBoolean(TAG_METAL));
  }
}
