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

  /^? if >=26.2 <26.3 {^/
  /^// Draws the same vertices with the glint and the texture
  public static VertexConsumer both(VertexConsumer first, VertexConsumer second) {
    return new VertexPair(first, second);
  }

  private record VertexPair(VertexConsumer first, VertexConsumer second) implements VertexConsumer {
    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
      first.addVertex(x, y, z);
      second.addVertex(x, y, z);
      return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
      first.setColor(red, green, blue, alpha);
      second.setColor(red, green, blue, alpha);
      return this;
    }

    @Override
    public VertexConsumer setColor(int color) {
      first.setColor(color);
      second.setColor(color);
      return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
      first.setUv(u, v);
      second.setUv(u, v);
      return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
      first.setUv1(u, v);
      second.setUv1(u, v);
      return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
      first.setUv2(u, v);
      second.setUv2(u, v);
      return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
      first.setNormal(x, y, z);
      second.setNormal(x, y, z);
      return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width) {
      first.setLineWidth(width);
      second.setLineWidth(width);
      return this;
    }
  }
  ^//^?}^/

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
