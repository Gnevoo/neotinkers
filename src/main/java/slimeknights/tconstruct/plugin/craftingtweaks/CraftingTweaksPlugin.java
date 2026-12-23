package slimeknights.tconstruct.plugin.craftingtweaks;

import net.blay09.mods.craftingtweaks.api.CraftingTweaksAPI;

/** Adds the buttons to rotate, balance and clear the grid of the crafting station */
public class CraftingTweaksPlugin {

  public static void init() {
    CraftingTweaksAPI.registerCraftingGridProvider(new TinkersCraftingGridProvider());
  }

}
