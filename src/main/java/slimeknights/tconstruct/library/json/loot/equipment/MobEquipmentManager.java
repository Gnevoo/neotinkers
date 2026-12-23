package slimeknights.tconstruct.library.json.loot.equipment;

import net.minecraft.util.RandomSource;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.mantle.data.LoadedTags;
import slimeknights.mantle.data.listener.ReloadListeners;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.util.JsonHelper;
import slimeknights.mantle.util.typed.TypedMapBuilder;
import slimeknights.tconstruct.TConstruct;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Loads the list of mob equipment replacements from JSON */
public class MobEquipmentManager extends SimpleJsonResourceReloadListener {
  public static final String FOLDER = "tinkering/mob_equipment";
  /** Singleton instance of the manager */
  private static final MobEquipmentManager INSTANCE = new MobEquipmentManager();
  /** Loadable for the list of entities */
  private static final Loadable<List<EntityType<?>>> ENTITY_LIST = Loadables.ENTITY_TYPE.list(1);
  /** Map of active replacements */
  private Map<EntityType<?>,List<MobEquipment>> replacements = Map.of();

  private MobEquipmentManager() {
    super(JsonHelper.DEFAULT_GSON, FOLDER);
  }

  /** @apiNote no need for addons to call this */
  @Internal
  public static void init() {
    ReloadListeners.data(TConstruct.getResource("mob_equipment"), INSTANCE);
    ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
      if (entity instanceof Mob mob && ((FreshMob)mob).tconstruct$takeFresh()) {
        INSTANCE.replaceEquipment(mob);
      }
    });
  }

  @Override
  protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager manager, ProfilerFiller profiler) {
    long time = System.nanoTime();
    int loaded = 0;

    // location of the objects only matters for debug, just parse each one
    Map<EntityType<?>, List<MobEquipment>> parsed = new HashMap<>();
    Function<EntityType<?>, List<MobEquipment>> ifAbsent = type -> new ArrayList<>();
    for (Entry<ResourceLocation,JsonElement> entry : jsons.entrySet()) {
      ResourceLocation key = entry.getKey();
      try {
        JsonObject json = GsonHelper.convertToJsonObject(entry.getValue(), key.toString());
        // parse the object
        List<MobEquipment> equipment = MobEquipment.LIST_LOADABLE.getIfPresent(json, "equip", TypedMapBuilder.builder().put(ContextKey.ID, key).put(ContextKey.DEBUG, "Mob Equipment " + key).build());

        // determine the entities
        JsonElement entityElement = JsonHelper.getElement(json, "entity");
        // primitive is either single value or tag
        if (entityElement.isJsonPrimitive()) {
          String type = entityElement.getAsString();
          // starting with # is a tag
          if (type.charAt(0) == '#') {
            // the tags of the reload are not in the registries yet, read them from the loaded tags
            TagKey<EntityType<?>> tag = Loadables.ENTITY_TYPE_TAG.parseString(type.substring(1), "entity");
            for (Holder<EntityType<?>> holder : LoadedTags.get(tag)) {
              parsed.computeIfAbsent(holder.value(), ifAbsent).addAll(equipment);
            }
          } else {
            parsed.computeIfAbsent(Loadables.ENTITY_TYPE.parseString(type, "entity"), ifAbsent).addAll(equipment);
          }
        } else if (entityElement.isJsonArray()) {
          // if its an array, assume an array of entitiy type names. No support for tags in the array
          for (EntityType<?> type : ENTITY_LIST.convert(entityElement, "entity")) {
            parsed.computeIfAbsent(type, ifAbsent).addAll(equipment);
          }
        } else {
          throw new JsonSyntaxException("Expected entity to be either a string or an array");
        }

        // add the value to the map
        loaded++;
      } catch (Exception e) {
        TConstruct.LOG.error("Failed to load mob equipment from {}", key, e);
      }
    }

    // build the final map
    this.replacements = parsed.entrySet().stream()
      .collect(Collectors.toMap(Entry::getKey, e -> e.getValue().stream().sorted(Comparator.comparing(MobEquipment::priority).reversed()).toList()));

    TConstruct.LOG.info("Loaded {} mob equipment replacements targeting {} mobs in {} ms", loaded, replacements.size(), (System.nanoTime() - time) / 1000000f);
  }

  /** Gets the equipment for the given entity */
  public List<MobEquipment> get(EntityType<?> type) {
    return replacements.getOrDefault(type, List.of());
  }

  /** Replaces the equipment of a mob that just spawned, after it got all its natural equipment */
  private void replaceEquipment(Mob mob) {
    RandomSource random = mob.getRandom();
    for (MobEquipment equipment : get(mob.getType())) {
      if (random.nextFloat() < equipment.chance()) {
        equipment.apply(mob);
      }
    }
  }

  /** Implemented by all mobs through a mixin, to tell which ones entering the level have just spawned instead of loading from disk */
  public interface FreshMob {
    /** Checks if the mob just spawned, only returns true once */
    boolean tconstruct$takeFresh();
  }
}
