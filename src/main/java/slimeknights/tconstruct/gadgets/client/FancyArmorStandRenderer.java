package slimeknights.tconstruct.gadgets.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.decoration.ArmorStand;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.gadgets.entity.FancyArmorStandEntity;
import slimeknights.tconstruct.gadgets.entity.FancyArmorStandEntity.StandType;

import java.util.EnumMap;
import java.util.Map;

/** Renderer for fancy armor stands */
public class FancyArmorStandRenderer extends ArmorStandRenderer {
  private static final Map<StandType, ResourceLocation> TEXTURES = new EnumMap<>(StandType.class);
  static {
    ResourceLocation base = TConstruct.getResource("textures/entity/armorstand/");
    for (StandType type : StandType.values()) {
      TEXTURES.put(type, base.withSuffix(type.name().toLowerCase() + ".png"));
    }
  }

  public FancyArmorStandRenderer(Context context) {
    super(context);
  }

  //? if >=1.21.2 {
  /*/^* State that includes the type of stand ^/
  private static class State extends net.minecraft.client.renderer.entity.state.ArmorStandRenderState {
    private StandType type = StandType.values()[0];
    private boolean clearHidden;
  }

  @Override
  public net.minecraft.client.renderer.entity.state.ArmorStandRenderState createRenderState() {
    return new State();
  }

  @Override
  public void extractRenderState(ArmorStand entity, net.minecraft.client.renderer.entity.state.ArmorStandRenderState state, float partialTicks) {
    super.extractRenderState(entity, state, partialTicks);
    FancyArmorStandEntity stand = (FancyArmorStandEntity) entity;
    ((State) state).type = stand.getStandType();
    ((State) state).clearHidden = stand.isClearHidden();
  }
  *///?}

  @Override
  public ResourceLocation getTextureLocation(/*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.ArmorStandRenderState*//*?} else {*/ArmorStand/*?}*/ entity) {
    return TEXTURES.get(/*? if >=1.21.2 {*//*((State) entity).type*//*?} else {*/((FancyArmorStandEntity)entity).getStandType()/*?}*/);
  }

  //? if >=1.21.9 {
  /*@Override
  public void submit(net.minecraft.client.renderer.entity.state.ArmorStandRenderState entity, PoseStack poses, net.minecraft.client.renderer.SubmitNodeCollector collector, net.minecraft.client.renderer.state.CameraRenderState camera) {
    if (((State) entity).type.isFullbright()) {
      entity.lightCoords = 0x00F000F0;
    }
    super.submit(entity, poses, collector, camera);
  }
  *///?} else {
  @Override
  public void render(/*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.ArmorStandRenderState entity, *//*?} else {*/ArmorStand entity, float yaw, float partialTicks, /*?}*/PoseStack poses, MultiBufferSource buffer, int packedLight) {
    if (/*? if >=1.21.2 {*//*((State) entity).type*//*?} else {*/((FancyArmorStandEntity)entity).getStandType()/*?}*/.isFullbright()) {
      packedLight = 0x00F000F0;
    }
    super.render(/*? if >=1.21.2 {*//*entity, *//*?} else {*/entity, yaw, partialTicks, /*?}*/poses, buffer, packedLight);
  }
  //?}

  @Override
  protected boolean isBodyVisible(/*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.ArmorStandRenderState*//*?} else {*/ArmorStand/*?}*/ stand) {
    return /*? if >=1.21.2 {*//*!stand.isInvisible && !((State) stand).clearHidden*//*?} else {*/!stand.isInvisible() && !((FancyArmorStandEntity)stand).isClearHidden()/*?}*/;
  }
}
