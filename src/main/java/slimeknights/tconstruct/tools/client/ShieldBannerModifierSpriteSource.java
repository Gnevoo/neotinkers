package slimeknights.tconstruct.tools.client;

//? if >=1.20.3 <1.21.5 {
import net.fabricmc.fabric.api.client.rendering.v1.AtlasSourceTypeRegistry;
//?}
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.RequiredArgsConstructor;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
//? if <1.21.5
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
//? if <1.19.4 {
/*// LazyLoadedImage is not public on this version, we keep our own copy below
*///?} else {
import net.minecraft.client.renderer.texture.atlas.sources.LazyLoadedImage;
//?}
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.ExtraCodecs;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.Map.Entry;
import java.util.Optional;

/** Sprite source creating modifier textures for banners using shield banner textures */
public record ShieldBannerModifierSpriteSource(int cropX, int cropY, int cropWidth, int cropHeight, ResourceLocation destinationPrefix, int offsetX, int offsetY, int outSize) implements SpriteSource {
  //? if <1.19.4 {
  /*// intRange does not exist on this version, use the constants vanilla has
  private static final Codec<Integer> NON_NEGATIVE = ExtraCodecs.NON_NEGATIVE_INT;
  private static final Codec<Integer> SHIELD_SIZE = Codec.intRange(0, 64);
  // 1.19.3 sprite sources keep the texture converter as a field rather than a constant on SpriteSource
  private static final net.minecraft.resources.FileToIdConverter TEXTURE_ID_CONVERTER = new net.minecraft.resources.FileToIdConverter("textures", ".png");
  *///?} else {
  private static final Codec<Integer> NON_NEGATIVE = ExtraCodecs.intRange(0, Integer.MAX_VALUE);
  private static final Codec<Integer> SHIELD_SIZE = ExtraCodecs.intRange(0, 64);
  //?}
  //? if >=1.20.5 {
  public static final MapCodec<ShieldBannerModifierSpriteSource> CODEC = RecordCodecBuilder.<ShieldBannerModifierSpriteSource>mapCodec(inst -> inst.group(
    SHIELD_SIZE.fieldOf("crop_x").forGetter(ShieldBannerModifierSpriteSource::cropX),
    SHIELD_SIZE.fieldOf("crop_y").forGetter(ShieldBannerModifierSpriteSource::cropY),
    SHIELD_SIZE.fieldOf("crop_width").forGetter(ShieldBannerModifierSpriteSource::cropWidth),
    SHIELD_SIZE.fieldOf("crop_height").forGetter(ShieldBannerModifierSpriteSource::cropHeight),
    ResourceLocation.CODEC.fieldOf("destination_prefix").forGetter(ShieldBannerModifierSpriteSource::destinationPrefix),
    NON_NEGATIVE.fieldOf("offset_x").forGetter(ShieldBannerModifierSpriteSource::offsetX),
    NON_NEGATIVE.fieldOf("offset_y").forGetter(ShieldBannerModifierSpriteSource::offsetY),
    NON_NEGATIVE.fieldOf("output_size").forGetter(ShieldBannerModifierSpriteSource::outSize)
  ).apply(inst, ShieldBannerModifierSpriteSource::new)).validate(ShieldBannerModifierSpriteSource::validate);
  //? if <1.21.5
  private static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);
  //?} elif <1.20 {
  /*public static final MapCodec<ShieldBannerModifierSpriteSource> CODEC = RecordCodecBuilder.<ShieldBannerModifierSpriteSource>mapCodec(inst -> inst.group(
    SHIELD_SIZE.fieldOf("crop_x").forGetter(ShieldBannerModifierSpriteSource::cropX),
    SHIELD_SIZE.fieldOf("crop_y").forGetter(ShieldBannerModifierSpriteSource::cropY),
    SHIELD_SIZE.fieldOf("crop_width").forGetter(ShieldBannerModifierSpriteSource::cropWidth),
    SHIELD_SIZE.fieldOf("crop_height").forGetter(ShieldBannerModifierSpriteSource::cropHeight),
    ResourceLocation.CODEC.fieldOf("destination_prefix").forGetter(ShieldBannerModifierSpriteSource::destinationPrefix),
    NON_NEGATIVE.fieldOf("offset_x").forGetter(ShieldBannerModifierSpriteSource::offsetX),
    NON_NEGATIVE.fieldOf("offset_y").forGetter(ShieldBannerModifierSpriteSource::offsetY),
    NON_NEGATIVE.fieldOf("output_size").forGetter(ShieldBannerModifierSpriteSource::outSize)
  ).apply(inst, ShieldBannerModifierSpriteSource::new)).flatXmap(ShieldBannerModifierSpriteSource::validate, ShieldBannerModifierSpriteSource::validate);
  private static final SpriteSourceType TYPE = new SpriteSourceType(CODEC.codec());
  *///?} else {
  /*public static final MapCodec<ShieldBannerModifierSpriteSource> CODEC = ExtraCodecs.validate(RecordCodecBuilder.<ShieldBannerModifierSpriteSource>mapCodec(inst -> inst.group(
    SHIELD_SIZE.fieldOf("crop_x").forGetter(ShieldBannerModifierSpriteSource::cropX),
    SHIELD_SIZE.fieldOf("crop_y").forGetter(ShieldBannerModifierSpriteSource::cropY),
    SHIELD_SIZE.fieldOf("crop_width").forGetter(ShieldBannerModifierSpriteSource::cropWidth),
    SHIELD_SIZE.fieldOf("crop_height").forGetter(ShieldBannerModifierSpriteSource::cropHeight),
    ResourceLocation.CODEC.fieldOf("destination_prefix").forGetter(ShieldBannerModifierSpriteSource::destinationPrefix),
    NON_NEGATIVE.fieldOf("offset_x").forGetter(ShieldBannerModifierSpriteSource::offsetX),
    NON_NEGATIVE.fieldOf("offset_y").forGetter(ShieldBannerModifierSpriteSource::offsetY),
    NON_NEGATIVE.fieldOf("output_size").forGetter(ShieldBannerModifierSpriteSource::outSize)
  ).apply(inst, ShieldBannerModifierSpriteSource::new)), ShieldBannerModifierSpriteSource::validate);
  private static final SpriteSourceType TYPE = new SpriteSourceType(CODEC.codec());
  *///?}

  private static DataResult<ShieldBannerModifierSpriteSource> validate(ShieldBannerModifierSpriteSource source) {
    if (source.cropX + source.cropWidth >= 64 || source.cropY + source.cropHeight >= 64) {
      return DataResult.error(() -> "Invalid banner shield modifier sprite source: crop region must be within 64 by 64");
    } else if (source.offsetX + source.cropWidth >= source.outSize || source.offsetY + source.cropHeight >= source.outSize) {
      return DataResult.error(() -> "Invalid banner shield modifier sprite source: crop result must be placed within output size " + source.outSize);
    }
    return DataResult.success(source);
  }

  /** Registers this sprite source, must be called before resources load */
  @Internal
  public static void register() {
    //? if >=1.21.5 {
    /*net.fabricmc.fabric.api.client.rendering.v1.AtlasSourceRegistry.register(TConstruct.getResource("shield_banner_to_modifier"), CODEC);
    *///?} elif >=1.20.3 {
    AtlasSourceTypeRegistry.register(TConstruct.getResource("shield_banner_to_modifier"), TYPE);
    //?} else {
    /*// Fabric API has no registry for sprite source types before 1.20.3, add it to the vanilla map
    net.minecraft.client.renderer.texture.atlas.SpriteSources.TYPES.put(TConstruct.getResource("shield_banner_to_modifier"), TYPE);
    *///?}
  }

  @Override
  public void run(ResourceManager manager, Output output) {
    // TODO 1.21: will have to copy textures over using a folder search since these are datapack controlled
    //? if >=1.20.5 {
    for (Entry<ResourceLocation, Material> entry : Sheets.SHIELD_MATERIALS.entrySet()) {
      ResourceLocation patternId = entry.getKey();
    //?} else {
    /*for (Entry<net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.entity.BannerPattern>, Material> entry : Sheets.SHIELD_MATERIALS.entrySet()) {
      ResourceLocation patternId = entry.getKey().location();
    *///?}
      ResourceLocation input = TEXTURE_ID_CONVERTER.idToFile(entry.getValue().texture());
      Optional<Resource> resource = manager.getResource(input);
      if (resource.isEmpty()) {
        TConstruct.LOG.warn("Unable to find shield texture {} to create modifier sprite", input);
      } else {
        LazyLoadedImage image = new LazyLoadedImage(input, resource.get(), 1);
        ResourceLocation destination = destinationPrefix.withSuffix(MaterialRenderInfo.getSuffix(patternId));
        output.add(destination, new BannerModifierSpriteSupplier(image, input, destination));
      }
    }
  }

  //? if >=1.21.5 {
  /*@Override
  public MapCodec<ShieldBannerModifierSpriteSource> codec() {
    return CODEC;
  }
  *///?} else {
  @Override
  public SpriteSourceType type() {
    return TYPE;
  }
  //?}

  /** Generates a cropped sprite lazily */
  @RequiredArgsConstructor
  private class BannerModifierSpriteSupplier implements /*? if >=1.21.11 {*//*DiscardableLoader*//*?} else {*/SpriteSupplier/*?}*/ {
    private final LazyLoadedImage original;
    private final ResourceLocation input, output;

    @Nullable
    @Override
    //? if >=1.21.11 {
    /*public SpriteContents get(SpriteResourceLoader loader) {
    *///?} elif >=1.20.2 {
    public SpriteContents apply(SpriteResourceLoader loader) {
    //?} else {
    /*public SpriteContents get() {
    *///?}
      try {
        // its possible the original is bigger than we expect due to HD pack, if so scale it accordingly
        // we only support scaling if it is a multiple of width
        NativeImage original = this.original.get();
        int scale = original.getWidth() / 64;
        if (scale == 0) {
          TConstruct.LOG.warn("Unable to crop {} to produce {} as texture size is less than 64", input, output);
        } else {
          NativeImage generated = new NativeImage(outSize * scale, outSize * scale, true);
          original.copyRect(generated, cropX * scale, cropY * scale, offsetX * scale, offsetY * scale, cropWidth * scale, cropHeight * scale, false, false);
          return new SpriteContents(this.output, new FrameSize(generated.getWidth(), generated.getHeight()), generated/*? if >=1.20.2 <1.21.9 {*/, ResourceMetadata.EMPTY/*?} elif <1.20.2 {*//*, AnimationMetadataSection.EMPTY*//*?}*/);
        }
      } catch (IllegalArgumentException | IOException ex) {
        TConstruct.LOG.warn("Unable to crop {} to produce {}", this.input, this.output, ex);
      } finally {
        this.original.release();
      }
      return null;
    }
  }

  //? if <1.19.4 {
  /*// copy of the vanilla Unstitcher lazy image, which is not public on this version
  private static class LazyLoadedImage {
    private final ResourceLocation id;
    private final Resource resource;
    private final java.util.concurrent.atomic.AtomicInteger referenceCount;
    private final java.util.concurrent.atomic.AtomicReference<NativeImage> image = new java.util.concurrent.atomic.AtomicReference<>();

    LazyLoadedImage(ResourceLocation id, Resource resource, int referenceCount) {
      this.id = id;
      this.resource = resource;
      this.referenceCount = new java.util.concurrent.atomic.AtomicInteger(referenceCount);
    }

    public NativeImage get() throws IOException {
      NativeImage image = this.image.get();
      if (image == null) {
        synchronized (this) {
          image = this.image.get();
          if (image == null) {
            try (java.io.InputStream stream = this.resource.open()) {
              image = NativeImage.read(stream);
              this.image.set(image);
            } catch (IOException ex) {
              throw new IOException("Failed to load image " + this.id, ex);
            }
          }
        }
      }
      return image;
    }

    public void release() {
      if (this.referenceCount.decrementAndGet() <= 0) {
        NativeImage image = this.image.getAndSet(null);
        if (image != null) {
          image.close();
        }
      }
    }
  }
  *///?}
}
