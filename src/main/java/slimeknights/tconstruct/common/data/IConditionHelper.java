package slimeknights.tconstruct.common.data;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;

/** Short names for the conditions used by data generators */
public interface IConditionHelper {
  /** Condition that passes if the given one does not */
  default ResourceCondition not(ResourceCondition condition) {
    return ResourceConditions.not(condition);
  }

  /** Condition that passes if any of the given ones does */
  default ResourceCondition or(ResourceCondition... conditions) {
    return ResourceConditions.or(conditions);
  }

  /** Condition that passes if all the given ones do */
  default ResourceCondition and(ResourceCondition... conditions) {
    return ResourceConditions.and(conditions);
  }

  /** Condition that passes if the mod is present */
  default ResourceCondition modLoaded(String modId) {
    return ResourceConditions.allModsLoaded(modId);
  }
}
