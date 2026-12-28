"""Emit semantic build instructions for the Blockbench MCP tools; does not write models."""
import json
import sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[2]
DATA=json.loads((ROOT/"content/mari_content.json").read_text(encoding="utf-8"))
MATERIALS=[
    ["#353940","#747D83","#B1C3C3","#EDF1DD"], # ceramic plate
    ["#3D2416","#79502B","#B07D37","#DEAD60"], # earthen bowl
    ["#682E27","#AD5140","#E38965","#FFC899"], # red seafood
    ["#703D16","#B67D2B","#E7BA62","#FFE3A0"], # batter/egg
    ["#203C23","#47753A","#83AA55","#C5D189"], # garnish/anemone
    ["#574234","#977A5C","#D4BC8A","#FFF0C9"], # barnacle/seafood flesh
    ["#352A39","#614553","#94604E","#CD8F56"], # urchin test
    ["#683B15","#A45F20","#DB983B","#F4C967"], # curry/soup
]


def plan(row):
    cubes=[]
    def cube(name,a,b,mat):
        tx=(mat%4)*8;ty=(mat//4)*8
        cubes.append({"name":name,"from_":a,"to":b,"faces":{face:{"uv":[tx,ty,tx+8,ty+8]} for face in ("up","down","north","south","east","west")}})
    name=row["id"];bowl=row["bowl"];ceramic=1 if bowl else 0
    # Stepped octagonal container: closed bottom, side walls and separate raised rim.
    cube("container_foot",[4,0,4],[12,.75,12],ceramic)
    cube("container_base",[3,.75,3],[13,1.5,13],ceramic)
    cube("container_mid",[2,1.5,3],[14,2.25,13],ceramic)
    cube("container_cross",[3,1.5,2],[13,2.25,14],ceramic)
    floor=3.25 if bowl else 2.5
    cube("container_front_rim",[3,2.25,2],[13,floor+1,3],ceramic)
    cube("container_rear_rim",[3,2.25,13],[13,floor+1,14],ceramic)
    cube("container_left_rim",[2,2.25,3],[3,floor+1,13],ceramic)
    cube("container_right_rim",[13,2.25,3],[14,floor+1,13],ceramic)
    if bowl:cube("broth_or_custard_surface",[3,2.25,3],[13,floor,13],3 if "egg" in name else 7)
    if "anemone" in name:
        mat=4 if name.startswith("stir") else 3 if "tempura" in name else 2
        cube("anemone_body",[5,floor,5],[11,floor+1,10],mat)
        for i,(x,z) in enumerate([(4,5),(6,4),(8,4),(10,5),(11,7),(5,9),(7,10),(9,10)]):
            cube("curled_tentacle_base_"+str(i),[x,floor+.5,z],[x+1.5,floor+1.5,z+1.5],mat)
            cube("curled_tentacle_tip_"+str(i),[x-.5,floor+1.5,z],[x+1,floor+2,z+1],mat)
    elif "sea_squirt" in name:
        for i,(x,z) in enumerate([(4,5),(7.5,4),(9,8)]):
            cube("squirt_cut_flesh_"+str(i),[x,floor,z],[x+2.5,floor+1.25,z+3],2)
            cube("squirt_rim_"+str(i),[x,floor+1.25,z],[x+1,floor+1.75,z+2],5)
    elif "barnacle" in name:
        for i,(x,z) in enumerate([(4,5),(7,4),(9,8),(5,9)]):
            cube("barnacle_shell_base_"+str(i),[x,floor,z],[x+2.5,floor+1,z+2.5],5)
            for side,(dx,dz) in enumerate([(0,0),(1.5,0),(0,1.5),(1.5,1.5)]):cube("barnacle_plates_"+str(i)+"_"+str(side),[x+dx,floor+1,z+dz],[x+dx+1,floor+2,z+dz+1],5)
    elif "urchin" in name:
        if not bowl:
            cube("opened_urchin_test",[4,floor,4],[12,floor+1,12],6)
            for i,(a,b) in enumerate([([3,floor+1,5],[4,floor+2,11]),([12,floor+1,5],[13,floor+2,11]),([5,floor+1,3],[11,floor+2,4]),([5,floor+1,12],[11,floor+2,13])]):cube("test_rim_"+str(i),a,b,6)
        for i,(x,z) in enumerate([(5,5),(8,5),(5,8),(8,8),(7,7)]):cube("urchin_roe_lobe_"+str(i),[x,floor+1,z],[x+2,floor+1.75,z+2],3)
    elif "crab" in name:
        cube("crab_carapace",[5,floor,5],[11,floor+2,10],2)
        cube("crab_shell_crown",[6,floor+2,6],[10,floor+2.5,9],3)
        for i,x in enumerate([3,11]):
            cube("crab_claw_arm_"+str(i),[x,floor+.5,4],[x+2,floor+1.5,7],2)
            cube("crab_pincer_"+str(i),[x,floor+1.5,3],[x+2,floor+2.25,5],3)
            for z in [8,10]:cube("crab_leg_"+str(i)+"_"+str(z),[x,floor,z],[x+2,floor+.75,z+1],2)
    else:
        # Mantis shrimp: two segmented cooked bodies, tail fans and catching limbs.
        for body,x in enumerate([4,8]):
            for segment in range(4):cube("shrimp_abdominal_segment_"+str(body)+"_"+str(segment),[x,floor+segment*.125,4+segment*1.5],[x+2.5,floor+1.25+segment*.125,5.25+segment*1.5],3 if "tempura" in name else 2)
            cube("shrimp_tail_fan_"+str(body),[x-.5,floor+.5,10],[x+3,floor+1.25,12],2)
            cube("shrimp_head_"+str(body),[x,floor,3],[x+2.5,floor+1.5,4],2)
            cube("shrimp_catching_limb_"+str(body),[x-.75,floor+.25,3],[x,floor+1,5.5],3)
    for i,(x,z) in enumerate([(4,10),(11,5),(10,11)]):cube("garnish_"+str(i),[x,floor+.1,z],[x+1.5,floor+.6,z+1],4)
    paint=[]
    for mat,colors in enumerate(MATERIALS):
        x=(mat%4)*8;y=(mat//4)*8
        paint += [{"kind":"fill","color":colors[1],"region":{"rect":[x,y,8,8]}},
                  {"kind":"fill","color":colors[0],"region":{"rect":[x,y+6,8,2]}},
                  {"kind":"fill","color":colors[2],"region":{"rect":[x+1,y+1,6,3]}},
                  {"kind":"fill","color":colors[3],"region":{"rect":[x+1,y+1,3,1]}},
                  {"kind":"fill","color":colors[2],"region":{"rect":[x+4,y+4,3,1]}}]
    return {"id":name,"texture_size":[32,16],"cubes":cubes,"paint":paint,"basis":"MCP-built closed stepped container and species-specific food geometry; dedicated material UV atlas, never a 2D icon"}


if __name__=="__main__":
    plans=[plan(row) for row in DATA["extra_content"] if row.get("placeable")]
    print(json.dumps(plans[int(sys.argv[1])] if len(sys.argv)>1 else plans,ensure_ascii=False))
