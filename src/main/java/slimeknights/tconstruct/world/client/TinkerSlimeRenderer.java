package slimeknights.tconstruct.world.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Slime;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.world.entity.ArmoredSlimeEntity;

public class TinkerSlimeRenderer extends SlimeRenderer {
  public static final Factory SKY_SLIME_FACTORY = new Factory(TConstruct.getResource("textures/entity/sky_slime.png"), TConstruct.getResource("textures/entity/steel_slime.png"));
  public static final Factory ENDER_SLIME_FACTORY = new Factory(TConstruct.getResource("textures/entity/ender_slime.png"), TConstruct.getResource("textures/entity/knightmetal_slime.png"));

  private final ResourceLocation slime, metal;
  public TinkerSlimeRenderer(EntityRendererProvider.Context context, ResourceLocation slime, ResourceLocation metal) {
    super(context);
    this.slime = slime;
    this.metal = metal;
    addLayer(/*? if >=1.21.2 {*//*new SlimeArmorLayer<>(this, context, false)*//*?} else {*/new SlimeArmorLayer<>(this, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelSet(), false)/*?}*/);
  }

  //? if >=1.21.2 {
  /*/^* State that includes the type of slime ^/
  private static class State extends net.minecraft.client.renderer.entity.state.SlimeRenderState {
    private boolean metal;
  }

  @Override
  public net.minecraft.client.renderer.entity.state.SlimeRenderState createRenderState() {
    return new State();
  }

  @Override
  public void extractRenderState(Slime entity, net.minecraft.client.renderer.entity.state.SlimeRenderState state, float partialTicks) {
    super.extractRenderState(entity, state, partialTicks);
    ((State) state).metal = ((ArmoredSlimeEntity) entity).isMetal();
  }
  *///?}

  @Override
  public ResourceLocation getTextureLocation(/*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.SlimeRenderState*//*?} else {*/Slime/*?}*/ entity) {
    if (slime != metal && /*? if >=1.21.2 {*//*((State) entity).metal*//*?} else {*/((ArmoredSlimeEntity) entity).isMetal()/*?}*/) {
      return metal;
    }
    return slime;
  }

  private record Factory(ResourceLocation slime, ResourceLocation metal) implements EntityRendererProvider<Slime> {
    public Factory(ResourceLocation texture) {
      this(texture, texture);
    }

    @Override
    /*? if >=1.21.2 {*//*public EntityRenderer<Slime, ?>*//*?} else {*/public EntityRenderer<Slime>/*?}*/ create(Context context) {
      return new TinkerSlimeRenderer(context, slime, metal);
    }
  }
}
