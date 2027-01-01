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

  //? if >=26.4 {
  /*private static final net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant SEE_THROUGH_LINES = new net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant(
    "tconstruct_see_through", new com.mojang.renderpearl.api.pipeline.ColorTargetState(com.mojang.renderpearl.api.pipeline.BlendFunction.TRANSLUCENT),
    new com.mojang.renderpearl.api.pipeline.DepthStencilState(com.mojang.renderpearl.api.pipeline.CompareOp.ALWAYS_PASS, false), true);

  /^* Creates the pipeline of the error block. The game would test the depth in the stages of improved transparency, and a type without them crashes it ^/
  private static com.mojang.blaze3d.pipeline.RenderPipeline seeThroughLines(@javax.annotation.Nullable net.minecraft.client.renderer.oit.OitStage stage) {
    net.minecraft.client.renderer.RenderPipelines.LinesParameters parameters = new net.minecraft.client.renderer.RenderPipelines.LinesParameters(SEE_THROUGH_LINES, stage);
    if (stage == null) {
      return net.minecraft.client.renderer.RenderPipelines.lines(parameters);
    }
    return net.minecraft.client.renderer.RenderPipelines.dynamicPipeline(parameters, "tconstruct_see_through", key -> com.mojang.blaze3d.pipeline.RenderPipeline.builder(
        net.minecraft.client.renderer.RenderPipelines.MATRICES_FOG_SNIPPET,
        switch (stage) {
          case DEPTH_BOUNDS -> net.minecraft.client.renderer.RenderPipelines.OIT_DEPTH_BOUNDS_SNIPPET;
          case TRANSMITTANCE -> net.minecraft.client.renderer.RenderPipelines.OIT_TRANSMITTANCE_SNIPPET;
          case ACCUMULATE -> net.minecraft.client.renderer.RenderPipelines.OIT_ACCUMULATE_SNIPPET;
        })
      .withLocation(TConstruct.getResource("pipeline/error_block_" + stage.name().toLowerCase(java.util.Locale.ROOT)))
      .withVertexShader("core/rendertype_lines")
      .withFragmentShader("core/rendertype_lines")
      .withCull(false)
      .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
      .withPrimitiveTopology(com.mojang.renderpearl.api.pipeline.PrimitiveTopology.LINES)
      .withDepthStencilState(SEE_THROUGH_LINES.nonOitDepthStencilState())
      .build());
  }
  *///?} elif >=1.21.5 {
  /*private static final com.mojang.blaze3d.pipeline.RenderPipeline ERROR_BLOCK_PIPELINE = net.minecraft.client.renderer.RenderPipelines.register(
    com.mojang.blaze3d.pipeline.RenderPipeline.builder(net.minecraft.client.renderer.RenderPipelines.LINES_SNIPPET)
      .withLocation(TConstruct.getResource("pipeline/error_block"))
      /^? if >=26.3 {^//^.withColorTargetState(new com.mojang.renderpearl.api.pipeline.ColorTargetState(com.mojang.renderpearl.api.pipeline.BlendFunction.TRANSLUCENT))^//^?}^/
      .withDepthTestFunction(com.mojang.blaze3d.platform.DepthTestFunction.NO_DEPTH_TEST)
      .build());
  *///?}
  //? if >=26.3 && <26.4 {
  /*/^* With improved transparency on, drawing a translucent type without these crashes the game ^/
  private static final net.minecraft.client.renderer.oit.OitPipelineSet OIT_ERROR_BLOCK = net.minecraft.client.renderer.oit.OitPipelineSet.builder(
    "tconstruct_error_block", com.mojang.renderpearl.api.pipeline.RenderPipeline.builder(net.minecraft.client.renderer.RenderPipelines.OIT_LINES_SNIPPET)).withoutDepthTest().build();
  static {
    net.minecraft.client.renderer.RenderPipelines.register(OIT_ERROR_BLOCK.depthBoundsPipeline());
    net.minecraft.client.renderer.RenderPipelines.register(OIT_ERROR_BLOCK.transmittancePipeline());
    net.minecraft.client.renderer.RenderPipelines.register(OIT_ERROR_BLOCK.accumulatePipeline());
  }
  *///?}

  /** Render type for the error block that is seen through everything, mostly based on {@link RenderType#LINES} */
  //? if >=1.21.11 {
  /*public static final RenderType ERROR_BLOCK = RenderType.create(
    TConstruct.resourceString("lines"),
    net.minecraft.client.renderer.rendertype.RenderSetup./^? if >=26.4 {^//^builder(TinkerRenderTypes::seeThroughLines)^//^?} else {^/builder(ERROR_BLOCK_PIPELINE)/^?}^/
      /^? if >=26.3 && <26.4 {^//^.setOitPipelines(OIT_ERROR_BLOCK)^//^?}^/
      .setLayeringTransform(net.minecraft.client.renderer.rendertype.LayeringTransform.VIEW_OFFSET_Z_LAYERING)
      /^? if <26.3 {^/.setOutputTarget(net.minecraft.client.renderer.rendertype.OutputTarget.ITEM_ENTITY_TARGET)/^?}^/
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
