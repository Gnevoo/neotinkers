package slimeknights.tconstruct.world.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.LavaSlimeModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Slime;
import slimeknights.tconstruct.TConstruct;

public class TerracubeRenderer extends /*? if >=1.21.2 {*//*MobRenderer<Slime,net.minecraft.client.renderer.entity.state.SlimeRenderState,LavaSlimeModel>*//*?} else {*/MobRenderer<Slime,LavaSlimeModel<Slime>>/*?}*/ {
  private static final ResourceLocation TEXTURE = TConstruct.getResource("textures/entity/terracube.png");
  //? if >=1.21.4 {
  /*/^* The magma cube got another texture layout in 1.21.4, ours still has the old one ^/
  public static final net.minecraft.client.model.geom.ModelLayerLocation LAYER = new net.minecraft.client.model.geom.ModelLayerLocation(TConstruct.getResource("terracube"), "main");

  /^* Creates the model of the magma cube with the layout from before 1.21.4 ^/
  public static net.minecraft.client.model.geom.builders.LayerDefinition createLayer() {
    net.minecraft.client.model.geom.builders.MeshDefinition mesh = new net.minecraft.client.model.geom.builders.MeshDefinition();
    net.minecraft.client.model.geom.builders.PartDefinition root = mesh.getRoot();
    for (int i = 0; i < 8; i++) {
      int u = i == 2 || i == 3 ? 24 : 0;
      int v = i == 2 ? 10 : i == 3 ? 19 : i;
      root.addOrReplaceChild("cube" + i, net.minecraft.client.model.geom.builders.CubeListBuilder.create().texOffs(u, v).addBox(-4, 16 + i, -4, 8, 1, 8), net.minecraft.client.model.geom.PartPose.ZERO);
    }
    root.addOrReplaceChild("inside_cube", net.minecraft.client.model.geom.builders.CubeListBuilder.create().texOffs(0, 16).addBox(-2, 18, -2, 4, 4, 4), net.minecraft.client.model.geom.PartPose.ZERO);
    return net.minecraft.client.model.geom.builders.LayerDefinition.create(mesh, 64, 32);
  }
  *///?}

  public TerracubeRenderer(EntityRendererProvider.Context context) {
    super(context, /*? if >=1.21.2 {*//*new LavaSlimeModel(*//*?} else {*/new LavaSlimeModel<>(/*?}*//*? if >=1.21.4 {*//*context.bakeLayer(LAYER)*//*?} else {*/context.bakeLayer(ModelLayers.MAGMA_CUBE)/*?}*/), 0.25F);
    addLayer(/*? if >=1.21.2 {*//*new SlimeArmorLayer<>(this, context, true)*//*?} else {*/new SlimeArmorLayer<>(this, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelSet(), true)/*?}*/);
  }

  @Override
  public ResourceLocation getTextureLocation(/*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.SlimeRenderState*//*?} else {*/Slime/*?}*/ entity) {
    return TEXTURE;
  }

  //? if >=1.21.2 {
  /*@Override
  public net.minecraft.client.renderer.entity.state.SlimeRenderState createRenderState() {
    return new net.minecraft.client.renderer.entity.state.SlimeRenderState();
  }

  @Override
  public void extractRenderState(Slime slime, net.minecraft.client.renderer.entity.state.SlimeRenderState state, float partialTicks) {
    super.extractRenderState(slime, state, partialTicks);
    state.squish = Mth.lerp(partialTicks, slime.oSquish, slime.squish);
    state.size = slime.getSize();
  }

  @Override
  protected void scale(net.minecraft.client.renderer.entity.state.SlimeRenderState state, PoseStack matrices) {
    int size = state.size;
    float squishFactor = state.squish / ((float)size * 0.5F + 1.0F);
  *///?} else {
  @Override
  protected void scale(Slime slime, PoseStack matrices, float partialTickTime) {
    int size = slime.getSize();
    float squishFactor = Mth.lerp(partialTickTime, slime.oSquish, slime.squish) / ((float)size * 0.5F + 1.0F);
  //?}
    float invertedSquish = 1.0F / (squishFactor + 1.0F);
    matrices.scale(invertedSquish * (float)size, 1.0F / invertedSquish * (float)size, invertedSquish * (float)size);
  }
}
