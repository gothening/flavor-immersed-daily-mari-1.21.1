"""Draft an extension from the closest audited real reference or a named template."""
import argparse
import copy
import json
import os
import re
from pathlib import Path

from catalog import Catalog, NS, read


ROOT = Path(__file__).resolve().parents[2]
WORLD = ("plant","terrain","multiblock","biome")
KINDS = ("ingredient", "food", "dish", "specimen", "species", "tool")
# Link common Chinese menu descriptors to the identifiers used by these resource packs.
DESCRIPTORS = {"鲍鱼":"abalone","虾":"shrimp","对虾":"prawn","螃蟹":"crab","龙虾":"lobster",
               "蒜":"garlic","黄油":"butter","扇贝":"scallop","海胆":"urchin","蛤":"clam",
               "标本":"specimen","钳":"tongs","网":"net","汤":"soup","炒":"fried","烤":"grilled"}


def words(text):
    return set(re.findall(r"[a-z]+", text.lower())) | {term for zh,term in DESCRIPTORS.items() if zh in text}


def options(catalog, kind):
    if kind == "species":
        return catalog.species.keys()
    if kind == "dish":
        return set(catalog.dishes) | {key for key,row in catalog.rows.items() if row["kind"] == "dish"} | {
            key for key, recipe in catalog.recipes.items() if recipe["type"]=="fidworkblock:cooking" and key in catalog.items}
    prefixes = {"ingredient":("raw_",), "specimen":("specimen_",), "tool":("coastal_",)}.get(kind, ())
    return {key for key,row in catalog.rows.items() if row["kind"]==kind} | {
        key for key in catalog.items if prefixes and key.split(":",1)[1].startswith(prefixes)
        and (kind!="tool" or key.endswith(("net","tongs")))}


def nearest(catalog, name, zh, kind):
    query = words(name+" "+zh)
    def score(key):
        ns,path = key.split(":",1)
        group = "entity" if kind=="species" else "item"
        label = catalog.languages["zh_cn"].get(f"{group}.{ns}.{path}", "")
        overlap = query & words(path+" "+label)
        weight = sum(4 if token in {"abalone","shrimp","prawn","crab","lobster","scallop","urchin","clam"}
                     else 1 for token in overlap)
        recipe=catalog.recipe_for(key) if kind=="dish" else None
        cooking=bool(recipe and recipe.get("type")=="fidworkblock:cooking")
        return weight,len(overlap),ns==NS,cooking,-len(path)
    ranked = sorted(sorted(options(catalog,kind)),key=score,reverse=True)
    return ranked[0] if ranked and score(ranked[0])[0]>0 else None


def draft(project, name, zh, *, kind=None, reference=None, template=None, en=None, upstream_mods=None):
    catalog = Catalog(project,upstream_mods)
    if f"{NS}:{name}" in catalog.items or f"{NS}:{name}" in catalog.species:
        raise ValueError("ID already registered")
    if (kind or template) in WORLD:
        base=read(project/".agents/skills/mari-content-expansion/templates"/((kind or template)+".json"))
        base.update(id=name, zh_cn=zh, en_us=en or name.replace("_"," ").title())
        return base
    if kind is None:
        if template in KINDS:
            kind=template
        elif template or reference:
            key = reference or f"{NS}:{template}"
            kind = catalog.rows.get(key,{}).get("kind")
            if kind is None:
                kind=next((candidate for candidate in KINDS if key in options(catalog,candidate)), "dish")
        else:
            kind= "ingredient" if name.startswith("raw_") else "specimen" if name.startswith("specimen_") else "dish"
    if reference and ":" not in reference:
        reference = f"{NS}:{reference}"
    reference = reference or (f"{NS}:{template}" if template and template not in KINDS else nearest(catalog,name,zh,kind))
    if reference and reference not in (catalog.items | catalog.rows.keys() | catalog.species.keys()):
        raise ValueError("Unknown reference: "+reference)
    base = read(project/".agents/skills/mari-content-expansion/templates"/(kind+".json"))
    candidate = catalog.rows.get(reference)
    if candidate and candidate["kind"] != kind:
        candidate = None
    row = copy.deepcopy(candidate or base)
    en = en or name.replace("_"," ").title()
    row.update(id=name,zh_cn=zh,en_us=en,kind=kind)
    if reference:
        row["reference"] = reference
    else:
        row.pop("reference",None)
    row["source"] = "Reference reviewed from project/dependency resources: " + (reference or kind)
    row["pending"] = ["Review inherited attributes, recipe purpose and original pixel changes before apply"]
    ref_name = reference.split(":",1)[1] if reference else None
    if not candidate and reference:
        if kind=="dish":
            row.update(catalog.dishes.get(reference,{}))
            row["placeable"] = ref_name in catalog.placement
            if reference not in catalog.dishes:
                row["pending"].append("Verify upstream food values and container in its registration source")
        if kind in ("ingredient","food","specimen") and ref_name in catalog.profiles:
            row.update(catalog.profiles[ref_name])
        if kind=="specimen" and ref_name in read(project/"content/mari_content.json")["specimens"]:
            row["entity"] = read(project/"content/mari_content.json")["specimens"][ref_name]
        if kind=="tool" and ref_name=="coastal_net":
            row.update(durability=96,tool_role="net",category=1)
        if kind in ("dish","food","tool") and catalog.recipe_for(reference):
            row["recipe"] = copy.deepcopy(catalog.recipe_for(reference))
    if kind=="species":
        if reference in catalog.species:
            row["species_data"] = copy.deepcopy(catalog.species[reference])
        row["species_data"].pop("reuse_upstream",None)
        row["static"] = row["species_data"]["static"]
        row["buried"] = row["species_data"]["harvest"]=="shovel"
        if not row["static"]:
            row.setdefault("movement","bottom")
        if row["species_data"]["harvest"]=="tongs":
            row["pending"].append("Verify crab/lobster taxon, movement and collision box against the reference")
        prior_item=row["species_data"]["ingredient"]
        prefix="specimen" if prior_item.split(":")[1].startswith("specimen_") else "raw"
        item=f"{prefix}_{name}"
        row.update(ingredient_id=item,ingredient_zh_cn=zh+("标本" if prefix=="specimen" else ""),
                   ingredient_en_us=(en+" Specimen" if prefix=="specimen" else "Raw "+en),
                   entity_texture=f"content/entity/{name}.png",entity_model=f"content/entity/{name}.json",
                   blockbench_model=f"content/entity/{name}.bbmodel")
        data = row["species_data"]
        data.update(entity=f"{NS}:{name}", ingredient=f"{NS}:{item}")
        role = data.get("reef_role")
        row["ecology_modes"] = [] if role == "lobster" else ["open"]
        if role:
            row["ecology_modes"].append("reef")
        if "burrow_waters" in data:
            row["ecology_modes"].append("burrow")
        if not candidate:
            row.update(catalog.profiles.get(prior_item.split(":")[1],{}))
    else:
        item=name
        if row.get("recipe"):
            row["recipe"]["result"]={"id":f"{NS}:{name}","count":1}
    row["art"]={"source":f"content/art/{item}.png"}
    if ref_name:
        row["art"]["reference"]=ref_name
    if row.get("tool_role")=="tongs":
        row["art"]["open"]=f"content/art/{item}_open.png"
    return row


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("id")
    parser.add_argument("zh_cn")
    parser.add_argument("--template")
    parser.add_argument("--reference")
    parser.add_argument("--en-us")
    parser.add_argument("--kind",choices=KINDS+WORLD)
    parser.add_argument("--project",type=Path,default=ROOT)
    parser.add_argument("--upstream-mods",type=Path,default=os.environ.get("MARI_UPSTREAM_MODS"))
    args=parser.parse_args()
    if not re.fullmatch(r"[a-z][a-z0-9_]*",args.id):
        parser.error("Invalid item ID")
    try:
        row=draft(args.project,args.id,args.zh_cn,kind=args.kind,reference=args.reference,
                  template=args.template,en=args.en_us,upstream_mods=args.upstream_mods)
    except ValueError as error:
        parser.error(str(error))
    folder=args.project/"content/drafts"
    folder.mkdir(parents=True,exist_ok=True)
    path=folder/(args.id+".json")
    with path.open("x",encoding="utf-8") as f:
        json.dump(row,f,ensure_ascii=False,indent=2)
        f.write("\n")
    print(path)


if __name__=="__main__":
    main()
