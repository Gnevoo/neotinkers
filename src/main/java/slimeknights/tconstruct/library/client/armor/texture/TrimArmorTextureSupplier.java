package slimeknights.tconstruct.library.client.armor.texture;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import lombok.RequiredArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;
//? if >=1.19.4
import net.minecraft.world.item.armortrim.TrimMaterial;
//? if >=1.19.4
import net.minecraft.world.item.armortrim.TrimPattern;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.mantle.data.loadable.common.ColorLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.modules.cosmetic.TrimModule;

import java.util.HashMap;
import java.util.Map;

/** Handles fetching textures for armor trims */
public record TrimArmorTextureSupplier(ModifierId modifier, ResourceLocation patternKey, ResourceLocation materialKey) implements ArmorTextureSupplier {
  /** Default instant using the tinkers modifier */
  public static TrimArmorTextureSupplier INSTANCE = new TrimArmorTextureSupplier(TinkerModifiers.trim.getId());
  public static final RecordLoadable<TrimArmorTextureSupplier> LOADER = RecordLoadable.create(ModifierId.PARSER.defaultField("modifier", TinkerModifiers.trim.getId(), TrimArmorTextureSupplier::modifier), TrimArmorTextureSupplier::new);

  /* Caches */
  private static final Map<String,ArmorTexture> ARMOR_CACHE = new HashMap<>();
  private static final Map<String,ArmorTexture> LEGGING_CACHE = new HashMap<>();
  /** Listener to clear caches associated with trim textures */
  public static final ResourceManagerReloadListener CACHE_INVALIDATOR = manager -> {
    ARMOR_CACHE.clear();
    LEGGING_CACHE.clear();
    //? if <26.3
    TrimArmorTexture.armorTrimAtlas = null;
  };

  /** @apiNote use {@link #TrimArmorTextureSupplier(ModifierId)} */
  @Internal
  public TrimArmorTextureSupplier {}

  public TrimArmorTextureSupplier(ModifierId modifier) {
    this(modifier, TrimModule.patternKey(modifier), TrimModule.materialKey(modifier));
  }

  @Override
  public ArmorTexture getArmorTexture(ItemStack stack, TextureType textureType, RegistryAccess access) {
    if (textureType != TextureType.WINGS) {
      String patternId = ModifierUtil.getPersistentString(stack, patternKey);
      String materialId = ModifierUtil.getPersistentString(stack, materialKey);
      if (!patternId.isEmpty() && !materialId.isEmpty()) {
        String key = patternId + '#' + materialId;
        Map<String,ArmorTexture> cache = textureType == TextureType.LEGGINGS ? LEGGING_CACHE : ARMOR_CACHE;
        ArmorTexture texture = cache.get(key);
        if (texture != null) {
          return texture;
        }
        //? if <1.19.4 {
        /*// armor trims do not exist before 1.19.4, so no trim data is ever written
        texture = ArmorTexture.EMPTY;
        *///?} else {
        TrimPattern pattern = access.registryOrThrow(Registries.TRIM_PATTERN)/*? if >=1.21.2 {*//*.getValue(*//*?} else {*/.get(/*?}*/ResourceLocation.tryParse(patternId));
        TrimMaterial material = access.registryOrThrow(Registries.TRIM_MATERIAL)/*? if >=1.21.2 {*//*.getValue(*//*?} else {*/.get(/*?}*/ResourceLocation.tryParse(materialId));
        texture = ArmorTexture.EMPTY;
        if (pattern != null && material != null) {
          ResourceLocation patternAsset = pattern.assetId();
          //? if >=26.3 {
          /*texture = TrimArmorTexture.create(patternAsset.withPrefix(textureType == TextureType.LEGGINGS ? "trims/entity/humanoid_leggings/" : "trims/entity/humanoid/"), pattern.decal(), material);
          *///?} else {
          texture = TrimArmorTexture.create(patternAsset.withPath(/*? if >=1.21.2 {*//*(textureType == TextureType.LEGGINGS ? "trims/entity/humanoid_leggings/" : "trims/entity/humanoid/") + patternAsset.getPath()*//*?} else {*/"trims/models/armor/" + patternAsset.getPath() + (textureType == TextureType.LEGGINGS ? "_leggings" : "")/*?}*/), material);
          //?}
        }
        //?}
        cache.put(key, texture);
        return texture;
      }
    }
    return ArmorTexture.EMPTY;
  }

  @Override
  public RecordLoadable<TrimArmorTextureSupplier> getLoader() {
    return LOADER;
  }

  /** Implementation of an armor texture for armor trims */
  @RequiredArgsConstructor
  public static class TrimArmorTexture implements ArmorTexture {
    //? if >=26.3 {
    /*/^* Texture of the trim without the colors of the material ^/
    private final ResourceLocation baseTexture;
    /^* Colors of the material ^/
    private final ResourceLocation palette;
    /^* If true, the trim is drawn as a decal ^/
    private final boolean decal;

    /^* Creates the trim texture for the given root texture and material ^/
    private static ArmorTexture create(ResourceLocation root, boolean decal, TrimMaterial material) {
      ResourceLocation withMaterial = material.paletteId();
      if (Minecraft.getInstance().getResourceManager().getResource(net.minecraft.client.resources.palette.Palette.ID_CONVERTER.idToFile(withMaterial)).isPresent()) {
        return new TrimArmorTexture(root, withMaterial, decal);
      }
    *///?} else {
    private static TextureAtlas armorTrimAtlas = null;
    private final TextureAtlasSprite trimSprite;

    /** Gets the texture atlas for trim */
    private static TextureAtlas getTrimAtlas() {
      //? if <1.19.4 {
      /*// armor trims do not exist before 1.19.4, so the atlas is never fetched
      return null;
      *///?} else {
      if (armorTrimAtlas == null) {
        //? if >=1.21.9 {
        /*armorTrimAtlas = slimeknights.mantle.client.AtlasCompat.manager().getAtlasOrThrow(net.minecraft.data.AtlasIds.ARMOR_TRIMS);
        *///?} else {
        armorTrimAtlas = Minecraft.getInstance().getModelManager().getAtlas(Sheets.ARMOR_TRIMS_SHEET);
        //?}
      }
      return armorTrimAtlas;
      //?}
    }

    /** Creates the trim texture for the given root texture and material */
    private static ArmorTexture create(ResourceLocation root, /*? if <1.19.4 {*//*Object material*//*?} else {*/TrimMaterial material/*?}*/) {
      //? if <1.19.4 {
      /*// armor trims do not exist before 1.19.4, so this is never called
      return ArmorTexture.EMPTY;
      *///?} else {
      // start by trying and finding the material specific sprite
      ResourceLocation withMaterial = root.withSuffix('_' + material./*? if >=1.21.5 {*//*assets().base().suffix()*//*?} else {*/assetName()/*?}*/);
      TextureAtlasSprite sprite = getTrimAtlas().getSprite(withMaterial);
      if (!MissingTextureAtlasSprite.getLocation().equals(sprite.contents().name())) {
        return new TrimArmorTexture(sprite);
      }
      //?}
    //?}
      //? if >=1.19.4 {
      // failed to find the unique sprite, go for tinting the base
      int color = -1;
      TextColor textColor = material.description().getStyle().getColor();
      if (textColor != null) {
        color = textColor.getValue() | 0xFF000000;
      }
      TConstruct.LOG.error("Missing material specific texture {}, defaulting to tinting base texture #{}", withMaterial, ColorLoadable.NO_ALPHA.getString(color));
      return new TintedArmorTexture(root.withPath("textures/" + root.getPath() + ".png"), color);
      //?}
    }

    @Override
    public void renderTexture(Model model, PoseStack matrices, MultiBufferSource bufferSource, int packedLight, int packedOverlay, float red, float green, float blue, float alpha, boolean hasGlint) {
      // ignoring glint as odds are very low trim texture is the first one
      //? if >=26.3 {
      /*var texture = Minecraft.getInstance().getPalettedTextureManager().getOrPrepare(baseTexture, palette);
      VertexConsumer buffer = texture.wrap(bufferSource.getBuffer(net.minecraft.client.renderer.rendertype.RenderTypes.armorTrim(texture.textureLocation(), decal)));
      *///?} elif <1.19.4 {
      /*// armor trims do not exist before 1.19.4, so no trim texture is ever created
      VertexConsumer buffer = trimSprite.wrap(bufferSource.getBuffer(Sheets.cutoutBlockSheet()));
      *///?} else {
      VertexConsumer buffer = trimSprite.wrap(bufferSource.getBuffer(Sheets.armorTrimsSheet(false)));
      //?}
      // 1.21: renderToBuffer takes a packed ARGB color rather than float channels
      //? if >=1.21 {
      model.renderToBuffer(matrices, buffer, packedLight, packedOverlay, FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
      //?} else {
      /*slimeknights.tconstruct.library.client.ModelCompat.render(model, matrices, buffer, packedLight, packedOverlay, FastColor.ARGB32.colorFromFloat(alpha, red, green, blue));
      *///?}
    }
  }
}
