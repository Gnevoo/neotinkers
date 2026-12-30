package slimeknights.tconstruct.library.client.model.block;

import slimeknights.mantle.util.typed.TypedMap;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
//? if <1.21.5
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.client.model.baked.DynamicModel;
import slimeknights.mantle.client.model.baked.RenderTypeModel;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;
import slimeknights.mantle.client.model.util.ColoredBlockModel;
import slimeknights.mantle.client.model.util.ExtraTextureContext;
import slimeknights.mantle.client.model.util.SimpleBlockModel;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.library.client.model.ModelProperties;
import slimeknights.tconstruct.library.client.model.PerspectiveModel;
import slimeknights.tconstruct.library.client.model.UniqueGuiModel;
import slimeknights.tconstruct.library.fluid.FluidTank;
import slimeknights.tconstruct.smeltery.item.TankItem;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;

/**
 * This model contains a single scalable fluid that can either be statically rendered or rendered in the TESR. It also supports rendering fluids in the item model
 */
@AllArgsConstructor
public class TankModel implements UnbakedGeometry {
  /** Shared loader instance */
  public static final GeometryLoader<TankModel> LOADER = TankModel::deserialize;

  protected final SimpleBlockModel model;
  @Nullable
  protected final SimpleBlockModel gui;
  protected final IncrementalFluidCuboid fluid;
  protected final boolean forceModelFluid;

  @Override
  public void resolveParents(Function<ResourceLocation,UnbakedModel> modelGetter, GeometryContext context) {
    model.resolveParents(modelGetter, context);
    if (gui != null) {
      gui.resolveParents(modelGetter, context);
    }
  }

  @Override
  public BakedModel bake(GeometryContext owner, ModelBaker baker, Function<Material,TextureAtlasSprite> spriteGetter, ModelState transform, ItemOverrides overrides) {
    BakedModel baked = model.bake(owner, baker, spriteGetter, transform, overrides);
    // bake the GUI model if present
    BakedModel bakedGui = baked;
    if (gui != null) {
      bakedGui = gui.bake(owner, baker, spriteGetter, transform, overrides);
    }
    return new Baked(owner, transform, baked, bakedGui, this);
  }

  /**
   * Baked variant to load in the custom overrides
   */
  private static class Baked extends DynamicModel implements PerspectiveModel {
    private final BakedModel gui;
    private final GeometryContext owner;
    private final ModelState originalTransforms;
    @SuppressWarnings("WeakerAccess")
    protected final TankModel original;
    private final FluidPartOverride overrides = new FluidPartOverride();
    private final Cache<CacheKey,BakedModel> cache = CacheBuilder
      .newBuilder()
      .maximumSize(64)
      .build();

    /** Cache key since fluids don't do equality over amount */
    private record CacheKey(FluidStack fluid, int increments) {}

    @SuppressWarnings("WeakerAccess")
    protected Baked(GeometryContext owner, ModelState transforms, BakedModel baked, BakedModel gui, TankModel original) {
      super(baked);
      this.gui = gui;
      this.owner = owner;
      this.originalTransforms = transforms;
      this.original = original;
    }

    @Override
    public BakedModel forDisplay(ItemDisplayContext display) {
      return display == ItemDisplayContext.GUI ? gui : getWrappedModel();
    }

    @Override
    public ItemOverrides getOverrides() {
      return overrides;
    }

    /**
     * Bakes the model with the given fluid element
     * @param owner        Owner for baking, should include the fluid texture
     * @param baseModel    Base model for original elements
     * @param fluid        Fluid element for baking
     * @param color        Color for the fluid part
     * @param luminosity   Luminosity for the fluid part
     * @return  Baked model
     */
    private BakedModel bakeWithFluid(GeometryContext owner, SimpleBlockModel baseModel, BlockElement fluid, int color, int luminosity) {
      // setup for baking, using dynamic location and sprite getter
      Function<Material,TextureAtlasSprite> spriteGetter = Material::sprite;
      TextureAtlasSprite particle = spriteGetter.apply(owner.getMaterial("particle"));
      SimpleBakedModel.Builder builder = SimpleBlockModel.bakedBuilder(owner, ItemOverrides.EMPTY).particle(particle);
      // first, add all regular elements
      for (BlockElement element : baseModel.getElements()) {
        SimpleBlockModel.bakePart(builder, owner, element, spriteGetter, originalTransforms);
      }
      // next, add in the fluid
      ColoredBlockModel.bakePart(builder, owner, fluid, color, luminosity, spriteGetter, originalTransforms);
      return RenderTypeModel.wrap(builder.build(), owner.getRenderType());
    }

    /**
     * Gets the model with the fluid part added
     * @param key  Cache key containing fluid and increments
     * @return  Model with the fluid part
     */
    private BakedModel getModel(CacheKey key) {
      // fetch fluid data
      FluidStack stack = key.fluid();
      FluidVariant variant = stack.toVariant();
      TextureAtlasSprite[] sprites = Objects.requireNonNull(FluidVariantRendering.getSprites(variant), "Fluid has no sprites");
      int color = FluidVariantRendering.getColor(variant);
      int luminosity = FluidVariantAttributes.getLuminance(variant);
      Map<String,Material> textures = ImmutableMap.of(
        "fluid", new Material(InventoryMenu.BLOCK_ATLAS, sprites[0].contents().name()),
        "flowing_fluid", new Material(InventoryMenu.BLOCK_ATLAS, sprites[1].contents().name()));
      GeometryContext textured = new ExtraTextureContext(owner, textures);

      // add fluid part
      BlockElement fluid = original.fluid.getPart(key.increments, FluidVariantAttributes.isLighterThanAir(variant));
      // bake the model
      BakedModel baked = bakeWithFluid(textured, original.model, fluid, color, luminosity);

      // if we have GUI, bake a GUI variant
      if (original.gui != null) {
        baked = new UniqueGuiModel.Baked(baked, bakeWithFluid(textured, original.gui, fluid, color, 0));
      }

      // return what we ended up with
      return baked;
    }

    /**
     * Gets a cached model with the fluid part added
     * @param fluid  Scaled contained fluid
     * @return  Cached model
     */
    private BakedModel getCachedModel(CacheKey fluid) {
      try {
        return cache.get(fluid, () -> getModel(fluid));
      }
      catch(ExecutionException e) {
        TConstruct.LOG.error("Failed to bake the tank model for {}", fluid, e);
        return getWrappedModel();
      }
    }

    /**
     * Gets a cached model with the fluid part added
     * @param fluid     Fluid contained
     * @param capacity  Tank capacity
     * @return  Cached model
     */
    private BakedModel getCachedModel(FluidStack fluid, int capacity) {
      int increments = original.fluid.getIncrements();
      return getCachedModel(new CacheKey(fluid.copy(), Mth.clamp(fluid.getAmount() * increments / capacity, 1, increments)));
    }

    @Override
    protected BakedModel getModel(@Nullable BlockState state, TypedMap data) {
      if (original.forceModelFluid || Config.CLIENT.tankFluidModel.get()) {
        FluidStack fluid = data.get(ModelProperties.FLUID_STACK);
        if (fluid != null && !fluid.isEmpty()) {
          return getCachedModel(fluid, data.getOrDefault(ModelProperties.TANK_CAPACITY, fluid.getAmount()));
        }
      }
      return getWrappedModel();
    }

    /** Override to add the fluid part to the item model */
    private class FluidPartOverride extends ItemOverrides {
      @Override
      public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
        // ensure we have a fluid
        if (stack.isEmpty() || !stack.has(DataComponents.CUSTOM_DATA)) {
          return model;
        }
        // determine fluid
        FluidTank tank = TankItem.getTank(stack);
        if (tank.isEmpty()) {
          return model;
        }
        // always baked model as this override is only used in our model
        return getCachedModel(tank.getFluid(), tank.getCapacity());
      }
    }
  }


  /** Loader for this model */
  public static TankModel deserialize(JsonObject json, JsonDeserializationContext context) {
    SimpleBlockModel model = SimpleBlockModel.deserialize(json, context);
    SimpleBlockModel gui = null;
    if (json.has("gui")) {
      gui = SimpleBlockModel.deserialize(GsonHelper.getAsJsonObject(json, "gui"), context);
    }
    IncrementalFluidCuboid fluid = IncrementalFluidCuboid.fromJson(GsonHelper.getAsJsonObject(json, "fluid"));
    boolean forceModelFluid = GsonHelper.getAsBoolean(json, "render_fluid_in_model", false);
    return new TankModel(model, gui, fluid, forceModelFluid);
  }
}
