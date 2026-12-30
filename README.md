![Neo Tinkers'](.github/images/banner.png)

# Neo Tinkers' for Fabric

Native **Fabric** port of [Neo Tinkers'](https://github.com/vancevoj/neotinkers), the NeoForge version of **Tinkers' Construct 3**, for **Minecraft 1.21 and 1.21.1**. It is written for Fabric API, without a compatibility layer.

**This is an unofficial fork.** All content is by SlimeKnights, and the port to 1.21.1 it is based on is by vancevoj. Neither of them made, endorses or supports this version: please report its problems [here](../../issues), not to them.

## Requirements

| | |
|---|---|
| Minecraft | 1.21 or 1.21.1 |
| Fabric Loader | 0.18.4 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | 0.116.2 or newer. On Minecraft 1.21 use the file for 1.21.1, which works on both |
| [Neo Mantle for Fabric](https://github.com/Gnevoo/neomantle/tree/fabric/1.21.1) | Required, the NeoForge version does not work |
| JEI or EMI | Optional, to see the recipes |

**Download both mods:** [Neo Tinkers' for Fabric](../../releases) and [Neo Mantle for Fabric](https://github.com/Gnevoo/neomantle/releases). Make a backup of your world before using it.

## Compatibility

The integrations of Tinkers' Construct are kept for the mods that have a version for Fabric 1.21.1: JEI, EMI, Crafting Tweaks, MmmMmmMmmMmm (test dummies), Farmer's Delight Refabricated, The One Probe, Iron Chests, Ender Zoology, Wall-Jump TXF and Architect's Palette. Metals of any mod that uses the common `c:` tags, such as Tech Reborn or Energized Power, can be melted and cast.

The full list and the differences with the NeoForge version are in [FABRIC_PORT.md](FABRIC_PORT.md) (in Spanish).

## Building

Clone [Neo Mantle for Fabric](https://github.com/Gnevoo/neomantle/tree/fabric/1.21.1) in a folder named `Mantle` next to this one, and run `./gradlew build`. The mod is left in `build/libs`. `./gradlew test`, `runGameTest` and `runCompatGameTest` run the tests.

## Credits and thanks

- **[SlimeKnights](https://github.com/SlimeKnights)**, the authors of [Tinkers' Construct](https://github.com/SlimeKnights/TinkersConstruct): mDiyo, boni, KnightMiner, progwml6 and everyone who has contributed to it over the years. The mod, its art and its ideas are theirs. Thank you for one of the best mods Minecraft has had.
- **[vancevoj](https://github.com/vancevoj)**, author of [Neo Tinkers'](https://github.com/vancevoj/neotinkers), who brought it to Minecraft 1.21.1 on NeoForge. This port starts from that work and would not exist without it. Thank you.

## License

Neo Tinkers' is a port of [Tinkers' Construct](https://github.com/SlimeKnights/TinkersConstruct) by SlimeKnights and is released under the same MIT License as the original. See [LICENSE](LICENSE) for the full text.

Copyright (c) 2022 SlimeKnights\
Copyright (c) 2026 vancevoj / Neo Tinkers'
