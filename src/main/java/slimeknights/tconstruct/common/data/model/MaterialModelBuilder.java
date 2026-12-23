package slimeknights.tconstruct.common.data.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import slimeknights.mantle.client.model.builder.GeometryBuilder;
import slimeknights.tconstruct.TConstruct;

/** Model builder for tool parts using the material loader */
public class MaterialModelBuilder extends GeometryBuilder {
  private JsonArray offset = null;

  public MaterialModelBuilder() {
    super(TConstruct.getResource("material"));
  }

  /** Sets the offset */
  public MaterialModelBuilder offset(int x, int y) {
    this.offset = new JsonArray(2);
    this.offset.add(x);
    this.offset.add(y);
    return this;
  }

  @Override
  public JsonObject toJson(JsonObject json) {
    json = super.toJson(json);
    if (offset != null) {
      json.add("offset", offset);
    }
    return json;
  }
}
