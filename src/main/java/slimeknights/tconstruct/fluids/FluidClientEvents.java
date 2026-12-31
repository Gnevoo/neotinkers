package slimeknights.tconstruct.fluids;

import slimeknights.tconstruct.fluids.client.PotionFluidRenderHandler;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
//? if >=1.21.6 <26.1 {
/*import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
*///?} elif <1.21.6
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import slimeknights.mantle.client.model.geometry.GeometryLoaders;
import slimeknights.mantle.registration.object.FlowingFluidObject;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.model.FluidContainerModel;

/**
 * Client setup of Tinkers' fluids
 */
public class FluidClientEvents {
  /** Registers the fluid rendering, colors and models */
  public static void init() {
    setTranslucent(TinkerFluids.honey);
    // slime
    setTranslucent(TinkerFluids.earthSlime);
    setTranslucent(TinkerFluids.skySlime);
    setTranslucent(TinkerFluids.enderSlime);
    // molten
    setTranslucent(TinkerFluids.moltenDiamond);
    setTranslucent(TinkerFluids.moltenEmerald);
    setTranslucent(TinkerFluids.moltenGlass);
    setTranslucent(TinkerFluids.liquidSoul);
    setTranslucent(TinkerFluids.moltenSoulsteel);
    setTranslucent(TinkerFluids.moltenAmethyst);

    // tinted by the contents
    FluidVariantRendering.register(TinkerFluids.potion.get(), new PotionFluidRenderHandler());
    ColorProviderRegistry.ITEM.register((stack, index) -> {
      if (index > 0) {
        return -1;
      }
      PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
      return contents != null ? contents.getColor() : -1;
    }, TinkerFluids.potion.asItem());

    GeometryLoaders.register(TConstruct.getResource("fluid_container"), FluidContainerModel.LOADER);
  }

  /** Sets the still and flowing fluids of the object to render translucent */
  private static void setTranslucent(FlowingFluidObject<?> fluid) {
    //? if >=1.21.6 <26.1 {
    /*BlockRenderLayerMap.putFluids(net.minecraft.client.renderer.chunk.ChunkSectionLayer.TRANSLUCENT, fluid.getStill(), fluid.getFlowing());
    *///?} elif <1.21.6
    BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(), fluid.getStill(), fluid.getFlowing());
  }
}
