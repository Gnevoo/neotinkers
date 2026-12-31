package slimeknights.tconstruct.world.client;

import slimeknights.tconstruct.library.client.model.PerspectiveModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import lombok.RequiredArgsConstructor;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import slimeknights.tconstruct.smeltery.client.util.TintedVertexBuilder;

/**
 * Skull model instance for the sake of making a Slimeskull with a block item
 * Requires {@link net.minecraft.world.inventory.InventoryMenu#BLOCK_ATLAS} as the texture for the skull.
 **/
//? if <1.21.2
@RequiredArgsConstructor
public class BlockModelSkullRenderer extends SkullModelBase/*? if >=1.21.2 {*//* implements CustomSkullModel*//*?}*/ {
  //? if <26.1
  private final ItemRenderer itemRenderer;
  private final BakedModel model;
  private final ItemStack stack;
  private float yRot = 0;
  private float xRot = 0;

  public BlockModelSkullRenderer(/*? if <26.1 {*/ItemRenderer itemRenderer, /*?}*/ItemStack stack) {
    //? if >=1.21.2 {
    /*super(new net.minecraft.client.model.geom.ModelPart(java.util.List.of(), java.util.Map.of()));
    /^? if <26.1 {^/this.itemRenderer = itemRenderer;/^?}^/
    this.model = /^? if >=1.21.4 {^//^slimeknights.mantle.client.model.item.OverridesItemModel.getModel(stack, null, null, 0)^//^?} else {^/itemRenderer.getModel(stack, null, null, 0)/^?}^/;
    this.stack = stack;
    *///?} else {
    this(itemRenderer, itemRenderer.getModel(stack, null, null/*? if >=1.17 {*/, 0/*?}*/), stack);
    //?}
  }

  //? if >=1.21.9 {
  /*@Override
  public void setupAnim(State state) {
    this.yRot = state.yRot * ((float)Math.PI / 180F);
    this.xRot = state.xRot * ((float)Math.PI / 180F);
  }
  *///?} else {
  @Override
  public void setupAnim(float pMouthAnimation, float yRot, float xRot) {
    this.yRot = yRot * ((float)Math.PI / 180F);
    this.xRot = xRot * ((float)Math.PI / 180F);
  }
  //?}

  @Override
  //? if >=1.21 {
  public void /*? if >=1.21.2 {*//*renderSkull*//*?} else {*/renderToBuffer/*?}*/(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
  //?} else {
  /*public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float redF, float greenF, float blueF, float alphaF) {
    int color = net.minecraft.util.FastColor.ARGB32.color((int)(alphaF * 255.0F), (int)(redF * 255.0F), (int)(greenF * 255.0F), (int)(blueF * 255.0F));
  *///?}
    poseStack.pushPose();

    // from CustomHeadLayer#translateToHead, with final scale adjusted
    poseStack.translate(0.0F, -0.25F, 0.0F);
    poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
    poseStack.scale(0.5F, -0.5F, -0.5F);

    // simplified from ItemRender#render
    BakedModel model = PerspectiveModel.resolve(this.model, ItemDisplayContext.HEAD);
    model.getTransforms().getTransform(ItemDisplayContext.HEAD).apply(false, poseStack/*? if >=1.21.5 {*//*.last()*//*?}*/);
    //? if <1.21.5
    poseStack.translate(-0.5F, -0.5F, -0.5F);
    // we don't really use rotation, but just in case
    if (yRot != 0 || xRot != 0) {
      /*? if <1.19.3 {*//*poseStack.mulPose(slimeknights.tconstruct.compat.OldMath.rotationZYX(0, yRot, xRot));*//*?} else {*/poseStack.mulPose((new Quaternionf()).rotationZYX(0, yRot, xRot));/*?}*/
    }
    // applying tint is a pain with these, so hope we don't need it
    // 1.21: color is a packed ARGB int
    if (color != 0xFFFFFFFF) {
      int alpha = color >> 24 & 255;
      int red = color >> 16 & 255;
      int green = color >> 8 & 255;
      int blue = color & 255;
      buffer = new TintedVertexBuilder(buffer, red, green, blue, alpha);
    }
    //? if >=26.1 {
    /*slimeknights.tconstruct.library.client.ModelCompat.renderQuads(poseStack, buffer, model.getAllQuads(), light, overlay);
    *///?} elif >=1.21.5 {
    /*ItemRenderer.renderQuadList(poseStack, buffer, model.getAllQuads(), new int[0], light, overlay);
    *///?} else {
    itemRenderer.renderModelLists(model, /*? if >=1.21.4 {*//*new int[0]*//*?} else {*/stack/*?}*/, light, overlay, poseStack, buffer);
    //?}

    poseStack.popPose();
  }
}
