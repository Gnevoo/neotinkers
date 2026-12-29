First stable release of **Neo Tinkers' for Fabric**: Tinkers' Construct 3 on Minecraft 1.21.1, written natively for Fabric. It is now based on Neo Tinkers' v42.

> **Update both mods together.** This version needs Neo Mantle 0.1.0, and neither of them works with the beta of the other. **Make a backup of your world** first: long games and servers with several players have had little testing.

## Changes since beta 1

### New
- Eating a tool with magnetic, enderference, venom, spectral, decay, conductive or floaty gives you that effect. Decay does it 25% of the time.

### Fixed
- Players could not join a world when another mod added a block without an item to a tag used by our recipes ("Empty ItemStack not allowed").
- The button list of the part builder and modifier worktable scrolls correctly when the number of recipes is not a multiple of 4.

### Better performance
- Tools no longer copy all their data every tick and every time their durability bar is drawn. Materials, tanks, copper cans and crystals also read their data without copying it.
- Info panels no longer split their text again every frame.

### For addons and data packs
- Old API that was marked for removal is gone. Addons that still use it need to update.
- No block, item or recipe id was removed. Part swapping override recipes now have their own serializer.

### Install
Put these in your `mods` folder, on the client and on the server, and remove the old ones:
1. `NeoTinkers-1.21.1-3.12.1-v42-fabric.0.1.0.jar`, below
2. [Neo Mantle for Fabric 0.1.0](https://github.com/Gnevoo/neomantle/releases/tag/fabric-0.1.0) (required)
3. [Fabric API](https://modrinth.com/mod/fabric-api) (required), with Fabric Loader 0.18.4 or newer
4. JEI or EMI (optional), to see the recipes

[Getting started](https://github.com/Gnevoo/neotinkers/wiki/Getting-started) · [Mod compatibility](https://github.com/Gnevoo/neotinkers/wiki/Mod-compatibility) · [Known issues](https://github.com/Gnevoo/neotinkers/wiki/Known-issues) · [Report a problem](https://github.com/Gnevoo/neotinkers/issues)

---

Primera versión estable de **Neo Tinkers' para Fabric**, basada ya en Neo Tinkers' v42. **Actualiza los dos mods a la vez** y haz antes una copia de tu mundo: se ha probado poco en partidas largas y con varios jugadores.

- **Nuevo:** comerte una herramienta con magnetic, enderference, venom, spectral, decay, conductive o floaty te da ese efecto (decay, el 25 % de las veces).
- **Arreglado:** no se podía entrar a un mundo si otro mod añadía un bloque sin objeto a una etiqueta de nuestras recetas; y la lista de botones del constructor de piezas y de la mesa de modificadores ya se desplaza bien.
- **Rendimiento:** las herramientas, los tanques y los materiales leen sus datos sin copiarlos.
- **Addons:** se ha quitado API antigua marcada para eliminar; los que aún la usen tienen que actualizarse.

[Instalación](https://github.com/Gnevoo/neotinkers/wiki/Instalacion) · [Primeros pasos](https://github.com/Gnevoo/neotinkers/wiki/Primeros-pasos) · [Compatibilidad](https://github.com/Gnevoo/neotinkers/wiki/Compatibilidad) · [Fallos conocidos](https://github.com/Gnevoo/neotinkers/wiki/Fallos-conocidos)

---

**Thanks** to [SlimeKnights](https://github.com/SlimeKnights), authors of Tinkers' Construct, and to [vancevoj](https://github.com/vancevoj), author of [Neo Tinkers'](https://github.com/vancevoj/neotinkers) for NeoForge, the work this port starts from (version 3.12.1-v42). This is an unofficial fork: they do not endorse or support it. MIT License.
