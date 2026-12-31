package slimeknights.tconstruct.smeltery.block.entity.controller;

import net.minecraft.world.Container;
import slimeknights.tconstruct.common.network.InventorySlotSyncPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.util.typed.TypedMap;
import slimeknights.mantle.util.typed.TypedMapBuilder;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.library.client.model.ModelProperties;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.entity.ITankBlockEntity.ITankInventoryBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;
import slimeknights.tconstruct.smeltery.menu.MelterContainerMenu;

import javax.annotation.Nullable;

public class MelterBlockEntity extends TinyMultiblockBlockEntity implements ITankInventoryBlockEntity, InventorySlotSyncPacket.Target/*? if <1.17 {*//*, slimeknights.mantle.compat.block.TickingBlockEntity*//*?}*//*? if <1.20 {*//*, net.fabricmc.fabric.api.rendering.data.v1.RenderAttachmentBlockEntity*//*?}*/ {

  /** Max capacity for the tank */
  private static final int TANK_CAPACITY = FluidValues.INGOT * 24;
  /* tags */
  private static final String TAG_INVENTORY = "inventory";
  /** Name of the GUI */
  private static final MutableComponent NAME = TConstruct.makeTranslation("gui", "melter");

  public static final BlockEntityTicker<MelterBlockEntity> SERVER_TICKER = (level, pos, state, self) -> self.serverTick(level, pos, state);

  /* Heating */
  /** Handles all the melting needs */
  private final MeltingModuleInventory meltingInventory = new MeltingModuleInventory(this, tank, Config.COMMON.melterOreRate, 3);

  /** Main constructor */
  public MelterBlockEntity(BlockPos pos, BlockState state) {
    this(TinkerSmeltery.melter.get(), pos, state);
  }

  /** Extendable constructor */
  @SuppressWarnings("WeakerAccess")
  protected MelterBlockEntity(BlockEntityType<? extends MelterBlockEntity> type, BlockPos pos, BlockState state) {
    super(type, pos, state, NAME, TANK_CAPACITY);
  }

  @Nullable
  @Override
  public AbstractContainerMenu createMenu(int id, Inventory inv, Player playerEntity) {
    return new MelterContainerMenu(id, inv, this);
  }

  @Override
  public MeltingModuleInventory getItemHandler() {
    return meltingInventory;
  }

  /*
   * Tank methods
   */

  //? if <1.20 {
  /*@Override
  public Object getRenderAttachmentData() {
    return getRenderData();
  }
  *///?} else {
  @Override
  //?}
  public TypedMap getRenderData() {
    return TypedMapBuilder.builder()
      .put(ModelProperties.FLUID_STACK, tank.getFluid())
      .put(ModelProperties.TANK_CAPACITY, tank.getCapacity())
      .build();
  }

  /*
   * Melting
   */

  @Override
  protected boolean needsFuel(int temperature) {
    return meltingInventory.canHeat(temperature);
  }

  @Override
  protected void heat() {
    meltingInventory.heatItems(fuelModule.getTemperature(), fuelModule.getRate());
  }

  @Override
  protected void cool() {
    meltingInventory.coolItems();
  }


  /*
   * NBT
   */

  @Override
  public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    if (tag.contains(TAG_INVENTORY, Tag.TAG_COMPOUND)) {
      meltingInventory.readFromTag(registries, tag.getCompound(TAG_INVENTORY));
    }
  }

  @Override
  public void saveSynced(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveSynced(tag, registries);
    tag.put(TAG_INVENTORY, meltingInventory.writeToTag(registries));
  }

  @Override
  public Container getSyncedContainer() {
    return meltingInventory;
  }
}
