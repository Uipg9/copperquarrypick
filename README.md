<p align="center"><img src="src/main/resources/assets/copperquarrypick/icon.png" width="128" alt="icon"></p>

# Copper Quarry Pick

A copper pick for builders: every stone block you mine drops extra cobble, so you need far fewer blocks for a build.
It oxidizes as you use it, and the bonus shrinks.

Fabric mod for Minecraft 26.3 (Java 25, Mojang names). Requires Fabric API only. Singleplayer and server.

- Recipe: 3 copper blocks over 2 sticks (pickaxe shape). Found in Tools & Utilities after the copper pickaxe.
- Mines like the vanilla copper pickaxe (same tier and speed; repair with copper ingots), but with **1500 durability**:
  oxidation is the main limit. Scrape with an axe to restore, wax with honeycomb to lock.
- Stone, cobblestone, deepslate, cobbled deepslate, andesite, diorite, granite, tuff, blackstone
  (block tag `copperquarrypick:quarry_stone`) drop extra copies of their normal drop:

  | Stage | Drops per block |
  |---|---|
  | Fresh | 2-4 |
  | Exposed | 2-3 |
  | Weathered | 1-2 |
  | Oxidized | 1 (a normal pick) |

- Oxidizes one stage every 120 bonus blocks mined (fully oxidized at 360, well within one pick's durability). Ores are never affected.
- Craft it with **honeycomb** to wax it (stage frozen). Craft it with any **axe** to scrape: removes wax first,
  otherwise goes back one stage. The axe loses 1 durability.
- Repairing two picks together in the crafting grid (vanilla repair) gives a Fresh, unwaxed pick.
  An anvil repair with copper ingots keeps the stage and wax.
- Silk Touch turns the bonus off. Fortune does nothing extra. The tooltip shows stage, drops and progress.

## Shopkeeper

If Shopkeeper is installed, the Copper Quarry Pick (90) appears in the Underground tier. Turn off with `config/copperquarrypick.json` → `"addToShop": false`.

## Development

`.\gradlew.bat build` runs the unit tests. See `ROADMAP.md`.

License: CC0-1.0.
