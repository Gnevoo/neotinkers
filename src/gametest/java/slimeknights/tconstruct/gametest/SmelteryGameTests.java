package slimeknights.tconstruct.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import slimeknights.tconstruct.library.fluid.FluidAction;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.block.FaucetBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedTankBlock.TankType;
import slimeknights.tconstruct.smeltery.block.controller.ControllerBlock;
import slimeknights.tconstruct.smeltery.block.entity.CastingBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.TankBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.controller.MelterBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.controller.SmelteryBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.tank.SmelteryTank;

/** Tests melting and casting through the same storages that pipes from other mods use */
public class SmelteryGameTests implements FabricGameTest {
  private static final BlockPos TARGET = new BlockPos(3, 2, 3);

  /** Inserts the fluid, returning the amount that went in, in millibuckets */
  private static int insert(GameTestHelper helper, BlockPos pos, Fluid fluid, int amount) {
    Storage<FluidVariant> storage = FluidStorage.SIDED.find(helper.getLevel(), helper.absolutePos(pos), Direction.UP);
    helper.assertTrue(storage != null, "The block has no fluid storage");
    try (Transaction transaction = Transaction.openOuter()) {
      long inserted = storage.insert(FluidVariant.of(fluid), FluidStack.toDroplets(amount), transaction);
      transaction.commit();
      return FluidStack.fromDroplets(inserted);
    }
  }

  @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 400)
  public void tableCastsIngots(GameTestHelper helper) {
    helper.setBlock(TARGET, TinkerSmeltery.searedTable.get());
    CastingBlockEntity table = (CastingBlockEntity) helper.getBlockEntity(TARGET/*? if >=1.21.5 {*//*, CastingBlockEntity.class*//*?}*/);
    table.setItem(CastingBlockEntity.INPUT, new ItemStack(TinkerSmeltery.ingotCast.get()));
    int inserted = insert(helper, TARGET, TinkerFluids.moltenIron.get(), 1000);
    helper.assertTrue(inserted == FluidValues.INGOT, "The table took " + inserted + " mB");
    helper.succeedWhen(() -> {
      helper.assertTrue(table.getItem(CastingBlockEntity.OUTPUT).is(Items.IRON_INGOT), "The table has no ingot");
      helper.assertTrue(table.getItem(CastingBlockEntity.INPUT).is(TinkerSmeltery.ingotCast.get()), "The table used up the gold cast");
    });
  }

  @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 1200)
  public void faucetPoursIntoBasin(GameTestHelper helper) {
    BlockPos faucet = TARGET.above();
    helper.setBlock(TARGET, TinkerSmeltery.searedBasin.get());
    helper.setBlock(faucet.north(), TinkerSmeltery.searedTank.get(TankType.INGOT_TANK));
    helper.setBlock(faucet, TinkerSmeltery.searedFaucet.get().defaultBlockState().setValue(FaucetBlock.FACING, Direction.SOUTH));
    insert(helper, faucet.north(), TinkerFluids.moltenIron.get(), 1000);
    helper.useBlock(faucet);
    CastingBlockEntity basin = (CastingBlockEntity) helper.getBlockEntity(TARGET/*? if >=1.21.5 {*//*, CastingBlockEntity.class*//*?}*/);
    helper.succeedWhen(() -> {
      helper.assertTrue(basin.getItem(CastingBlockEntity.OUTPUT).is(Items.IRON_BLOCK), "The basin has no iron block");
      TankBlockEntity tank = (TankBlockEntity) helper.getBlockEntity(faucet.north()/*? if >=1.21.5 {*//*, TankBlockEntity.class*//*?}*/);
      int left = tank.getTank().getFluidAmount();
      helper.assertTrue(left == 1000 - FluidValues.METAL_BLOCK, "The tank has " + left + " mB left");
    });
  }

  @GameTest(template = EMPTY_STRUCTURE)
  public void cancelledTransfersDoNothing(GameTestHelper helper) {
    helper.setBlock(TARGET, TinkerSmeltery.searedBasin.get());
    Storage<FluidVariant> storage = FluidStorage.SIDED.find(helper.getLevel(), helper.absolutePos(TARGET), Direction.UP);
    helper.assertTrue(storage != null, "The basin has no fluid storage");
    try (Transaction transaction = Transaction.openOuter()) {
      helper.assertTrue(storage.insert(FluidVariant.of(TinkerFluids.moltenIron.get()), FluidStack.toDroplets(FluidValues.METAL_BLOCK), transaction) > 0, "The basin takes no iron");
    }
    // the basin must be free for any other fluid
    int inserted = insert(helper, TARGET, TinkerFluids.moltenGold.get(), 1000);
    helper.assertTrue(inserted == FluidValues.METAL_BLOCK, "The basin took " + inserted + " mB of gold");
    helper.succeed();
  }

  @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 1200)
  public void melterMeltsWithSolidFuel(GameTestHelper helper) {
    helper.setBlock(TARGET, TinkerSmeltery.searedHeater.get());
    helper.setBlock(TARGET.above(), TinkerSmeltery.searedMelter.get());
    Storage<ItemVariant> heater = ItemStorage.SIDED.find(helper.getLevel(), helper.absolutePos(TARGET), Direction.NORTH);
    helper.assertTrue(heater != null, "The heater has no item storage");
    try (Transaction transaction = Transaction.openOuter()) {
      helper.assertTrue(heater.insert(ItemVariant.of(Items.COAL), 4, transaction) == 4, "The heater does not take coal");
      transaction.commit();
    }
    MelterBlockEntity melter = (MelterBlockEntity) helper.getBlockEntity(TARGET.above()/*? if >=1.21.5 {*//*, MelterBlockEntity.class*//*?}*/);
    melter.getItemHandler().setItem(0, new ItemStack(/*? if <1.17 {*//*slimeknights.tconstruct.shared.TinkerMaterials.copperIngot*//*?} else {*/Items.COPPER_INGOT/*?}*/));
    helper.succeedWhen(() -> {
      FluidStack fluid = melter.getTank().getFluid();
      helper.assertTrue(fluid.getFluid() == TinkerFluids.moltenCopper.get() && fluid.getAmount() == FluidValues.INGOT, "The melter has " + fluid.getAmount() + " mB of " + fluid.getHoverName().getString());
    });
  }

  @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 1200)
  public void smelteryMixesFluids(GameTestHelper helper) {
    // smallest smeltery: a block of floor and a ring of walls, with the controller and the fuel among them
    BlockPos inside = TARGET.above();
    helper.setBlock(TARGET, TinkerSmeltery.searedBricks.get());
    for (int x = -1; x <= 1; x++) {
      for (int z = -1; z <= 1; z++) {
        if (x != 0 || z != 0) {
          helper.setBlock(inside.offset(x, 0, z), TinkerSmeltery.searedBricks.get());
        }
      }
    }
    helper.setBlock(inside.south(), TinkerSmeltery.searedTank.get(TankType.FUEL_TANK));
    insert(helper, inside.south(), Fluids.LAVA, 1000);
    helper.setBlock(inside.north(), TinkerSmeltery.smelteryController.get().defaultBlockState().setValue(ControllerBlock.FACING, Direction.NORTH));
    SmelteryBlockEntity smeltery = (SmelteryBlockEntity) helper.getBlockEntity(inside.north()/*? if >=1.21.5 {*//*, SmelteryBlockEntity.class*//*?}*/);
    SmelteryTank<?> tank = smeltery.getTank();
    helper.succeedWhen(() -> {
      helper.assertTrue(tank.getCapacity() > 0, "The smeltery did not form");
      if (tank.getTanks() <= 1 && tank.getFluidInTank(0).isEmpty()) {
        tank.fill(new FluidStack(TinkerFluids.moltenCopper.get(), FluidValues.INGOT), FluidAction.EXECUTE);
        tank.fill(new FluidStack(TinkerFluids.moltenGold.get(), FluidValues.INGOT), FluidAction.EXECUTE);
      }
      FluidStack fluid = tank.getFluidInTank(0);
      helper.assertTrue(fluid.getFluid() == TinkerFluids.moltenRoseGold.get() && fluid.getAmount() == FluidValues.INGOT * 2, "The smeltery has " + fluid.getAmount() + " mB of " + fluid.getHoverName().getString());
    });
  }
}
