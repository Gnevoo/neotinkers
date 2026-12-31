package slimeknights.tconstruct.library.data;

import com.google.common.collect.Maps;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import net.minecraft.tags.TagKey;
import slimeknights.mantle.data.GenericDataProvider;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Generic class for generating tags at any location even for non-registries.
 * TODO: make updates based on {@link net.minecraft.data.tags.TagsProvider} changes, if any.
 */
public abstract class AbstractTagProvider<T> extends GenericDataProvider {
  /** Predicate to validate non-optional values. If the contents only exist in datapacks, they should be defined as optional */
  private final Predicate<ResourceLocation> staticValuePredicate;
  /** Function to get a key from a value */
  private final Function<T,ResourceLocation> keyGetter;
  /** Existing tag files in other datapacks */
  private final DataGenResources resources;
  /** Tags set to replace the existing contents, mapped by tag ID */
  private final Map<ResourceLocation,Boolean> replace = new HashMap<>();

  protected final Map<ResourceLocation, TagBuilder> builders = Maps.newLinkedHashMap();

  protected AbstractTagProvider(PackOutput packOutput, String folder, Function<T,ResourceLocation> keyGetter, Predicate<ResourceLocation> staticValuePredicate) {
    super(packOutput, Target.DATA_PACK, folder);
    this.keyGetter = keyGetter;
    this.staticValuePredicate = staticValuePredicate;
    this.resources = new DataGenResources(PackType.SERVER_DATA, folder, ".json");
  }

  /** Creates all tag instances */
  protected abstract void addTags();

  @Override
  public CompletableFuture<?> run(CachedOutput cache) {
    this.builders.clear();
    this.replace.clear();
    this.addTags();
    return allOf(this.builders.entrySet().stream().map(entry -> {
      List<TagEntry> tagEntries = entry.getValue().build();
      List<TagEntry> invalidEntries = tagEntries.stream()
                                                .filter((value) -> /*? if <1.19 {*//*value.required && !(value.tag ? this.builders.containsKey(value.id) : staticValuePredicate.test(value.id))*//*?} else {*/!value.verifyIfPresent(staticValuePredicate, this.builders::containsKey)/*?}*/)
                                                .filter(this::missing)
                                                .toList();
      ResourceLocation id = entry.getKey();
      if (!invalidEntries.isEmpty()) {
        return CompletableFuture.failedFuture(new IllegalArgumentException(String.format("Couldn't define tag %s as it is missing following references: %s", id, invalidEntries.stream().map(Objects::toString).collect(Collectors.joining(",")))));
      } else {
        return saveJson(cache, id, TagFile.CODEC, new TagFile(tagEntries, replace.getOrDefault(id, false)));
      }
    }));
  }

  /** Checks if a given required reference exists in another data pack */
  private boolean missing(TagEntry reference) {
    if (reference.required) {
      return !resources.exists(reference.id);
    }
    return false;
  }


  /* Make builders */

  /** Prepares a tag builder */
  protected TagAppender<T> tag(TagKey<T> pTag) {
    return new TagAppender<>(this.getOrCreateRawBuilder(pTag), pTag.location(), this.replace, keyGetter);
  }

  /** Raw method to make a builder */
  protected TagBuilder getOrCreateRawBuilder(TagKey<T> pTag) {
    return this.builders.computeIfAbsent(pTag.location(), location -> TagBuilder.create());
  }

  /** Vanilla's tag appender does not let us easily replace the key getter, so replace it */
  @SuppressWarnings({"UnusedReturnValue", "unused"})  // API
  public static final class TagAppender<T> {
    private final TagBuilder internalBuilder;
    /** ID of the tag being built, used to track the replace flag */
    private final ResourceLocation id;
    private final Map<ResourceLocation,Boolean> replace;
    private final Function<T,ResourceLocation> keyGetter;

    private TagAppender(TagBuilder internalBuilder, ResourceLocation id, Map<ResourceLocation,Boolean> replace, Function<T,ResourceLocation> keyGetter) {
      this.internalBuilder = internalBuilder;
      this.id = id;
      this.replace = replace;
      this.keyGetter = keyGetter;
    }

    /** Adds a value to the tag */
    public TagAppender<T> add(T value) {
      this.internalBuilder.addElement(keyGetter.apply(value));
      return this;
    }

    /** Adds a list of values to the tag */
    @SafeVarargs
    public final TagAppender<T> add(T... values) {
      for (T value : values) {
        add(value);
      }
      return this;
    }

    /** Adds a resource location to the tag */
    public TagAppender<T> add(ResourceLocation... ids) {
      for (ResourceLocation id : ids) {
        this.internalBuilder.addElement(id);
      }
      return this;
    }

    /** Adds an optional ID to the tag */
    public TagAppender<T> addOptional(ResourceLocation... ids) {
      for (ResourceLocation id : ids) {
        this.internalBuilder.addOptionalElement(id);
      }
      return this;
    }

    /** Adds an tag to the tag */
    @SafeVarargs
    public final TagAppender<T> addTag(TagKey<T>... tags) {
      for (TagKey<T> tag : tags) {
        this.internalBuilder.addTag(tag.location());
      }
      return this;
    }

    /** Adds an optional tag to the tag */
    public TagAppender<T> addOptionalTag(ResourceLocation... tags) {
      for (ResourceLocation tag : tags) {
        this.internalBuilder.addOptionalTag(tag);
      }
      return this;
    }

    /** Sets the tag to replace */
    public TagAppender<T> replace() {
      return replace(true);
    }

    /** Sets the tag to replace */
    public TagAppender<T> replace(boolean value) {
      this.replace.put(this.id, value);
      return this;
    }
  }
}
