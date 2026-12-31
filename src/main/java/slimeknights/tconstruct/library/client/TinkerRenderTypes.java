package slimeknights.tconstruct.library.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.client.renderer.RenderType;
import slimeknights.mantle.client.render.MantleRenderTypes;
import slimeknights.tconstruct.TConstruct;

import java.util.OptionalDouble;

public /*? if >=1.21.5 {*//*abstract *//*?}*/class TinkerRenderTypes /*? if <1.21.11 {*/extends RenderType /*?}*/{
  //? if >=1.21.11 {
  /*private TinkerRenderTypes() {}
  *///?} elif >=1.21.5 {
  /*private TinkerRenderTypes(String name, int bufferSize, boolean affectsCrumbling, boolean sort, Runnable setupState, Runnable clearState) {
    super(name, bufferSize, affectsCrumbling, sort, setupState, clearState);
  }
  *///?} else {
  public TinkerRenderTypes(String name, VertexFormat format, Mode mode, int bufferSize, boolean affectsCrumbling, boolean sort, Runnable setupState, Runnable clearState) {
    super(name, format, mode, bufferSize, affectsCrumbling, sort, setupState, clearState);
  }
  //?}

  //? if >=1.21.5 {
  /*private static final com.mojang.blaze3d.pipeline.RenderPipeline ERROR_BLOCK_PIPELINE = net.minecraft.client.renderer.RenderPipelines.register(
    com.mojang.blaze3d.pipeline.RenderPipeline.builder(net.minecraft.client.renderer.RenderPipelines.LINES_SNIPPET)
      .withLocation(TConstruct.getResource("pipeline/error_block"))
      .withDepthTestFunction(com.mojang.blaze3d.platform.DepthTestFunction.NO_DEPTH_TEST)
      .build());
  *///?}

  /** Render type for the error block that is seen through everything, mostly based on {@link RenderType#LINES} */
  //? if >=1.21.11 {
  /*public static final RenderType ERROR_BLOCK = RenderType.create(
    TConstruct.resourceString("lines"),
    net.minecraft.client.renderer.rendertype.RenderSetup.builder(ERROR_BLOCK_PIPELINE)
      .setLayeringTransform(net.minecraft.client.renderer.rendertype.LayeringTransform.VIEW_OFFSET_Z_LAYERING)
      .setOutputTarget(net.minecraft.client.renderer.rendertype.OutputTarget.ITEM_ENTITY_TARGET)
      .createRenderSetup());
  *///?} elif >=1.21.5 {
  /*public static final RenderType ERROR_BLOCK = RenderType.create(
    TConstruct.resourceString("lines"), 1536, ERROR_BLOCK_PIPELINE,
    RenderType.CompositeState.builder()
                             .setLineState(new LineStateShard(OptionalDouble.empty()))
                             .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                             .setOutputState(ITEM_ENTITY_TARGET)
                             .createCompositeState(false));
  *///?} else {
  public static final RenderType ERROR_BLOCK = RenderType.create(
    TConstruct.resourceString("lines"), DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES, 256, false, false,
    RenderType.CompositeState.builder()
                             .setShaderState(RENDERTYPE_LINES_SHADER)
                             .setLineState(new LineStateShard(OptionalDouble.empty()))
                             .setLayeringState(VIEW_OFFSET_Z_LAYERING)
                             .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                             .setOutputState(ITEM_ENTITY_TARGET)
                             .setWriteMaskState(COLOR_DEPTH_WRITE)
                             .setCullState(NO_CULL)
                             .setDepthTestState(NO_DEPTH_TEST)
                             .createCompositeState(false));
  //?}

  /** Render type for fluids, like {@link slimeknights.mantle.client.render.MantleRenderTypes#FLUID}, but disables cull so both sides show */
  //? if >=1.21.2 {
  /*public static final RenderType SMELTERY_FLUID = RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS);
  *///?} else {
  public static final RenderType SMELTERY_FLUID = RenderType.create(
    TConstruct.resourceString("smeltery_fluid"), DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 256, false, true,
    CompositeState.builder()
                  .setLightmapState(LIGHTMAP)
                  .setShaderState(MantleRenderTypes.FLUID_SHADER)
                  .setTextureState(BLOCK_SHEET_MIPPED)
                  .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                  .setCullState(NO_CULL)
                  .createCompositeState(false));
  //?}
}
