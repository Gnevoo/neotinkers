package slimeknights.tconstruct.smeltery.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import slimeknights.mantle.client.render.DirectBlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import slimeknights.mantle.client.render.FluidCuboid;
import slimeknights.mantle.client.render.FluidRenderer;
import slimeknights.mantle.client.render.MantleRenderTypes;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.tconstruct.smeltery.block.entity.GaugeBlockEntity;

import java.util.List;

/** Renderer for the obisidian gauge block */
public class GaugeBlockEntityRenderer implements DirectBlockEntityRenderer<GaugeBlockEntity> {
  public GaugeBlockEntityRenderer(Context context) {}

  @Override
  public void render(GaugeBlockEntity tile, float pPartialTick, PoseStack matrices, MultiBufferSource buffer, int light, int pPackedOverlay/*? if >=1.21.5 {*//*, net.minecraft.world.phys.Vec3 cameraPosition*//*?}*/) {
    List<FluidCuboid> fluids = FluidCuboid.REGISTRY.get(tile.getBlockState(), List.of());
    if (!fluids.isEmpty()) {
      // gauge has no tank of its own, renders the fluid of the neighbor it points to
      FluidStack fluid = FluidTransferHelper.getDrainable(tile.getTank(), null);
      if (!fluid.isEmpty()) {
        FluidRenderer.renderCuboids(matrices, buffer.getBuffer(MantleRenderTypes.FLUID), fluids, fluid, light);
      }
    }
  }
}
