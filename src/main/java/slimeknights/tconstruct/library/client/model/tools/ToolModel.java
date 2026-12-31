package slimeknights.tconstruct.library.client.model.tools;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ImmutableList;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import slimeknights.mantle.client.model.baked.LayeredModel;
import slimeknights.mantle.client.model.geometry.GeometryContext;
import slimeknights.mantle.client.model.geometry.GeometryLoader;
import slimeknights.mantle.client.model.geometry.ModelRenderType;
import slimeknights.mantle.client.model.geometry.UnbakedGeometry;
import slimeknights.mantle.client.model.util.MantleItemLayerModel;
import slimeknights.mantle.client.model.util.QuadTransforms;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.mapping.CompactLoadable;
import slimeknights.mantle.data.loadable.primitive.BooleanLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.util.ItemLayerPixels;
import slimeknights.mantle.util.JsonHelper;
import slimeknights.mantle.util.ReversedListBuilder;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo.TintedSprite;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfoLoader;
import slimeknights.tconstruct.library.client.model.PerspectiveModel;
import slimeknights.tconstruct.library.client.modifiers.IBakedModifierModel;
import slimeknights.tconstruct.library.client.modifiers.ModifierModelMap;
import slimeknights.tconstruct.library.client.modifiers.ModifierModelMapManager;
import slimeknights.tconstruct.library.client.modifiers.model.ModifierModel;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.worktable.ModifierSetWorktableRecipe;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.MaterialIdNBT;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.utils.LegacyData;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Model handling all tools, both multipart and non.
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ToolModel implements UnbakedGeometry {
  /** Location used for baking dynamic models, name does not matter so just using a constant */
  private static final ResourceLocation BAKE_LOCATION = TConstruct.getResource("dynamic_model_baking");
  /** Shared loader instance */
  public static final GeometryLoader<ToolModel> LOADER = ToolModel::deserialize;
  /** Set of transform types that make tools render small */
  private static final BitSet SMALL_TOOL_TYPES = new BitSet();
  /** Persistent data key for the set of invisible modifiers */
  private static final ResourceLocation INVISIBLE_MODIFIERS = TConstruct.getResource("invisible_modifiers");

  /** Registers a new small tool transform type */
  public static synchronized void registerSmallTool(ItemDisplayContext type) {
    SMALL_TOOL_TYPES.set(type.ordinal());
  }

  /** Color handler instance for all tools, handles both material and modifier colors */
  public static final ItemColor COLOR_HANDLER = (stack, index) -> {
    // TODO: reconsider material item colors, is there a usecase for dynamic colors as opposed to just an animated texture?
    if (index >= 0) {
      // for modifiers, we need the overrides instance to properly process
      BakedModel itemModel = /*? if >=1.21.4 {*//*slimeknights.mantle.client.model.item.OverridesItemModel.getDefaultModel(stack)*//*?} elif >=1.21.2 {*//*Minecraft.getInstance().getModelManager().getModel(net.minecraft.client.resources.model.ModelResourceLocation.inventory(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())))*//*?} else {*/Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(stack.getItem())/*?}*/;
      if (itemModel != null && itemModel.getOverrides() instanceof MaterialOverrideHandler overrides) {
        ToolStack tool = ToolStack.from(stack);
        // modifier model indexes start at the last part
        List<ModifierEntry> modifiers = (overrides.showTraits ? tool.getModifiers() : tool.getUpgrades()).getModifiers();
        ModifierEntry[] firsts = new ModifierEntry[overrides.firstModifiers.size()];
        for (int i = modifiers.size() - 1; i >= 0; i--) {
          ModifierEntry entry = modifiers.get(i);
          ModifierId id = entry.getId();
          int firstIndex = FirstModifier.indexOf(overrides.firstModifiers, id);
          if (firstIndex != -1) {
            firsts[firstIndex] = entry;
          } else {
            // colors are assumed to not be sensitive to the model's large status
            IBakedModifierModel modifierModel = overrides.modifierModels.get(entry.getId());
            if (modifierModel != null) {
              // indexes from [0,modelIndexes) are passed to this model
              // if below the range, make the index model relative
              // if above the range, add the count and let the next model handle it
              int modelIndexes = modifierModel.getTintIndexes();
              if (index < modelIndexes) {
                return modifierModel.getTint(tool, entry, index);
              }
              index -= modelIndexes;
            }
          }
        }
        // first, add the first modifier tints
        for (int i = firsts.length - 1; i >= 0; i--) {
          ModifierEntry entry = firsts[i];
          FirstModifier first = overrides.firstModifiers.get(i);
          if (entry != null || first.forced) {
            IBakedModifierModel model = overrides.modifierModels.get(first.id);
            if (model != null) {
              int modelIndexes = model.getTintIndexes();
              if (index < modelIndexes) {
                if (entry == null) {
                  entry = new ModifierEntry(first.id, 0);
                }
                return model.getTint(tool, entry, index);
              }
              index -= modelIndexes;
            }
          }
        }
        // iterate the constant in order of key (already reverse alphabetical)
        for (ModifierModel model : overrides.modifierModels.sortedConstant()) {
          int modelIndexes = model.getTintIndexes();
          if (index < modelIndexes) {
            return model.getTint(tool, ModifierEntry.EMPTY, index);
          }
          index -= modelIndexes;
        }
      }
    }
    return -1;
  };

  /** Gets an offset from JSON, or the default value if absent */
  private static Vec2 getOffset(JsonObject parent, String key) {
    if (parent.has(key)) {
      return MaterialModel.getVec2(parent, key);
    }
    return Vec2.ZERO;
  }

  /** Deserializes the model from JSON */
  public static ToolModel deserialize(JsonObject json, JsonDeserializationContext context) {
    List<ToolPart> parts = Collections.emptyList();
    if (json.has("parts")) {
      parts = JsonHelper.parseList(json, "parts", ToolPart::read);
    }
    boolean isLarge = GsonHelper.getAsBoolean(json, "large", false);
    boolean showTraits = GsonHelper.getAsBoolean(json, "show_traits", false);
    Vec2 offset = getOffset(json, "large_offset");
    // modifier root fetching
    List<ResourceLocation> modifierModels = List.of();
    if (json.has("modifier_maps")) {
      modifierModels = JsonHelper.parseList(json, "modifier_maps", Loadables.RESOURCE_LOCATION);
    }
    List<ResourceLocation> smallModifierRoots = List.of();
    List<ResourceLocation> largeModifierRoots = List.of();
    if (json.has("modifier_roots")) {
      // large model requires an object
      if (isLarge) {
        JsonObject modifierRoots = GsonHelper.getAsJsonObject(json, "modifier_roots");
        smallModifierRoots = JsonHelper.parseList(modifierRoots, "small", Loadables.RESOURCE_LOCATION);
        largeModifierRoots = JsonHelper.parseList(modifierRoots, "large", Loadables.RESOURCE_LOCATION);
      } else {
        // small requires an array
        smallModifierRoots = JsonHelper.parseList(json, "modifier_roots", Loadables.RESOURCE_LOCATION);
      }
    }
    // fetch data related to ammo display
    ResourceLocation ammoKey = null;
    Vec2 smallAmmoOffset = Vec2.ZERO;
    Vec2 largeAmmoOffset = Vec2.ZERO;
    boolean flipAmmo = false;
    boolean leftAmmo = false;
    if (json.has("ammo")) {
      JsonObject ammo = GsonHelper.getAsJsonObject(json, "ammo");
      ammoKey = JsonHelper.getResourceLocation(ammo, "key");
      flipAmmo = GsonHelper.getAsBoolean(ammo, "flip");
      leftAmmo = GsonHelper.getAsBoolean(ammo, "left");
      // large has an offset for both models
      if (isLarge) {
        if (!ammo.has("small_offset") && !ammo.has("large_offset")) {
          throw new JsonSyntaxException("Ammo must either have a small or large offset provided");
        }
        smallAmmoOffset = getOffset(ammo, "small_offset");
        largeAmmoOffset = getOffset(ammo, "large_offset");
      } else {
        // no large is just a single offset, and is required
        smallAmmoOffset = MaterialModel.getVec2(ammo, "offset");
      }
    }

    // modifiers first
    List<FirstModifier> firstModifiers = FirstModifier.LOADABLE.getOrDefault(json, "first_modifiers", List.of());
    return new ToolModel(parts, isLarge, offset, modifierModels, smallModifierRoots, largeModifierRoots, firstModifiers, ammoKey, flipAmmo, leftAmmo, smallAmmoOffset, largeAmmoOffset, showTraits);
  }

  /** List of tool parts in this model */
  private final List<ToolPart> toolParts;
  /** If true, this is a large tool and uses double resolution textures in hand */
  private final boolean isLarge;
  /** Transform matrix to apply to child parts */
  private final Vec2 offset;
  /** List of modifier models to read for this tool. Separate from the tool model for the sake of reuse. */
  private final List<ResourceLocation> modifierModels;
  /**
   * Location to fetch modifier textures for small variant.
   * @deprecated use {@link #modifierModels}
   */
  @Deprecated
  private final List<ResourceLocation> smallModifierRoots;
  /**
   * Location to fetch modifier textures for large variant
   * @deprecated use {@link #modifierModels}
   */
  @Deprecated
  private final List<ResourceLocation> largeModifierRoots;
  /** Modifiers that show first on tools, bypassing normal sort order */
  @Deprecated
  private final List<FirstModifier> firstModifiers;
  /** Location in tool NBT to find the ammo */
  @Nullable
  private final ResourceLocation ammoKey;
  /** If true, flips the ammo horizontally, as most bows have opposite orientation from ammo */
  private final boolean flipAmmo;
  /** If true, left handed models should have the ammo shifted to the left */
  private final boolean leftAmmo;
  /** Offset to apply to ammo quads for the small model */
  private final Vec2 smallAmmoOffset;
  /** Offset to apply to ammo quads for the large model */
  private final Vec2 largeAmmoOffset;
  /** If true, traits are displayed on the tool model. If false, just modifiers. */
  private final boolean showTraits;

  /**
   * Adds quads for relevant modifiers
   * @param spriteGetter    Sprite getter instance
   * @param modifierModels  Map of modifier models
   * @param firstModifiers  List of modifiers to show first
   * @param showTraits      If true, shows traits as well as crafted modifiers
   * @param tool            Tool instance
   * @param quadConsumer    Consumer for finished quads
   * @param pixels          Item layer pixel tracker to prevent z-fighting
   * @param transforms      Transforms to apply
   * @param isLarge         If true, the quads are for a large tool
   */
  private static void addModifierQuads(Function<Material, TextureAtlasSprite> spriteGetter, ModifierModelMap modifierModels, List<FirstModifier> firstModifiers, boolean showTraits, IToolStackView tool, Consumer<Collection<BakedQuad>> quadConsumer, @Nullable ItemLayerPixels pixels, Transformation transforms, boolean isLarge) {
    if (!modifierModels.isEmpty()) {
      // keep a running tint index so models know where they should start, currently starts at 0 as the main model does not use tint indexes
      int modelIndex = 0;
      // reversed order to ensure the pixels is updated correctly
      List<ModifierEntry> modifiers = (showTraits ? tool.getModifiers() : tool.getUpgrades()).getModifiers();
      // keep track of the entry for each first modifier, as that may impact how it renders
      ModifierEntry[] firsts = new ModifierEntry[firstModifiers.size()];
      if (!modifiers.isEmpty()) {
        // last, add all regular modifiers
        Set<ModifierId> hidden = ModifierSetWorktableRecipe.getModifierSet(tool.getPersistentData(), INVISIBLE_MODIFIERS);
        for (int i = modifiers.size() - 1; i >= 0; i--) {
          ModifierEntry entry = modifiers.get(i);
          ModifierId modifier = entry.getModifier().getId();
          int index = FirstModifier.indexOf(firstModifiers, modifier);
          if (index != -1) {
            // handle first modifiers later
            firsts[index] = entry;
          } else if (!hidden.contains(modifier)) {
            IBakedModifierModel model = modifierModels.get(modifier);
            if (model != null) {
              // if the modifier is in the list, delay adding its quads, but keep the expected tint index
              model.addQuads(tool, entry, spriteGetter, transforms, isLarge, modelIndex, quadConsumer, pixels);
              modelIndex += model.getTintIndexes();
            }
          }
        }
      }
      // first, add the first modifiers
      for (int i = firsts.length - 1; i >= 0; i--) {
        ModifierEntry entry = firsts[i];
        FirstModifier first = firstModifiers.get(i);
        if (entry != null || first.forced) {
          IBakedModifierModel model = modifierModels.get(first.id);
          if (model != null) {
            if (entry == null) {
              entry = new ModifierEntry(first.id, 0);
            }
            model.addQuads(tool, entry, spriteGetter, transforms, isLarge, modelIndex, quadConsumer, pixels);
            modelIndex += model.getTintIndexes();
          }
        }
      }
      // iterate the constant in order of key (already reverse alphabetical)
      for (ModifierModel model : modifierModels.sortedConstant()) {
        model.addQuads(tool, ModifierEntry.EMPTY, spriteGetter, transforms, isLarge, modelIndex, quadConsumer, pixels);
        modelIndex += model.getTintIndexes();
      }
    }
  }

  /** Modifier that may be forced */
  private record FirstModifier(ModifierId id, boolean forced) {
    private static final Loadable<List<FirstModifier>> LOADABLE = CompactLoadable.of(
      RecordLoadable.create(ModifierId.PARSER.requiredField("name", FirstModifier::id), BooleanLoadable.INSTANCE.defaultField("forced", false, false, FirstModifier::forced), FirstModifier::new),
      ModifierId.PARSER.map(id -> new FirstModifier(id, false), FirstModifier::id),
      f -> !f.forced).list(0);

    /** Gets the index of a modifier in the list */
    public static int indexOf(List<FirstModifier> list, ModifierId id) {
      for (int i = 0; i < list.size(); i++) {
        if (list.get(i).id.equals(id)) {
          return i;
        }
      }
      return -1;
    }
  }

  /** Makes a flat item model builder for the given context and overrides */
  private static LayeredModel.Builder makeModelBuilder(GeometryContext context, ItemOverrides overrides, TextureAtlasSprite particle) {
    return new LayeredModel.Builder(context.useAmbientOcclusion(), false, false, context.getTransforms(), overrides, particle);
  }

  /**
   * Same as {@link #bake(GeometryContext, ModelBaker, Function, ModelState, ItemOverrides)}, but uses fewer arguments and does not require an instance
   * @param owner           Model configuration
   * @param spriteGetter    Sprite getter function
   * @param largeTransforms Transform to apply to the large parts. If null, only generates small parts
   * @param parts           List of tool parts in this tool
   * @param modifierModels  Map of modifier models for this tool
   * @param firstModifiers  List of modifiers to show first on the tool
   * @param showTraits      If true, shows the traits on the tool. False shows just crafted modifiers.
   * @param materials       Materials to use for the parts
   * @param tool            Tool instance for modifier parsing
   * @param overrides       Override instance to use, will either be empty or {@link MaterialOverrideHandler}
   * @param smallExtraQuads Additional quads to add to the small model. Should already be transformed as desired.
   * @param largeExtraQuads Additional quads to add to the large model. Should already be transformed as desired.
   * @param leftExtraQuads  Additional quads to add to the left-handed model. Will be a large model if {@code largeTransforms} is non-null, otherwise small.
   * @return  Baked model
   */
  private static BakedModel bakeInternal(GeometryContext owner, Function<Material, TextureAtlasSprite> spriteGetter, @Nullable Transformation largeTransforms,
                                         List<ToolPart> parts, ModifierModelMap modifierModels, List<FirstModifier> firstModifiers, boolean showTraits,
                                         List<MaterialVariantId> materials, @Nullable IToolStackView tool, ItemOverrides overrides,
                                         Collection<BakedQuad> smallExtraQuads, Collection<BakedQuad> largeExtraQuads, Collection<BakedQuad> leftExtraQuads) {
    Transformation smallTransforms = Transformation.identity();

    // TODO: would be nice to support render types per material/per modifier
    // small model is used in GUIs (though that will be filtered to just front faces) and in small tool contexts like casting blocks
    ReversedListBuilder<Collection<BakedQuad>> smallQuads = new ReversedListBuilder<>();
    ItemLayerPixels smallPixels = new ItemLayerPixels();
    // large model is used in all other places
    ReversedListBuilder<Collection<BakedQuad>> largeQuads = largeTransforms != null ? new ReversedListBuilder<>() : smallQuads;
    ItemLayerPixels largePixels = largeTransforms != null ? new ItemLayerPixels() : smallPixels;

    // add quads for all modifiers first, for the sake of the item layer pixels
    if (tool != null && !modifierModels.isEmpty()) {
      addModifierQuads(spriteGetter, modifierModels, firstModifiers, showTraits, tool, smallQuads::add, smallPixels, smallTransforms, false);
      // if we have a large model, that means we will fetch models twice, once for large then again for small
      if (largeTransforms != null) {
        addModifierQuads(spriteGetter, modifierModels, firstModifiers, showTraits, tool, largeQuads::add, largePixels, largeTransforms, true);
      }
    }

    // add quads for all parts
    TextureAtlasSprite particle = null;
    for (int i = parts.size() - 1; i >= 0; i--) {
      ToolPart part = parts.get(i);

      // part with materials
      if (part.hasMaterials()) {
        // start by fetching the material we are rendering at this position, should only be null on invalid tools or during the initial bake
        int index = part.index();
        MaterialVariantId material = index < materials.size() ? materials.get(index) : MaterialId.UNKNOWN;
        TintedSprite materialSprite = MaterialModel.getMaterialSprite(spriteGetter, owner.getMaterial(part.getName(false)), material);
        particle = materialSprite.sprite();

        // need full quads for both as small is directly rendered in a few non-GUI cases
        smallQuads.add(MantleItemLayerModel.getQuadsForSprite(materialSprite.color(), -1, materialSprite.sprite(), smallTransforms, materialSprite.emissivity(), smallPixels));
        if (largeTransforms != null) {
          largeQuads.add(MaterialModel.getQuadsForMaterial(spriteGetter, owner.getMaterial(part.getName(true)), material, -1, largeTransforms, largePixels));
        }
      } else {
        // part without materials
        particle = spriteGetter.apply(owner.getMaterial(part.getName(false)));
        // same drill as above
        smallQuads.add(MantleItemLayerModel.getQuadsForSprite(-1, -1, particle, smallTransforms, 0, smallPixels));
        if (largeTransforms != null) {
          largeQuads.add(MantleItemLayerModel.getQuadsForSprite(-1, -1, spriteGetter.apply(owner.getMaterial(part.getName(true))), largeTransforms, 0, largePixels));
        }
      }
    }
    // should never happen, but just in case prevents a NPE
    if (particle == null) {
      particle = spriteGetter.apply(new Material(InventoryMenu.BLOCK_ATLAS, MissingTextureAtlasSprite.getLocation()));
      TConstruct.LOG.error("Created tool model without a particle sprite, this means it somehow has no parts. This should not be possible");
    }

    // time to bake the model
    ModelRenderType renderType = owner.getRenderType();
    LayeredModel.Builder smallBuilder = makeModelBuilder(owner, overrides, particle);
    List<BakedQuad> guiQuads = new ArrayList<>();
    LayeredModel.Builder leftBuilder = !leftExtraQuads.isEmpty() ? makeModelBuilder(owner, overrides, particle) : null;
    boolean leftIsSmall = largeTransforms == null && leftBuilder != null;

    smallQuads.build(quads -> {
      smallBuilder.addQuads(renderType, quads);
      if (leftIsSmall) {
        leftBuilder.addQuads(renderType, quads);
      }
      for (BakedQuad quad : quads) {
        if (quad./*? if >=1.21.5 {*//*direction()*//*?} else {*/getDirection()/*?}*/ == Direction.SOUTH) {
          guiQuads.add(quad);
        }
      }
    });

    // smallExtraQuads are never added to the leftBuilder
    smallBuilder.addQuads(renderType, smallExtraQuads);
    for (BakedQuad quad : smallExtraQuads) {
      if (quad./*? if >=1.21.5 {*//*direction()*//*?} else {*/getDirection()/*?}*/ == Direction.SOUTH) {
        guiQuads.add(quad);
      }
    }
    BakedModel small = smallBuilder.build();
    BakedModel gui = makeModelBuilder(owner, overrides, particle).addQuads(renderType, guiQuads).build();

    // if no large, use small for right
    BakedModel right;
    if (largeTransforms != null) {
      LayeredModel.Builder largeBuilder = makeModelBuilder(owner, overrides, particle);
      largeQuads.build(quads -> {
        largeBuilder.addQuads(renderType, quads);
        if (leftBuilder != null) {
          leftBuilder.addQuads(renderType, quads);
        }
      });
      // left has not received any extra quads
      largeBuilder.addQuads(renderType, largeExtraQuads);
      right = largeBuilder.build();
    } else {
      right = small;
    }

    // if no left, use right for left
    BakedModel left;
    if (leftBuilder != null) {
      leftBuilder.addQuads(renderType, leftExtraQuads);
      left = leftBuilder.build();
    } else {
      left = right;
    }

    // finish baking model
    return new BakedToolModel(right, left, small, gui);
  }

  @Override
  public BakedModel bake(GeometryContext owner, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelTransform, ItemOverrides overrides) {
    // warn on deprecated keys
    if (showTraits) {
      TConstruct.LOG.warn("Using deprecated key 'show_traits' in tool model {}, use 'constant' in modifier model maps with 'tconstruct:trait' instead", owner.getModelName());
    }
    if (!firstModifiers.isEmpty()) {
      TConstruct.LOG.warn("Using deprecated key 'first_modifiers' in tool model {}, use 'constant' in modifier model maps with 'tconstruct:crafted' and an early ID instead", owner.getModelName());
    }

    // default is just a single part named tool, no material
    List<ToolPart> toolParts = this.toolParts;
    if (toolParts.isEmpty()) {
      toolParts = ToolPart.DEFAULT_PARTS;
    }
    // if requested, check that all material textures exist
    if (Config.CLIENT.logMissingMaterialTextures.get()) {
      for (ToolPart part : toolParts) {
        if (part.hasMaterials()) {
          MaterialModel.validateMaterialTextures(owner, spriteGetter, part.getName(false), null);
          if (isLarge) {
            MaterialModel.validateMaterialTextures(owner, spriteGetter, part.getName(true), null);
          }
        }
      }
    }
    // load modifier models
    ModifierModelMap modifierModels = ModifierModelMapManager.INSTANCE.getModelsForTool(spriteGetter, this.modifierModels, smallModifierRoots, largeModifierRoots, BAKE_LOCATION);

    // build transforms for various states
    // large tools are stretched in X and Y by 200%, and get a special offset
    Transformation largeTransforms = isLarge ? new Transformation(new Vector3f((offset.x - 8) / 32, (-offset.y - 8) / 32, 0), null, new Vector3f(2, 2, 1), null) : null;
    // arrow quads are flipped, and also shifted
    Transformation smallAmmoTransforms = null;
    Transformation largeAmmoTransforms = null;
    Transformation leftAmmoTransforms = null;
    if (ammoKey != null) {
      // flipping rotates it 180 degrees, but because the origin is 0,0 instead of 0.5,0.5 it gets shifted
      // I could do some composition to shift the origin, but its faster to just correct for it below
      Quaternionf ammoRotation = flipAmmo ? Axis.YP.rotationDegrees(-180) : null;
      float flipOffset = flipAmmo ? 1 : 0;

      // left if requested is based on either small or right, reusing a variable allows us to keep the one that ended up used.
      Vector3f translation = new Vector3f(
        smallAmmoOffset.x / 16 + flipOffset,
        -smallAmmoOffset.y / 16,
        1f / 16 + flipOffset
      );
      smallAmmoTransforms = new Transformation(translation, ammoRotation, null, null);
      if (isLarge) {
        translation = new Vector3f(
          (offset.x / 2 + largeAmmoOffset.x + 4f) / 16 + flipOffset,
          (-offset.y / 2 - largeAmmoOffset.y + 4f) / 16,
          1f / 16 + flipOffset
        );
        largeAmmoTransforms = new Transformation(translation, ammoRotation, null, null);
      }
      // if we want left ammo, it copies whichever is the most recent from the two offsets
      if (leftAmmo) {
        translation = new Vector3f(translation.x(), translation.y(), -1f / 16 + flipOffset);
        leftAmmoTransforms = new Transformation(translation, ammoRotation, null, null);
      }
    }
    overrides = new MaterialOverrideHandler(owner, toolParts, firstModifiers, showTraits, largeTransforms, modifierModels, overrides, ammoKey, smallAmmoTransforms, largeAmmoTransforms, leftAmmoTransforms);
    // bake the original with no tool, meaning it will skip modifiers and materials
    return bakeInternal(owner, spriteGetter, largeTransforms, toolParts, modifierModels, firstModifiers, showTraits, List.of(), null, overrides, List.of(), List.of(), List.of());
  }

  /** Swaps out the large model for the small or gui model as needed */
  private static class BakedToolModel extends ForwardingBakedModel implements PerspectiveModel {
    /** Model to use for left-handed display. May be same as right-handed; ammo makes different */
    private final BakedModel left;
    /** Model to use for contexts requesting small models, such as smeltery blocks. Same as right if the tool has no large. */
    private final BakedModel small;
    /** Model to use in the GUI */
    private final BakedModel gui;

    /**
     * Creates a new baked tool model
     * @param right  Default and right-handed model
     * @param left   Left-handed model
     * @param small  Small model for contexts such as smeltery blocks
     * @param gui    Flat model for GUI display
     */
    public BakedToolModel(BakedModel right, BakedModel left, BakedModel small, BakedModel gui) {
      this.wrapped = right;
      this.left = left;
      this.small = small;
      this.gui = gui;
    }

    @Override
    public BakedModel forDisplay(ItemDisplayContext display) {
      if (display == ItemDisplayContext.GUI) {
        return gui;
      }
      if (display == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || display == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
        return left;
      }
      if (getWrappedModel() != small && SMALL_TOOL_TYPES.get(display.ordinal())) {
        return small;
      }
      return getWrappedModel();
    }
  }

  /**
   * Data class for a single tool part
   */
  private record ToolPart(String name, int index) {
    /** Default tool part instance for breakable textures */
    public static final ToolPart DEFAULT = new ToolPart("tool", -1);
    /** Default tool part list if one is not defined */
    public static final List<ToolPart> DEFAULT_PARTS = List.of(DEFAULT);

    /**
     * If true, this part has material variants
     */
    public boolean hasMaterials() {
      return index >= 0;
    }

    /**
     * Gets the name for this part
     * @param isLarge  If true, rendering a large tool
     * @return Texture name for this part
     */
    public String getName(boolean isLarge) {
      if (isLarge) {
        return "large_" + name;
      }
      return name;
    }

    /**
     * Reads a part from JSON
     */
    public static ToolPart read(JsonObject json) {
      String name = GsonHelper.getAsString(json, "name");
      int index = GsonHelper.getAsInt(json, "index", -1);
      return new ToolPart(name, index);
    }
  }

  /**
   * Dynamic override handler to swap in the material texture
   */
  public static final class MaterialOverrideHandler extends NestedOverrides {

    // contains all the baked models since they'll never change, cleared automatically as the baked model is discarded
    private final Cache<ToolCacheKey, BakedModel> cache = CacheBuilder
      .newBuilder()
      // ensure we can display every single tool that shows in JEI, plus a couple extra
      .maximumSize(MaterialRenderInfoLoader.INSTANCE.getAllRenderInfos().size() * 3L / 2)
      .build();

    // parameters needed for rebaking
    private final GeometryContext owner;
    private final List<ToolPart> toolParts;
    private final List<FirstModifier> firstModifiers;
    private final boolean showTraits;
    @Nullable
    private final Transformation largeTransforms;
    private final ModifierModelMap modifierModels;
    @Nullable
    private final ResourceLocation ammoKey;
    @Nullable
    private final Transformation smallAmmoTransforms;
    @Nullable
    private final Transformation largeAmmoTransforms;
    @Nullable
    private final Transformation leftAmmoTransforms;

    private MaterialOverrideHandler(GeometryContext owner, List<ToolPart> toolParts, List<FirstModifier> firstModifiers, boolean showTraits, @Nullable Transformation largeTransforms, ModifierModelMap modifierModels, ItemOverrides nested, @Nullable ResourceLocation ammoKey, @Nullable Transformation smallAmmoTransforms, @Nullable Transformation largeAmmoTransforms, @Nullable Transformation leftAmmoTransforms) {
      super(nested);
      this.owner = owner;
      this.toolParts = toolParts;
      this.firstModifiers = firstModifiers;
      this.showTraits = showTraits;
      this.largeTransforms = largeTransforms;
      this.modifierModels = modifierModels;
      this.ammoKey = ammoKey;
      this.smallAmmoTransforms = smallAmmoTransforms;
      this.largeAmmoTransforms = largeAmmoTransforms;
      this.leftAmmoTransforms = leftAmmoTransforms;
    }

    /**
     * Transforms a list of quads by the given transformation, returning new quads with updated positions, normals, and facing directions.
     * @param quads      Quads to transform
     * @param transform  Transformation to apply
     * @return  Transformed quads
     */
    private static List<BakedQuad> transformQuads(List<BakedQuad> quads, Transformation transform) {
      if (quads.isEmpty() || Transformation.identity().equals(transform)) {
        return quads;
      }
      Matrix4f posMatrix = new Matrix4f(transform.getMatrix());
      Matrix3f normalMatrix = /*? if <1.19.3 {*//*slimeknights.tconstruct.compat.OldMath.normalMatrix(posMatrix)*//*?} else {*/new Matrix3f(posMatrix).invert().transpose()/*?}*/;
      Vector4f pos = new Vector4f();
      Vector3f normal = new Vector3f();
      List<BakedQuad> result = new ArrayList<>(quads.size());
      for (BakedQuad quad : quads) {
        //? if >=1.21.11 {
        /*// the vertices only have positions since this version, the normal comes from the direction
        BakedQuad moved = new BakedQuad(
          posMatrix.transformPosition(quad.position0(), new Vector3f()), posMatrix.transformPosition(quad.position1(), new Vector3f()),
          posMatrix.transformPosition(quad.position2(), new Vector3f()), posMatrix.transformPosition(quad.position3(), new Vector3f()),
          quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
          /^? if >=26.1 {^//^Direction.rotate(posMatrix, quad.direction()), quad.materialInfo());^//^?} else {^/quad.tintIndex(), Direction.rotate(posMatrix, quad.direction()), quad.sprite(), quad.shade(), quad.lightEmission());/^?}^/
        /^? if >=26.1 {^//^slimeknights.tconstruct.library.client.ModelCompat.copyData(quad, moved);^//^?} else {^/QuadTransforms.setColor(moved, QuadTransforms.getColor(quad));/^?}^/
        result.add(moved);
        *///?} else {
        int[] vertices = Arrays.copyOf(quad.getVertices(), quad.getVertices().length);
        for (int i = 0; i < 4; i++) {
          int offset = i * QuadTransforms.VERTEX_STRIDE;
          pos.set(
            Float.intBitsToFloat(vertices[offset]),
            Float.intBitsToFloat(vertices[offset + 1]),
            Float.intBitsToFloat(vertices[offset + 2]),
            1f
          );
          /*? if <1.19.3 {*//*pos.transform(posMatrix)*//*?} else {*/posMatrix.transform(pos)/*?}*/;
          vertices[offset] = Float.floatToRawIntBits(pos.x());
          vertices[offset + 1] = Float.floatToRawIntBits(pos.y());
          vertices[offset + 2] = Float.floatToRawIntBits(pos.z());

          int packedNormal = vertices[offset + QuadTransforms.NORMAL_OFFSET];
          if (packedNormal != 0) {
            normal.set(
              (byte) (packedNormal & 0xFF) / 127f,
              (byte) ((packedNormal >> 8) & 0xFF) / 127f,
              (byte) ((packedNormal >> 16) & 0xFF) / 127f
            );
            /*? if <1.19.3 {*//*normal.transform(normalMatrix)*//*?} else {*/normalMatrix.transform(normal)/*?}*/;
            if (/*? if <1.19.3 {*//*normal.dot(normal)*//*?} else {*/normal.lengthSquared()/*?}*/ > 0) {
              normal.normalize();
            }
            int bx = ((int) (Mth.clamp(normal.x(), -1f, 1f) * 127f)) & 0xFF;
            int by = ((int) (Mth.clamp(normal.y(), -1f, 1f) * 127f)) & 0xFF;
            int bz = ((int) (Mth.clamp(normal.z(), -1f, 1f) * 127f)) & 0xFF;
            vertices[offset + QuadTransforms.NORMAL_OFFSET] = bx | (by << 8) | (bz << 16);
          }
        }
        Direction direction = Direction.rotate(posMatrix, quad./*? if >=1.21.5 {*//*direction()*//*?} else {*/getDirection()/*?}*/);
        result.add(new BakedQuad(vertices, quad.getTintIndex(), direction, /*? if >=1.21.5 {*//*quad.sprite(), quad.shade(), quad.lightEmission()*//*?} elif >=1.21.2 {*//*quad.getSprite(), quad.isShade(), quad.getLightEmission()*//*?} else {*/quad.getSprite(), quad.isShade()/*?}*/));
        //?}
      }
      return result;
    }

    /**
     * Bakes a copy of this model using the given materials, modifiers, and ammo
     * @param materials  New materials for the model
     * @param tool       Tool instance for modifier rendering
     * @param ammo       Loaded ammo stack, or empty if none
     * @param seed       Render seed for resolving ammo overrides
     * @return  Baked model
     */
    private BakedModel bakeDynamic(List<MaterialVariantId> materials, IToolStackView tool, ItemStack ammo, int seed) {
      // start by finding ammo quads
      List<BakedQuad> smallAmmoQuads = List.of();
      List<BakedQuad> largeAmmoQuads = List.of();
      List<BakedQuad> leftAmmoQuads = List.of();
      if (!ammo.isEmpty()) {
        // find ammo model, this automatically resolves ammo overrides
        BakedModel ammoModel = /*? if >=1.21.4 {*//*slimeknights.mantle.client.model.item.OverridesItemModel.getModel(ammo, null, null, seed)*//*?} else {*/Minecraft.getInstance().getItemRenderer().getModel(ammo, null, null/*? if >=1.17 {*/, seed/*?}*/)/*?}*/;
        if (ammoModel != /*? if >=1.21.5 {*//*BakedModel.missing()*//*?} else {*/Minecraft.getInstance().getModelManager().getMissingModel()/*?}*/) {
          // get all the quads for the ammo model
          List<BakedQuad> ammoQuads = new ArrayList<>();
          RandomSource rand = RandomSource.create();
          for (Direction direction : Direction.values()) {
            ammoQuads.addAll(ammoModel.getQuads(null, direction, rand));
          }
          ammoQuads.addAll(ammoModel.getQuads(null, null, rand));

          // bake tints into static colors; saves us having to redirect item colors which is slow
          ItemColor ammoColor = ColorProviderRegistry.ITEM.get(ammo.getItem());
          Int2IntMap tints = ammoColor != null ? new Int2IntArrayMap() : null;
          Int2IntFunction colorGetter = ammoColor != null ? tint -> 0xFF000000 | ammoColor.getColor(ammo, tint) : null;
          ammoQuads = ammoQuads.stream().map(quad -> {
            if (/*? if >=26.1 {*//*quad.materialInfo().isTinted()*//*?} else {*/quad.isTinted()/*?}*/) {
              //? if >=26.1 {
              /*BakedQuad.MaterialInfo material = quad.materialInfo();
              BakedQuad copy = new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(), quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                quad.direction(), /^? if >=26.3 {^//^new BakedQuad.MaterialInfo(material.sprite(), material.layer(), material.itemRenderType(), material.itemGlintRenderType(), material.itemGlintSpecialRenderType(), -1, material.shadeDirectionOverride(), material.lightEmission())^//^?} else {^/new BakedQuad.MaterialInfo(material.sprite(), material.layer(), material.itemRenderType(), -1, material.shade(), material.lightEmission())/^?}^/);
              slimeknights.tconstruct.library.client.ModelCompat.copyData(quad, copy);
              *///?} elif >=1.21.11 {
              /*BakedQuad copy = new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(), quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                -1, quad.direction(), quad.sprite(), quad.shade(), quad.lightEmission());
              QuadTransforms.setColor(copy, QuadTransforms.getColor(quad));
              *///?} else {
              int[] vertices = Arrays.copyOf(quad.getVertices(), quad.getVertices().length);
              BakedQuad copy = new BakedQuad(vertices, -1, quad./*? if >=1.21.5 {*//*direction()*//*?} else {*/getDirection()/*?}*/, /*? if >=1.21.5 {*//*quad.sprite(), quad.shade(), quad.lightEmission()*//*?} elif >=1.21.2 {*//*quad.getSprite(), quad.isShade(), quad.getLightEmission()*//*?} else {*/quad.getSprite(), quad.isShade()/*?}*/);
              //?}
              if (tints != null) {
                QuadTransforms.setColor(copy, tints.computeIfAbsent(/*? if >=26.1 {*//*quad.materialInfo().tintIndex()*//*?} else {*/quad.getTintIndex()/*?}*/, colorGetter));
              }
              return copy;
            }
            return quad;
          }).toList();
          // got our quads, now we need to offset them for the model
          if (smallAmmoTransforms != null) {
            smallAmmoQuads = transformQuads(ammoQuads, smallAmmoTransforms);
          }
          if (largeAmmoTransforms != null) {
            largeAmmoQuads = transformQuads(ammoQuads, largeAmmoTransforms);
          }
          if (leftAmmoTransforms != null) {
            leftAmmoQuads = transformQuads(ammoQuads, leftAmmoTransforms);
          }
        }
      }

      // bake internal does not require an instance to bake, we can pass in whatever material we want
      // use empty override list as the sub model never calls overrides, and already has a material
      return bakeInternal(owner, Material::sprite, largeTransforms, toolParts, modifierModels, firstModifiers, showTraits, materials, tool, ItemOverrides.EMPTY, smallAmmoQuads, largeAmmoQuads, leftAmmoQuads);
    }

    @Nullable
    @Override
    public BakedModel resolve(BakedModel originalModel, ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
      BakedModel resolved = super.resolve(originalModel, stack, world, entity, seed);
      if (resolved != originalModel) {
        return resolved;
      }

      // use material IDs for the sake of internal rendering materials
      List<MaterialVariantId> materialIds = MaterialIdNBT.from(stack).getMaterials();
      IToolStackView tool = ToolStack.from(stack);

      // if nothing unique, render original
      // TODO 1.21: with how forced modifiers work, this will probably be true way more often
      ModifierNBT modifiers = showTraits ? tool.getModifiers() : tool.getUpgrades();
      skip:
      if (materialIds.isEmpty() && modifiers.isEmpty() && modifierModels.sortedConstant().isEmpty()) {
        for (FirstModifier modifier : firstModifiers) {
          if (modifier.forced) {
            break skip;
          }
        }
        return originalModel;
      }

      // build the cache key for the modifiers, based on what the modifier requests
      // for many, it is just the modifier entry, but they can have more complex keys if needed
      ImmutableList.Builder<Object> builder = ImmutableList.builder();
      Set<ModifierId> hidden = ModifierSetWorktableRecipe.getModifierSet(tool.getPersistentData(), INVISIBLE_MODIFIERS);
      ModifierEntry[] firstEntries = new ModifierEntry[firstModifiers.size()];
      for (ModifierEntry entry : modifiers) {
        ModifierId id = entry.getId();
        int index = FirstModifier.indexOf(firstModifiers, id);
        if (index != -1) {
          // handle all the first entries together, keeps their order consistent
          firstEntries[index] = entry;
        } else if (!hidden.contains(id)) {
          IBakedModifierModel model = modifierModels.get(id);
          if (model != null) {
            Object cacheKey = model.getCacheKey(tool, entry);
            if (cacheKey != null) {
              builder.add(cacheKey);
            }
          }
        }
      }
      for (int i = 0; i < firstModifiers.size(); i++) {
        FirstModifier modifier = firstModifiers.get(i);
        ModifierEntry entry = firstEntries[i];
        if (entry != null || modifier.forced) {
          IBakedModifierModel model = modifierModels.get(modifier.id);
          if (model != null) {
            if (entry == null) {
              entry = new ModifierEntry(modifier.id, 0);
            }
            Object cacheKey = model.getCacheKey(tool, entry);
            if (cacheKey != null) {
              builder.add(cacheKey);
            }
          }
        }
      }
      for (ModifierModel model : modifierModels.constant().values()) {
        Object cacheKey = model.getCacheKey(tool, ModifierEntry.EMPTY);
        if (cacheKey != null) {
          builder.add(cacheKey);
        }
      }

      // fetch ammo info from the stack
      ItemStack ammo;
      ModDataNBT persistentData = tool.getPersistentData();
      if (ammoKey != null && persistentData.contains(ammoKey, Tag.TAG_COMPOUND)) {
        ClientLevel level = world != null ? world : Minecraft.getInstance().level;
        if (level != null) {
          CompoundTag ammoTag = persistentData.getCompound(ammoKey);
          ammo = LegacyData.parseItem(level.registryAccess(), ammoTag);
          builder.add(ammo.getItem());
          // 1.21: item NBT moved to components; the serialized ammo tag is the stable cache discriminator
          if (!ammoTag.isEmpty()) {
            builder.add(ammoTag);
          }
        } else {
          ammo = ItemStack.EMPTY;
        }
      } else {
        ammo = ItemStack.EMPTY;
      }

      // render special model
      try {
        return cache.get(new ToolCacheKey(materialIds, builder.build()), () -> bakeDynamic(materialIds, tool, ammo, /*? if <1.17 {*//*0*//*?} else {*/seed/*?}*/));
      } catch (ExecutionException e) {
        TConstruct.LOG.error("Failed to get tool model from cache", e);
        return originalModel;
      }
    }
  }

  /** Simple data class to cache built tool modifiers, contains everything unique in the textures */
  private record ToolCacheKey(List<MaterialVariantId> materials, List<Object> modifierData) {}
}
