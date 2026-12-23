# Port nativo a Fabric

Port no oficial de [Neo Tinkers'](https://github.com/vancevoj/neotinkers) y
[Neo Mantle](https://github.com/vancevoj/neomantle) a Fabric 1.21.1, escrito para Fabric.

**Reglas**

- El código usa Minecraft y **Fabric API**. Nada de `net.neoforged`, Porting Lib ni capas que imiten NeoForge.
- Rama `fabric/1.21.1` en los dos forks. La rama `1.21.1` se queda igual que el original.
- Mod ids `mantle` y `tconstruct`, y los mismos ids de bloques, objetos, fluidos y recetas que el original.
- El port acaba cuando no queda ningún import de `net.neoforged` y todas las pruebas de abajo pasan.

Las novedades de Neo Tinkers se traen a mano: `git fetch upstream`, mirar los commits nuevos y portar cada uno.

## Tamaño (2026-12-23)

| | Archivos | Usan NeoForge | Clases de NeoForge distintas |
|---|---|---|---|
| Mantle | 604 | 165 | 111 |
| Tinkers | 1.982 | 555 | 213 |

## Qué sustituye a qué

| NeoForge | Fabric |
|---|---|
| `@Mod`, bus del mod, `FML*SetupEvent` | `ModInitializer`, `ClientModInitializer`, `DedicatedServerModInitializer` |
| `@SubscribeEvent`, `NeoForge.EVENT_BUS` | Callbacks de Fabric API. Si no existe, un `Event<T>` propio en Mantle o Tinkers disparado por un mixin |
| `DeferredRegister`, `DeferredHolder` | Registro inmediato con `Registry.registerForHolder`, detrás de los registros que ya tiene Mantle |
| `FMLEnvironment`, `ModList` | `FabricLoader` |
| `IPayloadContext`, `PayloadRegistrar`, `PacketDistributor` | Networking API v1 (`PayloadTypeRegistry`, `ServerPlayNetworking`, `ClientPlayNetworking`) |
| `FluidStack` | `slimeknights.mantle.fluid.FluidStack` propio: fluido, componentes y cantidad en mB |
| `IFluidHandler`, `FluidTank`, `FluidAction` | `Storage<FluidVariant>`, `SingleVariantStorage` y transacciones |
| `IItemHandler`, `ItemStackHandler` | `Container` de Minecraft e `ItemStorage`/`InventoryStorage` |
| `Capabilities`, `ItemCapability` | API Lookup: `BlockApiLookup`, `ItemApiLookup`, `EntityApiLookup` |
| `AttachmentType` | Data Attachment API |
| `FluidType`, `IClientFluidTypeExtensions` | `FluidVariantAttributes`, `FluidRenderHandlerRegistry` y propiedades propias en Mantle |
| `ICondition` | `ResourceCondition` (`fabric:load_conditions`) |
| `ICustomIngredient` | `CustomIngredient` |
| `IGlobalLootModifier` | `LootTableEvents` y un cargador propio en Mantle |
| `ItemAbility`, `getToolModifiedState` | Acciones de herramienta propias en Mantle; `StrippableBlockRegistry`, `TillableBlockRegistry`, `FlattenableBlockRegistry` |
| `IGeometryLoader`, `BakedModelWrapper`, `ModelData` | Model Loading API y Renderer API; datos con `RenderDataBlockEntity` |
| `IClientItemExtensions` | `BuiltinItemRendererRegistry`, `ArmorRenderer` |
| `BiomeModifier` | `BiomeModifications` |
| `ModConfigSpec` | Configuración propia y pequeña en Mantle |
| `Tags`, `ItemAbilities` | `ConventionalItemTags`, `ConventionalBlockTags` (`c:`) |
| `GatherDataEvent`, `ExistingFileHelper` | Data Generation API (`DataGeneratorEntrypoint`) |
| Access transformers | Access widener |

### Fluidos: mB por dentro, droplets fuera

Las recetas, los tanques y las pantallas siguen en mB (1.000 por cubo), para que los datos y los paquetes de datos
existentes valgan igual. Hacia otros mods se expone `Storage<FluidVariant>` en droplets: 1 mB = 81 droplets exactos.
Solo se mueven mB enteros, así que nunca se crea ni se pierde fluido.

### Métodos que NeoForge añade a `Item` y `Block`

Tinkers los sobrescribe (`canPerformAction`, `getMaxDamage(stack)`, `getEnchantmentLevel`, `onLeftClickEntity`,
`shouldCauseReequipAnimation`…) y en Fabric nadie los llama. Por cada uno, en este orden: API de Fabric equivalente,
componente de datos de Minecraft, o una interfaz propia llamada desde un mixin. El compilador solo avisa si llevan
`@Override`, así que hay que repasar la lista completa a mano.

## Hitos

| Hito | Contenido | Se cierra cuando |
|---|---|---|
| **1. Mantle base** | Proyecto Fabric, arranque, registro, configuración, red | Compila; un servidor arranca con Mantle |
| **2. Mantle datos** | Condiciones, ingredientes, recetas, loot, comandos, fluidos | Recetas con condiciones y transferencia de fluidos probadas en un servidor |
| **3. Mantle cliente** | Modelos, render de fluidos, libro, pantallas | Cliente al menú y a un mundo sin modelos perdidos |
| **4. Tinkers base** | Registro de bloques, objetos, fluidos, entidades y materiales | Un servidor arranca y `/reload` no da errores |
| **5. Fundición** | Fundición, crisoles, moldes, aleaciones, tanques | Fundir y colar un lingote; una tubería de otro mod llena un tanque |
| **6. Herramientas** | Montaje, modificadores, minería, combate, armaduras | Montar, usar, romper y reparar cada herramienta |
| **7. Tinkers cliente** | Modelos de herramientas, pantallas, HUD, libros | Repaso visual completo |
| **8. Mundo e integraciones** | Islas, slimes, JEI, EMI | Paquete probado en un Fabric limpio |

## Pruebas

- GameTests de Fabric para lo que no necesita pantalla: transferencia de fluidos, colada, montaje, daño, reparación.
- `docs/IN_GAME_TESTS.md`: pasos manuales dentro del juego, con el resultado esperado.
- Comparación con la versión de NeoForge: mismos ids registrados y mismas recetas cargadas.

## Diferencias con la versión de NeoForge

Fabric no tiene equivalente para esto, o la solución sería peor que la diferencia:

- **Pestañas del creativo:** Fabric las ordena por id y no permite buscador propio en cada una.
- **Madera de slime:** el hacha también cuenta como herramienta correcta, además de la pala. Fabric no permite quitar
  bloques de una etiqueta ajena.
- **Etiquetas de dureza:** no existen las de madera y oro; esos bloques no exigen ninguna herramienta concreta por nivel.
- **Eventos sin equivalente:** creación de un objeto por un jugador, colocación de bloques por modificadores y explosiones
  propias (inicio y detonación). Los mods que dependan de ellos no se enteran.
- **Enderference:** no bloquea los teletransportes por comando.
- **Dragón del End:** su experiencia no se multiplica.
- **Energía de herramientas:** no se expone a otros mods.
- **Tanques apilados como objeto:** se llenan de uno en uno.
- **Leche:** el fluido es `tconstruct:milk`.
- **Condiciones de recetas:** usan los ids de Fabric (`fabric:load_conditions`); un paquete de datos para la versión de
  NeoForge hay que adaptarlo. `fabric:registry_contains` solo vale en recetas y logros; en materiales, modificadores y
  transferencias de fluidos siempre da falso, usa ahí `fabric:all_mods_loaded` o `mantle:tag_filled`.
- **Modificadores de botín:** van en `data/<id>/mantle/loot_modifiers`, porque otros mods usan `loot_modifiers` con su formato.
- **Configuración:** archivos `.json5`.
- **Efecto de carga (piggyback):** un solo icono para todos los niveles.
- **Fluidos de otros mods sin textura registrada:** no se dibujan.

## Estado

- [x] Mantle compila y pasa sus tests.
- [x] Tinkers compila sin código de NeoForge.
- [x] Tests de juego de Tinkers (`./gradlew runGameTest`): datos, fundición, herramientas, colocación a mano de todos los bloques y envío por red de recetas y datos.
- [x] Generación de datos igual a la original, salvo las diferencias de arriba.
- [x] Recorrido visual automático (`./gradlew runVisualTour`): bloques, objetos, pantallas, fundición, libros y equipo.
- [x] JEI y EMI.
- [x] El jar final arranca en servidor y en cliente (`./gradlew runFinalVisualTour`). Los nombres de Minecraft se traducen al crear
  el jar, así que hay fallos que no se ven en desarrollo: pásalo siempre antes de publicar.
- [ ] Repaso a mano de `docs/IN_GAME_TESTS.md`.
- [ ] Partida en un servidor dedicado con otro jugador.
- [x] Integraciones con los mods que existen para Fabric 1.21.1 (`./gradlew runCompatGameTest`, con los jar finales).

## Compatibilidad con otros mods

Tinkers se integra de dos formas: con código (JEI, Crafting Tweaks...) y con datos que se activan solos cuando el otro mod
está instalado (recetas, metales y etiquetas). Los datos se conservan todos, así que si un mod llega a Fabric con los mismos
identificadores, funcionará sin cambios.

| Mod | En Fabric 1.21.1 | Integración |
|---|---|---|
| JEI, EMI | Sí | Todas las categorías de recetas |
| Crafting Tweaks | Sí | Botones de girar, repartir y vaciar en la estación de trabajo. Neo Tinkers la tiene desactivada |
| Dummmmmmy | Sí | Las armas arrojadizas desactivan el escudo del muñeco. Neo Tinkers la tiene desactivada |
| Farmer's Delight (Refabricated) | Sí | Masa de trigo y fundición de cuchillos |
| The One Probe | Sí | Modificador para el casco |
| Iron Chests | Sí | El cofre aparece al lado de la estación de trabajo |
| Ender Zoology, Wall-Jump TXF | Sí | Sus encantamientos se convierten en modificadores |
| Architect's Palette | Sí | Conexión de las plataformas |
| Tech Reborn, Energized Power y otros con metales | Sí | Fundición y colada de sus metales, por las etiquetas `c:` |
| Create, Twilight Forest, Ceramics, Immersive Engineering, Mekanism, Quark, Cyclic, Allomancy, Ensorcellation, Railcraft, Tools Complement, Oreberries Replanted, Headlight | No | Los datos están listos. Immersive Engineering necesitaría además su código (`ImmersiveEngineeringPlugin`) |
| Json Things, Diet | No | Solo código, excluido de la compilación |
