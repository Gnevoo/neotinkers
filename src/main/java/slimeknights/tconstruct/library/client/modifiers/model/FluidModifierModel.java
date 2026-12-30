package slimeknights.tconstruct.library.client.modifiers.model;

import com.mojang.math.Transformation;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.material.Fluid;
import org.joml.Vector3f;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.fluid.FluidStack;
import slimeknights.mantle.util.ItemLayerPixels;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.model.FluidContainerModel;
import slimeknights.tconstruct.library.client.model.MaskedItemQuads;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** Model for a fluid in a tool. */
public record FluidModifierModel(@Nullable Material small, @Nullable Material large, ToolTankHelper tankHelper) implements SimpleModifierModel {
  public static final RecordLoadable<FluidModifierModel> LOADER = RecordLoadable.create(
    ModifierModel.MATERIAL_LOADABLE.nullableField("mask", FluidModifierModel::small),
    ModifierModel.MATERIAL_LOADABLE.nullableField("mask_large", FluidModifierModel::large),
    ToolTankHelper.LOADABLE.defaultField("tank_helper", ToolTankHelper.TANK_HELPER, false, FluidModifierModel::tankHelper),
    FluidModifierModel::new);

  /** Translation to and from the vanilla block origin at 0.5, as tool transforms use the origin at 0 */
  private static final Transformation BLOCK_ORIGIN = new Transformation(new Vector3f(0.5f, 0.5f, 0.5f), null, null, null);
  private static final Transformation ITEM_ORIGIN = new Transformation(new Vector3f(-0.5f, -0.5f, -0.5f), null, null, null);

  /** Instance with default tank helper */
  public FluidModifierModel(@Nullable Material small, @Nullable Material large) {
    this(small, large, ToolTankHelper.TANK_HELPER);
  }

  /** Cache key for {@link #getCacheKey(IToolStackView, ModifierEntry)} */
  private record CacheKey(Fluid fluid) {}

  @Nullable
  @Override
  public Object getCacheKey(IToolStackView tool, ModifierEntry modifier) {
    FluidStack fluid = tankHelper().getFluid(tool);
    if (!fluid.isEmpty()) {
      // 1.21: FluidStack is component-backed and no longer exposes a tag; key on the fluid only
      return new CacheKey(fluid.getFluid());
    }
    return null;
  }

  @Override
  public RecordLoadable<FluidModifierModel> getLoader() {
    return LOADER;
  }

  @Override
  public void addQuads(IToolStackView tool, ModifierEntry modifier, Function<Material, TextureAtlasSprite> spriteGetter, Transformation transforms, boolean isLarge, int startTintIndex, Consumer<Collection<BakedQuad>> quadConsumer, @Nullable ItemLayerPixels pixels) {
    // ensure template exists
    Material template = isLarge ? large() : small();
    if (template != null) {
      // ensure we have fluid
      FluidStack fluid = tankHelper().getFluid(tool);
      if (!fluid.isEmpty()) {
        addQuads(fluid, template, spriteGetter, transforms, quadConsumer);
      }
    }
  }

  /**
   * Converts a tool transform, which rotates around the origin at 0, into the transform vanilla face baking expects, which rotates around the block origin at 0.5.
   * @param transform  Tool transform
   * @return  Equivalent transform around the block origin
   */
  private static Transformation toBlockOrigin(Transformation transform) {
    if (Transformation.identity().equals(transform)) {
      return transform;
    }
    return ITEM_ORIGIN.compose(transform).compose(BLOCK_ORIGIN);
  }

  /** Adds quads for the given fluid */
  public static void addQuads(FluidStack fluid, Material template, Function<Material,TextureAtlasSprite> spriteGetter, Transformation transforms, Consumer<Collection<BakedQuad>> quadConsumer) {
    // fluid properties
    FluidVariant variant = fluid.toVariant();
    TextureAtlasSprite fluidSprite = FluidVariantRendering.getSprite(variant);
    if (fluidSprite == null) {
      TConstruct.LOG.warn("No sprite for fluid {}, skipping its modifier quads", variant);
      return;
    }

    // bake the template as a mask with the fluid texture, like the fluid container model
    TextureAtlasSprite maskSprite = spriteGetter.apply(template);
    MaskedItemQuads.SimpleModelState state = new MaskedItemQuads.SimpleModelState(toBlockOrigin(transforms).compose(FluidContainerModel.FLUID_TRANSFORM)/*? if <1.21.5 {*/, false/*?}*/);
    int color = FluidVariantRendering.getColor(variant);
    int luminosity = FluidVariantAttributes.getLuminance(variant);
    List<BakedQuad> fluidQuads = MaskedItemQuads.bake(maskSprite, fluidSprite, -1, color, luminosity, state);
    quadConsumer.accept(fluidQuads);
  }
}
