"""Native-grid derivatives. No diffusion, smoothing, random pixels or palette quantization."""
import argparse
import colorsys
import hashlib
import json
import zipfile
from collections import Counter
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
from pixel_skill.config import PixelArtRequest
from pixel_skill.grid import image_to_grid, write_grid, render_grid_file
from pixel_skill.validator import validate_image

PROJECT=Path(__file__).resolve().parents[2]
NS="flavor_immersed_daily_mari"
ROOT=PROJECT/"content/art"
ASSETS=PROJECT/f"src/main/resources/assets/{NS}"
read=lambda p:json.loads(p.read_text(encoding="utf-8"))
dump=lambda p,v:p.write_text(json.dumps(v,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
lum=lambda c:.2126*c[0]+.7152*c[1]+.0722*c[2]


def save(identifier,image,source,notes,egg=False):
    image=image.convert("RGBA")
    image.putdata([p if p[3] else (0,0,0,0) for p in image.getdata()])
    folder=ROOT/"editable"/identifier;folder.mkdir(parents=True,exist_ok=True)
    palette=sorted({p[:3] for p in image.getdata() if p[3]},key=lambda c:(lum(c),c))
    req=PixelArtRequest.model_validate({"schema_version":2,"asset_id":identifier,"description":notes,
        "asset_type":"static","style_profile":"coastal_item","project_root":str(PROJECT),"width":16,"height":16,
        "palette":{"mode":"fixed","colors":["#%02X%02X%02X"%c for c in palette],"color_count":len(palette),"count_rule":"exact","source":"request"},
        "alpha":{"mode":"binary"},"generation":{"provider":"offline","allow_image_generation":False}})
    write_grid(folder/"grid.json",[image_to_grid(image,palette)],palette,req)
    final=render_grid_file(folder/"grid.json");path=ROOT/("eggs" if egg else "")/(identifier+".png")
    path.parent.mkdir(parents=True,exist_ok=True);final.save(path)
    preview=final.resize((128,128),Image.Resampling.NEAREST);preview.save(folder/"preview_8x.png")
    validation=validate_image(path,req)
    dump(folder/"validation.json",validation.to_dict());assert validation.success,validation.to_dict()
    dump(folder/"request.json",req.model_dump(mode="json"))
    strip=Image.new("RGBA",(len(palette)*8,16));draw=ImageDraw.Draw(strip)
    for i,c in enumerate(palette):draw.rectangle((i*8,0,i*8+7,15),fill=c+(255,))
    strip.save(folder/"palette.png")
    return {"id":identifier,"source":str(source),"source_sha256":hashlib.sha256(Path(source).read_bytes()).hexdigest(),
        "output":str(path),"sha256":hashlib.sha256(path.read_bytes()).hexdigest(),"size":[16,16],"colors":len(palette),"notes":notes,"validation":validation.to_dict(),"status":"INTEGRATED_PENDING_FINAL_REVIEW"}


def sheet(entries,path,title):
    font=ImageFont.truetype("C:/Windows/Fonts/arial.ttf",12)
    cols=5;cellw=212;cellh=180
    image=Image.new("RGB",(cols*cellw,35+((len(entries)+cols-1)//cols)*cellh),(34,39,48));draw=ImageDraw.Draw(image)
    draw.text((10,8),title,font=font,fill="white")
    for i,(name,source) in enumerate(entries):
        x=(i%cols)*cellw;y=35+(i//cols)*cellh
        icon=Image.open(source).convert("RGBA")
        image.paste(icon.resize((128,128),Image.Resampling.NEAREST),(x+6,y+8),icon.resize((128,128),Image.Resampling.NEAREST))
        draw.rectangle((x+150,y+15,x+171,y+36),fill=(139,139,139),outline=(55,55,55))
        image.paste(icon,(x+153,y+18),icon)
        draw.text((x+5,y+142),name,font=font,fill="white")
    image.save(path)


def references():
    ROOT.mkdir(parents=True,exist_ok=True)
    from catalog import vanilla_archive
    jar=vanilla_archive(PROJECT)
    with zipfile.ZipFile(jar) as z:(ROOT/"slime_ball_reference.png").write_bytes(z.read("assets/minecraft/textures/item/slime_ball.png"))
    content=read(PROJECT/"content/mari_content.json")
    refs=[("vanilla_slime_ball",ROOT/"slime_ball_reference.png")]
    refs += [(row["art"]["reference"],ASSETS/"textures/item"/(row["art"]["reference"]+".png")) for row in content["extra_content"]]
    sheet(refs,ROOT/"reference_contact_sheet.png","M1 native references / 8x and native size")
    return content


def ramp_map(source,anchors):
    """One-to-one ramp; preserve lightness ordering, cluster boundaries and highlights."""
    colors=sorted({p[:3] for p in source.getdata() if p[3]},key=lambda c:(lum(c),c))
    lo,hi=lum(colors[0]),lum(colors[-1]);result={};used=set()
    for i,color in enumerate(colors):
        t=(lum(color)-lo)/max(1,hi-lo);slot=t*(len(anchors)-1);k=min(len(anchors)-2,int(slot));u=slot-k
        mapped=tuple(round(anchors[k][j]*(1-u)+anchors[k+1][j]*u) for j in range(3))
        # Only resolve exact RGB collisions; never merge meaningful source shades.
        if mapped in used:
            mapped=min((tuple(max(0,min(255,mapped[j]+d[j])) for j in range(3)) for d in ((1,0,0),(0,1,0),(0,0,1),(-1,0,0),(0,-1,0),(0,0,-1))),key=lambda c:100000 if c in used else abs(lum(c)-lum(mapped)))
        assert mapped not in used
        used.add(mapped);result[color]=mapped
    return result


def eggs(content):
    source=ROOT/"slime_ball_reference.png";base=Image.open(source).convert("RGBA");assert base.size==(16,16)
    species={p.stem:read(p) for p in (PROJECT/f"src/main/resources/data/{NS}/coastal_species").glob("*.json")}
    results=[]
    for name,row in sorted(species.items()):
        if not row["entity"].startswith(NS+":"):continue
        texture=ASSETS/"textures/entity"/(row["entity"].split(":")[1]+".png")
        raw=ASSETS/"textures/item"/(row["ingredient"].split(":")[1]+".png")
        reference=Image.open(raw if raw.exists() else texture).convert("RGBA")
        counts=Counter(p[:3] for p in reference.getdata() if p[3] and .07<lum(p)<235)
        candidates=sorted(counts,key=lambda c:counts[c]*(.4+colorsys.rgb_to_hsv(*(v/255 for v in c))[1]),reverse=True)
        mid=candidates[0];h,s,v=colorsys.rgb_to_hsv(*(c/255 for c in mid))
        def hsv(hue,sat,val):return tuple(round(c*255) for c in colorsys.hsv_to_rgb(hue%1,max(0,min(1,sat)),max(0,min(1,val))))
        anchors=[hsv(h-.035,min(1,s+.15),.12),hsv(h,s,.40),hsv(h,s,.68),hsv(h+.025,s*.65,.91),hsv(h+.035,s*.24,.99)]
        mapping=ramp_map(base,anchors);icon=base.copy();icon.putdata([mapping[p[:3]]+(255,) if p[3] else (0,0,0,0) for p in base.getdata()])
        # A deliberately placed species marking, never random noise: follow the right-hand midtone cluster.
        # Two-part patterns retain the slime-ball highlight and dark perimeter.
        accessory=next((c for c in candidates[1:] if abs(lum(c)-lum(mid))>20 and sum(abs(c[j]-mid[j]) for j in range(3))>65),anchors[1])
        if "urchin" in name:points=[(9,7),(10,8),(9,10),(7,11)]
        elif any(w in name for w in ("prawn","shrimp","lobster")):points=[(9,7),(10,7),(9,9),(10,9)]
        elif "crab" in name:points=[(6,8),(7,8),(10,8),(11,8)]
        elif any(w in name for w in ("clam","scallop","oyster","mussel","cockle")):points=[(7,8),(8,9),(9,10)]
        else:points=[(9,8),(10,8),(10,9)]
        for x,y in points:
            if icon.getpixel((x,y))[3]:icon.putpixel((x,y),accessory+(255,))
        if name=="fiddler_crab":
            # Enlarged orange right claw marking separates the fiddler from the snow crab.
            for x,y,c in [(10,7,anchors[3]),(11,7,anchors[2]),(10,8,anchors[2]),(11,8,anchors[1])]:icon.putpixel((x,y),c+(255,))
        results.append(save(name+"_spawn_egg",icon,source,"Vanilla slime-ball clusters and outline; species-specific dark/mid/highlight ramp from "+str(raw if raw.exists() else texture)+"; local anatomical family marking.",True))
    return results


def dishes(content):
    results=[]
    ramps={
        "sea_anemone_soup":[(87,27,43),(153,53,66),(218,102,96),(255,176,142)],
        "stir_fried_sea_anemone":[(51,56,32),(87,111,54),(146,161,72),(224,211,124)],
        "sea_anemone_tempura":[(118,52,26),(179,92,37),(230,156,61),(255,217,123)],
        "sea_squirt_sashimi":[(116,33,26),(186,62,36),(235,115,64),(255,187,118)],
        "sea_squirt_salad":[(124,39,29),(205,76,42),(245,136,72),(255,202,126)],
        "braised_sea_squirt":[(89,25,21),(144,45,27),(204,85,38),(247,151,77)],
        "barnacle_soup":[(76,69,62),(130,119,99),(197,181,147),(255,234,191)],
        "steamed_barnacle":[(82,64,54),(141,111,86),(202,172,130),(251,224,179)],
        "grilled_sea_urchin":[(102,42,16),(172,72,16),(235,132,27),(255,204,80)],
        "sea_urchin_steamed_egg":[(137,90,31),(195,143,57),(239,195,98),(255,231,158)],
        "coconut_crab_curry":[(101,48,22),(161,86,32),(215,137,47),(250,191,85)],
        "crispy_fiddler_crab":[(99,39,18),(162,72,25),(219,116,39),(255,185,83)],
        "mantis_shrimp_tempura":[(114,56,26),(174,101,40),(223,157,69),(255,218,136)],
        "salt_pepper_mantis_shrimp":[(100,46,31),(163,81,47),(219,132,78),(255,201,139)]}
    for row in content["extra_content"]:
        identifier=row["id"];reference=ASSETS/"textures/item"/(row["art"]["reference"]+".png")
        if identifier=="grilled_sea_urchin":reference=ASSETS/"textures/item/raw_purple_sea_urchin.png"
        source=Image.open(reference).convert("RGBA");assert source.size==(16,16)
        image=source.copy();ramp=ramps[identifier]
        # Material-specific bounding regions preserve the container, outline and garnish.
        box=(4,4,12,10) if row["art"]["family"] in ("soup","bowl") else (4,3,12,11)
        if identifier=="stir_fried_sea_anemone":
            reference=ASSETS/"textures/item/seafood_tempura.png";source=Image.open(reference).convert("RGBA");image=source.copy();box=(3,4,12,10)
        if identifier=="coconut_crab_curry":
            reference=ASSETS/"textures/item/sea_urchin_rice.png";source=Image.open(reference).convert("RGBA");image=source.copy();box=(4,4,12,10)
        colors={source.getpixel((x,y))[:3] for y in range(box[1],box[3]) for x in range(box[0],box[2]) if source.getpixel((x,y))[3]}
        region=Image.new("RGBA",(len(colors),1));region.putdata([c+(255,) for c in sorted(colors)])
        mapping=ramp_map(region,ramp)
        for y in range(box[1],box[3]):
            for x in range(box[0],box[2]):
                p=source.getpixel((x,y))
                if p[3]:image.putpixel((x,y),mapping[p[:3]]+(255,))
        # Explicit ingredient clusters. Each list is bounded and has a material/shape purpose.
        def cluster(points,colors):
            for x,y,k in points:
                if 0<=x<16 and 0<=y<16:image.putpixel((x,y),colors[k]+(255,))
        green=[(39,74,36),(77,125,45),(137,172,76)]
        if identifier in ("sea_anemone_soup","stir_fried_sea_anemone","sea_anemone_tempura"):
            # Curled tentacle tips with shadow roots, not an unrelated flower or meat slab.
            cluster([(5,5,2),(5,6,1),(6,7,0),(8,4,3),(8,5,2),(8,6,1),(9,7,0),(11,5,3),(10,6,2),(10,7,1),(6,8,2),(7,8,3),(9,9,1)],ramp)
        if identifier in ("sea_squirt_sashimi","sea_squirt_salad"):
            cluster([(5,5,3),(6,5,2),(6,6,1),(8,5,3),(9,5,2),(9,6,1),(10,7,3),(11,7,2),(11,8,1)],ramp)
            if identifier.endswith("salad"):cluster([(4,7,1),(5,8,2),(7,6,1),(7,7,2),(9,9,0),(10,9,1),(11,10,2)],green)
        if identifier=="braised_sea_squirt":
            cluster([(5,5,0),(6,5,1),(5,6,1),(6,6,3),(10,4,0),(11,4,1),(10,5,2),(6,9,0),(7,9,1),(8,11,2)],ramp)
            cluster([(8,8,0),(9,8,1),(10,9,2)],green)
        if identifier in ("barnacle_soup","steamed_barnacle"):
            for cx,cy in [(5,6),(8,5),(10,8)]:cluster([(cx,cy-1,3),(cx-1,cy,2),(cx,cy,0),(cx+1,cy,1),(cx,cy+1,2)],ramp)
        if identifier=="grilled_sea_urchin":
            # Open the existing urchin test; retain its spines rather than a sushi belt/rice silhouette.
            dark=[(32,24,35),(57,40,52),(91,57,49),(131,85,47)]
            mapping=ramp_map(source,dark);image.putdata([mapping[p[:3]]+(255,) if p[3] else (0,0,0,0) for p in source.getdata()])
            for y,left,right in [(4,8,11),(5,6,12),(6,5,13),(7,4,13),(8,4,12),(9,5,11),(10,6,10)]:
                cluster([(x,y,0 if y>7 else 1) for x in range(left,right+1)],dark)
            cluster([(7,5,2),(8,5,3),(9,5,2),(6,6,1),(7,6,2),(8,6,3),(10,6,2),(11,6,3),(11,7,2),(5,7,1),(6,7,2),(7,7,3),(6,8,2),(7,8,1),(9,8,2),(10,8,3),(9,9,2),(8,9,1)],ramp)
        if identifier=="sea_urchin_steamed_egg":
            orange=[(139,66,16),(216,123,25),(255,184,54),(255,223,119)]
            cluster([(5,6,1),(6,6,2),(6,7,0),(9,5,1),(10,5,3),(10,6,2),(8,8,1),(9,8,2),(8,9,0)],orange)
            cluster([(5,9,1),(6,9,2),(10,8,0)],green)
        if identifier=="coconut_crab_curry":
            shell=[(82,36,28),(140,65,41),(202,107,57),(249,166,91)]
            cluster([(5,5,1),(6,5,2),(7,6,3),(8,6,2),(9,6,1),(6,7,2),(7,7,3),(8,7,1),(4,6,1),(10,7,2),(10,8,1)],shell)
            cluster([(5,8,0),(6,9,1),(9,9,2)],green)
        if identifier=="crispy_fiddler_crab":
            cluster([(10,4,1),(11,3,2),(12,3,3),(12,4,2),(11,5,1),(10,5,0)],ramp)
            cluster([(5,6,3),(6,6,2),(7,8,3),(9,7,1),(10,9,3)],ramp)
        if "mantis_shrimp" in identifier:
            # Segmented tail fan / paired cooked appendages, clearly separate from the prawn reference.
            cluster([(4,7,0),(5,6,2),(6,5,3),(7,5,1),(8,6,2),(9,7,3),(10,8,1),(11,9,2),(12,9,3),(12,10,1),(10,10,0)],ramp)
            if identifier.startswith("salt_pepper"):
                pepper=[(65,48,38),(107,74,47),(237,216,171)]
                cluster([(6,6,0),(8,7,0),(10,8,0),(7,9,2),(11,7,2)],pepper)
        results.append(save(identifier,image,reference,"Preserved mature container/outline clusters; separately mapped core food material ramp with source-color lightness ordering; bounded species, garnish and cooking-state edits."))
        results[-1]["changed_visible_pixels"]=sum(a!=b for a,b in zip(image.getdata(),source.getdata()) if a[3] or b[3])
    return results


if __name__=="__main__":
    parser=argparse.ArgumentParser();parser.add_argument("--references",action="store_true");parser.add_argument("--eggs",action="store_true");parser.add_argument("--dishes",action="store_true");args=parser.parse_args()
    content=references()
    if args.eggs:
        results=eggs(content);dump(ROOT/"egg_art_manifest.json",results)
        sheet([(r["id"].replace("_spawn_egg",""),Path(r["output"])) for r in results],ROOT/"spawn_egg_contact_sheet.png","48 local spawn eggs / native 16x16 and 8x")
        assert len(results)==48
        assert len({r["sha256"] for r in results})==48,"Duplicate egg palettes require an explicit species-specific revision"
    if args.dishes:
        results=dishes(content);dump(ROOT/"dish_art_manifest.json",results)
        sheet([(r["id"],Path(r["output"])) for r in results],ROOT/"dish_contact_sheet.png","14 new dishes / native 16x16 and 8x")
        assert len({r["sha256"] for r in results})==14
    print("Native references extracted"+("; 48 egg grids validated" if args.eggs else ""))
