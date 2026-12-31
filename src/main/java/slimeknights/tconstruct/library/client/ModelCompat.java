package slimeknights.tconstruct.library.client;

//? if <1.21 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.util.FastColor;

/^* Draws models with a packed color, for versions where they take each component ^/
public final class ModelCompat {
  private ModelCompat() {}

  public static void render(Model model, PoseStack matrices, VertexConsumer buffer, int light, int overlay, int color) {
    model.renderToBuffer(matrices, buffer, light, overlay,
      FastColor.ARGB32.red(color) / 255f, FastColor.ARGB32.green(color) / 255f, FastColor.ARGB32.blue(color) / 255f, FastColor.ARGB32.alpha(color) / 255f);
  }
}
*///?} elif >=26.1 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.util.LightCoordsUtil;
import slimeknights.mantle.client.model.util.QuadTransforms.VertexData;

import java.util.List;

/^* Helpers for the models that the game no longer draws or changes on its own ^/
public final class ModelCompat {
  private ModelCompat() {}

  /^* Hides all parts of the model ^/
  public static void hideAll(HumanoidModel<?> model) {
    model.head.visible = false;
    model.hat.visible = false;
    model.body.visible = false;
    model.rightArm.visible = false;
    model.leftArm.visible = false;
    model.rightLeg.visible = false;
    model.leftLeg.visible = false;
  }

  /^* Draws the quads with their color and light ^/
  public static void renderQuads(PoseStack matrices, VertexConsumer buffer, List<BakedQuad> quads, int light, int overlay) {
    QuadInstance instance = new QuadInstance();
    instance.setOverlayCoords(overlay);
    for (BakedQuad quad : quads) {
      VertexData data = (VertexData) (Object) quad;
      int luminosity = Math.max(0, data.mantle$getLuminosity());
      instance.setColor(data.mantle$getColor());
      instance.setLightCoords(LightCoordsUtil.pack(Math.max(LightCoordsUtil.block(light), luminosity), Math.max(LightCoordsUtil.sky(light), luminosity)));
      buffer.putBakedQuad(matrices.last(), quad, instance);
    }
  }

  /^* Copies the color and light of a quad to another one ^/
  public static void copyData(BakedQuad from, BakedQuad to) {
    VertexData source = (VertexData) (Object) from;
    VertexData target = (VertexData) (Object) to;
    target.mantle$setColor(source.mantle$getColor());
    target.mantle$setLuminosity(source.mantle$getLuminosity());
  }
}
*///?}
