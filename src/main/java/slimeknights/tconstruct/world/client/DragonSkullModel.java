package slimeknights.tconstruct.world.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.ModelPart;

/** Recreation of {@link net.minecraft.client.model.dragon.DragonHeadModel} but adjusted for slimeskulls. */
public class DragonSkullModel extends SkullModelBase/*? if >=1.21.2 {*//* implements CustomSkullModel*//*?}*/ {
  private final ModelPart root;
  private final ModelPart head;
  private final ModelPart jaw;

  //? if <1.17 {
  /*public DragonSkullModel() {
    net.minecraft.client.model.dragon.DragonHeadModel model = new net.minecraft.client.model.dragon.DragonHeadModel(0.0F);
    this.root = model.head;
    this.head = model.head;
    this.jaw = model.jaw;
  }
  *///?} else {
  public DragonSkullModel(ModelPart root) {
    //? if >=1.21.2
    /*super(root);*/
    this.root = root;
    this.head = root.getChild("head");
    this.jaw = this.head.getChild("jaw");
  }
  //?}

  //? if >=1.21.9 {
  /*@Override
  public void setupAnim(State state) {
    this.jaw.xRot = (float)(Math.sin(state.animationPos * Math.PI * 0.2f) + 1) * 0.2f;
    this.head.yRot = state.yRot * ((float)Math.PI / 180);
    this.head.xRot = state.xRot * ((float)Math.PI / 180);
  }
  *///?} else {
  @Override
  public void setupAnim(float pMouthAnimation, float yRot, float xRot) {
    this.jaw.xRot = (float)(Math.sin(pMouthAnimation * Math.PI * 0.2f) + 1) * 0.2f;
    this.head.yRot = yRot * ((float)Math.PI / 180);
    this.head.xRot = xRot * ((float)Math.PI / 180);
  }
  //?}

  @Override
  //? if >=1.21 {
  public void /*? if >=1.21.2 {*//*renderSkull*//*?} else {*/renderToBuffer/*?}*/(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
  //?} else {
  /*public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
  *///?}
    // note this does not work properly with rotations due to the head origin being weird
    // however, our only usage of this is in SlimeskullArmorRenderer so its not an issue
    // could patch setupAnim to set two local floats and apply the rotation here via Quaternionf#rotationZYX if it becomes an issue
    poseStack.pushPose();
    poseStack.translate(0, -0.25f, 0.075f);
    poseStack.scale(0.5f, 0.5f, 0.49f);
    //? if >=1.21 {
    this.root.render(poseStack, buffer, light, overlay, color);
    //?} else {
    /*this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    *///?}
    poseStack.popPose();
  }
}
