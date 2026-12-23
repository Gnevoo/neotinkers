package slimeknights.tconstruct.common.data.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.client.model.builder.GeometryBuilder;

/** Fluent builder for a model JSON file. */
public class ModelJson {
  private final JsonObject json = new JsonObject();
  private final JsonObject textures = new JsonObject();

  /** Sets the parent model */
  public ModelJson parent(ResourceLocation parent) {
    this.json.addProperty("parent", parent.toString());
    return this;
  }

  /** Sets a texture by key */
  public ModelJson texture(String key, ResourceLocation texture) {
    this.textures.addProperty(key, texture.toString());
    return this;
  }

  /** Sets a texture by key to a raw value, such as a connection type */
  public ModelJson texture(String key, String reference) {
    this.textures.addProperty(key, reference);
    return this;
  }

  /** Sets the render type */
  public ModelJson renderType(String renderType) {
    this.json.addProperty("render_type", renderType);
    return this;
  }

  /** Adds a custom loader to the model, writing its loader ID and fields */
  public ModelJson loader(GeometryBuilder loader) {
    loader.toJson(this.json);
    return this;
  }

  /** Adds any extra property to the model */
  public ModelJson property(String key, JsonElement value) {
    this.json.add(key, value);
    return this;
  }

  /** Returns the built JSON */
  public JsonObject build() {
    if (!this.textures.isEmpty()) {
      this.json.add("textures", this.textures);
    }
    return this.json;
  }
}
