package slimeknights.tconstruct.library.modifiers.data;

import net.minecraft.world.entity.EquipmentSlot;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ModifierMaxLevelTest {
  @Test
  void removingMax_usesShield() {
    ModifierMaxLevel level = new ModifierMaxLevel();
    level.set(EquipmentSlot.OFFHAND, 2);
    level.set(EquipmentSlot.HEAD, 3);
    level.set(EquipmentSlot.HEAD, 0);
    assertThat(level.getMax()).isEqualTo(2);
    assertThat(level.getMaxSlot()).isEqualTo(EquipmentSlot.OFFHAND);
  }
}
