package slimeknights.tconstruct.compat.old.client;

//? if <1.17 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.geom.ModelPart;

// Head with a second layer around it, from another part of the texture
public class HatSkullModel extends SkullModel {
  private final ModelPart hat;

  public HatSkullModel(int hatX, int hatY, int width, int height) {
    super(0, 0, width, height);
    this.hat = new ModelPart(this, hatX, hatY);
    this.hat.addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, 0.25F);
  }

  @Override
  public void setupAnim(float animation, float yRot, float xRot) {
    super.setupAnim(animation, yRot, xRot);
    this.hat.yRot = this.head.yRot;
    this.hat.xRot = this.head.xRot;
  }

  @Override
  public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
    super.renderToBuffer(pose, buffer, light, overlay, red, green, blue, alpha);
    this.hat.render(pose, buffer, light, overlay, red, green, blue, alpha);
  }
}
*///?}
