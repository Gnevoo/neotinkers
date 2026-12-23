package slimeknights.tconstruct.library.client.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemDisplayContext;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;
import slimeknights.mantle.client.model.util.SimpleBlockModel;

import java.util.function.Function;

/** Model providing a variant for the GUI */
@RequiredArgsConstructor
public class UniqueGuiModel implements UnbakedGeometry {
  /** Shared loader instance */
  public static final GeometryLoader<UniqueGuiModel> LOADER = UniqueGuiModel::deserialize;

  protected final SimpleBlockModel model;
  protected final SimpleBlockModel gui;

  @Override
  public void resolveParents(Function<ResourceLocation,UnbakedModel> modelGetter, GeometryContext context) {
    model.resolveParents(modelGetter, context);
    gui.resolveParents(modelGetter, context);
  }

  @Override
  public BakedModel bake(GeometryContext owner, ModelBaker baker, Function<Material,TextureAtlasSprite> spriteGetter, ModelState transform, ItemOverrides overrides) {
    return new Baked(
      model.bake(owner, baker, spriteGetter, transform, overrides),
      gui.bake(owner, baker, spriteGetter, transform, overrides)
    );
  }

  /** Wrapper that swaps the model for the GUI */
  public static class Baked extends ForwardingBakedModel implements PerspectiveModel {
    private final BakedModel gui;

    public Baked(BakedModel base, BakedModel gui) {
      this.wrapped = base;
      this.gui = gui;
    }

    @Override
    public BakedModel forDisplay(ItemDisplayContext display) {
      return display == ItemDisplayContext.GUI ? gui : wrapped;
    }
  }

  /** Loader for this model */
  public static UniqueGuiModel deserialize(JsonObject json, JsonDeserializationContext context) {
    return new UniqueGuiModel(
      SimpleBlockModel.deserialize(json, context),
      SimpleBlockModel.deserialize(GsonHelper.getAsJsonObject(json, "gui"), context)
    );
  }
}
