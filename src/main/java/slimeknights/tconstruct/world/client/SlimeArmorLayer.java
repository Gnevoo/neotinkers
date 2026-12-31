package slimeknights.tconstruct.world.client;

//? if >=1.21.2 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
/^? if >=1.21.4 {^//^import net.minecraft.client.resources.model.EquipmentClientInfo;^//^?} else {^/import net.minecraft.world.item.equipment.EquipmentModel;/^?}^/
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock.Type;
import slimeknights.tconstruct.library.client.armor.MultilayerArmorRenderer;

import java.util.Map;

/^* Slimes are not humanoid so they cannot use the vanilla armor layer, this is a reimplementation of some of {@link HumanoidArmorLayer} ^/
public class SlimeArmorLayer<M extends EntityModel<? super SlimeRenderState>> extends RenderLayer<SlimeRenderState,M> {
  private final HumanoidModel<HumanoidRenderState> armorModel;
  public final Map<Type,SkullModelBase> skullModels/^? if >=1.21.4 {^//^ = new java.util.HashMap<>()^//^?} else {^//^?}^/;
  private final EquipmentLayerRenderer equipmentRenderer;
  /^? if <26.1 {^/private final ItemRenderer itemRenderer;/^?}^/
  private final boolean lavaSlime;
  /^? if >=1.21.9 {^/
  /^private final net.minecraft.client.renderer.PlayerSkinRenderCache playerSkinRenderCache;
  ^//^?}^/
  /^? if >=1.21.4 {^//^private final net.minecraft.client.model.geom.EntityModelSet modelSet;^//^?}^/
  /^* State for the renderers of our armor ^/
  private final HumanoidRenderState armorState = new HumanoidRenderState();

  public SlimeArmorLayer(RenderLayerParent<SlimeRenderState,M> parent, EntityRendererProvider.Context context, boolean lavaSlime) {
    super(parent);
    this.armorModel = new HumanoidModel<>(context.bakeLayer(/^? if >=1.21.9 {^//^ModelLayers.PLAYER_ARMOR.head()^//^?} else {^/ModelLayers.PLAYER_OUTER_ARMOR/^?}^/));
    /^? if >=1.21.4 {^//^this.modelSet = context.getModelSet();^//^?} else {^/this.skullModels = SkullBlockRenderer.createSkullRenderers(context.getModelSet());/^?}^/
    this.equipmentRenderer = context.getEquipmentRenderer();
    /^? if <26.1 {^/this.itemRenderer = context.getItemRenderer();/^?}^/
    this.lavaSlime = lavaSlime;
    /^? if >=1.21.9 {^/
    /^this.playerSkinRenderCache = context.getPlayerSkinRenderCache();
    ^//^?}^/
  }

  /^? if >=1.21.9 {^/
  /^@Override
  public void submit(PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, int packedLight, SlimeRenderState state, float headYaw, float headPitch) {
    ItemStack helmet = ((HelmetHolder) state).tconstruct$getHelmet();
    if (!helmet.isEmpty()) {
      matrices.pushPose();
      matrices.translate(0, lavaSlime ? 1.5 - 0.425 * Math.max(0, state.squish) : 1.5, 0);
      matrices.scale(0.9f, 0.9f, 0.9f);

      Item item = helmet.getItem();
      ArmorRenderer renderer = MultilayerArmorRenderer.getRenderer(item);
      if (renderer != null || HumanoidArmorLayer.shouldRender(helmet, EquipmentSlot.HEAD)) {
        armorModel.setAllVisible(false);
        armorModel.head.visible = true;
        armorModel.hat.visible = true;
        if (renderer != null) {
          armorState.wornHeadAnimationPos = state.wornHeadAnimationPos;
          renderer.render(matrices, collector, helmet, armorState, EquipmentSlot.HEAD, packedLight, armorModel);
        } else {
          helmet.get(DataComponents.EQUIPPABLE).assetId().ifPresent(model ->
            equipmentRenderer.renderLayers(EquipmentClientInfo.LayerType.HUMANOID, model, armorModel, armorState, helmet, matrices, collector, packedLight, state.outlineColor));
        }
      } else if (item instanceof BlockItem block && block.getBlock() instanceof AbstractSkullBlock skullBlock) {
        matrices.scale(1.1875F, -1.1875F, -1.1875F);
        matrices.translate(-0.5, 0.0, -0.5);
        Type type = skullBlock.getType();
        net.minecraft.client.renderer.RenderType renderType;
        if (type == net.minecraft.world.level.block.SkullBlock.Types.PLAYER && helmet.get(DataComponents.PROFILE) != null) {
          renderType = this.playerSkinRenderCache.getOrDefault(helmet.get(DataComponents.PROFILE)).renderType();
        } else {
          renderType = SkullBlockRenderer.getSkullRenderType(type, null);
        }
        SkullBlockRenderer.submitSkull(/^¹? if <26.1 {¹^/null, 180.0F, /^¹?}¹^/state.wornHeadAnimationPos, matrices, collector, packedLight, this.skullModels.computeIfAbsent(type, key -> SkullBlockRenderer.createModel(modelSet, key)), renderType, state.outlineColor, null);
      } else if (!state.headItem.isEmpty()) {
        CustomHeadLayer.translateToHead(matrices, CustomHeadLayer.Transforms.DEFAULT);
        state.headItem.submit(matrices, collector, packedLight, OverlayTexture.NO_OVERLAY, state.outlineColor);
      }
      matrices.popPose();
    }
  }
  ^//^?} else {^/
  @Override
  public void render(PoseStack matrices, MultiBufferSource buffer, int packedLight, SlimeRenderState state, float headYaw, float headPitch) {
    ItemStack helmet = /^? if >=1.21.4 {^//^((HelmetHolder) state).tconstruct$getHelmet()^//^?} else {^/state.headItem/^?}^/;
    if (!helmet.isEmpty()) {
      matrices.pushPose();
      matrices.translate(0, lavaSlime ? 1.5 - 0.425 * Math.max(0, state.squish) : 1.5, 0);
      matrices.scale(0.9f, 0.9f, 0.9f);

      Item item = helmet.getItem();
      ArmorRenderer renderer = MultilayerArmorRenderer.getRenderer(item);
      // helmet renderer, based on humanoid armor layer
      if (renderer != null || HumanoidArmorLayer.shouldRender(helmet, EquipmentSlot.HEAD)) {
        armorModel.setAllVisible(false);
        armorModel.head.visible = true;
        armorModel.hat.visible = true;
        if (renderer != null) {
          armorState.wornHeadAnimationPos = state.wornHeadAnimationPos;
          renderer.render(matrices, buffer, helmet, armorState, EquipmentSlot.HEAD, packedLight, armorModel);
        } else {
          helmet.get(DataComponents.EQUIPPABLE)./^? if >=1.21.4 {^//^assetId^//^?} else {^/model/^?}^/().ifPresent(model ->
            equipmentRenderer.renderLayers(/^? if >=1.21.4 {^//^EquipmentClientInfo^//^?} else {^/EquipmentModel/^?}^/.LayerType.HUMANOID, model, armorModel, helmet, matrices, buffer, packedLight));
        }
      // block model renderer, based on custom head layer
      } else if (item instanceof BlockItem block && block.getBlock() instanceof AbstractSkullBlock skullBlock) {
        matrices.scale(1.1875F, -1.1875F, -1.1875F);
        matrices.translate(-0.5, 0.0, -0.5);
        Type type = skullBlock.getType();
        SkullBlockRenderer.renderSkull(null, 180.0F, state.wornHeadAnimationPos, matrices, buffer, packedLight, /^? if >=1.21.4 {^//^this.skullModels.computeIfAbsent(type, key -> SkullBlockRenderer.createModel(modelSet, key))^//^?} else {^/this.skullModels.get(type)/^?}^/, SkullBlockRenderer.getRenderType(type, helmet.get(DataComponents.PROFILE)));
      } else if (/^? if >=1.21.4 {^//^!state.headItem.isEmpty()^//^?} else {^/state.headItemModel != null/^?}^/) {
        // standard rendering
        CustomHeadLayer.translateToHead(matrices, CustomHeadLayer.Transforms.DEFAULT);
        /^? if >=1.21.4 {^//^state.headItem.render(matrices, buffer, packedLight, OverlayTexture.NO_OVERLAY);^//^?} else {^/this.itemRenderer.render(helmet, ItemDisplayContext.HEAD, false, matrices, buffer, packedLight, OverlayTexture.NO_OVERLAY, state.headItemModel);/^?}^/
      }
      matrices.popPose();
    }
  }
  /^?}^/

  /^? if >=1.21.4 {^//^
  /^¹* State that keeps the helmet, vanilla only keeps its model ¹^/
  public interface HelmetHolder {
    ItemStack tconstruct$getHelmet();

    void tconstruct$setHelmet(ItemStack helmet);
  }
  ^//^?}^/
}
*///?} else {
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.FastColor;
import net.minecraft.tags.ItemTags;
import slimeknights.tconstruct.library.client.armor.MultilayerArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SkullBlock.Type;

import java.util.Map;

/** Generics do not match to use the vanilla armor layer, so this is a reimplementation of some of {@link HumanoidArmorLayer} */
public class SlimeArmorLayer<T extends Slime, M extends HierarchicalModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T,M> {
  private final A armorModel;
  public final Map<Type,SkullModelBase> skullModels;
  private final boolean lavaSlime;
  public SlimeArmorLayer(RenderLayerParent<T,M> pRenderer, A armorModel, EntityModelSet modelSet, boolean lavaSlime) {
    super(pRenderer);
    this.armorModel = armorModel;
    this.skullModels = /*? if <1.17 {*//*SkullBlockRenderer.MODEL_BY_TYPE*//*?} else {*/SkullBlockRenderer.createSkullRenderers(modelSet)/*?}*/;
    this.lavaSlime = lavaSlime;
  }

  @Override
  public void render(PoseStack matrices, MultiBufferSource buffer, int packedLight, T entity, float pLimbSwing, float swing, float partialTicks, float age, float headYaw, float headPitch) {
    ItemStack helmet = entity.getItemBySlot(EquipmentSlot.HEAD);
    if (!helmet.isEmpty()) {
      matrices.pushPose();
      if (lavaSlime) {
        float squish = Mth.lerp(partialTicks, entity.oSquish, entity.squish);
        if (squish < 0) {
          squish = 0;
        }
        matrices.translate(0, 1.5 - 0.425 * squish, 0);
      } else {
        matrices.translate(0, 1.5, 0);
      }
      matrices.scale(0.9f, 0.9f, 0.9f);

      Item item = helmet.getItem();
      // helmet renderer, based on humanoid armor layer
      if (item instanceof ArmorItem armor && /*? if <1.19.4 {*//*armor.getSlot() == EquipmentSlot.HEAD*//*?} else {*/armor.getType() == ArmorItem.Type.HELMET/*?}*/) {
        this.getParentModel().copyPropertiesTo(armorModel);
        armorModel.setAllVisible(false);
        armorModel.head.visible = true;
        armorModel.hat.visible = true;
        ArmorRenderer renderer = MultilayerArmorRenderer.getRenderer(item);
        if (renderer != null) {
          renderer.render(matrices, buffer, helmet, entity, EquipmentSlot.HEAD, packedLight, cast(armorModel));
        } else {
          boolean enchanted = helmet.hasFoil();
          int dye = /*? if >=1.20.5 {*/helmet.is(ItemTags.DYEABLE) ? FastColor.ARGB32.opaque(/*?} else {*//*helmet.getItem() instanceof net.minecraft.world.item.DyeableLeatherItem ? 0xFF000000 | (*//*?}*/DyedItemColor.getOrDefault(helmet, DyedItemColor.LEATHER_COLOR)) : -1;
          //? if >=1.20.5 {
          for (ArmorMaterial.Layer layer : armor.getMaterial().value().layers()) {
            renderModel(matrices, buffer, packedLight, enchanted, armorModel, layer.dyeable() ? dye : -1, layer.texture(false));
          }
          //?} else {
          /*ResourceLocation material = new ResourceLocation(armor.getMaterial().getName());
          renderModel(matrices, buffer, packedLight, enchanted, armorModel, dye, material.withPath("textures/models/armor/" + material.getPath() + "_layer_1.png"));
          if (helmet.getItem() instanceof net.minecraft.world.item.DyeableLeatherItem) {
            renderModel(matrices, buffer, packedLight, enchanted, armorModel, -1, material.withPath("textures/models/armor/" + material.getPath() + "_layer_1_overlay.png"));
          }
          *///?}
        }
      } else {
        // block model renderer, based on custom head layer

        // skull block rendering
        if (item instanceof BlockItem block && block.getBlock() instanceof AbstractSkullBlock skullBlock) {
          matrices.scale(1.1875F, -1.1875F, -1.1875F);
          ResolvableProfile profile = helmet.get(DataComponents.PROFILE);
          matrices.translate(-0.5, 0.0, -0.5);
          SkullBlock.Type type = skullBlock.getType();
          //? if <1.17 {
          /*SkullBlockRenderer.renderSkull(null, 180.0F, type, profile != null ? profile.gameProfile() : null, pLimbSwing, matrices, buffer, packedLight);
          *///?} else {
          SkullModelBase skullModel = this.skullModels.get(type);
          RenderType renderType = SkullBlockRenderer.getRenderType(type, /*? if >=1.20.5 {*/profile/*?} else {*//*profile != null ? profile.gameProfile() : null*//*?}*/);
          SkullBlockRenderer.renderSkull(null, 180.0F, pLimbSwing, matrices, buffer, packedLight, skullModel, renderType);
          //?}
        } else {
          // standard rendering
          //? if <1.17 {
          /*matrices.translate(0.0, -0.25, 0.0);
          matrices.mulPose(com.mojang.math.Vector3f.YP.rotationDegrees(180.0F));
          matrices.scale(0.625F, -0.625F, -0.625F);
          *///?} else
          CustomHeadLayer.translateToHead(matrices, false);
          Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(entity, helmet, ItemDisplayContext.HEAD, false, matrices, buffer, packedLight);
        }
      }
      matrices.popPose();
    }
  }

  private static void renderModel(PoseStack matrices, MultiBufferSource buffer, int packedLight, boolean enchanted, Model model, int color, ResourceLocation texture) {
    VertexConsumer vertexconsumer = ItemRenderer.getArmorFoilBuffer(buffer, RenderType.armorCutoutNoCull(texture), enchanted);
    //? if >=1.21 {
    model.renderToBuffer(matrices, vertexconsumer, packedLight, OverlayTexture.NO_OVERLAY, color);
    //?} else {
    /*slimeknights.tconstruct.library.client.ModelCompat.render(model, matrices, vertexconsumer, packedLight, OverlayTexture.NO_OVERLAY, color);
    *///?}
  }

  /** Casts the model to the type of the armor renderers, which do not depend on the entity */
  @SuppressWarnings("unchecked")
  private static HumanoidModel<LivingEntity> cast(HumanoidModel<?> model) {
    return (HumanoidModel<LivingEntity>)model;
  }
}
//?}
