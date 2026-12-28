"""Build the six-template verification fixture in a disposable copy of the selected project."""
import argparse
import copy
import json
import shutil
import tempfile
from pathlib import Path
from PIL import Image

import art
import generate
from catalog import Catalog, NS, vanilla_archive
from draft import draft


PROBES = ("garlic_butter_abalone", "raw_abalone_slices", "butter_kelp_crisp",
          "specimen_starfish_display", "striped_limpet", "jade_porcelain_crab")


def write(path, value):
    path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+"\n", encoding="utf-8")


def fixture_model(project, name):
    folder=project/"content/entity"
    bb=generate.read(folder/(name+".bbmodel"))
    parts=[]
    for cube in bb["elements"]:
        a,b=cube["from"],cube["to"]
        name_part=cube["name"]
        u,v=cube.get("uv_offset",[0,0])
        parts.append(dict(u=u,v=v,x=(a[0]+b[0])/2,y=-(a[1]+b[1])/2,z=(a[2]+b[2])/2,
                          width=b[0]-a[0],height=b[1]-a[1],depth=b[2]-a[2],
                          pitch=0,yaw=0,roll=0,motion=-1 if "left_leg_" in name_part
                          else 1 if "right_leg_" in name_part else 0))
    write(folder/(name+".json"),{"width":64,"height":32,"parts":parts})


def static_recipe(item, *inputs):
    return {"type":"minecraft:crafting_shapeless","ingredients":[{"item":i} for i in inputs],
            "result":{"id":f"{NS}:{item}","count":1}}


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--project",type=Path,required=True)
    parser.add_argument("--upstream-mods",type=Path,required=True)
    parser.add_argument("--entity-fixtures", type=Path, required=True)
    parser.add_argument("--output",type=Path,required=True)
    args=parser.parse_args()
    with tempfile.TemporaryDirectory(prefix="mari-extension-") as directory:
        project = Path(directory)
        source = args.project.resolve()
        for name in ("src", "content", ".agents/skills/mari-content-expansion/templates"):
            shutil.copytree(source / name, project / name, ignore=shutil.ignore_patterns(".history"))
        fixtures = project / "content/entity"
        fixtures.mkdir(exist_ok=True)
        for name in PROBES[-2:]:
            for extension in (".bbmodel", ".png"):
                file = name + extension
                shutil.copy2(args.entity_fixtures / file, fixtures / file)
        # The generator reads vanilla 1.21.1 recipes from the selected target.
        vanilla = vanilla_archive(source)
        target = project / vanilla.relative_to(source)
        target.parent.mkdir(parents=True)
        shutil.copy2(vanilla, target)
        shutil.copy2(source / "gradle.properties", project)
        verify(project, args.upstream_mods, args.output)


def verify(project, upstream, output):
    output.mkdir(parents=True, exist_ok=True)
    manifest=project/"content/mari_content.json"
    original=generate.read(manifest)
    if any(row["id"] in PROBES for row in original["extra_content"]):
        parser.error("Remove the prior fixture from the isolated manifest before recreating it")
    catalog=Catalog(project,upstream)

    def make(name, zh, **options):
        row=draft(project,name,zh,upstream_mods=upstream,**options)
        row.pop("pending")
        return row

    # The dish starts from only the ID and display name. Review the actual flavorful
    # wok sibling and keep nutrition/category and the abalone input from the main reference.
    dish=make(PROBES[0],"蒜香黄油鲍鱼")
    assert dish["reference"]==NS+":steamed_abalone"
    wok=copy.deepcopy(catalog.recipes[NS+":lemon_butter_shrimp"])
    wok["ingredients"]=[dish["recipe"]["ingredients"][0],{"item":"flavor_immersed_daily:butter"},
                        {"item":"flavor_immersed_daily:garlic"}]
    wok["result"]={"id":NS+":"+dish["id"],"count":1}
    dish.update(recipe=wok,placeable=False,source="Steamed abalone ingredient and food profile; FID wok technique from Mari lemon butter shrimp. Served as a normal food item.")

    ingredient=make(PROBES[1],"鲍鱼薄片",kind="ingredient",reference="raw_variegated_abalone")
    ingredient["recipe"]=static_recipe(ingredient["id"],"flavor_immersed_daily_argo:raw_abalone")
    food=make(PROBES[2],"黄油海苔脆片",kind="food",reference="abalone_sashimi")
    food.update(nutrition=3,saturation=.25,bowl=False,toxic=False,
                recipe=static_recipe(food["id"],"minecraft:dried_kelp","flavor_immersed_daily:butter"))
    food["exclude_tags"]=catalog.tags_for(NS+":abalone_sashimi")
    specimen=make(PROBES[3],"教学海星标本",kind="specimen",reference="specimen_common_starfish")
    specimen["recipe"]=static_recipe(specimen["id"],NS+":specimen_common_starfish","minecraft:paper")

    limpet=make(PROBES[4],"条纹笠贝",kind="species",reference="pacific_abalone")
    limpet.update(width=.47,height=.32,edible=True,nutrition=2,saturation=.2,toxic=False)
    limpet["species_data"]["spawn"].update(weight=13,local_cap=2,max_depth=5,order=2900)
    crab=make(PROBES[5],"青瓷蟹",kind="species",reference="blue_swimming_crab")
    crab.update(taxon="crab",width=.85,height=.24,movement="bottom",sideways=True,health=5,
                speed=.19,edible=True,nutrition=2,saturation=.2,toxic=False,
                exclude_tags=[NS+":foods/raw_swimming_crabs"])
    crab["species_data"]["spawn"].update(weight=11,local_cap=2,order=2901)
    assert crab["species_data"]["harvest"]=="tongs"
    for row in (limpet,crab):
        fixture_model(project,row["id"])

    assets=project/f"src/main/resources/assets/{NS}/textures/item"
    art.PROJECT=project
    art.ROOT=project/"content/art"
    inputs=[
      (dish, "steamed_abalone", (165,97,46), (238,199,90)),
      (ingredient, "raw_variegated_abalone",(145,78,58),(222,163,102)),
      (food, "abalone_sashimi",(50,85,53),(135,159,81)),
      (specimen, "specimen_common_starfish",(124,69,75),(212,150,108)),
      (limpet,"raw_variegated_abalone",(98,52,84),(222,171,144)),
      (crab,"raw_blue_swimming_crab",(41,106,99),(159,195,136)),
    ]
    sprites=[];artifacts=[]
    for row,source,mid,bright in inputs:
        path=assets/(source+".png")
        icon=Image.open(path).convert("RGBA")
        edits=0
        for y in range(4,11):
            for x in range(4,12):
                r,g,b,a=icon.getpixel((x,y))
                if a>=128 and (x+y)%3!=0:
                    rgb=bright if r+g+b>410 else mid
                    icon.putpixel((x,y),rgb+(255,))
                    edits+=1
        assert edits>=4
        icon.putdata([p[:3]+(255,) if p[3]>=128 else (0,0,0,0) for p in icon.getdata()])
        item=row.get("ingredient_id",row["id"])
        entry=art.save(item,icon,path,"Independent extension test pixel derivative; isolated build only.")
        artifacts.append(entry)
        sprites.append((item,Path(entry["output"])))
    art.sheet(sprites,output/"isolated_items_contact_sheet.png","Verification fixtures / not release content")
    write(output/"isolated_art_sources.json",artifacts)

    rows=(dish,ingredient,food,specimen,limpet,crab)
    test_content=copy.deepcopy(original)
    test_content["extra_content"].extend(rows)

    failures={}
    for label,mutation in [
            ("duplicate_id",lambda d:d["extra_content"].append(copy.deepcopy(d["extra_content"][-1]))),
            ("missing_translation",lambda d:d["extra_content"][-1].pop("en_us")),
            ("missing_item",lambda d:d["extra_content"][-4]["recipe"]["ingredients"].append({"item":NS+":unknown_item"})),
            ("missing_tag",lambda d:d["extra_content"][-6]["recipe"]["ingredients"].append({"tag":NS+":foods/unknown"})),
            ("toxic_input",lambda d:d["extra_content"][-6]["recipe"]["ingredients"].append({"tag":NS+":foods/toxic_seafood"})),
            ("invalid_harvest",lambda d:d["extra_content"][-1]["species_data"].update(harvest="net")),
            ("no_ecology",lambda d:d["extra_content"][-2]["species_data"].pop("spawn")),
            ("retired_display",lambda d:d["placeable_existing_dishes"].append("grilled_sea_urchin"))]:
        invalid=copy.deepcopy(test_content)
        mutation(invalid)
        write(manifest,invalid)
        try:
            generate.render(project,upstream_mods=upstream)
        except ValueError as error:
            failures[label]=str(error)
        else:
            raise AssertionError("Invalid case accepted: "+label)
    write(manifest,test_content)
    outputs,missing=generate.render(project,upstream_mods=upstream)
    assert not missing
    tracked={p:generate.file_bytes(p) for p in outputs}
    changed=generate.apply(project,outputs)
    assert changed["changed_files"]>0
    assert generate.apply(project,generate.render(project,upstream_mods=upstream)[0])["changed_files"]==0
    report=generate.read(project/"content/tag_inheritance.json")
    slices=report[NS+":"+ingredient["id"]]
    assert NS+":foods/raw_abalones" in slices["inherited_tags"]
    assert NS+":steamed_abalone" in slices["compatible_recipes"]
    source_tag=project/f"src/main/resources/data/{NS}/tags/item/foods/raw_abalones.json"
    assert set(generate.read(source_tag)["values"]) >= {
        NS+":raw_abalone_slices", NS+":raw_striped_limpet", NS+":raw_variegated_abalone","flavor_immersed_daily_argo:raw_abalone"}
    assert generate.rollback(project,changed["transaction"])==changed["changed_files"]
    assert all(generate.file_bytes(path)==old for path,old in tracked.items())
    reapplied=generate.apply(project,generate.render(project,upstream_mods=upstream)[0])
    assert reapplied["changed_files"]==changed["changed_files"]
    assert generate.apply(project,generate.render(project,upstream_mods=upstream)[0])["changed_files"]==0
    write(output/"isolated_content_cases.json",{"status":"PASS_GENERATOR","rows":rows,
          "rejected":failures,"tag_report":report,"rollback_restored":len(tracked),"changes":reapplied})
    print(json.dumps({"probes":PROBES,"negative_cases":len(failures),
                      "files_restored":changed["changed_files"],"idempotent":True},ensure_ascii=False))


if __name__=="__main__":
    main()
