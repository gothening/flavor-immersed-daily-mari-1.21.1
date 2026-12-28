"""Compile the coastal sprite grids once, preserving all approved inputs."""
from art import ROOT, PROJECT, ASSETS, save, sheet, read, dump
from PIL import Image, ImageDraw
from zipfile import ZipFile
from io import BytesIO

manifest=read(PROJECT/'content/mari_content.json')
jar=next((PROJECT/'build/moddev/artifacts').glob('*minecraft-resources.jar'))
archive=ZipFile(jar)
def vanilla(name):
    return Image.open(BytesIO(archive.read('assets/minecraft/textures/block/'+name+'.png'))).convert('RGBA')

rows=[]
def store(key,image,source,note):
    path=ROOT/(key+'.png')
    if path.exists():
        import hashlib,sys
        old=next((x for x in read(ROOT/'shore_sources.json') if x['id']==key),None)
        if '--refresh' not in sys.argv or not old or old['status']!='INTEGRATED_PENDING_FINAL_REVIEW' or old['sha256']!=hashlib.sha256(path.read_bytes()).hexdigest():
            raise FileExistsError(path)
    rows.append(save(key,image,source,note))

def tone(rgb,light):
    return tuple(min(255,int(c*light)) for c in rgb)+(255,)

colors=['739640','92ad4b','448052','55602f','81963d','497655','6da836','aac547','279468',
        '8b355b','9e3838','b15437','81702d','c38d32','da817b','823f48','2f7448','9b712b']
for i,row in enumerate(manifest['plants']):
    n=row['id']
    if row['kind']=='carpet': continue
    base=['fern','large_fern_top','large_fern_bottom'][i] if i<3 else 'moss_block' if i<9 else 'glow_lichen'
    src=vanilla(base)
    out=Image.new('RGBA',(16,16))
    c=tuple(bytes.fromhex(colors[i if i<3 else (i+3)//2 if i<9 else i-3]))
    draw=ImageDraw.Draw(out)
    if i<9:
        for (x,y) in [(x,y) for y in range(16) for x in range(16)]:
            r,g,b,a=src.getpixel((x,y))
            if a: out.putpixel((x,y),tone((164,80,40) if i==2 and y<5 and x<9 else c,.28+max(r,g,b)/180))
        if i in (1,2):
            # Compact the large-fern reference into a fan of separate blades.
            out=Image.new('RGBA',(16,16))
            draw=ImageDraw.Draw(out)
            for k,(x,y) in enumerate([(1,7),(14,6),(4,3),(12,2),(7,0)]):
                leaf=(164,79,39) if i==2 and k==3 else c
                d=1 if x<8 else -1
                mid=((x+8)//2,(y+13)//2)
                draw.line([(8,15),mid,(x,y+1)],tone(leaf,.5),2)
                for h in range(y+1,mid[1]+2,2):
                    a=x+(8-x)*(h-y)//(15-y)
                    w=2 if i==1 else 1
                    draw.line([(a-w,h-1),(a,h+1),(a+w,h)],tone(leaf,.95+(h%3)*.12),2 if i==1 else 1)
                draw.line([(8,15),mid,(x,y)],tone(leaf,.83))
                draw.point((x,y),tone(leaf,1.45))
    else:
        # Different fronds, lobes, air bladders and forked holdfasts.
        for k in range(5):
            x=2+3*k
            y=1+(k*3+i*2)%5
            def stroke(points,width,shade):
                draw.line(points,tone(c,shade),width)
            if i in (9,11,12,18,20):
                w=2 if i==20 else 3+(k+i)%2
                stroke([(7,14),(x,9),(x+1,y)],w,.59)
                stroke([(7,13),(x,8),(x+1,y)],w-1,1)
                stroke([(x,7),(x+1,y)],1,1.38)
            elif i==16:
                for v in (y+2,y+6,12):
                    draw.ellipse((x-2,v-2,x+1,v+1),tone(c,.64))
                    draw.ellipse((x-1,v-2,x+1,v),tone(c,1.13))
                    out.putpixel((x,v-2),tone(c,1.55))
            else:
                stroke([(8,14),(x,10),(x,y)],2,.58)
                stroke([(8,13),(x,9),(x,y)],1,1.05)
                for v in range(y+1,11,2 if i==19 else 3):
                    side=(-1 if (v+k)%2 else 1)
                    stroke([(x,v),(x+side*2,v-2)],1 if i in (10,19) else 2,1.27)
                    if i in (15,17,19): stroke([(x,v),(x-side*2,v-1)],1,.96)
        for y in range(16):
            for x in range(16):
                if src.getpixel((x,y))[3] and out.getpixel((x,y))[3] and (x+y)%3==0:
                    out.putpixel((x,y),tone(c,.8))
    store(n,out,jar,'minecraft:block/'+base+'; coastal palette and silhouette')
    raw='raw_'+n
    if not any(r['id']==raw for r in manifest['extra_content']): continue
    bundle=Image.new('RGBA',(16,16))
    pen=ImageDraw.Draw(bundle)
    for k in range(3+i%2):
        x=1+k*2
        y=7+k+(i+k)%3
        pen.polygon([(x,y),(x+5,2+k),(x+8,4+k),(x+3,y+4),(x,y+2)],tone(c,.47))
        pen.line([(x+1,y),(x+5,3+k),(x+7,4+k),(x+3,y+2)],tone(c,.88),2)
        pen.line([(x+2,y),(x+5,3+k)],tone(c,1.4))
    store(raw,bundle,ROOT/(n+'.png'),'Folded seaweed strips; matching frond palette')

for i,(n,ref) in enumerate([('seaweed_egg_drop_soup','sea_anemone_soup'),('cold_fern_salad','sea_squirt_salad'),('garlic_fern','stir_fried_sea_anemone'),('stir_fried_fern_with_pork','spanish_seafood_rice')]):
    path=ROOT/(ref+'.png')
    if not path.exists(): path=ASSETS/'textures/item'/(ref+'.png')
    out=Image.open(path).convert('RGBA')
    pen=ImageDraw.Draw(out)
    for k in range(6):
        x=3+k%3*3
        y=5+k//3*2+(k+i)%2
        pen.line([(x,y+1),(x+1,y),(x+3,y)],'#492d42' if not i else '#365227',2)
        pen.line([(x,y),(x+1,y-1),(x+2,y-1)],['#703550','#a6c953','#8caa38','#709635'][i])
        if k%2 or not i: pen.line((x+1,y,x+2,y+1),['#ffe793','#cee380','#ffe4ae','#e28969'][i])
    if i==3:
        for x,y in [(3,6),(6,8),(9,5),(10,8)]:
            pen.line([(x,y),(x+2,y-1),(x+3,y)],'#903c29',2)
            pen.line([(x,y-1),(x+2,y-2)],'#f5a478')
    store(n,out,path,'Preserved Mari vessel, native garnish clusters')
dump(ROOT/'shore_sources.json',rows)
sheet([(r['id'],r['output']) for r in rows],ROOT/'shore_contact.png','MARI   /   Coastal flora     +     ingredients     +     kitchen    |    native 16 x 16')
