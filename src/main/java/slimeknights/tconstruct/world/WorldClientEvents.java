package slimeknights.tconstruct.world;

import com.google.common.base.Suppliers;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.PiglinHeadModel;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import slimeknights.mantle.data.listener.ReloadListeners;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.ClientEventBase;
import slimeknights.tconstruct.library.client.particle.SlimeParticle;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.shared.block.SlimeType;
import slimeknights.tconstruct.tools.client.SlimeskullArmorRenderer;
import slimeknights.tconstruct.tools.data.material.MaterialIds;
import slimeknights.tconstruct.world.block.FoliageType;
import slimeknights.tconstruct.world.client.DragonSkullModel;
import slimeknights.tconstruct.world.client.SkullModelHelper;
import slimeknights.tconstruct.world.client.SlimeColorReloadListener;
import slimeknights.tconstruct.world.client.SlimeColorizer;
import slimeknights.tconstruct.world.client.TerracubeRenderer;
import slimeknights.tconstruct.world.client.TinkerSlimeRenderer;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * Client setup of the world package
 */
public class WorldClientEvents extends ClientEventBase {
  /** Registers the slime colors, particles, models, renderers and color handlers */
  public static void init() {
    // slime colors
    for (FoliageType type : FoliageType.values()) {
      ReloadListeners.resources(TConstruct.getResource("slime_colors/" + type.getSerializedName()), new SlimeColorReloadListener(type));
    }

    // particle factories
    ParticleFactoryRegistry.getInstance().register(TinkerWorld.skySlimeParticle.get(), new SlimeParticle.Factory(SlimeType.SKY));
    ParticleFactoryRegistry.getInstance().register(TinkerWorld.enderSlimeParticle.get(), new SlimeParticle.Factory(SlimeType.ENDER));
    ParticleFactoryRegistry.getInstance().register(TinkerWorld.terracubeParticle.get(), new SlimeParticle.Factory(Items.CLAY_BALL));

    // model layers
    // TODO: do we really need a separate copy of each head for each mob, or can we reuse them?
    Supplier<LayerDefinition> normalHead = /*? if <1.17 {*//*() -> () -> new SkullModel(0, 0, 64, 32)*//*?} else {*/Suppliers.memoize(SkullModel::createMobHeadLayer)/*?}*/;
    Supplier<LayerDefinition> customHead = Suppliers.memoize(() -> SkullModelHelper.createHeadLayer(0, 0, 32, 16));
    Supplier<LayerDefinition> headOverlayCustom = Suppliers.memoize(() -> SkullModelHelper.createHeadHatLayer(0, 16, 32, 32));
    registerLayerDefinition(TinkerHeadType.BLAZE, normalHead);
    registerLayerDefinition(TinkerHeadType.ENDERMAN, customHead);
    registerLayerDefinition(TinkerHeadType.STRAY, headOverlayCustom);

    // zombie
    registerLayerDefinition(TinkerHeadType.HUSK, Suppliers.memoize(() -> SkullModelHelper.createHeadLayer(0, 0, 64, 64)));
    registerLayerDefinition(TinkerHeadType.DROWNED, headOverlayCustom);

    // spiders
    Supplier<LayerDefinition> spiderHead = Suppliers.memoize(() -> SkullModelHelper.createHeadLayer(32, 4, 64, 32));
    registerLayerDefinition(TinkerHeadType.SPIDER, spiderHead);
    registerLayerDefinition(TinkerHeadType.CAVE_SPIDER, spiderHead);

    // piglin
    Supplier<LayerDefinition> piglinHead = /*? if <1.17 {*//*() -> PiglinHeadModel::new*//*?} else {*/Suppliers.memoize(() -> LayerDefinition.create(PiglinHeadModel.createHeadModel(), 64, 64))/*?}*/;
    //? if <1.19.3
    /*registerLayerDefinition(TinkerHeadType.PIGLIN, piglinHead);*/
    registerLayerDefinition(TinkerHeadType.PIGLIN_BRUTE, piglinHead);
    registerLayerDefinition(TinkerHeadType.ZOMBIFIED_PIGLIN, piglinHead);

    // crafted
    EntityModelLayerRegistry.registerModelLayer(SkullModelHelper.FLUID_CANNON, headOverlayCustom::get);
    //? if >=1.21.4
    /*EntityModelLayerRegistry.registerModelLayer(TerracubeRenderer.LAYER, TerracubeRenderer::createLayer);*/

    // entity renderers
    EntityRendererRegistry.register(TinkerWorld.skySlimeEntity.get(), TinkerSlimeRenderer.SKY_SLIME_FACTORY);
    EntityRendererRegistry.register(TinkerWorld.enderSlimeEntity.get(), TinkerSlimeRenderer.ENDER_SLIME_FACTORY);
    EntityRendererRegistry.register(TinkerWorld.terracubeEntity.get(), TerracubeRenderer::new);

    // skull textures
    registerHeadModel(TinkerHeadType.BLAZE, MaterialIds.blaze, ResourceLocation.parse(/*? if >=26.1 {*//*"textures/entity/blaze/blaze.png"*//*?} else {*/"textures/entity/blaze.png"/*?}*/));
    registerHeadModel(TinkerHeadType.ENDERMAN, MaterialIds.enderPearl, TConstruct.getResource("textures/entity/skull/enderman.png"));
    SlimeskullArmorRenderer.registerHeadModel(MaterialIds.dragonScale, modelSet -> new DragonSkullModel(/*? if >=1.17 {*/modelSet.bakeLayer(ModelLayers.DRAGON_SKULL)/*?}*/), ResourceLocation.parse("textures/entity/enderdragon/dragon.png"));
    SlimeskullArmorRenderer.registerHeadModel(MaterialIds.gunpowder, ModelLayers.CREEPER_HEAD, ResourceLocation.parse("textures/entity/creeper/creeper.png"));
    // skeleton
    SlimeskullArmorRenderer.registerHeadModel(MaterialIds.bone, ModelLayers.SKELETON_SKULL, ResourceLocation.parse("textures/entity/skeleton/skeleton.png"));
    SlimeskullArmorRenderer.registerHeadModel(MaterialIds.necroticBone, ModelLayers.WITHER_SKELETON_SKULL, ResourceLocation.parse("textures/entity/skeleton/wither_skeleton.png"));
    registerHeadModel(TinkerHeadType.STRAY, MaterialIds.ice, TConstruct.getResource("textures/entity/skull/stray.png"));
    // zombies
    SlimeskullArmorRenderer.registerHeadModel(MaterialIds.leather, ModelLayers.ZOMBIE_HEAD, ResourceLocation.parse("textures/entity/zombie/zombie.png"));
    registerHeadModel(TinkerHeadType.HUSK, MaterialIds.iron, ResourceLocation.parse("textures/entity/zombie/husk.png"));
    registerHeadModel(TinkerHeadType.DROWNED, MaterialIds.copper, TConstruct.getResource("textures/entity/skull/drowned.png"));
    // spider
    registerHeadModel(TinkerHeadType.SPIDER, MaterialIds.string, ResourceLocation.parse("textures/entity/spider/spider.png"));
    registerHeadModel(TinkerHeadType.CAVE_SPIDER, MaterialIds.darkthread, ResourceLocation.parse("textures/entity/spider/cave_spider.png"));
    // piglins
    /*? if <1.19.3 {*//*registerPiglinHeadModel(TinkerHeadType.PIGLIN, MaterialIds.gold*//*?} else {*/SlimeskullArmorRenderer.registerPiglinHeadModel(MaterialIds.gold, ModelLayers.PIGLIN_HEAD/*?}*/, ResourceLocation.parse("textures/entity/piglin/piglin.png"));
    registerPiglinHeadModel(TinkerHeadType.PIGLIN_BRUTE, MaterialIds.roseGold, ResourceLocation.parse("textures/entity/piglin/piglin_brute.png"));
    registerPiglinHeadModel(TinkerHeadType.ZOMBIFIED_PIGLIN, MaterialIds.pigIron, ResourceLocation.parse("textures/entity/piglin/zombified_piglin.png"));
    // crafted
    SlimeskullArmorRenderer.registerHeadModel(MaterialIds.knightmetal, SkullModelHelper.FLUID_CANNON, TConstruct.getResource("textures/entity/skull/fluid_cannon.png"));

    // block colors - slime plants
    for (FoliageType type : FoliageType.values()) {
      ColorProviderRegistry.BLOCK.register(
        (state, reader, pos, index) -> getSlimeColorByPos(pos, type, null),
        TinkerWorld.vanillaSlimeGrass.get(type), TinkerWorld.earthSlimeGrass.get(type), TinkerWorld.skySlimeGrass.get(type),
        TinkerWorld.enderSlimeGrass.get(type), TinkerWorld.ichorSlimeGrass.get(type));
      ColorProviderRegistry.BLOCK.register(
        (state, reader, pos, index) -> getSlimeColorByPos(pos, type, SlimeColorizer.LOOP_OFFSET),
        TinkerWorld.slimeLeaves.get(type));
      ColorProviderRegistry.BLOCK.register(
        (state, reader, pos, index) -> getSlimeColorByPos(pos, type, null),
        TinkerWorld.slimeFern.get(type), TinkerWorld.slimeTallGrass.get(type), TinkerWorld.pottedSlimeFern.get(type));
    }

    // block colors - vines
    ColorProviderRegistry.BLOCK.register(
      (state, reader, pos, index) -> getSlimeColorByPos(pos, FoliageType.SKY, SlimeColorizer.LOOP_OFFSET),
      TinkerWorld.skySlimeVine.get());
    ColorProviderRegistry.BLOCK.register(
      (state, reader, pos, index) -> getSlimeColorByPos(pos, FoliageType.ENDER, SlimeColorizer.LOOP_OFFSET),
      TinkerWorld.enderSlimeVine.get());

    // item colors - slime grass items
    registerBlockItemColorAlias(TinkerWorld.vanillaSlimeGrass);
    registerBlockItemColorAlias(TinkerWorld.earthSlimeGrass);
    registerBlockItemColorAlias(TinkerWorld.skySlimeGrass);
    registerBlockItemColorAlias(TinkerWorld.enderSlimeGrass);
    registerBlockItemColorAlias(TinkerWorld.ichorSlimeGrass);
    // item colors - plant items
    registerBlockItemColorAlias(TinkerWorld.slimeLeaves);
    registerBlockItemColorAlias(TinkerWorld.slimeFern);
    registerBlockItemColorAlias(TinkerWorld.slimeTallGrass);
    registerBlockItemColorAlias(TinkerWorld.skySlimeVine);
    registerBlockItemColorAlias(TinkerWorld.enderSlimeVine);
  }

  /**
   * Block colors for a slime type
   * @param pos   Block position
   * @param type  Slime foliage color
   * @param add   Offset position
   * @return  Color for the given position, or the default if position is null
   */
  private static int getSlimeColorByPos(@Nullable BlockPos pos, FoliageType type, @Nullable BlockPos add) {
    if (pos == null) {
      return type.getColor();
    }
    if (add != null) {
      pos = pos.offset(add);
    }

    return SlimeColorizer.getColorForPos(pos, type);
  }

  /** Registers a skull with the entity renderer and the slimeskull renderer */
  private static void registerHeadModel(TinkerHeadType skull, MaterialId materialId, ResourceLocation texture) {
    SkullBlockRenderer.SKIN_BY_TYPE.put(skull, texture);
    SlimeskullArmorRenderer.registerHeadModel(materialId, SkullModelHelper.HEAD_LAYERS.get(skull), texture);
  }

  /** Registers a piglin skull with the entity renderer and the slimeskull renderer */
  private static void registerPiglinHeadModel(TinkerHeadType skull, MaterialId materialId, ResourceLocation texture) {
    SkullBlockRenderer.SKIN_BY_TYPE.put(skull, texture);
    SlimeskullArmorRenderer.registerPiglinHeadModel(materialId, SkullModelHelper.HEAD_LAYERS.get(skull), texture);
  }

  /** Registers a head model layer */
  private static void registerLayerDefinition(TinkerHeadType head, Supplier<LayerDefinition> supplier) {
    EntityModelLayerRegistry.registerModelLayer(SkullModelHelper.HEAD_LAYERS.get(head), supplier::get);
    //? if <1.17
    /*SkullBlockRenderer.MODEL_BY_TYPE.put(head, supplier.get().create());*/
  }
}
