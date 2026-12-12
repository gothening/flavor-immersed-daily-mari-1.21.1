# Flavor Immersed Daily: Coastal Life

0.9.0 release candidate for Minecraft 1.21.1, NeoForge 21.1.259 and Java 21. Mod ID `fid_coastal_life`.

Explore sandy shores, stony shores, warm reefs, cold oceans and mangrove mudflats to find 55 implemented coastal creatures. The roster includes seven existing FIDA creatures, 39 ingredients, 16 specimens and 44 dishes across six categories. Harvest exposed creatures with an empty hand, dig up burrowers with a shovel and catch mobile creatures with a coastal net crafted from sticks and string.

## Install or build

Place the Coastal Life JAR, FID 2026.11.26 and FIDA 2026.11.15 in the NeoForge instance's `mods/` directory. Biology Dictionary 1.4.0 is optional. The tested dictionary setup included Architectury 13.0.11 and Cloth Config 15.0.140.

To build, use Java 21 and place the released FID and FIDA JARs in `libs/`, or supply `-PupstreamMods=<directory>`. Run `gradlew.bat build`. The same dependency directory supports `runData` and `runGameTestServer`.

## Configure or extend

Edit `fid_coastal_life-server.toml` to set replenishment rates, search budgets, population limits and enabled habitats. Datapacks can adjust `data/<namespace>/coastal_species/` definitions and edit biome, substrate and ingredient tags. Recipes run through the existing FID/FIDA cooking appliances.

- [Species](docs/FINAL_SPECIES_REGISTRY.md) and [dishes](docs/FINAL_FOOD_REGISTRY.md)
- [Species definitions](docs/SPECIES_RUNTIME_SCHEMA.md), [spawn settings](docs/SPAWN_AND_REGENERATION.md) and [dictionary integration](docs/BIOLOGY_DICTIONARY_COMPAT.md)
- [Release notes](docs/CHANGELOG.md), [acceptance checklist](docs/FINAL_ACCEPTANCE_CHECKLIST.md) and [known issues](docs/FINAL_KNOWN_ISSUES.md)
- [Asset manifest](asset_manifest.json) for art handoff and stable resource identifiers

Current Coastal Life visuals support functional validation and await the dedicated art pass. Mod metadata records the add-on license. The NeoForge MDK template and wrapper retain their [template license](TEMPLATE_LICENSE.txt). FID and FIDA provide their own runtime assets.
