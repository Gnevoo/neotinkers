package slimeknights.tconstruct.library.utils;

import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.world.level.ItemLike;
//? if <26.3
import net.minecraft.world.level.block.ComposterBlock;
//? if >=26.3
//import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Sets what an item does in vanilla blocks, which is part of the item since Minecraft 26.3 */
public final class ItemDefaults {
  private ItemDefaults() {}

  /** Lets the item be used in the composter, with the chance to raise the level */
  public static void setCompostable(ItemLike item, float chance) {
    //? if >=26.3 {
    /*int percent = Math.round(chance * 100);
    var key = switch (percent) {
      case 50 -> ContextIntProviders.COMPOSTABLE_LOW_MEDIUM;
      case 65 -> ContextIntProviders.COMPOSTABLE_MEDIUM;
      case 85 -> ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH;
      case 100 -> ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE;
      // the others are in our data
      default -> net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.CONTEXT_INT_PROVIDER, slimeknights.tconstruct.TConstruct.getResource("compostable/" + percent));
    };
    net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(context -> context.modify(item.asItem(), builder ->
      builder.set(net.minecraft.core.component.DataComponents.COMPOSTABLE, new net.minecraft.world.item.component.Compostable(key))));
    *///?} else
    ComposterBlock.COMPOSTABLES.put(item.asItem(), chance);
  }

  /** Lets the item burn in furnaces for the given ticks */
  public static void setFuel(ItemLike item, int burnTime) {
    //? if >=26.3 {
    /*net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(context -> context.modify(item.asItem(), builder ->
      builder.set(net.minecraft.core.component.DataComponents.COOKING_FUEL, new net.minecraft.world.item.component.CookingFuel(
        new net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt.Constant(burnTime),
        net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat.fromKey(net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER)))));
    *///?} else
    FuelRegistry.INSTANCE.add(item, burnTime);
  }
}
