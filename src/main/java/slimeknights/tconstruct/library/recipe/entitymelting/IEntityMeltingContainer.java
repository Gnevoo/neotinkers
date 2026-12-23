package slimeknights.tconstruct.library.recipe.entitymelting;

import slimeknights.mantle.recipe.container.IEmptyContainer;

/**
 * Empty recipe input for entity melting recipes. Entity melting matches against an {@link net.minecraft.world.entity.EntityType},
 * so this container carries no items and exists only to satisfy the recipe type bounds.
 */
public interface IEntityMeltingContainer extends IEmptyContainer {
  /** Empty instance, for cases where a nonnull inventory is required */
  IEntityMeltingContainer EMPTY = new IEntityMeltingContainer() {};
}
