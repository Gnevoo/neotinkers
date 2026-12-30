package slimeknights.tconstruct.tools.client;

import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.tools.item.CrystalshotItem.CrystalshotEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class CrystalshotRenderer extends /*? if >=1.21.2 {*//*ArrowRenderer<CrystalshotEntity,CrystalshotRenderer.State>*//*?} else {*/ArrowRenderer<CrystalshotEntity>/*?}*/ {
  private static final Map<String,ResourceLocation> TEXTURES = new HashMap<>();
  private static final Function<String,ResourceLocation> TEXTURE_GETTER = variant -> TConstruct.getResource("textures/entity/arrow/" + variant + ".png");
  public CrystalshotRenderer(Context context) {
    super(context);
  }

  //? if >=1.21.2 {
  /*/^* State that includes the type of crystal ^/
  public static class State extends net.minecraft.client.renderer.entity.state.ArrowRenderState {
    private String variant = "";

    private String getVariant() {
      return variant;
    }
  }

  @Override
  public State createRenderState() {
    return new State();
  }

  @Override
  public void extractRenderState(CrystalshotEntity arrow, State state, float partialTicks) {
    super.extractRenderState(arrow, state, partialTicks);
    state.variant = arrow.getVariant();
  }
  *///?}

  @Override
  public ResourceLocation getTextureLocation(/*? if >=1.21.2 {*//*State*//*?} else {*/CrystalshotEntity/*?}*/ arrow) {
    return TEXTURES.computeIfAbsent(arrow.getVariant(), TEXTURE_GETTER);
  }
}
