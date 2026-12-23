package slimeknights.tconstruct.library.client.data.util;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import lombok.extern.log4j.Log4j2;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.GsonHelper;
import slimeknights.tconstruct.library.data.DataGenResources;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.NoSuchElementException;

/**
 * Logic to read sprites from existing images and return native images which can later be modified
 */
@Log4j2
public class DataGenSpriteReader extends AbstractSpriteReader {
  private final DataGenResources images;
  private final DataGenResources metadata;

  public DataGenSpriteReader(String folder) {
    this.images = new DataGenResources(PackType.CLIENT_RESOURCES, folder, ".png");
    this.metadata = new DataGenResources(PackType.CLIENT_RESOURCES, folder, ".png.mcmeta");
  }

  @Override
  public boolean exists(ResourceLocation path) {
    return images.exists(path);
  }

  @Override
  public boolean metadataExists(ResourceLocation path) {
    return metadata.exists(path);
  }

  @Override
  public NativeImage read(ResourceLocation path) throws IOException {
    try {
      NativeImage image;
      try (InputStream stream = images.open(path)) {
        image = NativeImage.read(stream);
      }
      openedImages.add(image);
      return image;
    } catch (IOException|NoSuchElementException e) {
      log.error("Failed to read image at {}", path);
      throw e;
    }
  }

  @Override
  public JsonObject readMetadata(ResourceLocation path) throws IOException {
    try (BufferedReader reader = metadata.openAsReader(path)) {
      return GsonHelper.parse(reader);
    }
  }
}
