package slimeknights.tconstruct.tools.client;

//? if <1.21.9 {
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;

import java.util.Objects;
//?}
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
//? if <26.1
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.definition.module.aoe.AreaOfEffectIterator;
import slimeknights.tconstruct.library.tools.definition.module.aoe.AreaOfEffectIterator.AOEMatchType;
import slimeknights.tconstruct.library.tools.definition.module.mining.IsEffectiveToolHook;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.BlockSideHitListener;

import java.util.Iterator;

/** Shows which other blocks a tool will break along with the targeted one */
public class ToolRenderEvents {
  /** Maximum number of blocks from the iterator to render */
  private static final int MAX_BLOCKS = 60;
  //? if <1.21.9 {
  /** True while drawing the outline of the extra blocks */
  private static boolean highlighting = false;
  //?}

  /** Registers the event listeners */
  public static void init() {
    // Fabric API has no events for this on 1.21.9, so LevelRendererMixin calls the methods since then
    //? if <1.21.9 {
    WorldRenderEvents.BLOCK_OUTLINE.register((context, outline) -> {
      // the event also runs for each outline that we draw
      if (!highlighting) {
        highlighting = true;
        try {
          renderBlockHighlights(context.worldRenderer(), Objects.requireNonNull(context.matrixStack()));
        } finally {
          highlighting = false;
        }
      }
      return true;
    });
    // right after vanilla draws the damage of the main block
    WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> renderBlockDamageProgress(context.worldRenderer(), Objects.requireNonNull(context.matrixStack())));
    //?}
  }

  /**
   * Renders the outline on the extra blocks
   *
   * @param worldRender  Renderer of the world
   * @param matrices     Transformations of the world being rendered
   */
  public static void renderBlockHighlights(LevelRenderer worldRender, PoseStack matrices/*? if >=26.2 {*//*, net.minecraft.client.renderer.SubmitNodeCollector collector*//*?}*/) {
    Level world = Minecraft.getInstance().level;
    Player player = Minecraft.getInstance().player;
    if (world == null || player == null) {
      return;
    }
    // must have the right tags
    ItemStack stack = player.getMainHandItem();
    if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)) {
      return;
    }
    // must be targeting a block
    HitResult result = Minecraft.getInstance().hitResult;
    if (result == null || result.getType() != Type.BLOCK) {
      return;
    }
    // must not be broken, must be right interface
    ToolStack tool = ToolStack.from(stack);
    if (tool.isBroken()) {
      return;
    }
    BlockHitResult blockTrace = (BlockHitResult)result;
    BlockPos origin = blockTrace.getBlockPos();
    BlockState state = world.getBlockState(origin);
    AOEMatchType matchType = AOEMatchType.BREAKING;
    // if we have any modifier that has an AOE interaction, make our match type more liberal
    if (tool.getModifiers().has(TinkerTags.Modifiers.AOE_INTERACTION)) {
      matchType = AOEMatchType.DISPLAY;
    } else if (!IsEffectiveToolHook.isEffective(tool, state)) {
      return;
    }
    UseOnContext context = new UseOnContext(world, player, InteractionHand.MAIN_HAND, stack, blockTrace);
    Iterator<BlockPos> extraBlocks = tool.getHook(ToolHooks.AOE_ITERATOR).getBlocks(tool, context, state, matchType).iterator();
    if (!extraBlocks.hasNext()) {
      return;
    }

    // set up renderer
    //? if <26.2 {
    MultiBufferSource.BufferSource buffers = worldRender.renderBuffers.bufferSource();
    VertexConsumer vertexBuilder = buffers.getBuffer(RenderType.lines());
    //?}
    matrices.pushPose();

    // start drawing
    Camera renderInfo = Minecraft.getInstance().gameRenderer.getMainCamera();
    Entity viewEntity = renderInfo.getEntity();
    Vec3 vector3d = renderInfo.getPosition();
    double x = vector3d.x();
    double y = vector3d.y();
    double z = vector3d.z();
    int rendered = 0;
    do {
      BlockPos pos = extraBlocks.next();
      if (world.getWorldBorder().isWithinBounds(pos)) {
        rendered++;
        //? if >=26.2 {
        /*matrices.pushPose();
        matrices.translate(pos.getX() - x, pos.getY() - y, pos.getZ() - z);
        collector.submitShapeOutline(matrices, world.getBlockState(pos).getShape(world, pos, net.minecraft.world.phys.shapes.CollisionContext.of(viewEntity)), RenderType.lines(), net.minecraft.util.ARGB.color(102, 0xFF000000), Minecraft.getInstance().getWindow().getAppropriateLineWidth(), false);
        matrices.popPose();
        *///?} elif >=1.21.9 {
        /*net.minecraft.client.renderer.ShapeRenderer.renderShape(matrices, vertexBuilder, world.getBlockState(pos).getShape(world, pos, net.minecraft.world.phys.shapes.CollisionContext.of(viewEntity)), pos.getX() - x, pos.getY() - y, pos.getZ() - z, net.minecraft.util.ARGB.color(102, 0xFF000000)/^? if >=1.21.11 {^//^, Minecraft.getInstance().getWindow().getAppropriateLineWidth()^//^?}^/);
        *///?} else {
        worldRender.renderHitOutline(matrices, vertexBuilder, viewEntity, x, y, z, pos, world.getBlockState(pos)/*? if >=1.21.2 {*//*, net.minecraft.util.ARGB.color(102, 0xFF000000)*//*?}*/);
        //?}
      }
    } while(rendered < MAX_BLOCKS && extraBlocks.hasNext());
    matrices.popPose();
    //? if <26.2
    buffers.endBatch();
  }

  /** Renders the block damage process on the extra blocks */
  public static void renderBlockDamageProgress(LevelRenderer worldRender, PoseStack matrices/*? if >=26.1 {*//*, net.minecraft.client.renderer.SubmitNodeCollector collector*//*?}*/) {

    // validate required variables are set
    MultiPlayerGameMode controller = Minecraft.getInstance().gameMode;
    if (controller == null || !controller.isDestroying()) {
      return;
    }
    Level world = Minecraft.getInstance().level;
    Player player = Minecraft.getInstance().player;
    if (world == null || player == null || Minecraft.getInstance().getCameraEntity() == null) {
      return;
    }
    // must have the right tags
    ItemStack stack = player.getMainHandItem();
    if (stack.isEmpty() || !stack.is(TinkerTags.Items.HARVEST)) {
      return;
    }
    // must be targeting a block
    HitResult result = Minecraft.getInstance().hitResult;
    if (result == null || result.getType() != Type.BLOCK) {
      return;
    }
    // must not be broken, must be right interface
    ToolStack tool = ToolStack.from(stack);
    if (tool.isBroken()) {
      return;
    }
    // find breaking progress
    BlockHitResult blockTrace = (BlockHitResult)result;
    BlockPos target = blockTrace.getBlockPos();
    BlockDestructionProgress progress = null;
    //? if >=26.2 {
    /*java.util.SortedSet<BlockDestructionProgress> progresses = Minecraft.getInstance().level.destructionProgress().get(target.asLong());
    if (progresses != null && !progresses.isEmpty()) {
      progress = progresses.last();
    }
    *///?} else {
    for (Int2ObjectMap.Entry<BlockDestructionProgress> entry : Minecraft.getInstance().levelRenderer.destroyingBlocks.int2ObjectEntrySet()) {
      if (entry.getValue().getPos().equals(target)) {
        progress = entry.getValue();
        break;
      }
    }
    //?}
    if (progress == null) {
      return;
    }
    // determine extra blocks to highlight
    BlockState state = world.getBlockState(target);
    // must not be broken, and the tool definition must be effective
    if (!IsEffectiveToolHook.isEffective(tool, state)) {
      return;
    }
    UseOnContext context = new UseOnContext(world, player, InteractionHand.MAIN_HAND, stack, blockTrace.withDirection(BlockSideHitListener.getSideHit(player)));
    Iterator<BlockPos> extraBlocks = tool.getHook(ToolHooks.AOE_ITERATOR).getBlocks(tool, context, state, AreaOfEffectIterator.AOEMatchType.BREAKING).iterator();
    if (!extraBlocks.hasNext()) {
      return;
    }

    // set up buffers
    matrices.pushPose();
    //? if <26.1 {
    MultiBufferSource.BufferSource vertices = worldRender.renderBuffers.crumblingBufferSource();
    VertexConsumer vertexBuilder = vertices.getBuffer(ModelBakery.DESTROY_TYPES.get(progress.getProgress()));
    //?}

    // finally, render the blocks
    Camera renderInfo = Minecraft.getInstance().gameRenderer.getMainCamera();
    double x = renderInfo.getPosition().x;
    double y = renderInfo.getPosition().y;
    double z = renderInfo.getPosition().z;
    //? if <26.1
    BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
    int rendered = 0;
    do {
      BlockPos pos = extraBlocks.next();
      matrices.pushPose();
      matrices.translate(pos.getX() - x, pos.getY() - y, pos.getZ() - z);
      //? if <26.1
      PoseStack.Pose entry = matrices.last();
      //? if >=26.1 {
      /*BlockState extra = world.getBlockState(pos);
      if (extra.getRenderShape() == net.minecraft.world.level.block.RenderShape.MODEL) {
        /^? if >=26.2 {^/
        /^java.util.List<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart> parts = new java.util.ArrayList<>();
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(extra).collectParts(net.minecraft.util.RandomSource.create(extra.getSeed(pos)), parts);
        collector.submitBreakingBlockModel(matrices, parts, progress.getProgress()/^¹? if >=26.3 {¹^//^¹, true¹^//^¹?}¹^/);
        ^//^?} else {^/
        collector.submitBreakingBlockModel(matrices, Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(extra), extra.getSeed(pos), progress.getProgress());
        /^?}^/
      }
      *///?} elif >=1.20.5 {
      VertexConsumer blockBuilder = new SheetedDecalTextureGenerator(vertexBuilder, entry, 1);
      //?} else {
      /*VertexConsumer blockBuilder = new SheetedDecalTextureGenerator(vertexBuilder, entry.pose(), entry.normal()/^? if >=1.19.3 {^/, 1/^?}^/);
      *///?}
      //? if <26.1
      dispatcher.renderBreakingTexture(world.getBlockState(pos), pos, world, matrices, blockBuilder);
      matrices.popPose();
      rendered++;
    } while (rendered < MAX_BLOCKS && extraBlocks.hasNext());
    // finish rendering
    matrices.popPose();
    //? if <26.1
    vertices.endBatch();
  }
}
