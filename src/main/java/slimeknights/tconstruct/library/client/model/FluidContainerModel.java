/*
 * Minecraft Forge
 * Copyright (c) 2016-2021.
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation version 2.1
 * of the License.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301  USA
 */

package slimeknights.tconstruct.library.client.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.math.Transformation;
import lombok.RequiredArgsConstructor;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockMath;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import slimeknights.mantle.client.model.baked.LayeredModel;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;
import slimeknights.mantle.client.model.util.GeometryContextWrapper;
import slimeknights.mantle.client.model.util.MantleItemLayerModel;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.fluid.FluidTransferHelper;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Item model for a fluid container, with baked tints and fluid stack sensitive models.
 * Does not handle covers.
 */
public record FluidContainerModel(FluidStack fluid, boolean flipGas) implements UnbakedGeometry {
  public static final GeometryLoader<FluidContainerModel> LOADER = FluidContainerModel::deserialize;

  /** Transform that moves the fluid slightly forward in Z to avoid z-fighting with the base */
  public static final Transformation FLUID_TRANSFORM = new Transformation(new Vector3f(), /*? if <1.19.3 {*//*null*//*?} else {*/new Quaternionf()/*?}*/, new Vector3f(1, 1, 1.002f), /*? if <1.19.3 {*//*null*//*?} else {*/new Quaternionf()/*?}*/);

  /** Deserializes this model from JSON */
  public static FluidContainerModel deserialize(JsonObject json, JsonDeserializationContext context) {
    FluidStack fluidStack = FluidStack.EMPTY;
    // parse the fluid
    if (json.has("fluid")) {
      JsonElement fluidElement = json.get("fluid");
      Fluid fluid;
      if (fluidElement.isJsonObject()) {
        JsonObject fluidObject = fluidElement.getAsJsonObject();
        fluid = Loadables.FLUID.getIfPresent(fluidObject, "name");
        // 1.21: FluidStack is component-backed; the legacy 'nbt' tag on the model fluid is no longer supported
      } else {
        fluid = Loadables.FLUID.convert(fluidElement, "fluid");
      }
      fluidStack = new FluidStack(fluid, FluidStack.BUCKET);
    }
    boolean flipGas = GsonHelper.getAsBoolean(json, "flip_gas", true);
    return new FluidContainerModel(fluidStack, flipGas);
  }

  /** Gets the given sprite, or null if the texture is not present in the model */
  @Nullable
  private static TextureAtlasSprite getSprite(GeometryContext context, Function<Material,TextureAtlasSprite> spriteGetter, String key) {
    if (context.hasMaterial(key)) {
      return spriteGetter.apply(context.getMaterial(key));
    }
    return null;
  }

  /** Bakes the model for the given fluid variant */
  private static BakedModel bakeInternal(GeometryContext context, Function<Material,TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides, FluidVariant variant, boolean flipGas) {
    // get basic sprites
    TextureAtlasSprite baseSprite = getSprite(context, spriteGetter, "base");
    TextureAtlasSprite fluidSprite = variant.isBlank() ? null : FluidVariantRendering.getSprite(variant);

    // determine particle
    TextureAtlasSprite particleSprite = getSprite(context, spriteGetter, "particle");
    if (particleSprite == null) particleSprite = fluidSprite;
    if (particleSprite == null) particleSprite = baseSprite;
    if (particleSprite == null) {
      TConstruct.LOG.error("No valid particle sprite for fluid container model, you should supply either 'base' or 'particle'");
      particleSprite = spriteGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, MissingTextureAtlasSprite.getLocation()));
    }

    // if its a gas and we flipping, flip it
    if (flipGas && !variant.isBlank() && FluidVariantAttributes.isLighterThanAir(variant)) {
      modelState = new MaskedItemQuads.SimpleModelState(modelState.getRotation().compose(new Transformation(null, new Quaternionf(0, 0, 1, 0), null, null))/*? if <1.21.5 {*/, modelState.isUvLocked()/*?}*/);
    }

    // start building the model
    LayeredModel.Builder modelBuilder = LayeredModel.builder(context, false, particleSprite, overrides);

    // add in the base
    if (baseSprite != null) {
      // item layers transform vertices directly, so convert the block centered model rotation to the corner origin
      Transformation rotation = modelState.getRotation();
      if (!Transformation.identity().equals(rotation)) {
        rotation = BlockMath.blockCenterToCorner(rotation);
      }
      modelBuilder.addQuads(context.getRenderType(), MantleItemLayerModel.getQuadsForSprite(-1, 0, baseSprite, rotation, 0));
    }

    // add in fluid
    if (fluidSprite != null) {
      TextureAtlasSprite maskSprite = spriteGetter.apply(context.getMaterial("fluid"));
      ModelState fluidState = new MaskedItemQuads.SimpleModelState(modelState.getRotation().compose(FLUID_TRANSFORM)/*? if <1.21.5 {*/, modelState.isUvLocked()/*?}*/);
      List<BakedQuad> quads = MaskedItemQuads.bake(maskSprite, fluidSprite, 1, FluidVariantRendering.getColor(variant), FluidVariantAttributes.getLuminance(variant), fluidState);
      modelBuilder.addQuads(context.getRenderType(), quads);
    }
    return modelBuilder.build();
  }

  @Override
  public BakedModel bake(GeometryContext context, ModelBaker bakery, Function<Material,TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides) {
    // We need to disable GUI 3D and block lighting for this to render properly
    context = new FlatContext(context);
    // fluid sprites are not available until the atlas is uploaded, so the fluid is always added when the item is first rendered
    overrides = new FluidOverrideHandler(context, overrides, modelState, fluid.toVariant(), flipGas);
    return bakeInternal(context, spriteGetter, modelState, overrides, FluidVariant.blank(), flipGas);
  }

  /** Context that disables GUI 3D and block lighting, needed for fluids in items to render flat and bright */
  private static final class FlatContext extends GeometryContextWrapper {
    FlatContext(GeometryContext base) {
      super(base);
    }

    @Override
    public boolean isGui3d() {
      return false;
    }

    @Override
    public boolean useBlockLight() {
      return false;
    }
  }

  /** Handles swapping the model based on the fluid set in the model, or the contained fluid if the model has none */
  @RequiredArgsConstructor
  private static final class FluidOverrideHandler extends ItemOverrides {
    /** Cache of the baked models, keyed by fluid variant since a stack also compares its amount */
    private final Map<FluidVariant,BakedModel> cache = new ConcurrentHashMap<>();

    private final GeometryContext context;
    private final ItemOverrides nested;
    private final ModelState modelState;
    /** Fluid set in the model, blank to use the fluid contained in the stack */
    private final FluidVariant fixedFluid;
    private final boolean flipGas;

    /** Gets the model directly, for creating the cached models */
    private BakedModel getUncachedModel(FluidVariant fluid) {
      return bakeInternal(context, Material::sprite, modelState, ItemOverrides.EMPTY, fluid, flipGas);
    }

    @Override
    public BakedModel resolve(BakedModel originalModel, ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
      BakedModel overriden = nested.resolve(originalModel, stack, world, entity, seed);
      if (overriden != originalModel) return overriden;
      if (!fixedFluid.isBlank()) {
        return cache.computeIfAbsent(fixedFluid, this::getUncachedModel);
      }
      if (!stack.isEmpty()) {
        Storage<FluidVariant> storage = ContainerItemContext.withConstant(stack).find(FluidStorage.ITEM);
        if (storage != null) {
          FluidStack fluid = FluidTransferHelper.getDrainable(storage, null);
          if (!fluid.isEmpty()) {
            return cache.computeIfAbsent(fluid.toVariant(), this::getUncachedModel);
          }
        }
      }
      return originalModel;
    }
  }
}
