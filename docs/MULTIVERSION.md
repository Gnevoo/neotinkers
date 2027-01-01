# Versiones de Minecraft

Un solo código para todas las versiones, con [Stonecutter](https://stonecutter.kikugie.dev/). Cada grupo de versiones que
puede compartir jar es un proyecto de Gradle con el nombre de la más nueva:

| Proyecto | Minecraft | Notas |
|---|---|---|
| `1.16.5` | 1.16.5 | Java 16 o posterior, aunque el juego use Java 8 de serie. Como 1.17.1 y, además, no hay cobre, amatista, geodas ni pizarra profunda. El mod trae su propio cobre (`TinkerMaterials.copperIngot`, `copperBlock` y `TinkerWorld.copperOre`, con sus datos en `src/compat/1.16.5`) y sus geodas (`compat.old.GeodeFeature`). Las recetas que pedían objetos de 1.17 usan otros (`oldIngredients117` en `convert-resources.gradle`): cuarzo por amatista, cristal por el catalejo, hielo azul por el cubo de nieve polvo, prismarina por la espeleotema, membrana de fantasma por el sensor de sculk y el bloque de cobre por el pararrayos; el material de amatista queda oculto y el bronce de amatista se hace con cuarzo fundido. Los métodos de `Entity`, `Item`, `Block` y otros que llegaron con 1.17 están en `compat.old` y los llaman los mixins de `mixin.old`. Las etiquetas de los bloques que mina cada herramienta se calculan con las herramientas del juego (`OldBlockTags`), que a su vez las siguen en los bloques del mod (`OldTools`). No existe el sistema de pruebas del juego: `gametest.old.TestRunner` abre el cliente, crea un mundo plano y ejecuta allí las mismas pruebas, así que `runGameTest` necesita una pantalla. |
| `1.17.1` | 1.17 y 1.17.1 | Java 16. Como 1.18.2 y, además, los registros no tienen `Holder` ni etiquetas (los imita Mantle, `compat.registry`), los objetos de Fabric no reciben el `ItemStack` (`compat.OldFabricItem` y sus mixins) y las islas, los árboles y las geodas no se leen de los datos: `compat.OldWorldgen` los registra desde los mismos archivos, que `convert-resources.gradle` deja en `old_worldgen`. Sin Crafting Tweaks. |
| `1.18.1` | 1.18 y 1.18.1 | Java 17. Como 1.18.2 con lo que cambia en 1.17.1, salvo que las geodas y las vetas usan los mismos archivos que en 1.18.2 (`placed_feature`, que también lee `compat.OldWorldgen`) y las islas son una `StructureFeature` con generador de piezas. Sin Crafting Tweaks. |
| `1.18.2` | 1.18.2 | Java 17. Como 1.19.2 y, además, no hay cuernos de cabra ni sus sonidos (el cuerno del mod y la embestida quedan sin esa parte), ranas, manglares ni objetos de la ciudad antigua: las recetas que los pedían usan otros (`oldIngredients` en `convert-resources.gradle`: tótem de la inmortalidad por el fragmento de eco y la brújula de recuperación, tierra de almas por la vena de sculk). Las raíces y los adornos de los árboles de enderbark son clases propias (`compat.EnderbarkTrunkPlacer` y `compat.AttachedToLeavesDecorator`), las islas son una `StructureFeature` que comprueba ella misma su frecuencia, y el sigilo rápido lo aplica `LocalPlayerMixin`, porque no existe el encantamiento. Los monstruos solo evitan los bloques que siempre hacen daño, no los de una fundición en marcha. |
| `1.19.2` | 1.19, 1.19.1 y 1.19.2 | Java 17. Como 1.19.3 y, además, las pestañas del inventario creativo son clases que se crean una vez (`compat.CreativeTabs`), no hay cabeza de piglin (el mod trae su modelo y sus texturas), ni carteles colgantes, ni atlas definidos en los datos (`TextureAtlasMixin` añade los dibujos), ni JOML (`compat.OldMath`), y los árboles se registran en el código (`KeyedTreeGrower`). El mismo jar sirve en 1.19 y 1.19.1: los restos de fabricación según la pila, que su Fabric API no tiene, los pone `RecipeRemainderMixin` con `compat.OldFabricItem`. |
| `1.19.3` | 1.19.3 | Java 17. Como 1.19.4 y, además, no hay adornos de armadura, pinceles, cerezo ni antorchas y semillas de 1.19.4 (`convert-resources.gradle` quita lo que los usa), los tipos de daño los imita Mantle, los objetos se dibujan con `TransformType` y no hay texturas con paletas en los datos. |
| `1.19.4` | 1.19.4 | Java 17. Como 1.20.1 y, además, las pantallas dibujan sin `GuiGraphics`, que imita Mantle, los bloques llevan un `Material` y el botín no tiene `LootParams`. |
| `1.20.1` | 1.20 y 1.20.1 | Java 17. Como 1.20.2 y, además, sin `RecipeHolder`, `AdvancementHolder` ni paquetes con tipo, y el botín se lee con Gson: los imita `slimeknights.mantle.compat`. |
| `1.20.2` | 1.20.2 | Java 17. Como 1.20.4, con los datos y las recetas en el formato de esa versión, que escribe `gradle/convert-resources.gradle`. |
| `1.20.4` | 1.20.3 y 1.20.4 | Java 17. Los componentes, los `StreamCodec` y los atributos de alcance, altura y gravedad no existen: los imitan `slimeknights.mantle.compat` y los mixins `*Reach*` y `LivingEntityStepHeight`. Sin JEI y sin los nombres antiguos de objetos, igual que en 1.20.6; las recetas se ven con EMI. En 1.20.3 hace falta la Fabric API de 1.20.4. |
| `1.20.6` | 1.20.5 y 1.20.6 | Sin JEI, porque su API para 1.20.6 es anterior a la que usa el mod; las recetas se ven con EMI. Sin los nombres antiguos de objetos (`LegacyIds`): Minecraft no tiene alias de registro hasta 1.21. |
| `1.21.1` | 1.21 y 1.21.1 | La versión en la que está escrito el código. |
| `1.21.3` | 1.21.2 y 1.21.3 | Sin JEI ni EMI, no existen para estas versiones: las recetas se ven en los libros. En 1.21.2 los nombres antiguos de objetos tampoco funcionan. |
| `1.21.4` | 1.21.4 | Sin EMI ni JEI, que no existen para esta versión. Las cabezas usan el modelo especial de Minecraft (`TinkerHeadType`). |
| `1.21.5` | 1.21.5 | Sin EMI, que no existe para esta versión. JEI cambió su API: `RecipeWidget` y `RecipeCompat` de `plugin/jei/util` cubren lo que ya no tiene. Los escudos son un componente (`BLOCKS_ATTACKS`): `LivingEntityMixin` hace que nuestras herramientas bloqueen sin tenerlo. `renderOverlay` y el tipo de dibujo de errores usan las `RenderPipeline` nuevas. |
| `1.21.8` | 1.21.6, 1.21.7 y 1.21.8 | Sin EMI. JEI no existe para 1.21.6; para 1.21.7 es la 23.1.0.8 y para 1.21.8 la 24.2.0.6. Las entidades guardan en `ValueOutput`: `EntityData` lo pasa a las etiquetas de siempre. Las pantallas se dibujan por orden de llamada, con `GuiPose` y `GuiCompat` de Mantle, y `TagEntries` sustituye al constructor de etiquetas que tenía Fabric API. |
| `1.21.10` | 1.21.9 y 1.21.10 | Sin EMI. El mundo se dibuja por envíos (`SubmitNodeCollector`), y las teclas tienen categorías registradas. Ya no existe `Item.verifyComponentsAfterLoad`: lo sustituyen `LoadedItem` y los mixins `ItemMixin` e `ItemStackMixin`. |
| `1.21.11` | 1.21.11 | Sin EMI. Desde esta versión JEI necesita además MezzConfig. `ResourceLocation` pasa a llamarse `Identifier`, los `RenderType` se hacen con `RenderSetup` y los `BakedQuad` guardan posiciones en vez de vértices. |
| `26.1.2` | 26.1, 26.1.1 y 26.1.2 | Java 25. Sin EMI. Minecraft ya no viene ofuscado: Loom no remapea y el jar sale de `jar`, no de `remapJar`. Muchas clases cambian de nombre o de paquete (`>=26.1` en `stonecutter.gradle`) y las pantallas usan `extract*` en lugar de `render*`. |
| `26.2` | 26.2 | Sin EMI. `MultiBufferSource` ya no existe: se usa la copia de Mantle. |
| `26.3` | 26.3 | Sin EMI. El tiempo sin recibir daño tras un golpe se guarda aparte (`damageCooldownTime`), y las recetas se leen antes que el resto de datos y en paralelo. Los botones del ratón cambian de número (1 izquierdo, 2 central, 3 derecho): nuestras pantallas usan siempre 0, 1 y 2, y `MouseButtons` de Mantle los convierte al recibir un clic del juego o al pasarlo a un botón suyo. |
| `26.4.1` | 26.4 y 26.4.1 | Sin EMI. Los sonidos de los bloques y lo que hacen los dispensadores son datos: los escribe `gradle/convert-loot.gradle` y los leen `BlockSounds` y `library/utils/dispenser`. No hay `flowing_x`: un fluido es a la vez quieto y en movimiento. Los argumentos de los comandos pasan por `TinkerArgument`. La Fabric API para 26.4.1 pide Fabric Loader 0.20. |

## Uso

```
./gradlew :1.21.1:build
./gradlew :1.20.6:runDatagen        # hace falta antes de compilar 1.20.6
./gradlew :1.20.6:build :1.20.6:runGameTest
```

El jar queda en `versions/<proyecto>/build/libs`. Los datos generados de 1.21.1 están en `src/generated/resources`; los de
1.20.6 cambian de formato y no se guardan en el repositorio, van a `versions/1.20.6/build/generated/data`. Desde 1.21.2 no hay
que generar nada: `gradle/convert-resources.gradle`, igual en los dos repositorios, pasa los de 1.21.1 al formato nuevo al
compilar. Las etiquetas `c:` que le falten a la Fabric API de una versión van en `src/compat/<proyecto>/data`.

Con la variable `MINECRAFT_VERSIONS=1.20.6` Gradle solo prepara esa versión y la 1.21.1, que tiene el código. Así compila
`release.yml`, con un trabajo por versión. Solo se ejecuta al subir una etiqueta `fabric-X`: ni las ramas ni los pull requests compilan en
Actions. Antes de publicar, prueba en local con los comandos de arriba.

Actions no compila Neo Mantle: usa los jar ya publicados de `mantle_minimum`. Si hace falta uno más nuevo, publica antes Neo Mantle y
sube `mantle_minimum`; si no cambia, basta con publicar Neo Tinkers'. Para hacer lo mismo en local, pon en `NEO_MANTLE_JARS` la carpeta
con los jar de Neo Mantle de la versión y de 1.21.1.

## Dónde va cada diferencia

1. **Números de versión y dependencias**: `versions/<proyecto>/gradle.properties`.
2. **Un cambio de nombre o de paquete sin cambio de comportamiento**: una línea en `stonecutter.gradle`.
3. **Unas líneas distintas**: comentarios de Stonecutter. Lo que está activo es siempre lo de 1.21.1:

   ```java
   //? if >=1.21 {
   nuevo();
   //?} else {
   /*viejo();
   *///?}
   ```

4. **La misma diferencia en muchos sitios**: una clase `*Compat` que esconda el cambio, y una línea en `stonecutter.gradle`
   que lleve a ella.

No cambies de versión activa al hacer un commit: el código se guarda siempre en 1.21.1 (`./gradlew "Reset active project"`).

## Añadir una versión

1. `versions/<nueva>/gradle.properties` copiado de la más cercana, y la versión en `settings.gradle`.
2. Compilar, y arreglar con las cuatro formas de arriba.
3. `build` y `runGameTest`. Los mixins de cliente solo se comprueban al abrir el juego: `runVisualTour`.
4. Probar el jar en cada versión de Minecraft del grupo, no solo en la del proyecto, y con la Fabric API mínima declarada.
5. Añadir el jar en `.github/stores.json` y la fila en la tabla de este archivo y del README.
