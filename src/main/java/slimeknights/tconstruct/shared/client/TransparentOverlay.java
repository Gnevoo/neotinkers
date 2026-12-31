package slimeknights.tconstruct.shared.client;

//? if <1.21.5
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
//? if <1.21.5
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import org.joml.Matrix4f;
import slimeknights.tconstruct.common.TinkerTags;

/**
 * Renders the screen overlay of blocks in {@link TinkerTags.Blocks#TRANSPARENT_OVERLAY}, which tint the screen while the player's view is inside them.
 * Replaces the vanilla texture overlay for those blocks.
 */
public final class TransparentOverlay {
  private TransparentOverlay() {}

  //? if >=26.2 {
  /*/^* Hands over the overlay of the block blocking the player's view, called when vanilla would draw its own. True if vanilla must not draw ^/
  public static boolean submit(net.minecraft.client.renderer.SubmitNodeCollector collector, PoseStack poseStack) {
    Minecraft minecraft = Minecraft.getInstance();
    Player player = minecraft.player;
    if (player == null) {
      return false;
    }
    BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    for (int i = 0; i < 8; i++) {
      pos.set(
        player.getX() + ((i >> 0) % 2 - 0.5F) * player.getBbWidth() * 0.8F,
        player.getEyeY() + ((i >> 1) % 2 - 0.5F) * 0.1F * player.getScale(),
        player.getZ() + ((i >> 2) % 2 - 0.5F) * player.getBbWidth() * 0.8F);
      BlockState state = player.level().getBlockState(pos);
      if (state.getRenderShape() != net.minecraft.world.level.block.RenderShape.INVISIBLE && isViewBlocking(state, player, pos)) {
        slimeknights.mantle.client.render.SubmitBufferSource buffers = new slimeknights.mantle.client.render.SubmitBufferSource(collector);
        boolean rendered = render(minecraft, state, player, poseStack, buffers);
        buffers.submit();
        return rendered;
      }
    }
    return false;
  }
  *///?}

  /** Checks if the block blocks the view of a player standing in it */
  private static boolean isViewBlocking(BlockState state, Player player, BlockPos pos) {
    return state.isViewBlocking(player.level(), pos/*? if >=26.3 {*//*, AABB.ofSize(player.getEyePosition(), 0.1, 0.1, 0.1)*//*?}*/);
  }

  /**
   * Renders the overlay of the block blocking the player's view, if it uses the transparent overlay
   * @param minecraft  Minecraft instance
   * @param state      State of the block blocking the view
   * @param player     Player to render for
   * @param poseStack  Screen pose stack
   * @return  True if the block uses this overlay, meaning the vanilla overlay must not draw
   */
  public static boolean render(Minecraft minecraft, BlockState state, Player player, PoseStack poseStack/*? if >=1.21.5 {*//*, net.minecraft.client.renderer.MultiBufferSource buffers*//*?}*/) {
    if (!state.is(TinkerTags.Blocks.TRANSPARENT_OVERLAY)) {
      return false;
    }
    Level level = minecraft.level;
    if (level != null) {
      // locate the blocking block, using the same sample points as the vanilla view blocking lookup
      BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
      for (int i = 0; i < 8; i++) {
        mutablePos.set(
          player.getX() + ((i >> 0) % 2 - 0.5F) * player.getBbWidth() * 0.8F,
          player.getEyeY() + ((i >> 1) % 2 - 0.5F) * 0.1F * player.getScale(),
          player.getZ() + ((i >> 2) % 2 - 0.5F) * player.getBbWidth() * 0.8F);
        if (state == level.getBlockState(mutablePos) && isViewBlocking(state, player, mutablePos)) {
          renderOverlay(minecraft, level, state, mutablePos.immutable(), player, poseStack/*? if >=1.21.5 {*//*, buffers*//*?}*/);
          break;
        }
      }
    }
    return true;
  }

  /** Draws the overlay quad for the block at the given position, if the player collides with it */
  private static void renderOverlay(Minecraft minecraft, Level level, BlockState state, BlockPos pos, Player player, PoseStack poseStack/*? if >=1.21.5 {*//*, net.minecraft.client.renderer.MultiBufferSource buffers*//*?}*/) {
    float width = player.getBbWidth() * 0.8F;
    // check collision of the block again, for non-full blocks
    if (!Shapes.joinIsNotEmpty(state.getShape(level, pos).move(pos.getX(), pos.getY(), pos.getZ()), Shapes.create(/*? if <1.17 {*//*AABB.ofSize(width, 1.0E-6D, width).move(player.getEyePosition(1.0F))*//*?} else {*/AABB.ofSize(player.getEyePosition(1.0F), width, 1.0E-6D, width)/*?}*/), BooleanOp.AND)) {
      return;
    }

    TextureAtlasSprite texture = minecraft.getBlockRenderer().getBlockModelShaper().getParticleIcon(state);
    //? if <1.21.5 {
    RenderSystem.setShaderTexture(0, texture.atlasLocation());
    // position and texture only, the color is passed through the shader color below
    RenderSystem.setShader(GameRenderer::getPositionTexShader);
    //?}

    // brightness of the water overlay, with blending for the translucent texture
    BlockPos eyePos = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
    float brightness = /*? if <1.19 {*//*level.dimensionType().brightness(level.getMaxLocalRawBrightness(eyePos))*//*?} else {*/LightTexture.getBrightness(level.dimensionType(), level.getMaxLocalRawBrightness(eyePos))/*?}*/;
    //? if <1.21.5 {
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
    RenderSystem.setShaderColor(brightness, brightness, brightness, 1.0f);
    //?}

    // draw the quad
    float u0 = texture.getU0();
    float u1 = texture.getU1();
    float v0 = texture.getV0();
    float v1 = texture.getV1();
    Matrix4f matrix = poseStack.last().pose();
    //? if >=1.21.5 {
    /*int color = net.minecraft.util.ARGB.colorFromFloat(1, brightness, brightness, brightness);
    com.mojang.blaze3d.vertex.VertexConsumer buffer = buffers.getBuffer(net.minecraft.client.renderer.RenderType.blockScreenEffect(texture.atlasLocation()));
    buffer.addVertex(matrix, -1, -1, -0.5f).setUv(u1, v1).setColor(color);
    buffer.addVertex(matrix, 1, -1, -0.5f).setUv(u0, v1).setColor(color);
    buffer.addVertex(matrix, 1, 1, -0.5f).setUv(u0, v0).setColor(color);
    buffer.addVertex(matrix, -1, 1, -0.5f).setUv(u1, v0).setColor(color);
    *///?} else {
    //? if >=1.21 {
    BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
    //?} else {
    /*BufferBuilder buffer = Tesselator.getInstance().getBuilder();
    buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
    *///?}
    //? if >=1.21 {
    buffer.addVertex(matrix, -1, -1, -0.5f).setUv(u1, v1);
    buffer.addVertex(matrix, 1, -1, -0.5f).setUv(u0, v1);
    buffer.addVertex(matrix, 1, 1, -0.5f).setUv(u0, v0);
    buffer.addVertex(matrix, -1, 1, -0.5f).setUv(u1, v0);
    //?} else {
    /*buffer.vertex(matrix, -1, -1, -0.5f).uv(u1, v1).endVertex();
    buffer.vertex(matrix, 1, -1, -0.5f).uv(u0, v1).endVertex();
    buffer.vertex(matrix, 1, 1, -0.5f).uv(u0, v0).endVertex();
    buffer.vertex(matrix, -1, 1, -0.5f).uv(u1, v0).endVertex();
    *///?}
    //? if >=1.21 {
    BufferUploader.drawWithShader(buffer.buildOrThrow());
    //?} else {
    /*BufferUploader.drawWithShader(buffer.end());
    *///?}
    RenderSystem.disableBlend();
    //?}
  }
}
