package slimeknights.tconstruct.library.client.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.client.armor.ArmorModelManager.ArmorModel;
import slimeknights.tconstruct.library.client.armor.texture.ArmorTextureSupplier;
import slimeknights.tconstruct.library.client.armor.texture.ArmorTextureSupplier.ArmorTexture;
import slimeknights.tconstruct.library.client.armor.texture.ArmorTextureSupplier.TextureType;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

/** Draws a piece of armor with the list of textures of its armor model, along with wings if the piece has them */
public class MultilayerArmorRenderer implements ArmorRenderer {
  /** All renderers of our armor, for entities that cannot use the vanilla armor layer */
  private static final Map<Item, ArmorRenderer> RENDERERS = new HashMap<>();
  /** Baked models by layer, cleared with resources */
  private static final Map<ModelLayerLocation, HumanoidModel</*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/>> ARMOR_MODELS = new HashMap<>();
  @Nullable
  private static /*? if >=1.21.2 {*//*ElytraModel*//*?} else {*/ElytraModel<LivingEntity>/*?}*/ wingsModel;

  /** Name of the armor model */
  private final ResourceLocation name;

  public MultilayerArmorRenderer(ResourceLocation name) {
    this.name = name;
    ArmorModelManager.INSTANCE.addUsedModel(name);
  }

  /** Registers the renderer for the given item */
  public static void register(ArmorRenderer renderer, Item item) {
    ArmorRenderer.register(renderer, item);
    RENDERERS.put(item, renderer);
  }

  /** Gets the renderer for the given item, null if it is not one of our armor pieces */
  @Nullable
  public static ArmorRenderer getRenderer(Item item) {
    return RENDERERS.get(item);
  }

  /** Clears the baked models, called on resource reload */
  static void clearModels() {
    ARMOR_MODELS.clear();
    wingsModel = null;
  }

  //? if >=1.21.9 {
  /*@Override
  public void render(PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, ItemStack stack, net.minecraft.client.renderer.entity.state.HumanoidRenderState entity, EquipmentSlot slot, int light, HumanoidModel<net.minecraft.client.renderer.entity.state.HumanoidRenderState> contextModel) {
    slimeknights.mantle.client.render.SubmitBufferSource buffers = new slimeknights.mantle.client.render.SubmitBufferSource(collector);
    renderLayers(matrices, buffers, stack, entity, slot, light, getArmorModel(slot, contextModel, entity.isBaby));
    buffers.submit();
  }
  *///?} else {
  @Override
  public void render(PoseStack matrices, MultiBufferSource buffers, ItemStack stack, /*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/ entity, EquipmentSlot slot, int light, HumanoidModel</*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/> contextModel) {
    renderLayers(matrices, buffers, stack, entity, slot, light, getArmorModel(slot, contextModel/*? if >=1.21.2 {*//*, entity.isBaby*//*?}*/));
  }
  //?}

  /** Draws all layers of the armor model */
  protected final void renderLayers(PoseStack matrices, MultiBufferSource buffers, ItemStack stack, /*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/ entity, EquipmentSlot slot, int light, HumanoidModel</*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/> armorModel) {
    ArmorModel model = ArmorModelManager.INSTANCE.getModel(name);
    if (model.layers().isEmpty()) {
      return;
    }
    RegistryAccess access = /*? if >=1.21.2 {*//*Minecraft.getInstance().level.registryAccess()*//*?} else {*/entity.level().registryAccess()/*?}*/;
    TextureType textureType = TextureType.fromSlot(slot);
    /*? if >=1.21.2 {*//*ElytraModel*//*?} else {*/ElytraModel<LivingEntity>/*?}*/ wings = slot == EquipmentSlot.CHEST && ModifierUtil.checkVolatileFlag(stack, ModifiableArmorItem.ELYTRA) ? getWings(entity, armorModel) : null;
    // only the first layer gets the glint
    boolean armorGlint = stack.hasFoil();
    boolean wingGlint = armorGlint;
    for (ArmorTextureSupplier textureSupplier : model.layers()) {
      ArmorTexture texture = textureSupplier.getArmorTexture(stack, textureType, access);
      if (texture != ArmorTexture.EMPTY) {
        texture.renderTexture(armorModel, matrices, buffers, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1, armorGlint);
        armorGlint = false;
      }
      if (wings != null) {
        texture = textureSupplier.getArmorTexture(stack, TextureType.WINGS, access);
        if (texture != ArmorTexture.EMPTY) {
          matrices.pushPose();
          matrices.translate(0.0D, 0.0D, 0.125D);
          texture.renderTexture(wings, matrices, buffers, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1, wingGlint);
          matrices.popPose();
          wingGlint = false;
        }
      }
    }
  }

  /** Gets the armor model for the slot, in the pose of the model of the entity */
  protected static HumanoidModel</*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/> getArmorModel(EquipmentSlot slot, HumanoidModel</*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/> contextModel/*? if >=1.21.2 {*//*, boolean baby*//*?}*/) {
    //? if >=1.21.9 {
    /*ModelLayerLocation modelLayer = (baby ? ModelLayers.ZOMBIE_BABY_ARMOR : ModelLayers.PLAYER_ARMOR).get(slot);
    HumanoidModel<net.minecraft.client.renderer.entity.state.HumanoidRenderState> model = ARMOR_MODELS.computeIfAbsent(modelLayer,
      layer -> new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(layer)));
    copyProperties(contextModel, model);
    *///?} else {
    HumanoidModel</*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/> model = ARMOR_MODELS.computeIfAbsent(/*? if >=1.21.2 {*//*baby ? (slot == EquipmentSlot.LEGS ? ModelLayers.ZOMBIE_BABY_INNER_ARMOR : ModelLayers.ZOMBIE_BABY_OUTER_ARMOR) : *//*?}*/slot == EquipmentSlot.LEGS ? ModelLayers.PLAYER_INNER_ARMOR : ModelLayers.PLAYER_OUTER_ARMOR,
      layer -> new HumanoidModel<>(/*? if <1.17 {*//*layer == ModelLayers.PLAYER_INNER_ARMOR ? 0.5F : 1.0F*//*?} else {*/Minecraft.getInstance().getEntityModels().bakeLayer(layer)/*?}*/));
    contextModel.copyPropertiesTo(model);
    //?}
    model.setAllVisible(false);
    switch (slot) {
      case HEAD -> {
        model.head.visible = true;
        model.hat.visible = true;
      }
      case CHEST -> {
        model.body.visible = true;
        model.rightArm.visible = true;
        model.leftArm.visible = true;
      }
      case LEGS -> {
        model.body.visible = true;
        model.rightLeg.visible = true;
        model.leftLeg.visible = true;
      }
      case FEET -> {
        model.rightLeg.visible = true;
        model.leftLeg.visible = true;
      }
      default -> {}
    }
    return model;
  }

  /** Gets the elytra model in the pose of the entity */
  private static /*? if >=1.21.2 {*//*ElytraModel*//*?} else {*/ElytraModel<LivingEntity>/*?}*/ getWings(/*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/ entity, EntityModel</*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/> armorModel) {
    if (wingsModel == null) {
      wingsModel = /*? if >=1.21.2 {*//*new ElytraModel(*//*?} else {*/new ElytraModel<>(/*?}*//*? if >=1.17 {*/Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.ELYTRA)/*?}*/);
    }
    //? if >=1.21.2 {
    /*wingsModel.setupAnim(entity);
    *///?} else {
    armorModel.copyPropertiesTo(wingsModel);
    wingsModel.setupAnim(entity, 0, 0, 0, 0, 0);
    //?}
    return wingsModel;
  }

  //? if >=1.21.9 {
  /*/^* Copies part poses from the entity model to the armor model ^/
  private static void copyProperties(HumanoidModel<?> from, HumanoidModel<?> to) {
    copyPart(from.head, to.head);
    copyPart(from.hat, to.hat);
    copyPart(from.body, to.body);
    copyPart(from.rightArm, to.rightArm);
    copyPart(from.leftArm, to.leftArm);
    copyPart(from.rightLeg, to.rightLeg);
    copyPart(from.leftLeg, to.leftLeg);
  }

  private static void copyPart(net.minecraft.client.model.geom.ModelPart from, net.minecraft.client.model.geom.ModelPart to) {
    to.x = from.x;
    to.y = from.y;
    to.z = from.z;
    to.xRot = from.xRot;
    to.yRot = from.yRot;
    to.zRot = from.zRot;
    to.xScale = from.xScale;
    to.yScale = from.yScale;
    to.zScale = from.zScale;
  }
  *///?}

  /** Renders a model multiplying two colors, one of them packed */
  public static void renderColored(Model model, PoseStack matrices, VertexConsumer buffer, int light, int overlay, int color, float red, float green, float blue, float alpha) {
    //? if >=1.21 {
    model.renderToBuffer(matrices, buffer, light, overlay, FastColor.ARGB32.multiply(color, FastColor.ARGB32.colorFromFloat(alpha, red, green, blue)));
    //?} else {
    /*slimeknights.tconstruct.library.client.ModelCompat.render(model, matrices, buffer, light, overlay, FastColor.ARGB32.multiply(color, FastColor.ARGB32.colorFromFloat(alpha, red, green, blue)));
    *///?}
  }
}
