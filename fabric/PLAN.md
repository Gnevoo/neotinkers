# Neo Tinkers' en Fabric: arquitectura y plan

Port no oficial a Fabric 1.21.1 de [Neo Tinkers'](https://github.com/vancevoj/neotinkers) y
[Neo Mantle](https://github.com/vancevoj/neomantle). Mod id `tconstruct`, igual que el original.

## Regla principal

**No se toca `src/`.** Todo lo de Fabric vive en `fabric/`. Así las actualizaciones de Neo Tinkers se traen con
`git fetch upstream && git merge upstream/1.21.1` sin conflictos.

## Cómo funciona

```
NeoMantle.jar ─┐                                         ┌─ mantle-fabric.jar
               ├─ convert: reescribe enlaces, remapea ───┤
NeoTinkers.jar ┘   y añade fabric.mod.json               └─ neotinkers-fabric.jar
                                                               │ dependen de
                                                    neoforge_compat (compat/)
                                       clases de NeoForge + mixins + puente con Fabric API
```

- **`compat/`**: la parte de la API de NeoForge que usan los dos mods, funcionando en Fabric.
  Contiene las clases `net.neoforged.*` necesarias, mixins para lo que NeoForge parchea en Minecraft
  y el puente con Fabric API (registros, red, eventos, Transfer API).
- **`convert`** (pendiente): convierte los jars de NeoForge ya compilados en jars de Fabric.
- **`tools/`**: herramientas de desarrollo.

### Por qué así

Medido el 2026-12-23 sobre Neo Tinkers v41 (1.982 clases) y Neo Mantle v31 (604):

| Enfoque | Pendiente de partida |
|---|---|
| Adaptar el código fuente a las API de Fabric (TinkersConstruct-Fabric, 2026-12-03) | 23.220 errores en Tinkers y 932 en Mantle |
| Compilar el código sin cambios con la API de NeoForge en el classpath | 376 errores entre los dos |
| Convertir los jars compilados, sin generadores de datos (**elegido**) | 86 miembros sin enlazar, más 73 de EMI, JEI y JSON Things (M7) |

Que enlace no significa que funcione: los 86 miembros son lo mínimo para cargar. Los eventos y los métodos
que NeoForge llama desde sus parches a Minecraft fallan en silencio si falta el mixin, y no salen en `linkCheck`.
Por eso cada hito se cierra con una prueba en el juego.

## Los tres tipos de trabajo

1. **Miembros que faltan** (`linkCheck` los lista):
   - métodos de instancia: un mixin los añade a la clase de Minecraft con el mismo nombre;
   - métodos estáticos, constructores y campos: un mixin no puede añadirlos como públicos, así que `convert`
     redirige la llamada a una clase de `compat`.
2. **Eventos**: unos 75 tipos. Cada uno necesita un mixin o un callback de Fabric API que lo dispare.
3. **Métodos de extensión**: `IItemExtension`, `IBlockExtension`, etc. Las interfaces se inyectan solas con el class
   tweaker, pero Minecraft no las llama. Cada método que Tinkers sobrescribe (`canPerformAction`, `getMaxDamage`,
   `getEnchantmentLevel`, `getAttributeModifiers`…) necesita su mixin en el punto donde NeoForge lo invoca.

Fuentes para los mixins, por orden: el parche de NeoForge 21.1.266 (qué hay que replicar),
[Kilt 1.21.1](https://github.com/KiltMC/Kilt/tree/version/1.21.1) y
[Porting Lib](https://github.com/Fabricators-of-Create/Porting-Lib) (cómo se ha resuelto ya).

## Hitos

| Hito | Contenido | Se cierra cuando |
|---|---|---|
| **M0** ✔ | Proyecto Fabric, class tweaker, `linkCheck` | `./gradlew :compat:build :compat:linkCheck` |
| **M1** | Arranque: bus de eventos, ciclo de vida, `DeferredRegister`, `RegisterEvent`, configuración, `convert` | Un servidor Fabric carga Mantle y Tinkers y registra todos sus bloques y objetos |
| **M2** | Datos: condiciones, ingredientes, recetas, tags `c:`, loot modifiers, data maps, red, attachments | `/reload` sin errores; un cliente entra en el servidor |
| **M3** | Fluidos e inventarios: `FluidType`, capabilities y puente con la Transfer API | Fundir y colar un lingote; una tubería de otro mod llena un tanque |
| **M4** | Herramientas: métodos de extensión y eventos de combate, minería e interacción | Montar, usar, romper y reparar cada herramienta |
| **M5** | Cliente: modelos, render de fluidos, pantallas, HUD, libros | Repaso visual sin texturas ni modelos perdidos |
| **M6** | Mundo y entidades: generación, slimes, islas | Las islas y los slimes aparecen |
| **M7** | JEI y EMI, y paquete publicable | Recetas visibles en un Fabric limpio con solo los jars publicados |

## Pruebas

- `linkCheck`: el número de miembros que faltan solo puede bajar.
- GameTests de Fabric en M3 y M4 para lo que no necesita pantalla (fundir, colar, montar, dañar, reparar).
- `fabric/IN_GAME_TESTS.md`: pasos manuales dentro del juego, desde M1.

## Puntos delicados

- **Unidades de fluido**: Tinkers trabaja en mB (1.000 por cubo) y Fabric en droplets (81.000). Se sigue en mB por
  dentro y se convierte ×81 solo en el puente, moviendo siempre mB enteros para no crear ni perder fluido.
- **Clases duplicadas**: Forge Config API Port también trae `net.neoforged.*` de configuración y Kilt lo trae todo.
  Plan: usar Forge Config API Port como dependencia para la configuración y declararse incompatible con Kilt.
- **Sodium** cambia el render de bloques: comprobar en M5 los modelos y los fluidos con y sin él.
- **Licencias**: Tinkers y Mantle son MIT. NeoForge, Kilt y Porting Lib son LGPL-2.1, así que `compat/` es
  LGPL-2.1 y hay que conservar sus avisos de copyright.

## Comandos

Requisitos: Java 21 y Neo Mantle clonado al lado, en `../Mantle`.

```
./gradlew build                                # en la raíz: genera los jars de NeoForge
cd fabric && ./gradlew :compat:build           # compila la capa de compatibilidad
cd fabric && ./gradlew :compat:linkCheck       # informe en compat/build/link-check/missing.txt
```

El class tweaker se regenera con `tools/at2classtweaker.py` a partir de los access transformers de NeoForge,
Mantle y Tinkers y del `injected-interfaces.json` de NeoForge. Después hay que quitar las cuatro líneas
`*PacketListenerExtension`: `ICommonPacketListener.send` choca con los nombres intermediary y Loom no puede remapear.
