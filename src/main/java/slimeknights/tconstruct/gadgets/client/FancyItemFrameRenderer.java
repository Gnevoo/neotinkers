package slimeknights.tconstruct.gadgets.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.gadgets.entity.FancyItemFrameEntity;
import slimeknights.tconstruct.gadgets.entity.FrameType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class FancyItemFrameRenderer<T extends FancyItemFrameEntity> extends /*? if <1.17 {*//*net.minecraft.client.renderer.entity.EntityRenderer*//*?} else {*/ItemFrameRenderer/*?}*/<T> {
  public static final Map<FrameType, ResourceLocation> LOCATIONS_MODEL = new EnumMap<>(FrameType.class);
  public static final Map<FrameType, ResourceLocation> LOCATIONS_MODEL_MAP = new EnumMap<>(FrameType.class);
  static {
    for (FrameType type : FrameType.values()) {
      String name = type == FrameType.REVERSED_GOLD ? FrameType.GOLD.getSerializedName() : type.getSerializedName();
      LOCATIONS_MODEL.put(type, TConstruct.getResource("block/frame/" + name));
      LOCATIONS_MODEL_MAP.put(type, TConstruct.getResource("block/frame/" + name + "_map"));
    }
  }

  /**
   * Gets the extra frame models that need loading, so the client can add them through {@code ModelLoadingPlugin}
   * @return  Model ids to load
   */
  public static List<ResourceLocation> getModels() {
    List<ResourceLocation> models = new ArrayList<>(LOCATIONS_MODEL.values());
    models.addAll(LOCATIONS_MODEL_MAP.values());
    return models;
  }

  //? if <1.17 {
  /*// the renderer of the game only took its own frame
  private final net.minecraft.client.renderer.entity.ItemRenderer itemRenderer;

  public FancyItemFrameRenderer(EntityRendererProvider.Context context) {
    super(context);
    this.itemRenderer = context.getItemRenderer();
  }

  @Override
  public ResourceLocation getTextureLocation(T frame) {
    return net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS;
  }

  @Override
  public Vec3 getRenderOffset(T frame, float partialTicks) {
    return new Vec3(frame.getDirection().getStepX() * 0.3F, -0.25, frame.getDirection().getStepZ() * 0.3F);
  }

  // Only frames with a renamed item show a name, while looking at them
  @Override
  protected boolean shouldShowName(T frame) {
    if (!net.minecraft.client.Minecraft.renderNames() || !frame.getItem().hasCustomHoverName() || this.entityRenderDispatcher.crosshairPickEntity != frame) {
      return false;
    }
    float distance = frame.isDiscrete() ? 32.0F : 64.0F;
    return this.entityRenderDispatcher.distanceToSqr(frame) < distance * distance;
  }

  @Override
  protected void renderNameTag(T frame, net.minecraft.network.chat.Component name, PoseStack matrices, MultiBufferSource buffer, int light) {
    super.renderNameTag(frame, frame.getItem().getHoverName(), matrices, buffer, light);
  }
  *///?} else {
  public FancyItemFrameRenderer(EntityRendererProvider.Context context) {
    super(context);
  }
  //?}

  @Override
  protected int getBlockLightLevel(T frame, BlockPos pPos) {
    int baseLight = super.getBlockLightLevel(frame, pPos);
    return frame.getFrameType() == FrameType.MANYULLYN ? Math.max(7, baseLight) : baseLight;
  }

  //? if >=1.21.9 {
  /*private net.minecraft.client.renderer.SubmitNodeCollector currentCollector;
  private net.minecraft.client.renderer.state.CameraRenderState currentCamera;

  @Override
  public void submit(net.minecraft.client.renderer.entity.state.ItemFrameRenderState state, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
    currentCollector = collector;
    currentCamera = camera;
    slimeknights.mantle.client.render.SubmitBufferSource bufferIn = new slimeknights.mantle.client.render.SubmitBufferSource(collector);
    renderFrame(state, matrices, bufferIn, state.lightCoords);
    bufferIn.submit();
    currentCollector = null;
    currentCamera = null;
  }
  *///?}

  //? if >=1.21.2 {
  /*/^* State that keeps the frame ^/
  private static class State extends net.minecraft.client.renderer.entity.state.ItemFrameRenderState {
    private FancyItemFrameEntity frame;
  }

  @Override
  public net.minecraft.client.renderer.entity.state.ItemFrameRenderState createRenderState() {
    return new State();
  }

  @Override
  public void extractRenderState(T frame, net.minecraft.client.renderer.entity.state.ItemFrameRenderState state, float partialTicks) {
    super.extractRenderState(frame, state, partialTicks);
    ((State) state).frame = frame;
  }
  *///?}

  //? if >=1.21.9 {
  /*private void renderFrame(net.minecraft.client.renderer.entity.state.ItemFrameRenderState state, PoseStack matrices, MultiBufferSource bufferIn, int packedLight) {
    FancyItemFrameEntity frame = ((State) state).frame;
  *///?} elif >=1.21.2 {
  /*@Override
  public void render(net.minecraft.client.renderer.entity.state.ItemFrameRenderState state, PoseStack matrices, MultiBufferSource bufferIn, int packedLight) {
    FancyItemFrameEntity frame = ((State) state).frame;
  *///?} else {
  @Override
  public void render(T frame, float entityYaw, float partialTicks, PoseStack matrices, MultiBufferSource bufferIn, int packedLight) {
  //?}
    FrameType frameType = frame.getFrameType();

    // base entity rendering logic, since calling super gives us the item frame renderer that we are replacing
    //? if >=1.21.9 {
    /*if (state.nameTag != null) {
      this.submitNameTag(state, matrices, currentCollector, currentCamera);
    }
    *///?} elif >=1.21.2 {
    /*if (state.nameTag != null) {
      this.renderNameTag(state, state.nameTag, matrices, bufferIn, packedLight);
    }
    *///?} else {
    if (this.shouldShowName(frame)) {
      this.renderNameTag(frame, frame.getDisplayName(), matrices, bufferIn, packedLight/*? if >=1.20.5 {*/, partialTicks/*?}*/);
    }
    //?}

    // orient the renderer
    matrices.pushPose();
    Direction facing = frame.getDirection();
    Vec3 offset = this.getRenderOffset(/*? if >=1.21.2 {*//*state*//*?} else {*/frame, partialTicks/*?}*/);
    matrices.translate(facing.getStepX() * 0.46875D - offset.x(), facing.getStepY() * 0.46875D - offset.y(), facing.getStepZ() * 0.46875D - offset.z());
    matrices.mulPose(Axis.XP.rotationDegrees(frame.getXRot()));
    matrices.mulPose(Axis.YP.rotationDegrees(180.0F - frame.getYRot()));

    // render the frame
    ItemStack stack = frame.getItem();
    boolean isMap = !stack.isEmpty() && stack.getItem() instanceof MapItem;
    // clear does not render the frame if filled
    boolean frameVisible = !frame.isInvisible() && (frameType != FrameType.CLEAR || stack.isEmpty());
    if (frameVisible) {
      matrices.pushPose();
      matrices.translate(-0.5D, -0.5D, -0.5D);
      //? if >=26.1 {
      /*List<net.minecraft.client.renderer.block.model.BlockModelPart> parts = new ArrayList<>();
      Minecraft.getInstance().getModelManager().getModel(slimeknights.tconstruct.gadgets.GadgetClientEvents.FRAME_MODEL_KEYS.get(isMap ? LOCATIONS_MODEL_MAP.get(frameType) : LOCATIONS_MODEL.get(frameType)))
        .collectParts(net.minecraft.util.RandomSource.create(42), parts);
      currentCollector.submitBlockModel(matrices, Sheets.cutoutBlockSheet(), parts, new int[0], packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor);
      *///?} elif >=1.21.5 {
      /*net.minecraft.client.renderer.block.ModelBlockRenderer.renderModel(
        matrices.last(), bufferIn.getBuffer(Sheets.cutoutBlockSheet()),
        blockRenderer.getBlockModelShaper().getModelManager().getModel(slimeknights.tconstruct.gadgets.GadgetClientEvents.FRAME_MODEL_KEYS.get(isMap ? LOCATIONS_MODEL_MAP.get(frameType) : LOCATIONS_MODEL.get(frameType))),
        1.0F, 1.0F, 1.0F, packedLight, OverlayTexture.NO_OVERLAY);
      *///?} elif <1.19.4 {
      /*// the frame models are extra models without an inventory variant, so fetch them by their resource location
      /^? if <1.19 {^//^net.minecraft.client.Minecraft.getInstance().getBlockRenderer()^//^?} else {^/blockRenderer/^?}^/.getModelRenderer().renderModel(
        matrices.last(), bufferIn.getBuffer(Sheets.cutoutBlockSheet()), null,
        net.fabricmc.fabric.api.client.model.BakedModelManagerHelper.getModel(/^? if <1.19 {^//^net.minecraft.client.Minecraft.getInstance().getBlockRenderer()^//^?} else {^/blockRenderer/^?}^/.getBlockModelShaper().getModelManager(), isMap ? LOCATIONS_MODEL_MAP.get(frameType) : LOCATIONS_MODEL.get(frameType)),
        1.0F, 1.0F, 1.0F, packedLight, OverlayTexture.NO_OVERLAY);
      *///?} else {
      blockRenderer.getModelRenderer().renderModel(
        matrices.last(), bufferIn.getBuffer(Sheets.cutoutBlockSheet()), null,
        blockRenderer.getBlockModelShaper().getModelManager().getModel(isMap ? LOCATIONS_MODEL_MAP.get(frameType) : LOCATIONS_MODEL.get(frameType)),
        1.0F, 1.0F, 1.0F, packedLight, OverlayTexture.NO_OVERLAY);
      //?}
      matrices.popPose();
    }

    // render the item
    if (!stack.isEmpty()) {
      // if no frame, offset the item farther back
      matrices.translate(0.0D, 0.0D, 0.4375D);

      // determine rotation for the item inside
      MapItemSavedData mapdata = null;
      if (isMap) {
        mapdata = MapItem.getSavedData(stack, frame.level());
      }
      int frameRotation = frame.getRotation();
      // for diamond, render the timer as a partial rotation
      if (frameType.hasMoreRotations()) {
        int rotation = mapdata != null ? (frameRotation + 2) % 4 * 4 : frameRotation;
        matrices.mulPose(Axis.ZP.rotationDegrees(rotation * 360f / 16f));
      } else {
        int rotation = mapdata != null ? (frameRotation + 2) % 4 * 2 : frameRotation;
        matrices.mulPose(Axis.ZP.rotationDegrees(rotation * 360f / 8f));
      }
      if (mapdata != null) {
        matrices.scale(0.0078125F, 0.0078125F, 0.0078125F);
        matrices.translate(-64.0D, -64.0D, -1.0D);
        int light = frameType == FrameType.MANYULLYN ? 0x00F000F0 : packedLight;
        MapId mapId = stack.get(DataComponents.MAP_ID);
        assert mapId != null;
        //? if >=1.21.9 {
        /*Minecraft.getInstance().getMapRenderer()./^? if >=26.4 {^//^submit^//^?} else {^/render/^?}^/(state.mapRenderState, matrices, currentCollector, true, light);
        *///?} elif >=1.21.2 {
        /*Minecraft.getInstance().getMapRenderer()./^? if >=26.4 {^//^submit^//^?} else {^/render/^?}^/(state.mapRenderState, matrices, bufferIn, true, light);
        *///?} else if >=1.20.5 {
        Minecraft.getInstance().gameRenderer.getMapRenderer().render(matrices, bufferIn, mapId, mapdata, true, light);
        //?} else {
        /*Minecraft.getInstance().gameRenderer.getMapRenderer().render(matrices, bufferIn, /^? if >=1.17 {^/mapId.id(), /^?}^/mapdata, true, light);
        *///?}
      } else {
        float scale = frameType == FrameType.CLEAR ? 0.75f : 0.5f;
        matrices.scale(scale, scale, scale);
        int light = frameType == FrameType.MANYULLYN ? 0x00F000F0 : packedLight;
        //? if <1.19.4 {
        /*// renderStatic has no level on this version
        this.itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, matrices, bufferIn, frame.getId());
        *///?} elif >=1.21.9 {
        /*slimeknights.mantle.client.render.SubmitBufferSource.renderItem(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, matrices, bufferIn, frame.level(), frame.getId());
        *///?} else {
        /*? if >=1.21.4 {*//*Minecraft.getInstance().getItemRenderer()*//*?} else {*/this.itemRenderer/*?}*/.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, matrices, bufferIn, frame.level(), frame.getId());
        //?}
      }
    }

    matrices.popPose();
  }
}
