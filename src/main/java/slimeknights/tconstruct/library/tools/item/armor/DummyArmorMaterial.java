package slimeknights.tconstruct.library.tools.item.armor;

import lombok.Getter;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
//? if >=1.21.5 {
/*import net.minecraft.world.item.equipment.ArmorType;
*///?} else {
import net.minecraft.world.item.ArmorItem;
//?}
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import slimeknights.mantle.registration.object.IdAwareObject;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Armor material that returns 0 for all stats except the equip sound and name, since Tinkers bypasses all the vanilla
 * armor stat usages and computes them dynamically from the tool.
 * <p>
 * In 1.21 {@link ArmorMaterial} is a final record and can no longer be implemented, so this class instead acts as an
 * identity holder ({@link #getId()}/{@link #getName()}) that produces a zeroed {@link ArmorMaterial} via
 * {@link #getArmorMaterial()} for the {@link ArmorItem} super constructor.
 */
@Getter
public class DummyArmorMaterial implements IdAwareObject/*? if <1.20.5 {*//*, ArmorMaterial*//*?}*/ {
  //? if >=1.20.5 <1.21.2 {
  /** Map of zeroed defense values, used by the dummy material */
  private static final Map<ArmorItem.Type,Integer> NO_DEFENSE;
  static {
    NO_DEFENSE = new EnumMap<>(ArmorItem.Type.class);
    for (ArmorItem.Type type : ArmorItem.Type.values()) {
      NO_DEFENSE.put(type, 0);
    }
  }
  //?}

  private final ResourceLocation id;
  private final SoundEvent equipSound;
  //? if >=1.20.5 <1.21.2 {
  /** Holder wrapping a zeroed armor material, lazily passed to the {@link ArmorItem} super constructor */
  private final Holder<ArmorMaterial> armorMaterial;
  //?}

  public DummyArmorMaterial(ResourceLocation id, SoundEvent equipSound) {
    this.id = id;
    this.equipSound = equipSound;
    //? if >=1.20.5 <1.21.2 {
    // 1.21: NeoForge only invokes the custom armor model (getGenericArmorModel) INSIDE the per-layer
    // loop in HumanoidArmorLayer.renderArmorPiece. With an empty layer list the loop never runs and
    // all Tinkers armor renders invisible, so declare a single dummy layer. Its texture is never
    // drawn (MultilayerArmorRenderer renders to its own buffer), it only makes the loop iterate once.
    this.armorMaterial = Holder.direct(new ArmorMaterial(NO_DEFENSE, 0, Holder.direct(equipSound), () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(id)), 0, 0));
    //?}
  }

  //? if <1.20.5 {
  /*public ArmorMaterial getArmorMaterial() {
    return this;
  }

  @Override
  public int /^? if <1.19.4 {^//^getDurabilityForSlot(net.minecraft.world.entity.EquipmentSlot slot)^//^?} else {^/getDurabilityForType(ArmorItem.Type type)/^?}^/ {
    return -1; // damageable, the real durability comes from the tool
  }

  @Override
  public int /^? if <1.19.4 {^//^getDefenseForSlot(net.minecraft.world.entity.EquipmentSlot slot)^//^?} else {^/getDefenseForType(ArmorItem.Type type)/^?}^/ {
    return 0;
  }

  @Override
  public int getEnchantmentValue() {
    return 0;
  }

  @Override
  public Ingredient getRepairIngredient() {
    return Ingredient.EMPTY;
  }

  @Override
  public float getToughness() {
    return 0;
  }

  @Override
  public float getKnockbackResistance() {
    return 0;
  }
  *///?}

  /** Gets the name of this material, matching the ID. Used as the registry key by Tinkers' display logic. */
  public String getName() {
    return id.toString();
  }
}
