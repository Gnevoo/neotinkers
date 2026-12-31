package slimeknights.tconstruct.library.data.recipe;

//? if >=1.21.6 {
/*import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagKey;

import java.util.function.Function;

/^* Adds entries to a tag. Takes the place of the builder that Fabric API had until 1.21.5 ^/
public final class TagEntries<T> {
  private final TagBuilder builder;
  private final TagKey<T> tag;

  private TagEntries(TagBuilder builder, TagKey<T> tag) {
    this.builder = builder;
    this.tag = tag;
  }

  /^* Creates the builder of a tag from the method of the provider that makes the vanilla ones ^/
  public static <T> TagEntries<T> of(Function<TagKey<T>,TagBuilder> provider, TagKey<T> tag) {
    return new TagEntries<>(provider.apply(tag), tag);
  }

  @SuppressWarnings("unchecked")
  private ResourceLocation getId(T value) {
    ResourceLocation id = ((Registry<T>) BuiltInRegistries.REGISTRY.getValue(tag.registry().location())).getKey(value);
    if (id == null) {
      throw new IllegalArgumentException("Unregistered value " + value + " in " + tag);
    }
    return id;
  }

  public TagEntries<T> add(T value) {
    builder.addElement(getId(value));
    return this;
  }

  @SafeVarargs
  public final TagEntries<T> add(T... values) {
    for (T value : values) {
      add(value);
    }
    return this;
  }

  public TagEntries<T> add(ResourceLocation id) {
    builder.addElement(id);
    return this;
  }

  public TagEntries<T> add(ResourceKey<? extends T> key) {
    builder.addElement(key.location());
    return this;
  }

  @SafeVarargs
  public final TagEntries<T> add(ResourceKey<? extends T>... keys) {
    for (ResourceKey<? extends T> key : keys) {
      add(key);
    }
    return this;
  }

  @SafeVarargs
  public final TagEntries<T> addAll(ResourceKey<? extends T>... keys) {
    return add(keys);
  }

  public TagEntries<T> addOptional(ResourceLocation id) {
    builder.addOptionalElement(id);
    return this;
  }

  public TagEntries<T> addTag(TagKey<T> other) {
    builder.addTag(other.location());
    return this;
  }

  /^* Vanilla does not check that the tag exists here either ^/
  public TagEntries<T> forceAddTag(TagKey<T> other) {
    return addTag(other);
  }

  public TagEntries<T> addOptionalTag(ResourceLocation id) {
    builder.addOptionalTag(id);
    return this;
  }

  public TagEntries<T> addOptionalTag(TagKey<T> other) {
    return addOptionalTag(other.location());
  }
}
*///?}
