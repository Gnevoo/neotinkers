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
*///?}
