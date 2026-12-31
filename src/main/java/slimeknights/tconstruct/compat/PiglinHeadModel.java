package slimeknights.tconstruct.compat;

//? if <1.19.3 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.PiglinModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.MeshDefinition;

// Head of a piglin as a block, Minecraft has it since 1.19.3
@Environment(EnvType.CLIENT)
public class PiglinHeadModel extends SkullModelBase {
  private final ModelPart head;

  public PiglinHeadModel(ModelPart root) {
    this.head = root.getChild("head");
  }

  public static MeshDefinition createHeadModel() {
    return PiglinModel.createMesh(CubeDeformation.NONE);
  }

  @Override
  public void setupAnim(float animation, float yRot, float xRot) {
    this.head.yRot = yRot * ((float)Math.PI / 180f);
    this.head.xRot = xRot * ((float)Math.PI / 180f);
  }

  @Override
  public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
    this.head.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
  }
}
*///?}
