package slimeknights.tconstruct.client;

import net.fabricmc.api.ClientModInitializer;
import slimeknights.mantle.client.network.ClientNetwork;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.fluids.FluidClientEvents;
import slimeknights.tconstruct.gadgets.GadgetClientEvents;
import slimeknights.tconstruct.shared.CommonsClientEvents;
import slimeknights.tconstruct.shared.TinkerClient;
import slimeknights.tconstruct.smeltery.SmelteryClientEvents;
import slimeknights.tconstruct.tables.TableClientEvents;
import slimeknights.tconstruct.tools.ToolClientEvents;
import slimeknights.tconstruct.tools.client.ModifierClientEvents;
import slimeknights.tconstruct.world.WorldClientEvents;

/**
 * Entry point of Tinkers' Construct on the client
 */
public class TConstructClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ClientNetwork.registerReceivers(TinkerNetwork.getInstance());
    TinkerClient.init();
    CommonsClientEvents.init();
    FluidClientEvents.init();
    GadgetClientEvents.init();
    WorldClientEvents.init();
    TableClientEvents.init();
    ToolClientEvents.init();
    ModifierClientEvents.init();
    SmelteryClientEvents.init();
  }
}
