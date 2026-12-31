package slimeknights.tconstruct.tools.client;

import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import slimeknights.tconstruct.library.client.armor.MultilayerArmorRenderer;
import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
//? if >=1.19.4
import net.minecraft.world.entity.WalkAnimationState;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfoLoader;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.MaterialIdNBT;
import slimeknights.tconstruct.library.utils.SimpleCache;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.world.client.BlockModelSkullRenderer;
import slimeknights.tconstruct.world.client.PiglinSkullModel;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;

/** Renders a slimeskull helmet with both the helmet and skull */
public class SlimeskullArmorRenderer extends MultilayerArmorRenderer {
  /** Cache of colors for materials */
  static final SimpleCache<MaterialVariantId,Integer> MATERIAL_COLOR_CACHE = new SimpleCache<>(mat ->
    MaterialRenderInfoLoader.INSTANCE.getRenderInfo(mat)
            .map(MaterialRenderInfo::vertexColor)
            .orElse(-1));
  /** Listener to clear caches */
  public static final ResourceManagerReloadListener RELOAD_LISTENER = manager -> {
    HEAD_MODELS = null;
    MATERIAL_COLOR_CACHE.clear();
  };

  public SlimeskullArmorRenderer(ResourceLocation name) {
    super(name);
  }

  //? if >=1.21.9 {
  /*@Override
  public void render(PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, ItemStack stack, net.minecraft.client.renderer.entity.state.HumanoidRenderState entity, EquipmentSlot slot, int light, HumanoidModel<net.minecraft.client.renderer.entity.state.HumanoidRenderState> contextModel) {
    slimeknights.mantle.client.render.SubmitBufferSource buffers = new slimeknights.mantle.client.render.SubmitBufferSource(collector);
    renderDirect(matrices, buffers, stack, entity, slot, light, contextModel);
    buffers.submit();
  }

  private void renderDirect(PoseStack matrices, MultiBufferSource buffers, ItemStack stack, net.minecraft.client.renderer.entity.state.HumanoidRenderState entity, EquipmentSlot slot, int light, HumanoidModel<net.minecraft.client.renderer.entity.state.HumanoidRenderState> contextModel) {
  *///?} else {
  @Override
  public void render(PoseStack matrices, MultiBufferSource buffers, ItemStack stack, /*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/ entity, EquipmentSlot slot, int light, HumanoidModel</*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/> contextModel) {
  //?}
    HumanoidModel</*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/> armorModel = getArmorModel(slot, contextModel/*? if >=1.21.2 {*//*, entity.isBaby*//*?}*/);
    MaterialId head = MaterialIdNBT.getMaterial(stack, 0).getId();
    if (!head.equals(MaterialId.UNKNOWN)) {
      SkullModelBase skull = getHeadModel(head);
      ResourceLocation texture = HEAD_TEXTURES.get(head);
      if (skull != null && texture != null) {
        renderSkull(matrices, buffers, stack, entity, light, armorModel, skull, texture);
      }
    }
    // offset and resize helmet to be around head
    matrices.pushPose();
    matrices.translate(0.0D, /*? if >=1.21.2 {*//*entity.isBaby*//*?} else {*/armorModel.young/*?}*/ ? -0.09D : -0.025D, 0.0D);
    matrices.scale(1.1f, 1.1f, 1.1f);
    renderLayers(matrices, buffers, stack, entity, slot, light, armorModel);
    matrices.popPose();
  }

  /** Draws the skull inside the helmet */
  private static void renderSkull(PoseStack matrices, MultiBufferSource buffers, ItemStack stack, /*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/ entity, int light, HumanoidModel</*? if >=1.21.2 {*//*net.minecraft.client.renderer.entity.state.HumanoidRenderState*//*?} else {*/LivingEntity/*?}*/> armorModel, SkullModelBase skull, ResourceLocation texture) {
    //? if >=1.21.9 {
    /*/^? if >=26.3 {^/
    /^VertexConsumer buffer = buffers.getBuffer(stack.hasFoil() ? net.minecraft.client.renderer.rendertype.RenderTypes.armorCutoutNoCullGlint(texture) : net.minecraft.client.renderer.rendertype.RenderTypes.entityCutoutZOffset(texture));
    ^//^?} elif >=26.1 {^/
    /^RenderType skullType = net.minecraft.client.renderer.rendertype.RenderTypes.entityCutoutZOffset(texture);
    VertexConsumer buffer = stack.hasFoil() ? com.mojang.blaze3d.vertex.VertexMultiConsumer.create(buffers.getBuffer(RenderType.armorEntityGlint()), buffers.getBuffer(skullType)) : buffers.getBuffer(skullType);
    ^//^?} else {^/
    RenderType skullType = RenderType.entityCutoutNoCullZOffset(texture);
    VertexConsumer buffer = stack.hasFoil() ? com.mojang.blaze3d.vertex.VertexMultiConsumer.create(buffers.getBuffer(RenderType.armorEntityGlint()), buffers.getBuffer(skullType)) : buffers.getBuffer(skullType);
    /^?}^/
    *///?} else {
    VertexConsumer buffer = ItemRenderer.getArmorFoilBuffer(buffers, RenderType.entityCutoutNoCullZOffset(texture), stack.hasFoil());
    //?}
    matrices.pushPose();
    if (/*? if >=1.21.2 {*//*entity.isCrouching*//*?} else {*/armorModel.crouching/*?}*/) {
      matrices.translate(0, armorModel.head.y / 16.0F, 0);
    }
    if (/*? if >=1.21.2 {*//*entity.isBaby*//*?} else {*/armorModel.young/*?}*/) {
      matrices.scale(0.85F, 0.85F, 0.85F);
      matrices.translate(0.0D, 0.9D, 0.0D);
    } else {
      matrices.scale(1.115f, 1.115f, 1.115f);
    }
    // handle head rotation directly as it fixes issues with dragon heads
    // could fix it directly, but saves us some math to handle here
    /*? if <1.19.3 {*//*matrices.mulPose(slimeknights.tconstruct.compat.OldMath.rotationZYX(0, armorModel.head.yRot, armorModel.head.xRot));*//*?} else {*/matrices.mulPose((new Quaternionf()).rotationZYX(0, armorModel.head.yRot, armorModel.head.xRot));/*?}*/
    //? if <1.19.4 {
    /*// walk animation states do not exist before 1.19.4, the position lives on the entity
    float walkState = entity.getVehicle() instanceof LivingEntity vehicle ? vehicle.animationPosition : entity.animationPosition;
    skull.setupAnim(walkState, 0, 0);
    *///?} elif >=1.21.9 {
    /*SkullModelBase.State skullState = new SkullModelBase.State();
    skullState.animationPos = entity.wornHeadAnimationPos;
    skull.setupAnim(skullState);
    *///?} else {
    //? if <1.21.2
    WalkAnimationState walkState = entity.getVehicle() instanceof LivingEntity vehicle ? vehicle.walkAnimation : entity.walkAnimation;
    skull.setupAnim(/*? if >=1.21.2 {*//*entity.wornHeadAnimationPos*//*?} else {*/walkState.position()/*?}*/, 0, 0);
    //?}
    //? if >=1.21.2 {
    /*if (skull instanceof slimeknights.tconstruct.world.client.CustomSkullModel custom) {
      custom.renderSkull(matrices, buffer, light, OverlayTexture.NO_OVERLAY, getHeadColor(stack));
    } else {
      skull.renderToBuffer(matrices, buffer, light, OverlayTexture.NO_OVERLAY, getHeadColor(stack));
    }
    *///?} elif >=1.21 {
    skull.renderToBuffer(matrices, buffer, light, OverlayTexture.NO_OVERLAY, getHeadColor(stack));
    //?} else {
    /*slimeknights.tconstruct.library.client.ModelCompat.render(skull, matrices, buffer, light, OverlayTexture.NO_OVERLAY, getHeadColor(stack));
    *///?}
    matrices.popPose();
  }

  /** Gets the color of the skull: the dye, or else the color of the slime. White if missing */
  private static int getHeadColor(ItemStack stack) {
    ModifierId dyed = TinkerModifiers.dyed.getId();
    if (ModifierUtil.getModifierLevel(stack, dyed) > 0) {
      return 0xFF000000 | ModifierUtil.getPersistentInt(stack, dyed, -1);
    }
    MaterialVariantId slime = MaterialIdNBT.getMaterial(stack, 1);
    return MaterialId.UNKNOWN.equals(slime) ? -1 : MATERIAL_COLOR_CACHE.apply(slime);
  }


  /* Head models */

  /** Map of all skull factories */
  private static final Map<MaterialId,Function<EntityModelSet,? extends SkullModelBase>> HEAD_MODEL_FACTORIES = new HashMap<>();
  /** Map of texture for the skull textures */
  private static final Map<MaterialId,ResourceLocation> HEAD_TEXTURES = new HashMap<>();

  /** Registers a head model and texture, using the default skull model */
  public static void registerHeadModel(MaterialId materialId, ModelLayerLocation headModel, ResourceLocation texture) {
    registerHeadModel(materialId, modelSet -> /*? if <1.17 {*//*modelSet.head(headModel)*//*?} else {*/new SkullModel(modelSet.bakeLayer(headModel))/*?}*/, texture);
  }

  /** Registers a head model and texture, using the piglin skull model */
  public static void registerPiglinHeadModel(MaterialId materialId, ModelLayerLocation headModel, ResourceLocation texture) {
    registerHeadModel(materialId, modelSet -> new PiglinSkullModel(/*? if >=1.17 {*/modelSet.bakeLayer(headModel)/*?}*/), texture);
  }

  /** Registers a skull model using an item as the model */
  public static void registerBlockModel(MaterialId materialId, ItemStack stack) {
    registerHeadModel(materialId, modelSet -> new BlockModelSkullRenderer(Minecraft.getInstance().getItemRenderer(), stack), InventoryMenu.BLOCK_ATLAS);
  }

  /** Registers a head model and texture, using a custom skull model */
  public static void registerHeadModel(MaterialId materialId, Function<EntityModelSet,? extends SkullModelBase> headFunction, ResourceLocation texture) {
    if (HEAD_MODEL_FACTORIES.containsKey(materialId)) {
      throw new IllegalArgumentException("Duplicate head model " + materialId);
    }
    HEAD_MODEL_FACTORIES.put(materialId, headFunction);
    HEAD_TEXTURES.put(materialId, texture);
  }

  /** Map of baked head models, if null it is not currently computed */
  private static Map<MaterialId, SkullModelBase> HEAD_MODELS;

  /** Gets the head model for the given material */
  @Nullable
  private static SkullModelBase getHeadModel(MaterialId materialId) {
    if (HEAD_MODELS == null) {
      // vanilla rebakes these a lot, so figure we should at least do it every resource reload
      EntityModelSet modelSet = /*? if <1.17 {*//*EntityModelSet.INSTANCE*//*?} else {*/Minecraft.getInstance().getEntityModels()/*?}*/;
      ImmutableMap.Builder<MaterialId,SkullModelBase> models = ImmutableMap.builder();
      for (Entry<MaterialId,Function<EntityModelSet,? extends SkullModelBase>> entry : HEAD_MODEL_FACTORIES.entrySet()) {
        models.put(entry.getKey(), entry.getValue().apply(modelSet));
      }
      HEAD_MODELS = models.build();
    }
    return HEAD_MODELS.get(materialId);
  }
}
