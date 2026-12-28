"""Read the active project and the selected immutable upstream JARs."""
import json
import re
from collections import defaultdict
from pathlib import Path
from zipfile import ZipFile


NS = "flavor_immersed_daily_mari"
UPSTREAM = ("flavor_immersed_daily", "flavor_immersed_daily_argo")
read = lambda path: json.loads(path.read_text(encoding="utf-8"))


def split_id(value):
    return value.split(":", 1) if ":" in value else (NS, value)


def identifier(value):
    return value if isinstance(value, str) else value["id"]


def ingredients(recipe):
    for value in recipe.get("ingredients", recipe.get("key", {}).values()):
        yield from value if isinstance(value, list) else [value]
    if "ingredient" in recipe:
        value = recipe["ingredient"]
        yield from value if isinstance(value, list) else [value]


def vanilla_archive(project):
    properties = (project / "gradle.properties").read_text(encoding="utf-8")
    version = re.search(r"^neo_version=(\S+)$", properties, re.M)[1]
    return project / "build/moddev/artifacts" / f"neoforge-{version}-client-extra-aka-minecraft-resources.jar"


class Catalog:
    def __init__(self, project, upstream_mods=None):
        self.project = project
        self.upstream_mods = upstream_mods
        self.tags = defaultdict(set)
        self.recipes = {}
        self.items = set()
        self.languages = defaultdict(dict)
        if upstream_mods:
            jars = sorted(path for path in upstream_mods.glob("*.jar")
                          if re.match(r"flavor_immersed_daily(?:_argo)?-1\.21\.1-", path.name))
            if len(jars) != 2:
                raise ValueError("Select a directory with one FID and one FIDA JAR")
            for path in jars:
                self.load_jar(path)
        vanilla = vanilla_archive(project)
        if vanilla.exists():
            self.load_jar(vanilla)
        for folder in ("src/main/resources",):
            root = project / folder
            for path in root.rglob("*.json"):
                self.resource(path.relative_to(root).as_posix(), lambda: read(path))
        baseline = read(project / "content/baseline_ids.json")
        self.items.update(f"{NS}:{name}" for name in baseline["items"])
        content = read(project / "content/mari_content.json")
        self.rows = {f"{NS}:{row['id']}": row for row in content["extra_content"]}
        self.items.update(f"{NS}:{row.get('ingredient_id', row['id'])}" for row in self.rows.values())
        self.items.update(f"{NS}:{row['id']}_spawn_egg" for row in self.rows.values() if row["kind"] == "species")
        self.species = {f"{NS}:{path.stem}": read(path) for path in
                        (project / f"src/main/resources/data/{NS}/coastal_species").glob("*.json")}
        self.species.update({key: row["species_data"] for key, row in self.rows.items()
                             if row["kind"] == "species"})
        self.profiles = content["food_profiles"]
        self.placement = set(content["placeable_existing_dishes"])
        self.guide = {row["item"]: row for row in read(
            project / f"src/main/resources/data/{NS}/item_guide/main.json")["items"]}
        java = (project / f"src/main/java/com/{NS}/CoastalDishes.java").read_text(encoding="utf-8")
        self.dishes = {f"{NS}:{name}": {"nutrition": int(nut), "saturation": float(sat), "bowl": bowl == "true"}
                       for name, nut, sat, bowl in re.findall(
                           r'new CoastalCuisine\.Dish\("(\w+)", (\d+), ([\d.]+)F, (true|false)\)', java)}

    def load_jar(self, path):
        with ZipFile(path) as jar:
            for name in jar.namelist():
                if not name.endswith(".json"):
                    continue
                self.resource(name, lambda: json.loads(jar.read(name)))

    def resource(self, name, load):
        match = re.fullmatch(r"data/([^/]+)/tags/item/(.+)\.json", name)
        if match:
            key = ":".join(match.groups())
            value = load()
            if value.get("replace"):
                self.tags[key].clear()
            self.tags[key].update(identifier(entry) for entry in value["values"])
            return
        match = re.fullmatch(r"data/([^/]+)/recipe/(.+)\.json", name)
        if match:
            self.recipes[":".join(match.groups())] = load()
            return
        match = re.fullmatch(r"assets/([^/]+)/models/item/([^/]+)\.json", name)
        if match:
            self.items.add(":".join(match.groups()))
            return
        match = re.fullmatch(r"assets/[^/]+/lang/(zh_cn|en_us)\.json", name)
        if match:
            values = load()
            self.languages[match[1]].update(values)
            for key in values:
                if key.startswith("item.") and key.count(".") == 2:
                    self.items.add(":".join(key.split(".")[1:]))

    def tags_for(self, value):
        return sorted(key for key, entries in self.tags.items() if value in entries)

    def resolve(self, key, seen=frozenset()):
        if key in seen:
            raise ValueError("Cyclic tag: " + key)
        if key not in self.tags:
            return set()
        values = set()
        for entry in self.tags[key]:
            values.update(self.resolve(entry[1:], seen | {key}) if entry.startswith("#") else {entry})
        return values

    def compatible_recipes(self, item):
        return sorted(key for key, recipe in self.recipes.items()
                      if any(ingredient.get("item") == item or
                             ("tag" in ingredient and item in self.resolve(ingredient["tag"]))
                             for ingredient in ingredients(recipe)))

    def recipe_for(self, item):
        direct = self.recipes.get(item)
        if direct:
            return direct
        return next((recipe for recipe in self.recipes.values()
                     if isinstance(recipe.get("result"), dict)
                     and recipe["result"].get("id") == item), None)
