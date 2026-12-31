package slimeknights.tconstruct.shared.inventory;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.Criterion;
//? if <26.3 {
//? if >=1.20 {
import net.minecraft.advancements.critereon.ContextAwarePredicate;
//?}
import net.minecraft.advancements.critereon.EntityPredicate;
//?}
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.shared.TinkerCommons;

import javax.annotation.Nullable;
import java.util.Optional;

/** Criteria that triggers when a container is opened */
public class BlockContainerOpenedTrigger extends SimpleCriterionTrigger<BlockContainerOpenedTrigger.Instance> {
  private static final ResourceLocation ID = TConstruct.getResource("block_container_opened");

  /** Gets the registry ID for this trigger, used during registration */
  public ResourceLocation getId() {
    return ID;
  }

  //? if >=1.20.3 {
  @SuppressWarnings("removal")
  @Override
  public Codec<Instance> codec() {
    return Instance.CODEC;
  }
  //?} elif >=1.20.2 {
  /*@Override
  public Instance createInstance(com.google.gson.JsonObject json, Optional<ContextAwarePredicate> player, net.minecraft.advancements.critereon.DeserializationContext context) {
    return new Instance(player, typeFromJson(json));
  }
  *///?} elif <1.20 {
  /*@Override
  public Instance createInstance(com.google.gson.JsonObject json, EntityPredicate.Composite player, net.minecraft.advancements.critereon.DeserializationContext context) {
    return new Instance(player, typeFromJson(json));
  }
  *///?} else {
  /*@Override
  public Instance createInstance(com.google.gson.JsonObject json, ContextAwarePredicate player, net.minecraft.advancements.critereon.DeserializationContext context) {
    return new Instance(player, typeFromJson(json));
  }
  *///?}

  /** Reads the block entity type from the conditions JSON, mirroring the codec's "type" field */
  private static BlockEntityType<?> typeFromJson(com.google.gson.JsonObject json) {
    ResourceLocation typeId = ResourceLocation.tryParse(net.minecraft.util.GsonHelper.getAsString(json, "type"));
    if (typeId == null) {
      throw new com.google.gson.JsonSyntaxException("Invalid block entity type id");
    }
    BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(typeId);
    if (type == null) {
      throw new com.google.gson.JsonSyntaxException("Unknown block entity type " + typeId);
    }
    return type;
  }

  /** Triggers this criteria */
  public void trigger(@Nullable BlockEntity tileEntity, @Nullable Inventory inv) {
    if (tileEntity != null && inv != null && inv.player instanceof ServerPlayer) {
      this.trigger((ServerPlayer)inv.player, instance -> instance.test(tileEntity.getType()));
    }
  }

  /** Instance of this trigger */
  //? if >=1.20.2 {
  public record Instance(/*? if >=26.3 {*//*Optional<net.minecraft.core.Holder<net.minecraft.world.level.storage.loot.predicates.LootItemCondition>>*//*?} else {*/Optional<ContextAwarePredicate>/*?}*/ player, BlockEntityType<?> type) implements SimpleCriterionTrigger.SimpleInstance {
  //?} else {
  /*public static class Instance extends net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance {
    private final BlockEntityType<?> type;

    public Instance(/^? if <1.20 {^//^EntityPredicate.Composite^//^?} else {^/ContextAwarePredicate/^?}^/ player, BlockEntityType<?> type) {
      super(ID, player);
      this.type = type;
    }

    @Override
    public com.google.gson.JsonObject serializeToJson(net.minecraft.advancements.critereon.SerializationContext context) {
      com.google.gson.JsonObject json = super.serializeToJson(context);
      json.addProperty("type", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type).toString());
      return json;
    }

  *///?}
    //? if >=1.20.3 {
    public static final Codec<Instance> CODEC = RecordCodecBuilder.create(inst -> inst.group(
      /*? if >=26.3 {*//*net.minecraft.world.level.storage.loot.predicates.LootItemCondition.CODEC*//*?} else {*/EntityPredicate.ADVANCEMENT_CODEC/*?}*/.optionalFieldOf("player").forGetter(Instance::player),
      BuiltInRegistries.BLOCK_ENTITY_TYPE.byNameCodec().fieldOf("type").forGetter(Instance::type)
    ).apply(inst, Instance::new));
    //?}

    public static /*? if >=1.20.2 {*/Criterion<Instance>/*?} else {*//*Instance*//*?}*/ container(BlockEntityType<?> type) {
      //? if >=1.20.2 {
      return TinkerCommons.CONTAINER_OPENED_TRIGGER.createCriterion(new Instance(Optional.empty(), type));
      //?} elif <1.20 {
      /*return new Instance(EntityPredicate.Composite.ANY, type);
      *///?} else {
      /*return new Instance(ContextAwarePredicate.ANY, type);
      *///?}
    }

    //? if >=1.20.2 <1.20.3 {
    /*@Override
    public Optional<ContextAwarePredicate> playerPredicate() {
      return player;
    }

    @Override
    public com.google.gson.JsonObject serializeToJson() {
      com.google.gson.JsonObject json = new com.google.gson.JsonObject();
      player.ifPresent(predicate -> json.add("player", predicate.toJson()));
      json.addProperty("type", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type).toString());
      return json;
    }
    *///?}

    /** Tests if this instance matches */
    public boolean test(BlockEntityType<?> type) {
      return this.type == type;
    }
  }
}
