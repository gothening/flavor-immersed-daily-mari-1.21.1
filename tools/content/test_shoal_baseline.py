"""Offline checks for the species, resources, and identities Shoal builds on."""

import unittest
from pathlib import Path

from catalog import NS, read


PROJECT = Path(__file__).resolve().parents[2]
ARGO = "flavor_immersed_daily_argo"
MAIN = PROJECT / "src/main/resources"
GENERATED = PROJECT / "src/generated/resources"
DATA = Path("data") / NS
ASSETS = Path("assets") / NS


def resources(folder):
    result = {}
    for root in (MAIN, GENERATED):
        for path in sorted((root / folder).rglob("*.json")):
            key = path.relative_to(root / folder).with_suffix("").as_posix()
            if key in result:
                raise AssertionError(f"Duplicate resource {folder}/{key}.json")
            result[key] = read(path)
    return result


class ShoalBaselineTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.species = resources(DATA / "coastal_species")
        cls.classification = read(PROJECT / "content/mari_content.json")["species_classification"]

    def test_species_and_content_manifest_agree_on_identity(self):
        entities = {row["entity"] for row in self.species.values()}
        self.assertEqual(len(self.species), len(entities))
        self.assertGreaterEqual(sum(entity.startswith(f"{NS}:") for entity in entities), 48)
        self.assertGreaterEqual(sum(entity.startswith(f"{ARGO}:") for entity in entities), 7)
        keys = {row["species"] for row in self.classification}
        self.assertEqual(len(keys), len(self.classification))
        self.assertEqual(keys, {f"{NS}:{key}" for key in self.species})
        for row in self.classification:
            with self.subTest(species=row["species"]):
                definition = self.species[row["species"].split(":", 1)[1]]
                self.assertEqual((definition["entity"], definition["ingredient"]),
                                 (row["entity"], row["item"]))
                self.assertEqual(definition.get("reuse_upstream", False),
                                 row["entity"].startswith(f"{ARGO}:"))

    def test_species_have_dictionary_entries_and_local_eggs(self):
        dictionary = resources(DATA / "biologydictionary/entity_spawn")
        models = resources(ASSETS / "models/item")
        for definition in self.species.values():
            entity = definition["entity"]
            namespace, name = entity.split(":", 1)
            with self.subTest(entity=entity):
                self.assertIn(entity.replace(":", "."), dictionary)
                if namespace == NS:
                    egg = f"{name}_spawn_egg"
                    self.assertIn(egg, models)
                    texture = ASSETS / "textures/item" / f"{egg}.png"
                    self.assertTrue(any((root / texture).is_file() for root in (MAIN, GENERATED)), texture)

    def test_restricted_species_keep_capture_item_identity(self):
        expected = {
            "arctic_surf_clam": f"{NS}:raw_arctic_surf_clam",
            "asiatic_hard_clam": f"{NS}:raw_asiatic_hard_clam",
            "bamboo_razor_clam": f"{ARGO}:raw_razor_clam",
            "blood_cockle": f"{NS}:raw_blood_cockle",
            "chinese_razor_clam": f"{NS}:raw_chinese_razor_clam",
            "geoduck": f"{NS}:raw_geoduck",
            "manila_clam": f"{ARGO}:raw_clam",
            "white_hard_clam": f"{NS}:raw_white_hard_clam",
            "japanese_spiny_lobster": f"{NS}:raw_japanese_spiny_lobster",
            "lobster": f"{ARGO}:raw_lobster",
            "ornate_spiny_lobster": f"{NS}:raw_ornate_spiny_lobster",
            "slipper_lobster": f"{NS}:raw_slipper_lobster",
        }
        for name, ingredient in expected.items():
            with self.subTest(species=name):
                entity_namespace = ARGO if name == "lobster" else NS
                self.assertEqual(self.species[name]["entity"], f"{entity_namespace}:{name}")
                self.assertEqual(self.species[name]["ingredient"], ingredient)

    def test_shore_plants(self):
        import json
        from zipfile import ZipFile
        from collections import Counter
        from PIL import Image
        archive = next((PROJECT / "build/moddev/artifacts").glob("*minecraft-resources.jar"))
        plants = read(PROJECT / "content/mari_content.json")["plants"]
        self.assertEqual(Counter(p["kind"] for p in plants),dict(fern=3,moss=3,carpet=3,algae=12))
        base = GENERATED / ASSETS
        with ZipFile(archive) as jar:
            for p in plants:
                n = p["id"]
                block = read(base/"models/block"/(n+".json"))
                self.assertIn("assets/minecraft/models/"+block["parent"].split(":")[1]+".json",jar.namelist())
                state = read(base/"blockstates"/(n+".json"))
                self.assertIn(NS+":block/"+n,json.dumps(state))
                if p["kind"]=="algae":
                    reference=jar.read("assets/minecraft/blockstates/glow_lichen.json").decode()
                    self.assertEqual(state,json.loads(reference.replace("minecraft:block/glow_lichen",NS+":block/"+n)))
                    self.assertEqual(block["render_type"],"minecraft:cutout")
                for tex in block["textures"].values():
                    with Image.open(base/"textures"/(tex.split(":")[1]+".png")) as img:
                        self.assertEqual(img.size,(16,16))
                        self.assertTrue(set(img.convert("RGBA").getchannel("A").tobytes()) <= {0,255})
                loot=read(GENERATED/DATA/"loot_table/blocks"/(n+".json"))["pools"]
                self.assertEqual(len(loot),1)
                self.assertEqual(loot[0]["entries"],[{"type":"minecraft:item","name":NS+":"+n}])
                self.assertEqual("#"+NS+":shore_shears" in json.dumps(loot),p["kind"] in ("fern","algae"))

    def test_shore_food_chain(self):
        reg=read(PROJECT/"content/shore_registry.json")
        self.assertEqual((len(set(reg["blocks"])),len(set(reg["items"])),len(set(reg["recipes"]))),(21,36,18))
        book=read(MAIN/DATA/"item_guide/main.json")["items"]
        for key in reg["items"]:
            self.assertEqual(sum(v["item"]==key and v["tab"] for v in book),1)
            n=key.split(":")[1]
            self.assertTrue((GENERATED/ASSETS/"models/item"/(n+".json")).is_file())
            for lang in ("en_us","zh_cn"):
                prefix="block." if key in reg["blocks"] else "item."
                self.assertIn(prefix+NS+"."+n,read(MAIN/ASSETS/"lang"/(lang+".json")))
        tags=resources(DATA/"tags/item/foods")
        self.assertEqual(tags["laver"]["values"],[NS+":raw_laver"])
        self.assertEqual(set(tags["ferns"]["values"]),{"minecraft:fern","minecraft:large_fern",NS+":golden_leather_fern"})
        self.assertEqual(len(tags["edible_seaweed"]["values"]),9)
        for key in tags["edible_seaweed"]["values"]:
            n=key.split(":")[1]
            recipe=read(GENERATED/DATA/"recipe"/(n+".json"))
            self.assertEqual(recipe["ingredients"],[{"item":NS+":"+n[4:]}])
            self.assertEqual(recipe["result"],{"id":key,"count":1})
            self.assertNotIn(n[4:],["brown_bubble_algae","coralline_algae","feather_algae"])
        for name,device in [("seaweed_egg_drop_soup","pot"),("cold_fern_salad",None),("garlic_fern","wok"),("stir_fried_fern_with_pork","wok")]:
            recipe=read(GENERATED/DATA/"recipe"/(name+".json"))
            self.assertEqual(recipe.get("appliance"),device)
            self.assertEqual(recipe["ingredients"][0]["tag"],NS+":foods/"+("laver" if device=="pot" else "ferns"))
            self.assertFalse((GENERATED/ASSETS/"blockstates"/(name+".json")).exists())
            if device=="pot": self.assertEqual(recipe["container"]["id"],"minecraft:bowl")

    def test_reef_export(self):
        manifest = read(PROJECT / "REEF_STRUCTURE_MANIFEST.json")["structures"]
        self.assertEqual(len(manifest), 12)
        variants = resources(ASSETS / "blockstates")
        seen = set()
        for layout in manifest:
            name = layout["id"].removesuffix("_reef")
            project = read(PROJECT / "art/reef" / (name + ".bbmodel"))
            positions = set()
            cubes = []
            for m in layout["members"]:
                offsets = m["offset"]
                self.assertTrue(all(v in (0, 1) for v in offsets))
                self.assertNotIn(tuple(offsets), positions)
                positions.add(tuple(offsets))
                self.assertNotIn(m["part"], seen)
                seen.add(m["part"])
                model = variants[m["block"]]["variants"]["part=" + str(m["part"])]["model"]
                data = read(MAIN / ASSETS / "models" / (model.split(":")[1] + ".json"))
                self.assertEqual([e["from"] + e["to"] for e in data["elements"]], m["boxes"])
                for b in m["boxes"]:
                    cubes.append([v + 16*k for v,k in zip(b, offsets*2)])
            self.assertEqual(cubes, [e["from"] + e["to"] for e in project["elements"]])
        self.assertEqual(seen, set(range(1,40)))
        rows = read(PROJECT / "SHOAL_SPECIES_MATRIX.json")
        self.assertEqual({r["entity"] for r in rows}, {d["entity"] for d in self.species.values()})
        self.assertEqual({r["entity"].split(":")[1] for r in rows if r["modes"] == ["reef"]},
                         {"ornate_spiny_lobster","japanese_spiny_lobster","slipper_lobster","lobster"})
        self.assertEqual(sum(r.get("reef_role") == "crab" for r in rows), 10)

    def test_burrows_have_one_product_and_no_portable_occupant(self):
        mapping = read(PROJECT / "BURROW_SPECIES_MAPPING.json")
        actual = {row["entity"]: row for row in mapping["species"]}
        expected = {row["entity"]: row for row in self.species.values() if row["harvest"] == "shovel"}
        self.assertEqual(len(actual), 8)
        self.assertEqual(actual.keys(), expected.keys())
        for entity, row in actual.items():
            self.assertEqual(row["ingredient"], expected[entity]["ingredient"])
            self.assertEqual(row["burrow_waters"], expected[entity]["burrow_waters"])
        self.assertEqual(actual[NS + ":arctic_surf_clam"]["burrow_waters"], ["cold"])
        for block in ("seaweed_sand", "seaweed_sand_with_air_hole"):
            loot = read(GENERATED / DATA / "loot_table/blocks" / (block + ".json"))
            self.assertEqual(len(loot["pools"]), 1)
            pool = loot["pools"][0]
            self.assertEqual(pool["rolls"], 1)
            self.assertEqual(pool["entries"], [{"type": "minecraft:item", "name": NS + ":seaweed_sand"}])
            self.assertNotIn("functions", pool)
            self.assertNotIn("functions", loot)

    def test_tool_recipes_and_models_remain_available(self):
        recipes = resources(DATA / "recipe")
        models = resources(ASSETS / "models/item")
        for tool in ("coastal_net", "coastal_tongs"):
            with self.subTest(tool=tool):
                self.assertEqual(recipes[tool]["result"]["id"], f"{NS}:{tool}")
                self.assertIn(tool, models)


    def test_seaweed_source_water(self):
        java = Path(__file__).resolve().parents[2]/"src/main/java/com"/NS
        sand = (java/"SeaweedSand.java").read_text("utf8")
        self.assertNotIn("WATERLOGGED",sand)
        self.assertNotIn("SimpleWaterloggedBlock",sand)
        for required in ("var water = pos.above()", "source(level, water)", "water.relative(d)",
                         "Direction.Plane.HORIZONTAL", "target.above()", "fluid.isSource()",
                         "FluidTags.WATER", "Blocks.WATER", "grow(level, pos, random, 24)"):
            self.assertIn(required,sand)
        self.assertNotIn("WATERLOGGED",(java/"SeaweedDirt.java").read_text("utf8"))


if __name__ == "__main__":
    unittest.main()
