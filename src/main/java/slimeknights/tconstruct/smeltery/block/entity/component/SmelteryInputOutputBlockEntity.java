package slimeknights.tconstruct.smeltery.block.entity.component;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.block.entity.BlockTexture;
import slimeknights.mantle.block.entity.IRetexturedBlockEntity;
import slimeknights.mantle.util.RetexturedHelper;
import slimeknights.mantle.util.typed.TypedMap;
import slimeknights.tconstruct.common.multiblock.IMasterLogic;
import slimeknights.tconstruct.library.fluid.TankStorage;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.entity.tank.ISmelteryTankHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Objects;


/**
 * Shared logic between drains, ducts and chutes
 */
public abstract class SmelteryInputOutputBlockEntity<T> extends SmelteryComponentBlockEntity implements IRetexturedBlockEntity/*? if <1.20 {*//*, net.fabricmc.fabric.api.rendering.data.v1.RenderAttachmentBlockEntity*//*?}*/ {
  /** Cached master block entity that provided {@link #cachedHandler} */
  @Nullable
  private BlockEntity cachedMaster = null;
  /** Cached storage proxied from the master, or null if absent */
  @Nullable
  private T cachedHandler = null;
  /** Whether the cached storage has been fetched */
  private boolean handlerFetched = false;

  /* Retexturing */
  private final BlockTexture texture = new BlockTexture(this);

  protected SmelteryInputOutputBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
    super(type, pos, state);
  }

  /** Clears all cached storage references */
  private void clearHandler() {
    cachedMaster = null;
    cachedHandler = null;
    handlerFetched = false;
  }

  @Override
  public void onMasterLoad(IMasterLogic master) {
    clearHandler();
  }

  @Override
  protected void setMaster(@Nullable BlockPos master, @Nullable Block block) {
    assert level != null;

    // if we have a new master, invalidate cached storage
    boolean masterChanged = false;
    if (!Objects.equals(getMasterPos(), master)) {
      clearHandler();
      masterChanged = true;
    }
    super.setMaster(master, block);
    // notify neighbors of the change (state change skips the notify flag)
    if (masterChanged) {
      //? if >=1.21.5 {
      /*level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
      *///?} else {
      level.blockUpdated(worldPosition, getBlockState().getBlock());
      //?}
    }
  }

  /**
   * Gets the storage to expose from the master block entity.
   * @param parent  Parent block entity
   * @return  Storage from parent, or null if absent
   */
  @Nullable
  protected abstract T getCapability(BlockEntity parent);

  /**
   * Fetches the proxied storage if missing or if the cached master was removed
   */
  @Nullable
  private T getCachedCapability() {
    if (handlerFetched && (cachedMaster == null || cachedMaster.isRemoved())) {
      clearHandler();
    }
    if (!handlerFetched) {
      if (validateMaster()) {
        BlockPos master = getMasterPos();
        if (master != null && this.level != null) {
          BlockEntity te = level.getBlockEntity(master);
          if (te != null && !te.isRemoved()) {
            cachedMaster = te;
            cachedHandler = getCapability(te);
            handlerFetched = true;
            return cachedHandler;
          }
        }
      }
      cachedMaster = null;
      cachedHandler = null;
      handlerFetched = true;
    }
    return cachedHandler;
  }

  /** Gets the storage for the given side, or null if there is no valid master */
  @Nullable
  public T getHandler(@Nullable Direction side) {
    return getCachedCapability();
  }


  /* Retexturing */

  //? if <1.20 {
  /*@Override
  public Object getRenderAttachmentData() {
    return getRenderData();
  }
  *///?} else {
  @Override
  //?}
  public TypedMap getRenderData() {
    return RetexturedHelper.getRenderData(getTexture());
  }

  @Nonnull
  @Override
  public Block getTexture() {
    return texture.getBlock();
  }

  @Override
  public String getTextureName() {
    return texture.getName();
  }

  @Override
  public void updateTexture(String name) {
    texture.update(name);
  }


  /* NBT */

  @Override
  protected boolean shouldSyncOnUpdate() {
    return true;
  }

  @Override
  protected void saveSynced(CompoundTag tags, HolderLookup.Provider registries) {
    super.saveSynced(tags, registries);
    texture.save(tags);
  }

  @Override
  public void loadAdditional(CompoundTag tags, HolderLookup.Provider registries) {
    super.loadAdditional(tags, registries);
    texture.load(tags);
  }


  /** Fluid implementation of smeltery IO */
  public static abstract class SmelteryFluidIO extends SmelteryInputOutputBlockEntity<Storage<FluidVariant>> {
    protected SmelteryFluidIO(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
    }

    /** Wraps the given storage */
    protected Storage<FluidVariant> makeWrapper(Storage<FluidVariant> capability) {
      return capability;
    }

    @Nullable
    @Override
    protected Storage<FluidVariant> getCapability(BlockEntity parent) {
      // fluid storage is not exposed directly on the smeltery controller
      if (parent instanceof ISmelteryTankHandler tankHandler) {
        TankStorage capability = tankHandler.getFluidCapability();
        if (capability != null) {
          return makeWrapper(capability);
        }
      }
      return null;
    }
  }

  /** Item implementation of smeltery IO */
  public static class ChuteBlockEntity extends SmelteryInputOutputBlockEntity<Storage<ItemVariant>> {
    public ChuteBlockEntity(BlockPos pos, BlockState state) {
      this(TinkerSmeltery.chute.get(), pos, state);
    }

    protected ChuteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
    }

    @Nullable
    @Override
    protected Storage<ItemVariant> getCapability(BlockEntity parent) {
      return level != null ? ItemStorage.SIDED.find(level, parent.getBlockPos(), null) : null;
    }
  }

}
