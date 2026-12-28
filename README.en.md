# Flavor Immersed Daily: mari

20261213v1 for Minecraft 1.21.1, NeoForge 21.1.259 and Java 21. Mod ID `flavor_immersed_daily_mari`.

Explore sandy shores, stony shores, warm reefs, cold oceans and mangrove mudflats to find 55 implemented coastal creatures. The roster includes seven existing FIDA creatures, 39 ingredients and 16 specimens; this version adds 14 dishes to the existing recipe roster. Harvest exposed creatures with an empty hand, dig up burrowers with a shovel and catch shrimp and mantis shrimp with a coastal net. Craft Coastal Tongs from iron ingots and sticks to catch live crabs and lobsters.

## Install or build

Place the mari JAR, FID 2026.11.26 and FIDA 2026.11.15 in the NeoForge instance's `mods/` directory. Biology Dictionary 1.4.0 is optional. The tested dictionary setup included Architectury 13.0.11 and Cloth Config 15.0.140.

To build, use Java 21 and place the released FID and FIDA JARs in `libs/`, or supply `-PupstreamMods=<directory>`. Run `gradlew.bat build`. See the [in-game acceptance checklist](USER_GAME_TEST_CHECKLIST.md) for user testing.

## Configure or extend

Edit `flavor_immersed_daily_mari-server.toml` to set replenishment rates, search budgets, population limits and enabled habitats. Datapacks can adjust `data/<namespace>/coastal_species/` definitions and edit biome, substrate and ingredient tags. Recipes run through the existing FID/FIDA cooking appliances.

- [Species](docs/FINAL_SPECIES_REGISTRY.md) and [dishes](docs/FINAL_FOOD_REGISTRY.md)
- [Species definitions](docs/SPECIES_RUNTIME_SCHEMA.md), [spawn settings](docs/SPAWN_AND_REGENERATION.md) and [dictionary integration](docs/BIOLOGY_DICTIONARY_COMPAT.md)
- [Release notes](docs/CHANGELOG.md), [acceptance checklist](docs/FINAL_ACCEPTANCE_CHECKLIST.md) and [known issues](docs/FINAL_KNOWN_ISSUES.md)
- [Asset manifest](asset_manifest.json) for art handoff and stable resource identifiers

Two-dimensional item icons retain the previously integrated art; three-dimensional review states remain independent. Mod metadata records the add-on license. The NeoForge MDK template and wrapper retain their [template license](TEMPLATE_LICENSE.txt). FID and FIDA provide their own runtime assets.

## Name and current scope

The official names are 烟火南山：碧海听潮生 and Flavor Immersed Daily: mari. The subtitle evokes seaside life and adapts “海上明月共潮生” from Zhang Ruoxu’s Tang-dynasty poem *春江花月夜*.

There are 144 local items and 48 local entity types, plus seven reused upstream entities. The dedicated tab contains 159 relevant items, with 48 local spawn eggs at the end. Sixteen specimens are static placeable decorations, reusing their entity renderers without spawning a living mob. Ten of the 50 local dishes support placement; sea squirt salad, stir-fried sea anemone, sea anemone tempura, sea squirt sashimi, steamed barnacles and grilled sea urchin are ordinary food items.

Two fictional toxic raw anemones and stir-fried sea anemone have real food effects: poison II, nausea II and blindness II, each for 300 ticks with probability 100%. Safe ingredient tags exclude toxic inputs. This is fictional game design, not real-world dietary advice.

See [the content extension guide](CONTENT_EXTENSION_GUIDE.md). Development spawn counters require `-Dmari.spawnDiagnostics=true`; they are disabled by default. Back up existing worlds and validate a copy before migration; registry aliases do not migrate external scripts, tags or removed candidate dish blocks.
