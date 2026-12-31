package slimeknights.tconstruct.smeltery.block.entity.module;

//? if <1.21.2
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/** Helpers for items that burn in the heater */
public final class SolidFuels {
  private SolidFuels() {}

  //? if >=26.3 {
  /*/^* Time shown by the client for the fuels it knows nothing about, the one of a wooden item ^/
  private static final int CLIENT_TIME = 200;
  *///?}

  /** Gets the time the item burns in ticks, 0 if it is not a fuel. The level is needed since Minecraft 1.21.2 */
  public static int getBurnTime(ItemLike item, @Nullable Level level) {
    //? if >=26.3 {
    /*net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(item);
    net.minecraft.world.item.component.CookingFuel fuel = stack.get(net.minecraft.core.component.DataComponents.COOKING_FUEL);
    if (fuel == null) {
      return 0;
    }
    if (fuel.burnTime() instanceof net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt.Constant constant) {
      return constant.value();
    }
    // the rest of the times are in the data of the world, which the client does not have
    if (!(level instanceof net.minecraft.server.level.ServerLevel server)) {
      return CLIENT_TIME;
    }
    var context = net.minecraft.util.context.ContextMap.builder()
      .set(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_STATE, slimeknights.tconstruct.smeltery.TinkerSmeltery.searedHeater.get().defaultBlockState()).build();
    return fuel.burnTime().get(new net.minecraft.world.level.storage.loot.LootContext.Builder(new net.minecraft.world.level.storage.loot.LootParams(server, context, java.util.Map.of(), 0)).create(java.util.Optional.empty()), 0);
    *///?} elif >=1.21.2 {
    /*return level == null ? 0 : level.fuelValues().burnDuration(new net.minecraft.world.item.ItemStack(item));
    *///?} else {
    Integer burnTime = FuelRegistry.INSTANCE.get(item);
    return burnTime == null ? 0 : burnTime;
    //?}
  }
}
