package slimeknights.tconstruct.smeltery.block.entity.controller;

import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerTags.Items;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.entity.module.MeltingModuleInventory;
import slimeknights.tconstruct.smeltery.block.entity.module.alloying.MultiAlloyingModule;
import slimeknights.tconstruct.smeltery.block.entity.module.alloying.SmelteryAlloyTank;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.HeatingStructureMultiblock;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.HeatingStructureMultiblock.StructureData;
import slimeknights.tconstruct.smeltery.block.entity.multiblock.SmelteryMultiblock;

import javax.annotation.Nullable;

public class SmelteryBlockEntity extends HeatingStructureBlockEntity {
  /** Fluid capacity per internal block */
  private static final int CAPACITY_PER_BLOCK = FluidValues.INGOT * 12;
  /** Number of wall blocks needed to increase the fuel cost by 1 */
  private static final int BLOCKS_PER_FUEL = 15;
  /** Name of the UI */
  private static final Component NAME = TConstruct.makeTranslation("gui", "smeltery");

  /** Module handling alloys */
  private final SmelteryAlloyTank alloyTank = new SmelteryAlloyTank(tank);
  @Getter
  private final MultiAlloyingModule alloyingModule = new MultiAlloyingModule(this, alloyTank);

  public SmelteryBlockEntity(BlockPos pos, BlockState state) {
    super(TinkerSmeltery.smeltery.get(), pos, state, NAME);
  }

  @Override
  protected HeatingStructureMultiblock<?> createMultiblock() {
    return new SmelteryMultiblock(this);
  }

  @Override
  protected MeltingModuleInventory createMeltingInventory() {
    return new MeltingModuleInventory(this, tank, Config.COMMON.smelteryOreRate);
  }

  @Override
  protected boolean isDebugItem(ItemStack stack) {
    return stack.is(Items.SMELTERY_DEBUG);
  }

  @Override
  protected boolean needsFuel(int temperature) {
    alloyTank.setTemperature(temperature);
    return super.needsFuel(temperature) || alloyingModule.canAlloy();
  }

  @Override
  protected void alloy() {
    alloyTank.setTemperature(fuelModule.getTemperature());
    alloyingModule.doAlloy();
  }

  @Override
  protected void setStructure(@Nullable StructureData structure) {
    super.setStructure(structure);
    if (structure != null) {
      int dx = structure.getInnerX(), dy = structure.getInnerY(), dz = structure.getInnerZ();
      int size = dx * dy * dz;
      tank.setCapacity(CAPACITY_PER_BLOCK * size);
      meltingInventory.resize(size, dropItem);
      // fuel rate: every 15 blocks in the wall makes the fuel cost 1 more
      // perimeter: 2 of the X and the Z wall, one of the floor
      fuelRate = 1 + ((2 * (dx * dy) + 2 * (dy * dz) + (dx * dz))) / BLOCKS_PER_FUEL;
    }
  }

  @Override
  public void notifyFluidsChanged(FluidChange type, FluidStack fluid) {
    super.notifyFluidsChanged(type, fluid);

    // adding a new fluid means recipes that previously did not match might match now
    // can ignore removing a fluid as that is handled internally by the module
    if (type == FluidChange.ADDED) {
      alloyingModule.clearCachedRecipes();
    }
  }
}
