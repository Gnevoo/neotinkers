package slimeknights.tconstruct.compat;

//? if <1.19 {
/*import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.compat.tag.TagEntry;

import java.util.ArrayList;
import java.util.List;

// Collects the entries of a tag, as the class of 1.19
public final class TagBuilder {
  private final List<TagEntry> entries = new ArrayList<>();

  public static TagBuilder create() {
    return new TagBuilder();
  }

  public List<TagEntry> build() {
    return List.copyOf(entries);
  }

  public TagBuilder addElement(ResourceLocation id) {
    entries.add(TagEntry.element(id));
    return this;
  }

  public TagBuilder addOptionalElement(ResourceLocation id) {
    entries.add(TagEntry.optionalElement(id));
    return this;
  }

  public TagBuilder addTag(ResourceLocation id) {
    entries.add(TagEntry.tag(id));
    return this;
  }

  public TagBuilder addOptionalTag(ResourceLocation id) {
    entries.add(TagEntry.optionalTag(id));
    return this;
  }
}
*///?}
