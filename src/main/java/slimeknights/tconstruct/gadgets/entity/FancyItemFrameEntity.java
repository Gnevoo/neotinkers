package slimeknights.tconstruct.gadgets.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.tconstruct.common.Sounds;
import slimeknights.tconstruct.gadgets.TinkerGadgets;
import slimeknights.tconstruct.library.utils.Util;
//? if >=1.21.6 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import slimeknights.tconstruct.library.utils.EntityData;
*///?}

public class FancyItemFrameEntity extends ItemFrame {
  private static final int DIAMOND_TIMER = 300;
  private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(FancyItemFrameEntity.class, EntityDataSerializers.INT);
  private static final String TAG_VARIANT = "Variant";
  private static final String TAG_ROTATION_TIMER = "RotationTimer";
  /** Number of bits needed for the facing direction in the spawn packet data */
  private static final int DIRECTION_BITS = 3;
  private static final int DIRECTION_MASK = (1 << DIRECTION_BITS) - 1;

  private int rotationTimer = 0;
  public FancyItemFrameEntity(EntityType<? extends FancyItemFrameEntity> type, Level level) {
    super(type, level);
  }

  public FancyItemFrameEntity(Level levelIn, BlockPos blockPos, Direction face, FrameType variant) {
    super(TinkerGadgets.itemFrameEntity.get(), levelIn);
    this.pos = blockPos;
    this.setDirection(face);
    this.entityData.set(VARIANT, variant.getId());
  }

  /** Quick helper as two types spin */
  private static boolean doesRotate(int type) {
    return type == FrameType.GOLD.getId() || type == FrameType.REVERSED_GOLD.getId() || type == FrameType.DIAMOND.getId();
  }

  /** Resets the rotation timer to 0 */
  public void updateRotationTimer(boolean overturn) {
    this.rotationTimer = overturn ? -DIAMOND_TIMER : 0;
  }

  @Override
  public InteractionResult interact(Player player, InteractionHand hand/*? if >=26.1 {*//*, net.minecraft.world.phys.Vec3 location*//*?}*/) {
    if (!player.isShiftKeyDown() && getFrameId() == FrameType.CLEAR.getId() && !getItem().isEmpty()) {
      BlockPos behind = blockPosition().relative(getDirection().getOpposite());
      Level level = /*? if <1.20 {*//*getCommandSenderWorld()*//*?} else {*/level()/*?}*/;
      BlockState state = level.getBlockState(behind);
      if (!state.isAir()) {
        InteractionResult result = /*? if >=1.20.5 {*/state.useWithoutItem(level, player, Util.createTraceResult(behind, getDirection(), false))/*?} else {*//*state.use(level, player, hand, Util.createTraceResult(behind, getDirection(), false))*//*?}*/;
        if (result.consumesAction()) {
          return result;
        }
      }
    }
    return super.interact(player, hand/*? if >=26.1 {*//*, location*//*?}*/);
  }

  @Override
  public void tick() {
    super.tick();
    // diamond spins on both sides
    int frameId = getFrameId();
    Level level = /*? if <1.20 {*//*getCommandSenderWorld()*//*?} else {*/level()/*?}*/;
    if (frameId == FrameType.DIAMOND.getId()) {
      rotationTimer++;
      // diamond winds down every 30 seconds, but does not go past 0, makes a full timer 3:30
      if (rotationTimer >= 300) {
        rotationTimer = 0;
        if (!level.isClientSide) {
          int curRotation = getRotation();
          if (curRotation > 0) {
            this.setRotation(curRotation - 1);
          }
        }
      }
      return;
    }
    // for gold and reversed gold, only increment timer serverside
    if (!level.isClientSide) {
      if (doesRotate(frameId)) {
        rotationTimer++;
        if (rotationTimer >= 20) {
          rotationTimer = 0;
          int curRotation = getRotation();
          if (frameId == FrameType.REVERSED_GOLD.getId()) {
            // modulo is not positive bounded, so we have to manually ensure positive
            curRotation -= 1;
            if (curRotation == -1) {
              curRotation = 7;
            }
            this.setRotation(curRotation);
          } else {
            this.setRotation(curRotation + 1);
          }
        }
      }
    }
  }

  @Override
  public void setItem(ItemStack stack, boolean updateComparator) {
    super.setItem(stack, updateComparator);
    // spinning frames reset to 0 on changing item
    if (updateComparator && !/*? if <1.20 {*//*getCommandSenderWorld()*//*?} else {*/level()/*?}*/.isClientSide && doesRotate(getFrameId())) {
      setRotation(0, false);
    }
  }

  /** Internal logic to set the rotation */
  private void setRotationRaw(int rotationIn, boolean updateComparator) {
    this.getEntityData().set(DATA_ROTATION, rotationIn);
    if (updateComparator) {
      this.level().updateNeighbourForOutputSignal(this.pos, Blocks.AIR);
    }
  }

  @Override
  public void setRotation(int rotationIn, boolean updateComparator) {
    this.rotationTimer = 0;
    // diamond, manyullyn, and netherite goes 0-8 rotation
    int id = getFrameId();
    if (FrameType.hasMoreRotations(id)) {
      // diamond caps at 16, while the others circle around
      if (id == FrameType.DIAMOND.getId()) {
        if (!/*? if <1.20 {*//*getCommandSenderWorld()*//*?} else {*/level()/*?}*/.isClientSide && updateComparator) {
          // play a sound as diamond is special
          this.playSound(Sounds.ITEM_FRAME_CLICK.getSound(), 1.0f, 1.0f);
        }
        rotationIn = Math.min(rotationIn, 16);
      } else {
        rotationIn = rotationIn % 16;
      }
      // diamond allows rotation between 0 and 16
      setRotationRaw(rotationIn, updateComparator);
    } else {
      // non diamond rotates around after 7
      setRotationRaw(rotationIn % 8, updateComparator);
    }
  }

  //? if >=1.20.5 {
  @Override
  protected void defineSynchedData(SynchedEntityData.Builder builder) {
    super.defineSynchedData(builder);
    builder.define(VARIANT, 0);
  }
  //?} else {
  /*@Override
  protected void defineSynchedData() {
    super.defineSynchedData();
    this.entityData.define(VARIANT, 0);
  }
  *///?}

  /** Gets the frame type */
  public FrameType getFrameType() {
    return FrameType.byId(this.getFrameId());
  }

  /** Gets the frame type */
  public Item getFrameItem() {
    return TinkerGadgets.itemFrame.get(getFrameType());
  }

  /** Gets the index of the frame type */
  protected int getFrameId() {
    return this.entityData.get(VARIANT);
  }

  //? if <1.17 {
  /*@Override
  public net.minecraft.world.entity.item.ItemEntity spawnAtLocation(net.minecraft.world.level.ItemLike item) {
    return super.spawnAtLocation(item == net.minecraft.world.item.Items.ITEM_FRAME ? getFrameItem() : item);
  }
  *///?}

  //? if >=1.17
  @Override
  protected ItemStack getFrameItemStack() {
    return new ItemStack(getFrameItem());
  }

  @Override
  public ItemStack getPickResult() {
    ItemStack held = this.getItem();
    if (held.isEmpty()) {
      return new ItemStack(getFrameItem());
    } else {
      return held.copy();
    }
  }

  @Override
  public boolean fireImmune() {
    return super.fireImmune() || getFrameId() == FrameType.NETHERITE.getId();
  }

  @Override
  public boolean ignoreExplosion(/*? if >=1.20.3 {*/Explosion explosion/*?}*/) {
    return super.ignoreExplosion(/*? if >=1.20.3 {*/explosion/*?}*/) || getFrameId() == FrameType.NETHERITE.getId();
  }

  @Override
  public int getAnalogOutput() {
    if (this.getItem().isEmpty()) {
      return 0;
    }
    int rotation = getRotation();
    // seems more useful to have 16 unique rotation values than 15 unique values plus 1 for empty
    if (FrameType.hasMoreRotations(getFrameId())) {
      return rotation;
    }
    return rotation % 8 + 1;
  }


  //? if >=1.21.6 {
  /*@Override
  public void addAdditionalSaveData(ValueOutput output) {
    super.addAdditionalSaveData(output);
    CompoundTag compound = new CompoundTag();
    writeData(compound);
    EntityData.write(output, compound);
  }

  @Override
  public void readAdditionalSaveData(ValueInput input) {
    super.readAdditionalSaveData(input);
    readData(EntityData.read(input));
  }
  *///?} else {
  @Override
  public void addAdditionalSaveData(CompoundTag compound) {
    super.addAdditionalSaveData(compound);
    writeData(compound);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag compound) {
    super.readAdditionalSaveData(compound);
    readData(compound);
  }
  //?}

  private void writeData(CompoundTag compound) {
    int frameId = this.getFrameId();
    compound.putInt(TAG_VARIANT, frameId);
    if (doesRotate(frameId)) {
      compound.putInt(TAG_ROTATION_TIMER, rotationTimer);
    }
  }

  private void readData(CompoundTag compound) {
    int frameId = compound.getInt(TAG_VARIANT);
    this.entityData.set(VARIANT, frameId);
    if (doesRotate(frameId)) {
      rotationTimer = compound.getInt(TAG_ROTATION_TIMER);
    }
  }

  @Override
  //? if >=1.21 {
  public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
  //?} else {
  /*public Packet<ClientGamePacketListener> getAddEntityPacket() {
  *///?}
    // the spawn data holds the frame type in the high bits and the facing direction in the low 3 bits
    return new ClientboundAddEntityPacket(this, /*? if <1.19 {*//*this.getType(), *//*?}*/(getFrameId() << DIRECTION_BITS) | getDirection().get3DDataValue(), this.getPos());
  }

  @Override
  public void recreateFromPacket(ClientboundAddEntityPacket packet) {
    super.recreateFromPacket(packet);
    int data = packet.getData();
    this.setDirection(Direction.from3DDataValue(data & DIRECTION_MASK));
    this.entityData.set(VARIANT, data >> DIRECTION_BITS);
  }


  @Override
  protected Component getTypeName() {
    return Component.translatable(getFrameItem().getDescriptionId());
  }
}
