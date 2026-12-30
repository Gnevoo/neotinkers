package slimeknights.tconstruct.smeltery;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import slimeknights.tconstruct.smeltery.block.entity.ChannelBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryInputOutputBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.TankBlockEntity;
import slimeknights.tconstruct.smeltery.item.CopperCanFluidHandler;
import slimeknights.tconstruct.smeltery.item.TankItem;
import slimeknights.tconstruct.smeltery.item.TankItemFluidHandler;

import java.util.function.Function;

/**
 * Exposes the fluids and items of the smeltery blocks to pipes, hoppers and buckets.
 * Block entities that are a {@link Container}, such as tables and chests, are not here as the Fabric API already exposes them.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SmelteryStorages {
  /** Registers all storages */
  static void register() {
    registerFluids();
    registerItems();

    // includes tanks from addons
    RegistryEntryAddedCallback.allEntries(BuiltInRegistries.ITEM, holder -> {
      if (holder.value() instanceof TankItem tank) {
        FluidStorage.ITEM.registerForItems((stack, context) -> new TankItemFluidHandler(context), tank);
      }
    });
    FluidStorage.ITEM.registerForItems((stack, context) -> new CopperCanFluidHandler(context), TinkerSmeltery.copperCan);
  }

  /** Registers the fluid storages of blocks */
  private static void registerFluids() {
    // tanks
    FluidStorage.SIDED.registerForBlockEntity(TankBlockEntity::getFluidHandler, TinkerSmeltery.tank.get());
    FluidStorage.SIDED.registerForBlockEntity(TankBlockEntity::getFluidHandler, TinkerSmeltery.fluidCannon.get());
    FluidStorage.SIDED.registerForBlockEntity((tank, side) -> tank.getTank(), TinkerSmeltery.castingTank.get());
    FluidStorage.SIDED.registerForBlockEntity((proxy, side) -> proxy.getItemTank()/*? if >=1.21.5 {*//*.getFluidStorage()*//*?}*/, TinkerSmeltery.proxyTank.get());
    FluidStorage.SIDED.registerForBlockEntity(ChannelBlockEntity::getFluidHandler, TinkerSmeltery.channel.get());
    // controllers
    FluidStorage.SIDED.registerForBlockEntity((melter, side) -> melter.getTank(), TinkerSmeltery.melter.get());
    FluidStorage.SIDED.registerForBlockEntity((alloyer, side) -> alloyer.getTank(), TinkerSmeltery.alloyer.get());
    // casting
    FluidStorage.SIDED.registerForBlockEntity((casting, side) -> casting.getTank(), TinkerSmeltery.basin.get());
    FluidStorage.SIDED.registerForBlockEntity((casting, side) -> casting.getTank(), TinkerSmeltery.table.get());
    // the tank of the smeltery is reached through its drains and ducts
    FluidStorage.SIDED.registerForBlockEntity(SmelteryInputOutputBlockEntity::getHandler, TinkerSmeltery.drain.get());
    FluidStorage.SIDED.registerForBlockEntity(SmelteryInputOutputBlockEntity::getHandler, TinkerSmeltery.duct.get());
  }

  /** Registers the item storages of blocks */
  private static void registerItems() {
    registerContainer(TinkerSmeltery.heater.get(), heater -> heater.getItemHandler());
    registerContainer(TinkerSmeltery.fluidCannon.get(), cannon -> cannon.getItemHandler());
    registerContainer(TinkerSmeltery.proxyTank.get(), proxy -> proxy.getItemTank());
    registerContainer(TinkerSmeltery.duct.get(), duct -> duct.getItemHandler());
    // controllers
    registerContainer(TinkerSmeltery.melter.get(), melter -> melter.getItemHandler());
    registerContainer(TinkerSmeltery.smeltery.get(), smeltery -> smeltery.getMeltingInventory());
    registerContainer(TinkerSmeltery.foundry.get(), foundry -> foundry.getMeltingInventory());
    // the inventory of the smeltery is reached through its chutes
    ItemStorage.SIDED.registerForBlockEntity(SmelteryInputOutputBlockEntity::getHandler, TinkerSmeltery.chute.get());
  }

  /** Registers the item storage for a block entity that keeps its container in a field */
  private static <T extends BlockEntity> void registerContainer(BlockEntityType<T> type, Function<T, Container> getter) {
    ItemStorage.SIDED.registerForBlockEntity((blockEntity, side) -> InventoryStorage.of(getter.apply(blockEntity), side), type);
  }
}
