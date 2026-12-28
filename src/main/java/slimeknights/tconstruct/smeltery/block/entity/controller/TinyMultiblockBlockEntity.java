package slimeknights.tconstruct.smeltery.block.entity.controller;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.block.entity.NameableBlockEntity;
import slimeknights.tconstruct.library.fluid.FluidTankAnimated;
import slimeknights.tconstruct.library.utils.NBTTags;
import slimeknights.tconstruct.smeltery.block.controller.ControllerBlock;
import slimeknights.tconstruct.smeltery.block.controller.TinyMultiblockControllerBlock;
import slimeknights.tconstruct.smeltery.block.entity.ITankBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.module.SolidFuelModule;

/** Shared logic for controllers with a single tank that are heated by the block below, notably the melter and alloyer */
public abstract class TinyMultiblockBlockEntity extends NameableBlockEntity implements ITankBlockEntity {
  /** Internal fluid tank output */
  @Getter
  protected final FluidTankAnimated tank;
  /** Fuel handling logic */
  @Getter
  protected final SolidFuelModule fuelModule;
  /** Last comparator strength to reduce block updates */
  @Getter @Setter
  private int lastStrength = -1;
  /** Internal tick counter */
  private int tick;

  protected TinyMultiblockBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Component name, int capacity) {
    super(type, pos, state, name);
    this.tank = new FluidTankAnimated(capacity, this);
    this.fuelModule = new SolidFuelModule(this, pos.below());
  }

  /**
   * Checks if there is anything to do at the given temperature, which means we need fuel.
   * @param temperature  Temperature of the fuel that would be used
   */
  protected abstract boolean needsFuel(int temperature);

  /** Runs the main logic every 4 ticks while we have fuel */
  protected abstract void heat();

  /** Called every 4 ticks when we have no fuel */
  protected void cool() {}

  /** Checks if we have something to heat us below */
  private boolean isFormed() {
    BlockState state = this.getBlockState();
    return state.hasProperty(ControllerBlock.IN_STRUCTURE) && state.getValue(ControllerBlock.IN_STRUCTURE);
  }

  /** Ticks the block entity on the server */
  protected void serverTick(Level level, BlockPos pos, BlockState state) {
    switch (tick) {
      // tick 0: find fuel
      case 0 -> {
        if (isFormed() && !fuelModule.hasFuel() && needsFuel(fuelModule.findFuel(false))) {
          fuelModule.findFuel(true);
        }
      }
      // tick 2: process contents and consume fuel. If not formed, still use up the leftover fuel from the last operation
      case 2 -> {
        boolean hasFuel = fuelModule.hasFuel();
        boolean formed = isFormed();
        if (formed) {
          TinyMultiblockControllerBlock.setActiveWithHeater(level, pos, state, hasFuel);
        }
        if (!hasFuel) {
          cool();
        } else {
          if (formed) {
            heat();
          }
          fuelModule.decreaseFuel(1);
        }
      }
    }
    tick = (tick + 1) % 4;
  }


  /*
   * NBT
   */

  @Override
  protected boolean shouldSyncOnUpdate() {
    return true;
  }

  @Override
  public void saveSynced(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveSynced(tag, registries);
    tag.put(NBTTags.TANK, tank.writeToNBT(registries, new CompoundTag()));
  }

  @Override
  public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.saveAdditional(tag, registries);
    fuelModule.writeToTag(tag);
  }

  @Override
  public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
    super.loadAdditional(tag, registries);
    tank.readFromNBT(registries, tag.getCompound(NBTTags.TANK));
    fuelModule.readFromTag(tag);
  }
}
