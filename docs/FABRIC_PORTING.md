# Porting Neo Tinkers' code to Fabric

Read first `Mantle/docs/FABRIC_PORTING.md` (rules and the table of replacements), everything there applies here. This file adds what is specific to Tinkers.
The port is native: only Minecraft, Fabric API and Mantle. `T` is `src/main/java/slimeknights/tconstruct`.

## Startup

- `TConstruct.onInitialize` creates the modules (`TinkerModule`), registers all objects and calls `registerLoaders()` and `setup()` of each module. `client/TConstructClient` starts the client. `common/data/TinkerDataGenerator` starts the data generation and calls `generateData(pack)` of each module.
- A class that listened to events has a `static void init()` that registers Fabric callbacks, called from the module (common) or from the client class of its package (client).

## Fluids

All amounts of our code are millibuckets, the transfer API uses droplets.

| Before | Here |
|---|---|
| `IFluidHandler` implemented by our tanks | `library/fluid/TankStorage`: `getTanks`, `getFluidInTank`, `getTankCapacity`, `fill` and `drain` with a `TransactionContext`. It is a `Storage<FluidVariant>`, so other mods can use it as is |
| `FluidTank` | `library/fluid/FluidTank`, or `FluidTankBase` to save and sync a block entity |
| `tank.fill(fluid, action)`, `tank.drain(...)` in our own code | The same calls work on any `TankStorage` with `library/fluid/FluidAction` |
| `IFluidHandler` of a neighbor or an unknown tank | `Storage<FluidVariant>` from `FluidStorage.SIDED.find(level, pos, side)`, moved with `FluidTransferHelper` of Mantle |
| `IFluidHandlerItem` | `library/fluid/ItemTankStorage` over a `ContainerItemContext`, registered in `FluidStorage.ITEM`. It changes one item of the stack at a time, amounts are not multiplied by the stack size |
| `FillOnlyFluidHandler` | `FilteringStorage.insertOnlyOf(storage)` |
| `FluidUtil.getFluidHandler(stack)` | `ContainerItemContext.withConstant(stack).find(FluidStorage.ITEM)` |

Rules for a `TankStorage`:

- Call `updateSnapshots(transaction)` right before changing a field, and never modify a `FluidStack` in place if it may be in a snapshot: replace it by a copy.
- Side effects (sync, `setChanged`, sounds, starting a recipe, notifying listeners) go in `onFinalCommit()`, never in `fill` or `drain`, as these may be undone. Compare with the state before the transaction if the effect depends on what changed.
- `getFluidInTank` returns the stored stack, callers must not modify it.

## Items

| Before | Here |
|---|---|
| `IItemHandler`, `IItemHandlerModifiable`, `ItemStackHandler` | Vanilla `Container` (`SimpleContainer`, or `ContainerHelper` with a `NonNullList`). `getSlots` is `getContainerSize`, `getStackInSlot` is `getItem`, `setStackInSlot` is `setItem`, `isItemValid` is `canPlaceItem`, `getSlotLimit` is `getMaxStackSize` |
| `SlotItemHandler` | Vanilla `Slot`, or `SmartContainerSlot` of Mantle |
| `Capabilities.ItemHandler.BLOCK` provided by us | `ItemStorage.SIDED.registerForBlockEntity((be, side) -> InventoryStorage.of(container, side), type)`. Block entities that implement `Container` need nothing |
| `ItemHandlerHelper.giveItemToPlayer` | `player.getInventory().placeItemBackInInventory(stack)` |
| `ItemHandlerHelper.canItemStacksStack` | `ItemStack.isSameItemSameComponents` |

## Tools

- A tool offers its tank through `FluidStorage.ITEM`, registered for all tool items by `TinkerTools`. Addons use the lookups of Fabric for their own ones, there is no provider list.
- Transactions never modify the `ItemStack` of the player: change a copy and `exchange` it in the context.

## Models

Mantle holds the base in `client/model` (geometry, baked, util). Examples to follow: `RetexturedModel`, `NBTKeyModel` and `CompositeModel` of Mantle, `library/client/model/block/TankModel` and `UniqueGuiModel` here.

| Before | Here |
|---|---|
| `IUnbakedGeometry<T>`, `IGeometryLoader`, `IGeometryBakingContext` | `UnbakedGeometry` (no type parameter), `GeometryLoader`, `GeometryContext` in `mantle.client.model.geometry` |
| `BakedModelWrapper` | `ForwardingBakedModel` of Fabric: set `this.wrapped` in the constructor, read `getWrappedModel()` |
| `applyTransform(display, ...)` that picks another model | Implement `PerspectiveModel.forDisplay(display)`; `ItemRendererMixin` calls it. A model with no custom choice needs nothing |
| `getQuads(state, side, rand, ModelData, RenderType)` reading data of the block entity | Extend `DynamicModel` of Mantle and implement `getModel(state, TypedMap data)`, which returns a (cached) baked model |
| `ModelData`, `ModelProperty` | `TypedMap` of Mantle, `ModelProperties` with `TypedMap.Key`. The block entity overrides `getRenderData()` and returns `TypedMapBuilder.builder().put(KEY, value).build()` |
| `requestModelDataUpdate()` | `level.sendBlockUpdated(pos, state, state, 0)` on the client |
| `CompositeModel.Baked.builder(...)`, `IModelBuilder` | `LayeredModel.builder(context, isGui3d, particle, overrides).addQuads(renderType, quads)...build()` for items with several layers |
| `RenderTypeGroup`, `context.getRenderTypeHint()` | `ModelRenderType` (may be null), `context.getRenderType()`, `RenderTypeModel.wrap(model, renderType)` |
| `IQuadTransformer`, `QuadTransformers` | `QuadTransforms.setColor(quad, argb)`, `setLuminosity(quad, light)`, which change the quad in place: use them on quads just made, or on a copy. `VERTEX_STRIDE`, `COLOR_OFFSET`, `UV_OFFSET`, `LIGHT_OFFSET` |
| `SimpleBlockModel.bakePart(..., quadTransformer, location)` | `SimpleBlockModel.bakePart(builder, owner, part, spriteGetter, state)`, `ColoredBlockModel.bakePart(builder, owner, part, color, luminosity, spriteGetter, state)` |
| `IClientFluidTypeExtensions.of(fluid)` | `FluidVariant variant = stack.toVariant()`, `FluidVariantRendering.getSprites(variant)` (0 still, 1 flowing, `sprite.contents().name()` is the texture), `FluidVariantRendering.getColor(variant)`, `FluidVariantAttributes.getLuminance(variant)`, `isLighterThanAir(variant)` |

## Reference sources

- `build/ref/mc`: Minecraft 1.21.1 without patches, path = package. `build/ref/fabric`: Fabric API.
- Open files by their exact path. Signatures must be checked there, never guessed.
