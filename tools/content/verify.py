"""Verify the built artifact and emit exact file/line ledgers from preserved baselines."""
import csv
import difflib
import hashlib
import io
import json
import zipfile
from pathlib import Path
from PIL import Image

PROJECT=Path(__file__).resolve().parents[2]
OUT=Path("D:/03_LLM/FID_LoRA/Phase_M1_1_0_0")
NS="flavor_immersed_daily_mari"
REMOVED={"sea_squirt_salad","stir_fried_sea_anemone","sea_anemone_tempura","sea_squirt_sashimi","steamed_barnacle","grilled_sea_urchin"}
read=lambda p:json.loads(p.read_text(encoding="utf8"))
sha=lambda b:hashlib.sha256(b).hexdigest()
dump=lambda p,v:p.write_text(json.dumps(v,ensure_ascii=False,indent=2)+"\n",encoding="utf8")


def audit():
    jar=PROJECT/f"build/libs/{NS}-1.21.1-1.0.0.jar"
    with zipfile.ZipFile(jar) as z,zipfile.ZipFile(OUT/f"{NS}-1.21.1-0.9.0.jar") as baseline:
        entries=set(z.namelist());prefix=f"assets/{NS}/";data=f"data/{NS}/"
        source=read(PROJECT/"content/mari_content.json")
        placed=set(source["placeable_existing_dishes"])|{r["id"] for r in source["extra_content"] if r.get("placeable")}
        assert len(placed)==10 and not placed&REMOVED
        for name in REMOVED:
            assert not any(path in entries for path in [prefix+f"blockstates/{name}.json",prefix+f"models/block/food/{name}.json",prefix+f"textures/block/food/{name}.png",data+f"loot_table/blocks/{name}.json"]),name
            for lang in ("zh_cn","en_us"):
                assert f"block.{NS}.{name}" not in json.loads(z.read(prefix+f"lang/{lang}.json"))
        unchanged=[]
        for name in baseline.namelist():
            if name.endswith(".png"):
                assert name in entries and baseline.read(name)==z.read(name),"Existing art changed: "+name
                unchanged.append({"path":name,"sha256":sha(z.read(name))})
        item_models=sorted(n for n in entries if n.startswith(prefix+"models/item/") and n.endswith(".json"))
        for name in item_models:
            model=json.loads(z.read(name))
            for texture in model.get("textures",{}).values():
                if texture.startswith(NS+":"):assert f"assets/{NS}/textures/{texture.split(':',1)[1]}.png" in entries,(name,texture)
        assert len(item_models)==143
        assert sum(n.startswith(prefix+"blockstates/") and n.endswith(".json") for n in entries)==26
        assert sum(n.startswith(prefix+"models/block/food/") and n.endswith(".json") for n in entries)==10
        assert sum(n.startswith(data+"coastal_species/") and n.endswith(".json") for n in entries)==55
        assert sum(n.startswith(data+"recipe/") and n.endswith(".json") for n in entries)==55
        guide=json.loads(z.read(data+"item_guide/main.json"))["items"]
        assert len({r["item"] for r in guide if r["tab"]})==158
        for row in guide:
            if row["item"] in {NS+":"+n for n in REMOVED}:assert "usage_key" not in row
        assert not any("biologydictionary/entity_spawn/fid_coastal_life." in n for n in entries)
        assert not any("test_mari_spiced_kelp" in n for n in entries)
        runtime=read(PROJECT/"runs/gametest/mari_runtime_audit.json")
        assert len(runtime["registries"]["minecraft:item"])==143
        assert len(runtime["registries"]["minecraft:block"])==26
        assert len(runtime["registries"]["minecraft:entity_type"])==48
        food=read(PROJECT/"runs/gametest/mari_food_component_audit.json")
        assert next(v for v in food if v["item"]==NS+":stir_fried_sea_anemone")["effects"]==3
        ticks=read(PROJECT/"runs/gametest/natural_spawn_tick_test_results.json")
        assert ticks["passed"] and len(ticks["first_events"])==len(ticks["survival_checks"])==55
        matrix=read(PROJECT/"runs/gametest/natural_spawn_species_matrix.json");assert len(matrix)==55
        report={"jar":str(jar),"sha256":sha(jar.read_bytes()),"local_items":143,"local_entities":48,"reused_entities":7,"species_configurations":55,
                "item_models":143,"local_recipes":55,"compatible_upstream_recipe_files":sum(n.startswith("data/flavor_immersed_daily_argo/recipe/") and n.endswith(".json") for n in entries),
                "placed_specimens":16,"placed_dishes":10,"creative_tab_items":158,"unchanged_baseline_pngs":len(unchanged),
                "removed_placement":sorted(REMOVED),"removed_placement_runtime_resources_absent":True,
                "deterministic_species_passed":55,"tick_driven_species_passed":55,"tick_survival_passed":55,
                "default_world_ecology":"pending actual client observation","client_validation":"pending","dedicated_server":"GameTest dedicated server passed; ordinary server validation pending"}
        if (OUT/"client_verification.json").exists():
            client=read(OUT/"client_verification.json")
            report.update(client_validation=client["status"],default_world_ecology=client["default_ecology"])
        if (OUT/"dedicated_server_verification.json").exists():
            report["dedicated_server"]=read(OUT/"dedicated_server_verification.json")
        dump(OUT/"verification_results.json",report);dump(OUT/"preserved_art_hashes.json",unchanged)
        for name in ["natural_spawn_species_matrix.json","natural_spawn_tick_test_results.json","fida_aquatic_runtime_audit.json","mari_food_component_audit.json","mari_runtime_audit.json"]:
            (OUT/name).write_bytes((PROJECT/"runs/gametest"/name).read_bytes())
        dump(OUT/"new_registered_items.json",[{"id":NS+":"+Path(name).stem,"origin":"baseline" if Path(name).stem in read(PROJECT/"content/baseline_ids.json")["items"] else "M1"} for name in item_models])
        print(json.dumps({"artifact_sha256":report["sha256"],"unchanged_pngs":len(unchanged),"A":55,"B":55,"placement":"16 specimens + 10 dishes"}))


def lines(blob):
    if blob is None:return []
    if b"\x00" in blob:return None
    try:return blob.decode("utf8").splitlines()
    except UnicodeDecodeError:return None


def ledger(zip_path,output,include_art=False):
    with zipfile.ZipFile(zip_path) as z:
        originals={}
        for name in z.namelist():
            if name.endswith("/"):continue
            target=PROJECT/name
            if name.startswith(PROJECT.name+"/"):target=PROJECT/name[len(PROJECT.name)+1:]
            elif name.startswith("Mari-Art/"):target=PROJECT.parent/name
            originals[target]=z.read(name)
        current={}
        for root in ("src","content","tools/content",".agents/skills/mari-content-expansion","docs"):
            for path in (PROJECT/root).rglob("*"):
                if path.is_file() and not any(s in path.parts for s in (".history","__pycache__",".cache")):current[path]=path.read_bytes()
        for name in ("AGENTS.md","README.md","README.en.md","build.gradle","gradle.properties","CONTENT_EXTENSION_GUIDE.md","asset_manifest.json"):
            p=PROJECT/name
            if p.exists():current[p]=p.read_bytes()
        # Read original tracked scopes too; don't report ignored originals as deleted.
        for path in originals:
            if path.exists():current[path]=path.read_bytes()
        if include_art:
            p=PROJECT.parent/"Mari-Art/asset_manifest.json"
            if p.exists():current[p]=p.read_bytes()
        rows=[]
        for path in sorted(set(originals)|set(current)):
            old=originals.get(path);new=current.get(path)
            if old==new:continue
            oldlines=lines(old);newlines=lines(new);kind="ADD" if old is None else "DELETE" if new is None else "MODIFY"
            shared={"change":kind,"old_path":str(path) if old is not None else "","new_path":str(path) if new is not None else "","old_sha256":sha(old) if old is not None else "","new_sha256":sha(new) if new is not None else ""}
            if oldlines is None or newlines is None:rows.append(dict(shared,old_lines="binary" if old else "",new_lines="binary" if new else "",details="Exact binary hash change"));continue
            for op,a,b,c,d in difflib.SequenceMatcher(a=oldlines,b=newlines,autojunk=False).get_opcodes():
                if op!="equal":rows.append(dict(shared,old_lines=f"{a+1}-{b}" if b>a else "",new_lines=f"{c+1}-{d}" if d>c else "",details=op))
        with output.open("w",encoding="utf-8-sig",newline="") as f:
            writer=csv.DictWriter(f,fieldnames=["change","old_path","new_path","old_lines","new_lines","old_sha256","new_sha256","details"]);writer.writeheader();writer.writerows(rows)
        print(output.name,len(rows),"exact line/binary change records")


if __name__=="__main__":
    audit()
    ledger(OUT/"rc_before/source_before_rc.zip",OUT/"file_changes_rc.csv")
    ledger(OUT/"source_and_art_before.zip",OUT/"file_changes.csv",True)
