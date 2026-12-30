package slimeknights.tconstruct.library.json;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import lombok.Data;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.minecraft.resources.ResourceLocation;
import slimeknights.mantle.util.JsonHelper;

import javax.annotation.Nullable;

/** Represents a redirect in a material or modifier JSON */
@SuppressWarnings("ClassCanBeRecord") // GSON does not support records
@Data
public class JsonRedirect {
  private final ResourceLocation id;
  @Nullable
  private final ResourceCondition condition;

  /** Serializes this to JSON */
  public JsonObject toJson() {
    JsonObject json = new JsonObject();
    json.addProperty("id", id.toString());
    if (condition != null) {
      //? if >=1.20.5 {
      json.add("condition", ResourceCondition.CODEC.encodeStart(JsonOps.INSTANCE, condition).getOrThrow(JsonRedirect::conditionError));
      //?} else {
      /*json.add("condition", net.minecraft.Util.getOrThrow(ResourceCondition.CODEC.encodeStart(JsonOps.INSTANCE, condition), JsonRedirect::conditionError));
      *///?}
    }
    return json;
  }

  /** Deserializes this from JSON */
  public static JsonRedirect fromJson(JsonObject json) {
    ResourceLocation id = JsonHelper.getResourceLocation(json, "id");
    ResourceCondition condition = null;
    if (json.has("condition")) {
      //? if >=1.20.5 {
      condition = ResourceCondition.CODEC.parse(JsonOps.INSTANCE, json.get("condition")).getOrThrow(JsonRedirect::conditionError);
      //?} else {
      /*condition = net.minecraft.Util.getOrThrow(ResourceCondition.CODEC.parse(JsonOps.INSTANCE, json.get("condition")), JsonRedirect::conditionError);
      *///?}
    }
    return new JsonRedirect(id, condition);
  }

  /** Error factory for condition (de)serialization */
  private static RuntimeException conditionError(String error) {
    return new com.google.gson.JsonSyntaxException("Failed to handle redirect condition: " + error);
  }
}
