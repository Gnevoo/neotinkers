package slimeknights.tconstruct.common.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/** The vanilla helper for doors has misleading parameter names, which once swapped both halves of the generated doors */
class DoorBlockStateTest {
  @Test
  void halvesUseTheirOwnModels() throws IOException {
    for (String wood : new String[] {"greenheart", "skyroot", "bloodshroom", "enderbark"}) {
      checkDoor(wood);
    }
  }

  /** Checks that the lower half uses the bottom models and the upper half the top models */
  private static void checkDoor(String wood) throws IOException {
    JsonObject variants;
    try (InputStream stream = DoorBlockStateTest.class.getResourceAsStream("/assets/tconstruct/blockstates/" + wood + "_door.json")) {
      assertThat(stream).isNotNull();
      variants = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("variants");
    }
    assertThat(variants.size()).isEqualTo(32);
    variants.entrySet().forEach(entry -> assertThat(entry.getValue().getAsJsonObject().get("model").getAsString())
      .as(entry.getKey())
      .contains(entry.getKey().contains("half=lower") ? "/bottom_" : "/top_"));
  }
}
