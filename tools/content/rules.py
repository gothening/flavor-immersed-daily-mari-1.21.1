"""Validation and inheritance rules shared with the build-time generator."""
import hashlib
import io
import json
from zipfile import ZipFile

from PIL import Image
from catalog import NS, identifier, ingredients, read, split_id, vanilla_archive

RETIRING_PLACEMENT = {"sea_squirt_salad", "stir_fried_sea_anemone", "sea_anemone_tempura",
                      "sea_squirt_sashimi", "steamed_barnacle", "grilled_sea_urchin"}
DEVICE_SLOTS = {"wok":6, "pot":6, "steambox":4, "dryer":1, "jar":4, "choppingboard":1,
                "fryingpan":2, "pressurecooker":3, "mortar":1, "teapot":4, "meatmincer":1,
                "squeezingmachine":1}


def geometry(model):
    keys = ("x","y","z","width","height","depth","pitch","yaw","roll")
    return tuple(tuple(part[key] for key in keys) for part in model["parts"])


def validate_species(row, project, known_models, allow_missing):
    name, data = row["id"], row["species_data"]
    item = row["ingredient_id"]
    if (data.get("entity") != f"{NS}:{name}" or data.get("ingredient") != f"{NS}:{item}"
            or item not in (f"raw_{name}", f"specimen_{name}")):
        raise ValueError("Mismatched species registry linkage: " + name)
    if data.get("static") is not row["static"] or data.get("reuse_upstream"):
        raise ValueError("Inconsistent species movement: " + name)
    harvest = data.get("harvest")
    role=data.get("reef_role")
    modes=([] if role=="lobster" else ["open"])+(["reef"] if role else [])+(["burrow"] if "burrow_waters" in data else [])
    if role not in (None,"crab","lobster","guest") or set(row.get("ecology_modes",modes))!=set(modes):
        raise ValueError("Mismatched ecology modes: "+name)
    if role and "burrow_waters" in data or role in ("crab","lobster") and harvest!="tongs":
        raise ValueError("Incompatible reef behaviour: "+name)
    if "burrow_waters" in data and (not row["static"] or harvest != "shovel"
            or not data["burrow_waters"] or not set(data["burrow_waters"]) <= {"cold", "temperate", "warm"}):
        raise ValueError("Invalid burrowing habitat: " + name)
    if harvest not in (("hand","shovel") if row["static"] else ("net","tongs")):
        raise ValueError("Invalid species harvest: " + name)
    if row.get("taxon") in {"crab","lobster"} and harvest != "tongs":
        raise ValueError("Crabs and lobsters require tongs: " + name)
    if not all(0 < row[field] <= 4 for field in ("width","height")):
        raise ValueError("Invalid species collision box: " + name)
    spawn = data.get("spawn", {})
    if not (0 <= spawn.get("min_depth",1) <= spawn.get("max_depth",-1) <= 64
            and 0 < spawn.get("weight",0) <= 10000 and 0 < spawn.get("local_cap",0) <= 64
            and 1 <= spawn.get("group_size",1) <= 4):
        raise ValueError("Invalid natural spawn bounds: " + name)
    def tag_values(kind, tag, seen=frozenset()):
        namespace,path=split_id(tag)
        if (namespace,path) in seen:raise ValueError("Cyclic ecology tag: "+tag)
        resource=f"data/{namespace}/tags/{kind}/{path}.json"
        files=[project/"src"/layer/"resources"/resource for layer in ("generated","main")]
        sources=[read(file) for file in files if file.is_file()]
        vanilla=vanilla_archive(project)
        if namespace=="minecraft" and vanilla.is_file():
            with ZipFile(vanilla) as archive:
                if resource in archive.namelist():sources.insert(0,json.loads(archive.read(resource)))
        values=set()
        for data in sources:
            if data.get("replace"):values.clear()
            for value in map(identifier,data["values"]):
                if value.startswith("#"):
                    values.update(tag_values(kind,value[1:], seen|{(namespace,path)}))
                else:
                    values.add(value)
        return values
    biomes = set()
    for habitat in spawn.get("habitats", []):
        region = habitat["region"]
        candidates = tag_values("worldgen/biome", "ecology/"+region)
        if "biome_filter" in habitat:
            candidates &= tag_values("worldgen/biome", habitat["biome_filter"])
        allowed = {"sandy_shore":("substrate/sand",), "rocky_shore":("crab_substrate",),
                   "mangrove_mudflat":("substrate/mud","substrate/sand","crab_substrate"),
                   "estuary":("substrate/mud",)}.get(region)
        substrates = set().union(*(tag_values("block", tag) for tag in habitat["substrates"]))
        if not candidates or not substrates or (allowed and not any(
                substrates & tag_values("block", value) for value in allowed)):
            raise ValueError("Unreachable habitat: " + name)
        biomes.update(candidates)
    if not biomes:
        raise ValueError("Species requires natural-generation biomes: " + name)
    row["dictionary"] = {"biomes":{"add":sorted(biomes)}}

    files = [project/row[key] for key in ("entity_model","entity_texture","blockbench_model")]
    if allow_missing and not all(path.is_file() for path in files):
        return
    model, bbmodel = read(files[0]), read(files[2])
    shape = geometry(model)
    if not shape or shape in known_models or not bbmodel.get("elements"):
        raise ValueError("Species requires distinct entity geometry and Blockbench source: " + name)
    known_models.add(shape)
    if not row["static"] and not any(part["motion"] in (-1,1,2,3) for part in model["parts"]):
        raise ValueError("Mobile species requires animated geometry: " + name)
    with Image.open(files[1]) as uv:
        if uv.size != (model["width"],model["height"]) or not uv.convert("RGBA").getbbox():
            raise ValueError("Model UV and texture dimensions differ: " + name)
    for part in model["parts"]:
        w,h,d = (part[key] for key in ("width","height","depth"))
        u,v = part["u"],part["v"]
        if min(u,v) < 0 or min(w,h,d) < 1 or u+2*(w+d)>model["width"] or v+d+h>model["height"]:
            raise ValueError("Entity model UV is outside its texture: " + name)


def validate_recipe(row, catalog, toxic):
    recipe = row["recipe"]
    if recipe.get("result", {}).get("id") != f"{NS}:{row['id']}":
        raise ValueError("Wrong recipe result: " + row["id"])
    values = list(ingredients(recipe))
    if not values or any(set(value) not in ({"item"},{"tag"}) for value in values):
        raise ValueError("Missing or unsupported recipe ingredients: " + row["id"])
    for value in values:
        item, tag = value.get("item"), value.get("tag")
        members = catalog.resolve(tag) if tag else {item}
        if item and item not in catalog.items and (catalog.upstream_mods or item.startswith(NS+":")):
            raise ValueError("Unknown recipe item: " + item)
        if tag and not members and (catalog.upstream_mods or tag.startswith(NS+":")):
            raise ValueError("Missing or empty recipe tag: " + tag)
        if members & toxic and not row.get("toxic"):
            raise ValueError("Toxic input to safe recipe: " + row["id"])
    if recipe["type"] == "minecraft:crafting_shaped":
        pattern = recipe["pattern"]
        if not (1 <= len(pattern) <= 3 and 1 <= len(pattern[0]) <= 3
                and all(len(line)==len(pattern[0]) for line in pattern)
                and set("".join(pattern).replace(" ","")) == set(recipe["key"])):
            raise ValueError("Invalid shaped recipe: " + row["id"])
    if recipe["type"] == "fidworkblock:cooking":
        appliance = recipe.get("appliance")
        if appliance not in DEVICE_SLOTS or len(recipe["ingredients"]) > DEVICE_SLOTS[appliance]:
            raise ValueError("Unsupported cooking appliance or slot count: " + row["id"])
        if recipe.get("cookingTime",0) <= 0 or (appliance == "dryer" and recipe.get("mode") not in {"oven","drying","dry"}):
            raise ValueError("Invalid cooking time or dryer mode: " + row["id"])


def tag_inheritance(project, rows, catalog, source, generated, outputs, toxic, put):
    report_file = project/"content/tag_inheritance.json"
    prior = read(report_file) if report_file.exists() else {}
    patches = {}
    def patch(tag):
        ns,path = split_id(tag)
        base = source/"data"/ns/"tags/item"/(path+".json")
        target = base if base.exists() else generated/"data"/ns/"tags/item"/(path+".json")
        if target not in patches:
            patches[target] = (json.loads(outputs[target]) if target in outputs else read(base)
                               if base.exists() else {"replace":False,"values":[]})
        return patches[target]["values"]
    for item, row in prior.items():
        for tag in row["inherited_tags"]:
            values = patch(tag)
            values[:] = [v for v in values if identifier(v) != item]
            catalog.tags[tag].discard(item)
    report = {}
    for row in rows:
        item = f"{NS}:{row.get('ingredient_id',row['id'])}"
        reference = row.get("reference")
        if reference in catalog.species:
            reference = catalog.species[reference]["ingredient"]
        edible = row["kind"] in {"food","dish"} or row.get("edible",False)
        role = row.get("tool_role")
        explicit = set(row.get("tags",[]))
        excluded = set(row.get("exclude_tags",[]))
        def appropriate(tag):
            ns,path = split_id(tag)
            food = path.startswith(("foods/","food/","ingredients/")) or path in {"fishes","cooked_fishes"}
            if item in toxic:
                return path.startswith(("foods/","food/")) and any(token in path for token in ("toxic","poison"))
            if row["kind"] == "tool":
                return (role == "net" and tag == f"{NS}:tools/coastal_nets"
                        or role == "tongs" and tag == f"{NS}:tools/coastal_tongs")
            return edible and food and not any(token in path for token in ("toxic","poison"))
        for tag in explicit:
            if tag not in catalog.tags or not appropriate(tag):
                raise ValueError("Missing or inappropriate explicit tag: "+tag)
        assigned = {tag for tag in catalog.tags_for(item)
                    if row["kind"] == "tool" and appropriate(tag)}
        applicable = (explicit | {tag for tag in catalog.tags_for(reference) if appropriate(tag)}) - excluded - assigned
        for tag in sorted(applicable):
            catalog.tags[tag].add(item)
            patch(tag).append(item)
        if reference or applicable or role:
            report[item] = {"reference":row.get("reference"),"inherited_tags":sorted(applicable),
                            "assigned_tags":sorted(assigned),
                            "excluded_tags":sorted((set(catalog.tags_for(reference))-applicable-assigned) | excluded)}
    for path, content in patches.items():
        if content["values"] or path.is_relative_to(source):
            put(path, content)
    for item,row in report.items():
        row["compatible_recipes"] = catalog.compatible_recipes(item)
    put(report_file, report)


def tongs_model(generated, name, model, source, outputs, missing, put):
    texture = NS + ":item/" + name + "_open"
    put(generated/"assets"/NS/"models/item"/(name+"_open.json"),
        {"parent":"minecraft:item/generated","textures":{"layer0":texture}})
    model["overrides"] = [{"predicate":{NS+":tongs_open":1},"model":texture}]
    if source.is_file():
        outputs[generated/"assets"/NS/"textures/item"/(name+"_open.png")] = source.read_bytes()
    else:
        missing.append(str(source))


def egg_texture(base, icon, species):
    def palette(img):
        return sorted({pixel[:3] for pixel in img.getdata() if pixel[3]},
                      key=lambda rgb: (sum(a*b for a,b in zip(rgb,(.213,.715,.072))),rgb))
    source = Image.open(base).convert("RGBA")
    colors,target = palette(source),palette(Image.open(io.BytesIO(icon)).convert("RGBA"))
    if len(target)<3:
        raise ValueError("Species icon needs shadow, middle and highlight colors: "+species)
    ramp = {}
    for i,color in enumerate(colors):
        ratio = i/(len(colors)-1)
        ramp[color] = tuple(round(a+ratio*(b-a)) for a,b in zip(target[0],target[-1]))+(255,)
    source.putdata([ramp[p[:3]] if p[3] else (0,0,0,0) for p in source.getdata()])
    pixels = [(x,y) for y in range(3,12) for x in range(3,12) if source.getpixel((x,y))[3]]
    source.putpixel(pixels[int(hashlib.sha256(species.encode()).hexdigest(),16)%len(pixels)], target[len(target)//2]+(255,))
    buffer = io.BytesIO()
    source.save(buffer, format="PNG")
    return buffer.getvalue()
