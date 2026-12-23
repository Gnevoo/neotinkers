package slimeknights.tconstruct.library.client.model.tools;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.Mantle;
import slimeknights.mantle.client.model.RetexturedModel;
import slimeknights.mantle.client.model.RetexturedModel.RetexturedContext;
import slimeknights.mantle.client.model.baked.DynamicModel;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;
import slimeknights.mantle.client.model.util.ColoredBlockModel;
import slimeknights.mantle.client.model.util.ColoredBlockModel.ColorData;
import slimeknights.mantle.client.model.util.ExtraTextureContext;
import slimeknights.mantle.client.model.util.ModelHelper;
import slimeknights.mantle.client.model.util.SimpleBlockModel;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.array.ArrayLoadable;
import slimeknights.mantle.data.loadable.primitive.StringLoadable;
import slimeknights.mantle.util.RetexturedHelper;
import slimeknights.mantle.util.typed.TypedMap;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo.TintedSprite;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfoLoader;
import slimeknights.tconstruct.library.client.model.ModelProperties;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.nbt.MaterialIdNBT;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;

/**
 * Model that handles dynamic materials using the block model elements style.
 * When used for tools, notably does not handle modifier models, just materials are considered.
 * @see MaterialModel
 * @see ToolModel
 */
@RequiredArgsConstructor
public class MaterialBlockModel implements UnbakedGeometry {
  /** Location for dynamic baking */
  private static final ResourceLocation BAKE_LOCATION = Mantle.getResource("material_block_dynamic");
  /** Loadable for the list of material textures */
  private static final Loadable<Set<String>> MATERIAL = StringLoadable.DEFAULT.set(ArrayLoadable.COMPACT);
  /** Loadable for the list of parts, each a list of material textures */
  private static final Loadable<List<Set<String>>> PARTS = StringLoadable.DEFAULT.set(ArrayLoadable.COMPACT_OR_EMPTY).list(1);
  /** Shared loader instance */
  public static final GeometryLoader<MaterialBlockModel> LOADER = MaterialBlockModel::deserialize;

  public enum ModelType { TOOL, PART, ANVIL }

  /** Block model to retexture. Expected each element is a single material or not a material, no multiple or mixed. */
  private final SimpleBlockModel model;
  /** List of parts, each is a set of materials to retexture */
  private final List<Set<String>> parts;
  /** Type of model to create. */
  private final ModelType type;

  /** Loads a material block model from JSON */
  public static MaterialBlockModel deserialize(JsonObject json, JsonDeserializationContext context) {
    SimpleBlockModel model = SimpleBlockModel.deserialize(json, context);

    // if retextured is set, using the anvil style model
    if (json.has("retextured")) {
      return new MaterialBlockModel(model, List.of(MATERIAL.getIfPresent(json, "retextured")), ModelType.ANVIL);
    }
    // if material is set, using the parts model
    if (json.has("material")) {
      return new MaterialBlockModel(model, List.of(MATERIAL.getIfPresent(json, "material")), ModelType.PART);
    }
    // otherwise, using the tool model
    return new MaterialBlockModel(model, PARTS.getIfPresent(json, "parts"), ModelType.TOOL);
  }

  @Override
  public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter, GeometryContext context) {
    model.resolveParents(modelGetter, context);
  }

  @Override
  public BakedModel bake(GeometryContext owner, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState transform, ItemOverrides overrides) {
    BakedModel baked = model.bake(owner, baker, spriteGetter, transform, overrides);
    List<Set<String>> parts = this.parts.stream().map(part -> RetexturedModel.getAllRetextured(owner, model, part)).toList();

    // part model - fetches material from NBT field
    if (type == ModelType.PART) {
      return new BakedPart(baked, owner, model, transform, parts.get(0));
    }
    // anvil model - fetches material from NBT field, but can also choose block texture
    if (type == ModelType.ANVIL) {
      return new BakedAnvil(baked, owner, model, transform, parts.get(0));
    }
    // for tools with just one material, use simpler tool model
    if (parts.size() == 1) {
      return new SimpleBakedTool(baked, owner, model, transform, parts.get(0));
    }
    // standard tool with multiple materials
    return new BakedTool(baked, owner, model, transform, parts);
  }

  /** Common logic between all variants of baking */
  private static abstract class AbstractBaked<T,P> extends DynamicModel {
    protected final GeometryContext owner;
    protected final SimpleBlockModel model;
    protected final ModelState transform;
    protected final TypedMap.Key<P> property;

    private AbstractBaked(BakedModel original, GeometryContext owner, SimpleBlockModel model, ModelState transform, TypedMap.Key<P> property) {
      super(original);
      this.owner = owner;
      this.model = model;
      this.transform = transform;
      this.property = property;
    }

    /** Fetches textures from the materials for baking */
    protected abstract void fetchMaterials(T materials, Function<Material, TextureAtlasSprite> spriteGetter, Map<String, Material> replacements, Map<String, TintedSprite> tints);

    /** Fetches a single material. For use in {@link #fetchMaterials(Object, Function, Map, Map)} */
    protected void fetchMaterial(MaterialVariantId material, Set<String> retextured, Function<Material, TextureAtlasSprite> spriteGetter, Map<String, Material> replacements, Map<String, TintedSprite> tints) {
      // fetch render info
      Optional<MaterialRenderInfo> optional = MaterialRenderInfoLoader.INSTANCE.getRenderInfo(material);
      if (optional.isPresent()) {
        MaterialRenderInfo info = optional.get();

        // may have multiple names going to the same texture
        Map<Material, TintedSprite> seen = new HashMap<>();
        for (String name : retextured) {
          Material texture = owner.getMaterial(name);
          TintedSprite tinted = seen.get(texture);
          if (tinted == null) {
            tinted = info.getSprite(texture, spriteGetter);
            seen.put(texture, tinted);
          }
          TextureAtlasSprite sprite = tinted.sprite();
          // bit annoying that we have to unwrap the sprite, but its needed to be fetched to check if its present
          replacements.put(name, new Material(sprite.atlasLocation(), sprite.contents().name()));
          // if we have a transform, save that with the name too
          if (tinted.color() != -1 || tinted.emissivity() > 0) {
            tints.put('#' + name, tinted);
          }
        }
      }
    }

    /** Retextures with the given materials list */
    protected BakedModel bakeWith(T materials) {
      // map of name to replacement texture
      Map<String,Material> replacements = new HashMap<>();
      // map of name to tint to apply, will likely be smaller than replacement textures
      Map<String,TintedSprite> tints = new HashMap<>();

      // delegate material fetching
      Function<Material,TextureAtlasSprite> spriteGetter = Material::sprite;
      fetchMaterials(materials, spriteGetter, replacements, tints);

      // quick exit in case we found nothing, should never happen
      if (replacements.isEmpty()) {
        return getWrappedModel();
      }

      // create context to swap the textures
      GeometryContext retextureContext = new ExtraTextureContext(owner, replacements);

      // if no parts need colors, we can just use standard baking
      if (tints.isEmpty()) {
        return model.bakeDynamic(retextureContext, transform);
      }

      // need to tint or apply light to some textures: build the color data to apply per part
      // for simplicity, assume the whole part is tinted if any face has a tint. Build your model to separate distinct material faces if needed
      List<BlockElement> elements = model.getElements();
      List<ColorData> colorData = new ArrayList<>(elements.size());
      for (BlockElement part : elements) {
        TintedSprite tint = null;
        for (BlockElementFace face : part.faces.values()) {
          TintedSprite faceTint = tints.get(face.texture());
          if (faceTint != null) {
            tint = faceTint;
            break;
          }
        }
        colorData.add(tint == null ? ColorData.DEFAULT : new ColorData(tint.color(), tint.emissivity(), null));
      }
      return ColoredBlockModel.bakeModel(retextureContext, elements, colorData, spriteGetter, transform, getWrappedModel().getOverrides());
    }

    /** Gets the cached model for the given materials. */
    protected abstract BakedModel getCachedModel(P materials);

    @Override
    protected BakedModel getModel(@Nullable BlockState state, TypedMap data) {
      P materials = data.get(property);
      if (materials != null) {
        return getCachedModel(materials);
      }
      return getWrappedModel();
    }
  }

  /** Custom overrides logic to sub in materials from NBT. */
  private static class MaterialsOverrides extends NestedOverrides {
    private final AbstractBaked<?, MaterialIdNBT> baked;
    public MaterialsOverrides(AbstractBaked<?,MaterialIdNBT> baked, ItemOverrides nested) {
      super(nested);
      this.baked = baked;
    }

    @Nullable
    @Override
    public BakedModel resolve(BakedModel originalModel, ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
      BakedModel resolved = super.resolve(originalModel, stack, world, entity, seed);
      if (resolved != originalModel) {
        return resolved;
      }
      if (stack.isEmpty() || !stack.has(DataComponents.CUSTOM_DATA)) {
        return originalModel;
      }
      return baked.getCachedModel(MaterialIdNBT.from(stack));
    }
  }

  /** Baked model for tools with multiple materials. */
  private static class BakedTool extends AbstractBaked<MaterialIdNBT,MaterialIdNBT> {
    /** Cache of texture name to baked model */
    private final Cache<MaterialIdNBT, BakedModel> cache = CacheBuilder
      .newBuilder()
      // ensure we can display every single tool that shows in JEI, plus a couple extra
      .maximumSize(MaterialRenderInfoLoader.INSTANCE.getAllRenderInfos().size() * 3L / 2)
      .build();

    private final List<Set<String>> parts;
    @Getter
    private final ItemOverrides overrides;
    private BakedTool(BakedModel original, GeometryContext owner, SimpleBlockModel model, ModelState transform, List<Set<String>> parts) {
      super(original, owner, model, transform, ModelProperties.MATERIALS);
      this.parts = parts;
      this.overrides = new MaterialsOverrides(this, original.getOverrides());
    }

    @Override
    protected void fetchMaterials(MaterialIdNBT materials, Function<Material, TextureAtlasSprite> spriteGetter, Map<String, Material> replacements, Map<String, TintedSprite> tints) {
      for (int i = 0; i < parts.size(); i++) {
        fetchMaterial(materials.getMaterial(i), parts.get(i), spriteGetter, replacements, tints);
      }
    }

    @Override
    protected BakedModel getCachedModel(MaterialIdNBT materials) {
      if (!materials.getMaterials().isEmpty()) {
        try {
          return cache.get(materials, () -> bakeWith(materials));
        } catch (ExecutionException e) {
          TConstruct.LOG.error("Failed to get tool model from cache", e);
        }
      }
      return getWrappedModel();
    }
  }

  /** Common logic between tool parts and tools with just 1 material. */
  private static abstract class BakedSingleMaterial<P> extends AbstractBaked<MaterialVariantId,P> {
    /** Cache of texture name to baked model */
    private final Map<MaterialVariantId, BakedModel> cache = new ConcurrentHashMap<>();

    protected final Set<String> retexture;
    private final Function<MaterialVariantId, BakedModel> baker = this::bakeWith;

    private BakedSingleMaterial(BakedModel original, GeometryContext owner, SimpleBlockModel model, ModelState transform, Set<String> retexture, TypedMap.Key<P> property) {
      super(original, owner, model, transform, property);
      this.retexture = retexture;
    }

    /** Gets the model for the given material */
    public BakedModel getCachedModel(MaterialVariantId material) {
      if (MaterialId.UNKNOWN.equals(material)) {
        return getWrappedModel();
      }
      return cache.computeIfAbsent(material, baker);
    }

    @Override
    protected void fetchMaterials(MaterialVariantId materials, Function<Material, TextureAtlasSprite> spriteGetter, Map<String, Material> replacements, Map<String, TintedSprite> tints) {
      fetchMaterial(materials, retexture, spriteGetter, replacements, tints);
    }
  }

  /** Baked model for tools with just 1 material. */
  private static class SimpleBakedTool extends BakedSingleMaterial<MaterialIdNBT> {
    @Getter
    private final ItemOverrides overrides;
    private SimpleBakedTool(BakedModel original, GeometryContext owner, SimpleBlockModel model, ModelState transform, Set<String> retexture) {
      super(original, owner, model, transform, retexture, ModelProperties.MATERIALS);
      this.overrides = new MaterialsOverrides(this, original.getOverrides());
    }

    @Override
    protected BakedModel getCachedModel(MaterialIdNBT materials) {
      return getCachedModel(materials.getMaterial(0));
    }
  }

  /** Baked model for tool parts. */
  private static class BakedPart extends BakedSingleMaterial<MaterialVariantId> {
    @Getter
    private final ItemOverrides overrides;
    private BakedPart(BakedModel original, GeometryContext owner, SimpleBlockModel model, ModelState transform, Set<String> retexture) {
      super(original, owner, model, transform, retexture, ModelProperties.MATERIAL);
      this.overrides = new MaterialOverrides(original.getOverrides());
    }

    /** Custom overrides logic to sub in materials from NBT. */
    private class MaterialOverrides extends NestedOverrides {
      public MaterialOverrides(ItemOverrides nested) {
        super(nested);
      }

      @Nullable
      @Override
      public BakedModel resolve(BakedModel originalModel, ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
        BakedModel resolved = super.resolve(originalModel, stack, world, entity, seed);
        if (resolved != originalModel) {
          return resolved;
        }
        if (stack.isEmpty() || !stack.has(DataComponents.CUSTOM_DATA)) {
          return originalModel;
        }
        return getCachedModel(IMaterialItem.getMaterialFromStack(stack));
      }
    }
  }

  /** Model that supports both block and material textures. */
  private static class BakedAnvil extends BakedSingleMaterial<MaterialVariantId> {
    private final Map<ResourceLocation, BakedModel> blockCache = new ConcurrentHashMap<>();
    private final Function<ResourceLocation, BakedModel> blockBaker = this::bakeWithBlock;
    @Getter
    private final MaterialBlockOverrides overrides;
    private BakedAnvil(BakedModel original, GeometryContext owner, SimpleBlockModel model, ModelState transform, Set<String> retexture) {
      super(original, owner, model, transform, retexture, ModelProperties.MATERIAL);
      this.overrides = new MaterialBlockOverrides();
    }

    /** Rebakes the model with a specific texture. See also {@link RetexturedModel} */
    private BakedModel bakeWithBlock(ResourceLocation texture) {
      return this.model.bakeDynamic(new RetexturedContext(this.owner, this.retexture, texture), this.transform);
    }

    /** Gets the cached model for the given block. */
    private BakedModel getCachedModel(Block block) {
      return this.blockCache.computeIfAbsent(ModelHelper.getParticleTexture(block), blockBaker);
    }

    @Override
    protected BakedModel getModel(@Nullable BlockState state, TypedMap data) {
      // block takes priority if present
      Block block = data.get(RetexturedHelper.BLOCK_PROPERTY);
      if (block != null) {
        return getCachedModel(block);
      }
      return super.getModel(state, data);
    }

    /** Custom overrides logic to sub in materials from NBT. */
    private class MaterialBlockOverrides extends ItemOverrides {
      @Nullable
      @Override
      public BakedModel resolve(BakedModel originalModel, ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
        if (stack.isEmpty() || !stack.has(DataComponents.CUSTOM_DATA)) {
          return originalModel;
        }
        Block block = RetexturedHelper.getTexture(stack);
        if (block != Blocks.AIR) {
          return getCachedModel(block);
        }
        return getCachedModel(IMaterialItem.getMaterialFromStack(stack));
      }
    }
  }
}
