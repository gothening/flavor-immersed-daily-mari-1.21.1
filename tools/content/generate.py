"""Deterministic build-time Mari definitions; never register items after registry freeze."""
import argparse
import base64
import hashlib
import json
import re
from pathlib import Path
from PIL import Image
import io
import os
from uuid import uuid4
from catalog import Catalog
from sand import sand_resources
from reef import reef_resources
from plants import plants
from rules import (RETIRING_PLACEMENT, egg_texture, geometry, tag_inheritance,
                   tongs_model, validate_recipe, validate_species)

NS="flavor_immersed_daily_mari"
KINDS={"ingredient","food","dish","specimen","species","tool"}
ID=re.compile(r"[a-z][a-z0-9_]*")
read=lambda p:json.loads(p.read_text(encoding="utf-8"))
encode=lambda v:(json.dumps(v,ensure_ascii=False,indent=2)+"\n").encode("utf-8")
jstr=lambda v:json.dumps(v,ensure_ascii=False)


def render(project,allow_missing=False,upstream_mods=None):
    content=read(project/"content/mari_content.json");entries=content["extra_content"]
    src=project/"src/main/resources";gen=project/"src/generated/resources";asset=src/"assets"/NS;data=src/"data"/NS
    baseline=read(project/"content/baseline_ids.json")
    catalog=Catalog(project,upstream_mods)
    known_models={geometry(read(path)) for path in (asset/"models/entity").glob("*.json")}
    starter_species={p.stem for p in (data/"coastal_species").glob("*.json")}
    names=[v["id"] for v in entries]
    occupied=set(baseline["items"]) | set(names)
    eggs={name+"_spawn_egg" for name in starter_species | {v["id"] for v in entries if v["kind"]=="species"}}
    if occupied & eggs:raise ValueError("Reserved egg ID conflict: "+str(occupied & eggs))
    occupied.update(eggs)
    flora=content["plants"]
    for plant in flora:
        if plant.get("pending") or not plant.get("zh_cn") or not plant.get("en_us"): raise ValueError("Incomplete plant")
        if not ID.fullmatch(plant["id"]) or plant["id"] in occupied: raise ValueError("Plant conflict")
        catalog.items.add(NS+":"+plant["id"])
    if RETIRING_PLACEMENT & set(content["placeable_existing_dishes"]):
        raise ValueError("Retired dish placement")
    if len(names)!=len(set(names)):raise ValueError("Duplicate content IDs")
    for row in entries:
        if not ID.fullmatch(row["id"]) or row["kind"] not in KINDS:raise ValueError("Invalid ID or kind")
        if row["id"] in baseline["items"]:raise ValueError("Registered ID conflict: "+row["id"])
        if row["kind"]=="species" and (data/"coastal_species"/(row["id"]+".json")).exists():raise ValueError("Entity ID conflict: "+row["id"])
        for field in ("zh_cn","en_us","source"):
            if not row.get(field):raise ValueError("Missing "+field+": "+row["id"])
        if row.get("pending"):raise ValueError("Unresolved gameplay decisions: "+row["id"])
        if row.get("reference") and row["reference"] not in (catalog.items | catalog.species.keys() | catalog.rows.keys()):
            raise ValueError("Unknown reference: "+row["reference"])
        if row["id"] in RETIRING_PLACEMENT and row.get("placeable"):
            raise ValueError("Retired dish placement: "+row["id"])
        if row["kind"]=="species":
            validate_species(row,project,known_models,allow_missing)
            item_id=row["ingredient_id"]
            if item_id in occupied:raise ValueError("Species ingredient registered twice: "+item_id)
            occupied.add(item_id)
        if row["kind"]=="tool" and not 0<row.get("durability",0)<=10000:
            raise ValueError("Invalid tool durability: "+row["id"])
        food=row["kind"] in ("dish","food") or row.get("edible")
        if food and not (1<=row.get("nutrition",0)<=20 and 0<=row.get("saturation",-1)<=1):
            raise ValueError("Invalid food component: "+row["id"])
        if row.get("toxic") and not food:raise ValueError("Toxic food requires real components: "+row["id"])
        if row["kind"]!="species" and not row.get("recipe"):raise ValueError("Missing recipe: "+row["id"])
    outputs={};missing=[]
    put=lambda p,v:outputs.__setitem__(p,encode(v))
    profiles=dict(content["food_profiles"])
    specimens=dict(content["specimens"])
    plants(project,gen,flora,outputs,put)
    put(project/"content/shore_registry.json",{
        "blocks":[NS+":"+p["id"] for p in flora],
        "items":[NS+":"+p["id"] for p in flora]+[NS+":"+e["id"] for e in entries if e["source"]=="shoal_plants"],
        "recipes":[NS+":"+e["id"] for e in entries if e["source"]=="shoal_plants"]+[NS+":"+p["id"] for p in flora if p["kind"]=="carpet"]})
    placeable=set(content["placeable_existing_dishes"])
    for row in entries:
        if row["kind"] in ("food","dish","specimen") or row.get("edible"):
            profiles[row.get("ingredient_id",row["id"])]={"edible":row["kind"] in ("food","dish") or row.get("edible",False),"nutrition":row.get("nutrition",2),"saturation":row.get("saturation",.2),"bowl":row.get("bowl",False),"toxic":row.get("toxic",False)}
        if row["kind"]=="specimen":specimens[row["id"]]=row["entity"]
        if row["kind"]=="dish" and row.get("placeable"):placeable.add(row["id"])
        if row["kind"]=="species" and row["ingredient_id"].startswith("specimen_") and row.get("placeable",True):
            specimens[row["ingredient_id"]]=row["species_data"]["entity"]
        if row["kind"]=="species":
            for field in ("ingredient_id","ingredient_zh_cn","ingredient_en_us","entity_texture","entity_model","dictionary"):
                if field not in row:raise ValueError("Species needs "+field)
            for field,target in (("entity_texture",gen/"assets"/NS/"textures/entity"/(row["id"]+".png")),("entity_model",gen/"assets"/NS/"models/entity"/(row["id"]+".json"))):
                source=project/row[field]
                if source.exists():outputs[target]=source.read_bytes()
                else:missing.append(str(source))
            put(gen/"data"/NS/"biologydictionary/entity_spawn"/(NS+"."+row["id"]+".json"),row["dictionary"])
            item_id=row["ingredient_id"]
            if item_id in baseline["items"] or item_id in names:raise ValueError("Species ingredient registered twice: "+item_id)
        else:item_id=row["id"]
        model={"parent":"minecraft:item/generated","textures":{"layer0":NS+":item/"+item_id}}
        if row.get("tool_role")=="tongs":
            tongs_model(gen,item_id,model,project/row["art"]["open"],outputs,missing,put)
        put(gen/"assets"/NS/"models/item"/(item_id+".json"),model)
        source=project/row.get("art",{}).get("source","content/art/"+row["id"]+".png")
        if source.exists():outputs[gen/"assets"/NS/"textures/item"/(item_id+".png")]=source.read_bytes()
        else:missing.append(str(source))
        if row.get("recipe"):put(gen/"data"/NS/"recipe"/(row["id"]+".json"),row["recipe"])
    definitions=[]
    for name,v in sorted(profiles.items()):
        definitions.append(f'Map.entry({jstr(name)}, new Profile({str(v["edible"]).lower()}, {v["nutrition"]}, {v["saturation"]}F, {str(v.get("bowl",False)).lower()}, {str(v["toxic"]).lower()}))')
    extra_dishes=[f'new CoastalCuisine.Dish({jstr(v["id"])}, {v["nutrition"]}, {v["saturation"]}F, {str(v.get("bowl",False)).lower()})' for v in entries if v["kind"]=="dish"]
    others=[v for v in entries if v["kind"] not in ("dish","species")]
    generated='''package com.flavor_immersed_daily_mari;

import java.util.List;
import java.util.Map;
import java.util.Set;

// Generated by tools/content/generate.py; edit content/mari_content.json.
final class GeneratedContent {
    record Profile(boolean edible, int nutrition, float saturation, boolean bowl, boolean toxic) {}
    record Extra(String id, String kind, int durability, String role) {}
    static final Map<String, Profile> FOOD = Map.ofEntries(
        '''+',\n        '.join(definitions)+''');
    static final Map<String, String> SPECIMENS = Map.ofEntries(
        '''+',\n        '.join(f'Map.entry({jstr(k)}, {jstr(v)})' for k,v in sorted(specimens.items()))+''');
    static final List<CoastalCuisine.Dish> DISHES = List.of(
        '''+',\n        '.join(extra_dishes)+''');
    static final Set<String> PLACED_FOODS = Set.of('''+', '.join(jstr(v) for v in sorted(placeable))+''');
    static final List<Extra> OTHER = List.of('''+', '.join(f'new Extra({jstr(v["id"])}, {jstr(v["kind"])}, {v.get("durability",96)}, {jstr(v.get("tool_role",""))})' for v in others)+''');
    static void registerSpecies() {
'''
    for row in entries:
        if row["kind"]!="species":continue
        for field in ("ingredient_id","width","height","static","species_data","art"):
            if field not in row:raise ValueError("Species needs "+field)
        if row["static"]:generated+=f'        Mari.registerStatic({jstr(row["id"])}, {jstr(row["ingredient_id"])}, {str(row.get("buried",False)).lower()}, {row["width"]}F, {row["height"]}F);\n'
        else:
            factory={"swim":"Swimmer","bottom":"BottomCrawler","amphibious":"ShoreCrawler","walk":"DryCrawler"}[row["movement"]]
            generated+=f'        Mari.registerMobile({jstr(row["id"])}, {jstr(row["ingredient_id"])}, CoastalMobileSeafood.{factory}::new, {str(row.get("sideways",False)).lower()}, {row["width"]}F, {row["height"]}F, {row.get("speed",.2)}F, {row.get("health",5)});\n'
        put(gen/"data"/NS/"coastal_species"/(row["id"]+".json"),row["species_data"])
    generated+='    }\n}\n'
    outputs[project/"src/generated/java/com"/NS/"GeneratedContent.java"]=generated.encode("utf-8")
    for lang in ("zh_cn","en_us"):
        file=asset/"lang"/(lang+".json");values=read(file)
        for key,zh,en in [("ingredient.ferns","蕨菜","ferns"),("ingredient.laver","紫菜（食材）","laver"),("ingredient.eggs","鸡蛋或蛋液","egg or liquid egg"),
                          ("habitat.crab_escape","受伤后会加速逃跑，瞄准后用赶海钳捕获。","Flees faster when hurt. Aim the tongs at the crab."),
                          ("habitat.reef","仅在天然礁石穴自然出现。用赶海钳瞄准露出的身体，受惊藏起后次日清晨再来。","Found naturally only in reef caves. Aim tongs at the exposed lobster. If startled, return next morning.")]:
            values["guide."+NS+"."+key]=zh if lang=="zh_cn" else en
        for plant in flora: values["block."+NS+"."+plant["id"]]=plant[lang]
        for key,zh,en in [("fern","在海岸高处用剪刀采集，骨粉可繁殖。","Shear on upper shores. Bone meal propagates it."),
                           ("algae","用剪刀采集附着藻，骨粉可扩散。","Shear attached algae. Bone meal spreads them."),
                           ("moss","海岸地表采集，骨粉可使苔藓蔓延。","Collect on shores. Bone meal spreads moss."),
                           ("carpet","采集沿岸藓毯或用两块同种苔藓合成。","Gather on shores or craft from two matching moss blocks.")]:
            values["guide."+NS+".plant."+key]=zh if lang=="zh_cn" else en
        for row in entries:
            if row["kind"]=="species":
                values[f"entity.{NS}."+row["id"]]=row[lang]
                values[f"item.{NS}."+row["ingredient_id"]]=row["ingredient_"+lang]
            else:values[f"item.{NS}."+row["id"]]=row[lang]
        for name in specimens:values[f"block.{NS}."+name]=values[f"item.{NS}."+name]
        for name in placeable:values[f"block.{NS}."+name]=values.get(f"item.{NS}."+name,name)
        for row in entries:
            if row["kind"]=="dish" and row["id"] not in placeable:values.pop(f"block.{NS}."+row["id"],None)
        keys={"obtain.creative_egg":("创造模式或命令获取，用于生成%s。","Available in Creative mode or by commands; spawns %s."),
              "usage.specimen":("可在坚固表面摆放展示，支持水下展示；破坏后回收标本。","Place on a solid surface on land or underwater; break to recover the specimen."),
              "usage.dish":("可摆放展示；空手右键食用，破坏后回收。","Place for display; eat with an empty hand, or break to recover."),
              "ingredient.safe_anemones":("珠海葵标本","beadlet anemone specimen"),
              "ingredient.raw_barnacles":("藤壶","barnacles"),
              "ingredient.raw_mantis_shrimps":("虾蛄","mantis shrimp"),
              "obtain.tongs":("瞄准%s，右击使用赶海钳并保持瞄准。","Aim the Coastal Tongs at %s and keep it in sight until the jaws close."),
              "usage.tongs":("右击活体蟹类或龙虾，钳口闭合后取得原料或标本。","Right-click a live crab or lobster. Collect its ingredient or specimen when the jaws close.")}
        for key,text in keys.items():values[f"guide.{NS}."+key]=text[0 if lang=="zh_cn" else 1]
        put(file,values)
    species={p.stem:read(p) for p in (data/"coastal_species").glob("*.json")}
    species.update({row["id"]:row["species_data"] for row in entries if row["kind"]=="species"})
    if content.get("sync_shoal_dictionary"):
        for definition in species.values():
            path=data/"biologydictionary/entity_spawn"/(definition["entity"].replace(":",".")+".json")
            if not path.exists(): continue
            info=read(path)
            values=info["biomes"]["add"]
            if NS+":shoal" not in values:
                values.append(NS+":shoal")
                put(path,info)
    local_species=[(name,v) for name,v in species.items() if v["entity"].startswith(NS+":")]
    for name,value in sorted(local_species):
        egg=name+"_spawn_egg"
        put(gen/"assets"/NS/"models/item"/(egg+".json"),{"parent":"minecraft:item/generated","textures":{"layer0":NS+":item/"+egg}})
        source=project/"content/art/eggs"/(egg+".png")
        if source.exists():outputs[gen/"assets"/NS/"textures/item"/(egg+".png")]=source.read_bytes()
        elif name not in starter_species:
            icon=gen/"assets"/NS/"textures/item"/(value["ingredient"].split(":")[1]+".png")
            if icon in outputs:
                outputs[gen/"assets"/NS/"textures/item"/(egg+".png")]=egg_texture(
                    project/"content/art/slime_ball_reference.png",outputs[icon],name)
            else:missing.append(str(icon))
        else:missing.append(str(source))
        for lang in ("zh_cn","en_us"):
            file=asset/"lang"/(lang+".json");values=json.loads(outputs[file])
            label=values.get(f"entity.{NS}."+name,name.replace('_',' ').title())
            values[f"item.{NS}."+egg]=label+("刷怪蛋" if lang=="zh_cn" else " Spawn Egg");put(file,values)
    for name,entity in sorted(specimens.items()):
        put(gen/"assets"/NS/"blockstates"/(name+".json"),{"variants":{"":{"model":NS+":block/specimen/"+name}}})
        put(gen/"assets"/NS/"models/block/specimen"/(name+".json"),{"textures":{"particle":NS+":entity/"+entity.split(":")[1]},"elements":[]})
    for name in sorted(set(specimens)|placeable):
        put(gen/"data"/NS/"loot_table/blocks"/(name+".json"),{"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":NS+":"+name}],"conditions":[{"condition":"minecraft:survives_explosion"}]}]})
    for name in sorted(placeable):
        source=project/"content/models"/(name+".json");texture=project/"content/model_textures"/(name+".png")
        if source.exists():outputs[gen/"assets"/NS/"models/block/food"/(name+".json")]=source.read_bytes()
        else:missing.append(str(source))
        if texture.exists():outputs[gen/"assets"/NS/"textures/block/food"/(name+".png")]=texture.read_bytes()
        else:missing.append(str(texture))
        put(gen/"assets"/NS/"blockstates"/(name+".json"),{"variants":{"facing="+direction:{"model":NS+":block/food/"+name,"y":angle} for direction,angle in (("north",0),("east",90),("south",180),("west",270))}})
    for name,values in content["new_tags"].items():
        existing=data/"tags/item/foods"/(name+".json")
        value=read(existing) if existing.exists() else {"replace":False,"values":[]}
        for identifier in values:
            if identifier not in value["values"]:value["values"].append(identifier)
        put(existing if existing.exists() else gen/"data"/NS/"tags/item/foods"/(name+".json"),value)
    for name,additions in content["append_tags"].items():
        file=data/"tags/item/foods"/(name+".json");value=read(file)
        for identifier in additions:
            if identifier not in value["values"]:value["values"].append(identifier)
        put(file,value)
    for role, members in (("net",[NS+":coastal_net"]),("tongs",[])):
        members += [NS+":"+v["id"] for v in others if v["kind"]=="tool" and v.get("tool_role")==role]
        tag="tools/coastal_"+("nets" if role=="net" else "tongs")
        put(gen/"data"/NS/"tags/item"/(tag+".json"),{"values":members})
    toxic={NS+":"+name for name,v in profiles.items() if v.get("toxic")}
    for path,blob in outputs.items():
        if "/tags/item/" in path.as_posix():
            relative=path.relative_to(gen if path.is_relative_to(gen) else src).as_posix()
            catalog.resource(relative,lambda:json.loads(blob))
    tag_inheritance(project,entries,catalog,src,gen,outputs,toxic,put)
    for row in entries:
        if row.get("recipe"):validate_recipe(row,catalog,toxic)
    for tag in (tag for tag in catalog.tags if tag.startswith(NS+":foods/") and "toxic" not in tag):
        if catalog.resolve(tag) & toxic:raise ValueError("Toxic ingredient leaked into safe tag: "+tag)
    guide=read(data/"item_guide/main.json");guide["items"]=[r for r in guide["items"] if r.get("generated_by")!="mari-content"]
    for row in guide["items"]:
        if row["item"].split(":")[1] in specimens:row["usage_key"]="guide."+NS+".usage.specimen"
        elif row["item"].split(":")[1] in placeable:row["usage_key"]="guide."+NS+".usage.dish"
        elif row.get("usage_key")=="guide."+NS+".usage.dish":row.pop("usage_key")
    for i,row in enumerate(entries):
        if row["kind"]=="species":
            display=row["ingredient_id"] in specimens
            guide["items"].append({"item":NS+":"+row["ingredient_id"],"category":row.get("category",12),"kind":"specimen" if display else "raw_material","tab":True,"order":1900+i,"species":[NS+":"+row["id"]],"upstream_compat":False,"generated_by":"mari-content","sources":["content/mari_content.json"]})
            if display:guide["items"][-1]["usage_key"]="guide."+NS+".usage.specimen"
            continue
        guide["items"].append({"item":NS+":"+row["id"],"category":row.get("category",15 if row["kind"]=="dish" else 13),"kind":row["kind"],"tab":True,"order":1 if row.get("tool_role")=="tongs" else 2000+i,"species":[],"recipes":[NS+":"+row["id"]] if row.get("recipe") else [],"upstream_compat":False,"generated_by":"mari-content","sources":["content/mari_content.json"]})
        if row["kind"]=="specimen":guide["items"][-1]["usage_key"]="guide."+NS+".usage.specimen"
        if row["kind"]=="dish" and row.get("placeable"):guide["items"][-1]["usage_key"]="guide."+NS+".usage.dish"
        if row.get("tool_role")=="tongs":guide["items"][-1]["usage_key"]="guide."+NS+".usage.tongs"
    for i,plant in enumerate(flora):
        guide["items"].append(dict(item=NS+":"+plant["id"],kind="plant",category=13,tab=True,order=2400+i,species=[],plant_hint="plant."+plant["kind"],generated_by="mari-content",upstream_compat=False))
    for i,(name,value) in enumerate(sorted(local_species)):
        guide["items"].append({"item":NS+":"+name+"_spawn_egg","category":99,"kind":"spawn_egg","tab":True,"order":3000+i,"species":[NS+":"+name],"spawn_entity":value["entity"],"upstream_compat":False,"generated_by":"mari-content","sources":["content/mari_content.json"]})
    tools=[row for row in guide["items"] if row.get("usage_key")=="guide."+NS+".usage.tongs"]
    if tools:
        guide["items"]=[row for row in guide["items"] if row not in tools]
        net=next(i for i,row in enumerate(guide["items"]) if row["item"]==NS+":coastal_net")
        guide["items"][net+1:net+1]=tools
    put(data/"item_guide/main.json",guide)
    if missing and not allow_missing:raise ValueError("Missing art/model inputs: "+", ".join(missing[:8]))
    hashes={}
    for path,blob in outputs.items():
        if path.suffix!=".png":continue
        image=Image.open(io.BytesIO(blob)).convert("RGBA");image.load()
        if "textures/item" in path.as_posix() or ("textures/block" in path.as_posix() and path.stem in {a["id"] for a in flora}):
            if image.size!=(16,16):raise ValueError("Expected native 16x16: "+str(path))
            pixels=[p if p[3] else (0,0,0,0) for p in (image.get_flattened_data() if hasattr(image,"get_flattened_data") else image.getdata())]
            if any(p[3] not in (0,255) for p in pixels):raise ValueError("Non-binary alpha: "+str(path))
            digest=hashlib.sha256(bytes(c for p in pixels for c in p)).hexdigest()
            if digest in hashes:raise ValueError("Duplicate new item artwork: "+str(path)+" / "+str(hashes[digest]))
            hashes[digest]=path
    for path,blob in outputs.items():
        if path.suffix!=".json" or "models/" not in path.as_posix():continue
        value=json.loads(blob)
        for texture in value.get("textures",{}).values():
            if texture.startswith("#"):continue
            ns,name=texture.split(":",1)
            if ns!=NS:continue
            candidates=[gen/"assets"/ns/"textures"/(name+".png"),src/"assets"/ns/"textures"/(name+".png")]
            if not allow_missing and not any(p in outputs or p.exists() for p in candidates):raise ValueError("Missing model texture: "+texture)
    sand_resources(gen, catalog, put)
    reef_resources(project, catalog, outputs)
    burrows = []
    for key, species in sorted(catalog.species.items()):
        if "burrow_waters" not in species:
            continue
        waters = species["burrow_waters"]
        if (not species["static"] or species["harvest"] != "shovel" or not species.get("spawn")
                or not waters or not set(waters) <= {"cold", "temperate", "warm"}):
            raise ValueError("Invalid burrowing species: " + key)
        burrows.append({field: species[field] for field in ("entity", "ingredient", "burrow_waters")})
    put(project / "BURROW_SPECIES_MAPPING.json", {
        "mode": "burrow", "scope": "all_biomes", "storage": "mari_burrows",
        "dig": "shovel", "collect": "empty_hand", "window_ticks": 200,
        "wrong_tool_retry_ticks": 10, "initial_percent": 5, "species": burrows
    })
    # Delete only previously owned generated files. Source art and unrelated DataGen stay intact.
    ownership=project/"content/generated_files.json"
    managed=sorted(p.relative_to(project).as_posix() for p in outputs if p.is_relative_to(gen) or p.is_relative_to(project/"src/generated/java"))
    if ownership.exists():
        for rel in read(ownership):
            path=(project/rel).resolve()
            if not path.is_relative_to(project/"src/generated"):raise ValueError("Unsafe generated ownership entry: "+rel)
            if rel not in managed and path.exists():outputs[path]=None
    put(ownership,managed)
    return outputs,missing


def file_bytes(path):
    return path.read_bytes() if path.exists() else None


def hash_bytes(blob):
    return hashlib.sha256(blob).hexdigest() if blob is not None else None


def write_file(path, blob):
    if blob is None:
        path.unlink(missing_ok=True)
    else:
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_bytes(blob)


def apply(project,outputs):
    changes={}
    for path,blob in outputs.items():
        old=file_bytes(path)
        if old != blob:
            changes[path.relative_to(project).as_posix()]={"before":base64.b64encode(old).decode()
                      if old is not None else None,"after":hash_bytes(blob)}
    transaction=None
    if changes:
        transaction=uuid4().hex[:16]
        journal=project/"content/.history"/(transaction+".json")
        journal.parent.mkdir(parents=True,exist_ok=True)
        with journal.open("xb") as handle:
            handle.write(encode({"schema":2,"changes":changes}))
        updated=[]
        try:
            for relative in changes:
                path=project/relative
                updated.append(relative)
                write_file(path,outputs[path])
        except OSError:
            for relative in reversed(updated):
                original=changes[relative]["before"]
                write_file(project/relative,base64.b64decode(original) if original is not None else None)
            raise
    return {"transaction":transaction,"changed_files":len(changes),"generated_outputs":len(outputs)}


def rollback(project, transaction):
    if not re.fullmatch(r"[0-9a-f]{16}",transaction):
        raise ValueError("Invalid transaction ID")
    journal=read(project/"content/.history"/(transaction+".json"))
    changes=journal["changes"] if journal.get("schema")==2 else {
        rel:{"before":data} for rel,data in journal.items()}
    paths={}
    for rel,change in changes.items():
        path=(project/rel).resolve()
        if not path.is_relative_to(project):raise ValueError("Unsafe rollback path")
        if "after" in change and hash_bytes(file_bytes(path)) != change["after"]:
            raise ValueError("Rollback would overwrite later edits: "+rel)
        paths[path]=base64.b64decode(change["before"]) if change["before"] is not None else None
    for path,blob in paths.items():write_file(path,blob)
    return len(paths)


def main():
    parser=argparse.ArgumentParser();parser.add_argument("--project",type=Path,default=Path(__file__).resolve().parents[2]);parser.add_argument("--apply",action="store_true");parser.add_argument("--dry-run",action="store_true");parser.add_argument("--check",action="store_true");parser.add_argument("--allow-missing-art",action="store_true");parser.add_argument("--rollback");parser.add_argument("--upstream-mods",type=Path,default=os.environ.get("MARI_UPSTREAM_MODS"));args=parser.parse_args();project=args.project.resolve()
    if args.apply and args.dry_run:parser.error("--apply and --dry-run are exclusive")
    if args.rollback:
        print(json.dumps({"rolled_back":args.rollback,"files":rollback(project,args.rollback)}));return
    outputs,missing=render(project,args.allow_missing_art,args.upstream_mods)
    different=[str(p.relative_to(project)) for p,b in outputs.items() if (p.exists() if b is None else not p.exists() or p.read_bytes()!=b)]
    result=apply(project,outputs) if args.apply else {"dry_run":True,"changed_files":len(different),"paths":different}
    result["missing_inputs"]=missing;print(json.dumps(result,ensure_ascii=False,indent=2))
    if args.check and different:raise SystemExit(1)


if __name__=="__main__":main()
