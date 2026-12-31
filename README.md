![Neo Tinkers'](.github/images/banner.png)

# Neo Tinkers' for Fabric

Native **Fabric** port of [Neo Tinkers'](https://github.com/vancevoj/neotinkers), the NeoForge version of **Tinkers' Construct 3**, for **Minecraft 1.16.5 to 26.4.1**. It is written for Fabric API, without a compatibility layer.

**This is an unofficial fork.** All content is by SlimeKnights, and the port to 1.21.1 it is based on is by vancevoj. Neither of them made, endorses or supports this version: please report its problems [here](../../issues), not to them.

## Requirements

| | |
|---|---|
| Minecraft | 26.4 or 26.4.1 (jar `26.4.1`), 26.3 (jar `26.3`), 26.2 (jar `26.2`), 26.1, 26.1.1 or 26.1.2 (jar `26.1.2`), 1.21.11 (jar `1.21.11`), 1.21.9 or 1.21.10 (jar `1.21.10`), 1.21.6, 1.21.7 or 1.21.8 (jar `1.21.8`), 1.21.5 (jar `1.21.5`), 1.21.4 (jar `1.21.4`), 1.21.2 or 1.21.3 (jar `1.21.3`), 1.21 or 1.21.1 (jar `1.21.1`), 1.20.5 or 1.20.6 (jar `1.20.6`), 1.20.3 or 1.20.4 (jar `1.20.4`), 1.20.2 (jar `1.20.2`), 1.20 or 1.20.1 (jar `1.20.1`), 1.19.4 (jar `1.19.4`), 1.19.3 (jar `1.19.3`), 1.19, 1.19.1 or 1.19.2 (jar `1.19.2`), 1.18.2 (jar `1.18.2`), 1.18 or 1.18.1 (jar `1.18.1`), 1.17 or 1.17.1 (jar `1.17.1`), 1.16.5 (jar `1.16.5`, with Java 16 or newer: the launcher gives it Java 8, so choose another one in the settings of the installation) |
| Fabric Loader | 0.18.4 or newer. On 26.3, 0.19.3 or newer. On 26.4 and 26.4.1, 0.20.0 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | On Minecraft 1.21 and 1.21.1, 0.116.2 or newer: use the file for 1.21.1, which works on both. On 1.20.5 and 1.20.6, 0.100.0 or newer: use the file for 1.20.6. On 1.20.3 and 1.20.4, 0.95.0 or newer: use the file for 1.20.4, also on 1.20.3, as those made for 1.20.3 are too old. On 1.20.2, 0.90.7 or newer. On 1.20 and 1.20.1, 0.83.0 or newer. On 1.19.4, 0.83.0 or newer. On 1.19.3, 0.76.1, on 1.19, 0.58.0, on 1.19.1, 0.58.5, and on 1.19.2 and 1.18.2, 0.77.0, the last one of each. On 1.18.1, 0.46.6, and on 1.18, 0.44.0, the last one of each. On 1.17.1, 0.46.1, on 1.17, 0.36.0, and on 1.16.5, 0.42.0, the last one of each. On 26.4 and 26.4.1, 0.169.4 or newer. On 26.3, 0.170.0 or newer. On 26.2, 0.161.2 or newer. On 26.1, 26.1.1 and 26.1.2, 0.145.1 or newer. On 1.21.11, 0.140.0 or newer. On 1.21.9 and 1.21.10, 0.134.1 or newer. On 1.21.6, 1.21.7 and 1.21.8, 0.128.2 or newer. On 1.21.5, 0.123.0 or newer. On 1.21.4, 0.111.0 or newer. On 1.21.2 and 1.21.3, the last one made for each |
| [Neo Mantle for Fabric](https://github.com/Gnevoo/neomantle/tree/fabric/1.21.1) | Required, the jar for the same version of Minecraft. The NeoForge version does not work |
| JEI or EMI | Optional, to see the recipes. Only EMI on 1.20 to 1.20.6, both on 1.21 and 1.21.1, and only JEI on 1.21.5 and from 1.21.7 on. From 1.21.11 on, JEI also needs [MezzConfig](https://modrinth.com/mod/mezzconfig). Neither works on 1.16.5 to 1.19.4, 1.21.2 to 1.21.4 and 1.21.6, where the books show the recipes |

**Download both mods:** [Neo Tinkers' for Fabric](../../releases) and [Neo Mantle for Fabric](https://github.com/Gnevoo/neomantle/releases). Make a backup of your world before using it.

## Compatibility

The integrations of Tinkers' Construct are kept for the mods that have a version for Fabric 1.21.1: JEI, EMI, Crafting Tweaks, MmmMmmMmmMmm (test dummies), Farmer's Delight Refabricated, The One Probe, Iron Chests, Ender Zoology, Wall-Jump TXF and Architect's Palette. Metals of any mod that uses the common `c:` tags, such as Tech Reborn or Energized Power, can be melted and cast. On Minecraft 1.20.5 and 1.20.6 only EMI has been tested.

The full list and the differences with the NeoForge version are in [FABRIC_PORT.md](FABRIC_PORT.md) (in Spanish).

## Building

Clone [Neo Mantle for Fabric](https://github.com/Gnevoo/neomantle/tree/fabric/1.21.1) in a folder named `Mantle` next to this one, and run `./gradlew :1.21.1:build`. The mod is left in `versions/1.21.1/build/libs`. `:1.21.1:test`, `:1.21.1:runGameTest` and `:1.21.1:runCompatGameTest` run the tests. For the other versions of Minecraft see [docs/MULTIVERSION.md](docs/MULTIVERSION.md) (in Spanish).

## Credits and thanks

- **[SlimeKnights](https://github.com/SlimeKnights)**, the authors of [Tinkers' Construct](https://github.com/SlimeKnights/TinkersConstruct): mDiyo, boni, KnightMiner, progwml6 and everyone who has contributed to it over the years. The mod, its art and its ideas are theirs. Thank you for one of the best mods Minecraft has had.
- **[vancevoj](https://github.com/vancevoj)**, author of [Neo Tinkers'](https://github.com/vancevoj/neotinkers), who brought it to Minecraft 1.21.1 on NeoForge. This port starts from that work and would not exist without it. Thank you.

## License

Neo Tinkers' is a port of [Tinkers' Construct](https://github.com/SlimeKnights/TinkersConstruct) by SlimeKnights and is released under the same MIT License as the original. See [LICENSE](LICENSE) for the full text.

Copyright (c) 2022 SlimeKnights\
Copyright (c) 2026 vancevoj / Neo Tinkers'
