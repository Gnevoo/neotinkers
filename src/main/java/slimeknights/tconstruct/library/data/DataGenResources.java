package slimeknights.tconstruct.library.data;

import javax.annotation.Nullable;
//? if >=1.17
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.server.packs.resources.Resource;
//? if >=1.19.3
import net.minecraft.server.packs.resources.IoSupplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Reads the resources that Minecraft and the loaded mods ship.
 * Meant for data generators that start from existing files, as they run before there is a resource manager.
 * @param type       Client resources or server data
 * @param folder     Folder inside the namespace, such as "textures"
 * @param extension  Extension of the files, including the dot
 */
public record DataGenResources(PackType type, String folder, String extension) {
  /** Folder where the data generator writes, null when not generating data */
  @Nullable
  private static final Path OUTPUT_FOLDER = Optional.ofNullable(System.getProperty("fabric-api.datagen.output-dir")).map(Path::of).orElse(null);

  /** Finds the file with the given name relative to the folder, without extension */
  public Optional<Path> find(ResourceLocation id) {
    return find(type, id.withPath(folder + '/' + id.getPath() + extension));
  }

  //? if >=1.17 {
  /** Gives access to the files by their full location, for the generators that take a provider */
  public static ResourceProvider asProvider(PackType type) {
    // the resource only needs the pack to tell where it comes from
    //? if <1.19 {
    /*return location -> {
      Path path = find(type, location).orElseThrow(() -> new java.io.FileNotFoundException(location.toString()));
      return new net.minecraft.server.packs.resources.SimpleResource("", location, Files.newInputStream(path), null);
    };
    *///?} else {
    return location -> find(type, location).map(path -> /*? if <1.19.3 {*//*new Resource("", () -> Files.newInputStream(path))*//*?} else {*/new Resource(null, IoSupplier.create(path))/*?}*/);
    //?}
  }
  //?}

  /** Finds the file with the given full location */
  private static Optional<Path> find(PackType type, ResourceLocation location) {
    String path = String.join("/", type.getDirectory(), location.getNamespace(), location.getPath());
    // the files from the previous run are in the mod as well, but they are the result and not a source
    if (OUTPUT_FOLDER != null && Files.exists(OUTPUT_FOLDER.resolve(path))) {
      return Optional.empty();
    }
    return FabricLoader.getInstance().getAllMods().stream()
      .flatMap(mod -> mod.findPath(path).stream())
      .findFirst();
  }

  /** Checks if the file exists */
  public boolean exists(ResourceLocation id) {
    return find(id).isPresent();
  }

  /** Opens the file, throwing if it does not exist */
  public InputStream open(ResourceLocation id) throws IOException {
    return Files.newInputStream(findOrThrow(id));
  }

  /** Opens the file as text, throwing if it does not exist */
  public BufferedReader openAsReader(ResourceLocation id) throws IOException {
    return Files.newBufferedReader(findOrThrow(id));
  }

  private Path findOrThrow(ResourceLocation id) throws IOException {
    return find(id).orElseThrow(() -> new NoSuchFileException(folder + '/' + id + extension));
  }
}
