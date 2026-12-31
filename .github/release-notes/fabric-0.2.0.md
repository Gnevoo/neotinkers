**Neo Tinkers' for Fabric** now runs on **every version of Minecraft from 1.16.5 to 26.4.1**, and hammers no longer close the game.

> **Update both mods together.** This version needs Neo Mantle 0.2.0. **Make a backup of your world** first: the new versions have passed the automatic tests, but long games, servers with several players and other mods have had little testing.

## Which file do I need?

The first number in the name of the file is the version of Minecraft. Take the same one of Neo Mantle.

| Minecraft | File |
|---|---|
| 26.4, 26.4.1 | `26.4.1` |
| 26.3 | `26.3` |
| 26.2 | `26.2` |
| 26.1, 26.1.1, 26.1.2 | `26.1.2` |
| 1.21.11 | `1.21.11` |
| 1.21.9, 1.21.10 | `1.21.10` |
| 1.21.6, 1.21.7, 1.21.8 | `1.21.8` |
| 1.21.5 | `1.21.5` |
| 1.21.4 | `1.21.4` |
| 1.21.2, 1.21.3 | `1.21.3` |
| 1.21, 1.21.1 | `1.21.1` |
| 1.20.5, 1.20.6 | `1.20.6` |
| 1.20.3, 1.20.4 | `1.20.4` |
| 1.20.2 | `1.20.2` |
| 1.20, 1.20.1 | `1.20.1` |
| 1.19.4 | `1.19.4` |
| 1.19.3 | `1.19.3` |
| 1.19, 1.19.1, 1.19.2 | `1.19.2` |
| 1.18.2 | `1.18.2` |
| 1.18, 1.18.1 | `1.18.1` |
| 1.17, 1.17.1 | `1.17.1` |
| 1.16.5, with Java 16 or newer | `1.16.5` |

## Changes since 0.1.0

### New
- Every version of Minecraft from 1.16.5 to 26.4.1.
- JEI works on 1.21.5 and from 1.21.7 on, and EMI on 1.20 to 1.20.6. The [README](https://github.com/Gnevoo/neotinkers/blob/fabric/1.21.1/README.md) says which one each version can use.
- Versions before 1.19 do not have some items of the recipes, so other items take their place. For example, a totem of undying is used in place of an echo shard. On 1.16.5 the mod brings its own copper.

### Fixed
- The game closed when aiming at a block with a sledge hammer, or with any tool that breaks several blocks at once.
- Shields did not block a hit that came exactly from the front.

### Install
Put these in your `mods` folder, on the client and on the server, and remove the old ones:
1. The file of Neo Tinkers' for your version of Minecraft, below
2. The same file of [Neo Mantle for Fabric 0.2.0](https://github.com/Gnevoo/neomantle/releases/tag/fabric-0.2.0) (required)
3. [Fabric API](https://modrinth.com/mod/fabric-api) (required), with Fabric Loader 0.18.4 or newer, 0.19.3 on Minecraft 26.3, and 0.20.0 on 26.4 and 26.4.1
4. JEI or EMI (optional), to see the recipes

[Getting started](https://github.com/Gnevoo/neotinkers/wiki/Getting-started) · [Mod compatibility](https://github.com/Gnevoo/neotinkers/wiki/Mod-compatibility) · [Known issues](https://github.com/Gnevoo/neotinkers/wiki/Known-issues) · [Report a problem](https://github.com/Gnevoo/neotinkers/issues)

---

**Neo Tinkers' para Fabric** funciona ya en **todas las versiones de Minecraft de la 1.16.5 a la 26.4.1**, y los martillos ya no cierran el juego. **Actualiza los dos mods a la vez** y haz antes una copia de tu mundo: las versiones nuevas pasan las pruebas automáticas, pero se han probado poco en partidas largas, con varios jugadores y con otros mods.

- **Qué archivo necesito:** el primer número del nombre es la versión de Minecraft (mira la tabla de arriba). Coge el mismo de Neo Mantle.
- **Nuevo:** JEI funciona en 1.21.5 y desde 1.21.7, y EMI de 1.20 a 1.20.6. Antes de 1.19 faltan algunos objetos de las recetas y se usan otros; por ejemplo, un tótem de la inmortalidad en lugar del fragmento de eco. En 1.16.5 el mod trae su propio cobre y hace falta Java 16 o posterior.
- **Arreglado:** el juego se cerraba al apuntar a un bloque con un martillo, o con cualquier herramienta que rompa varios a la vez; y los escudos no paraban un golpe que viniera justo de frente.

[Instalación](https://github.com/Gnevoo/neotinkers/wiki/Instalacion) · [Primeros pasos](https://github.com/Gnevoo/neotinkers/wiki/Primeros-pasos) · [Compatibilidad](https://github.com/Gnevoo/neotinkers/wiki/Compatibilidad) · [Fallos conocidos](https://github.com/Gnevoo/neotinkers/wiki/Fallos-conocidos)

---

**Thanks** to [SlimeKnights](https://github.com/SlimeKnights), authors of Tinkers' Construct, and to [vancevoj](https://github.com/vancevoj), author of [Neo Tinkers'](https://github.com/vancevoj/neotinkers) for NeoForge, the work this port starts from (version 3.12.1-v42). This is an unofficial fork: they do not endorse or support it. MIT License.
