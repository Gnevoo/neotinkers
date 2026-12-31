package slimeknights.tconstruct.world.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PiglinHeadModel;
import net.minecraft.client.model.geom.ModelPart;

/** Extension of {@link PiglinHeadModel} to adjust scale for slimeskulls */
public class PiglinSkullModel extends PiglinHeadModel/*? if >=1.21.2 {*//* implements CustomSkullModel*//*?}*/ {
  //? if >=1.17 {
  public PiglinSkullModel(ModelPart pRoot) {
    super(pRoot);
  }
  //?}

  @Override
  //? if >=1.21 {
  public void /*? if >=1.21.2 {*//*renderSkull*//*?} else {*/renderToBuffer/*?}*/(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
  //?} else {
  /*public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
  *///?}
    poseStack.pushPose();
    poseStack.scale(0.97f, 0.97f, 0.97f);
    //? if >=1.21 {
    super.renderToBuffer(poseStack, buffer, light, overlay, color);
    //?} else {
    /*super.renderToBuffer(poseStack, buffer, light, overlay, red, green, blue, alpha);
    *///?}
    poseStack.popPose();
  }
}
