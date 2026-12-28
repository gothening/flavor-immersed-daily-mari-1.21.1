"""Build matching editable models, voxel shapes and offline orthographic proofs."""
from pathlib import Path
import struct, zlib
import base64, json, uuid

ns = 'flavor_immersed_daily_mari'

def reef_resources(root, catalog, outputs):
    res = root / 'src/main/resources'
    assets = res / 'assets' / ns
    art = root / 'art/reef'
    template = json.loads((Path(__file__).resolve().parents[3]/'Mari-Art/staging/variegated_abalone/variegated_abalone.bbmodel').read_bytes())
    # Native 16px tiles. Indices 0–5 are sampled warm greys, 6–9 are moss.
    palette = bytes.fromhex("312a28 3d332d 423c35 4b423c 584e45 625950 39422b 505c33 697540 899050")
    stone = (
        "3344432102334432", "4544321001345533", "4432210233444344", "3321033444543323",
        "2210345544332102", "1033444433221032", "2344433210033443", "3443322033445434",
        "4321013445544334", "3210345544332213", "2033444332210032", "0344322101333442",
        "3443210344455433", "4541034455433344", "4332444332101234", "3223432101234433")
    patches = ((2,3),(3,3),(1,4),(2,4),(3,4),(4,4),(2,5),(4,5),(5,6),
               (9,10),(10,9),(10,10),(11,10),(9,11),(10,11),(8,12),(13,2),(14,2),(13,3))
    def chunk(key, payload):
        return struct.pack(">I",len(payload))+key+payload+struct.pack(">I",zlib.crc32(key+payload))
    textures, images = [], []
    for i in range(6):
        name = ('reef_stone_' if i<3 else 'reef_moss_')+str(i%3)
        pixels = bytearray()
        for y in range(16):
            pixels.append(0)
            for x in range(16):
                u,v = (x+5*(i%3))%16,(y+7*(i%3))%16
                if i%3==1: u=15-u
                tone=int(stone[v][u])
                if i>=3 and (u,v) in patches:
                    tone=9 if (u,v) in ((2,3),(10,9)) else 6+tone//2
                pixels.append(tone)
        png = (bytes.fromhex("89504e470d0a1a0a")+chunk(b'IHDR',struct.pack(">IIBBBBB",16,16,8,3,0,0,0))
               +chunk(b'PLTE',palette)+chunk(b'IDAT',zlib.compress(pixels,9))+chunk(b'IEND',b''))
        outputs[assets/'textures/block'/(name+'.png')] = png
        textures.append(name)
        images.append('data:image/png;base64,'+base64.b64encode(png).decode())
    def emit(p,data):
        p = root/p
        text = (data if isinstance(data,str) else json.dumps(data,indent=2,ensure_ascii=False))+'\n'
        outputs[p] = text.encode('utf8')

    # x,z,y. Caves always face the open south edge.
    plans = {
    'isolated':'000','flat':'000 100','twin_peak':'000 100',
    'layered':'000 100 001','sloped':'000 100 101','arch':'000c 001 101',
    'cavern':'000 100 010c 110c 011 111','honeycomb':'000c',
    'fissure':'000c 100c 001 101','ring':'000 100 010 110c',
    'tidal_pool':'000 100 010c 110c','cluster':'000 100 010c 110 001 111'}
    def geometry(name,x,z,y,c):
        if c:
            lip = 2 if name in ('honeycomb','tidal_pool') else 1
            accents = {
                'honeycomb': [[i,11,14,i+2,15,16] for i in (1,5,9,13)]+[[0,14,14,16,16,16]],
                'ring': [[0,1,13,2,9,16],[14,1,13,16,8,16]],
                'tidal_pool': [[x*11,14,9,x*11+5,16,14]],
                'arch': [[0,12,12,5,16,16],[11,12,11,16,16,16]],
                'cavern': [[x*12,8,11,x*12+4,16,16]],
                'fissure': [[x*10,12,11,x*10+6,16,16]],
                'cluster': [[3,14,11,9,16,16]]
            }
            return accents[name]+[[0,0,0,16,1,16],[0,1,0,16,12,2],[0,1,2,lip,12,15],
                    [16-lip,1,2,16,12,16],[0,11,1,16,14,14],[2,14,0,15,16,11],
                    [0,9,12,4,12,16],[13,8,12,16,11,15]]
        if name=='flat': return [[0,0,1,16,4,15],[x*3,4,3,16-x*4,6+x,13]]
        if name=='arch': return [[0,0,2,16,6,14],[0,6,4,16,9,12],[12 if x else 0,0,1,16 if x else 5,4,16]]
        if name=='layered': return [[i,4*i,i%2,16-i,4*i+3,15-i%2] for i in range(2 if x or y else 4)]+[[3,0,3,12,8 if x or y else 16,12]]
        if name=='sloped':
            # South elevation: steep foot, rounded crown at x=13, long right skirt.
            # The west base carries its own upper shoulder, like a tall fence.
            profile = [(0,32),(0,31),(0,30),(0,29),(0,28),(0,27),(1,26),(1,25),
                       (1,24),(1,23),(1,23),(1,22),(1,22),(2,21),(2,21),(2,20),
                       (2,20),(3,20),(3,19),(4,19),(4,18),(5,18),(5,18),(6,17),
                       (7,17),(7,16),(8,16),(9,16),(9,15),(10,15),(11,14),(12,14)]
            boxes=[]
            for h,(left,right) in enumerate(profile):
                if x and h//16!=y: continue
                inset = (0 if h<9 else 1 if h<17 else 2 if h<23 else 3 if h<27 else 4 if h<30 else 5)
                for trim,depth in [(0,2),(1,1),(3,0)]:
                    lo=max(16*x,left+trim)
                    hi=min(16*x+16,right-trim)
                    if lo>=hi: continue
                    z0=inset+depth
                    z1=16-z0
                    spans=[(z0,z1)] if trim==0 else [(z0,z0+1),(z1-1,z1)]
                    for front,back in spans:
                        box=[lo-16*x,h-16*y,front,hi-16*x,h+1-16*y,back]
                        prev=next((q for q in reversed(boxes) if q[4]==box[1] and q[0]==box[0]
                                   and q[2:4]==box[2:4] and q[5]==box[5] and q[4]-q[1]<16),None)
                        if prev: prev[4]+=1
                        else: boxes.append(box)
            return boxes
        if name=='fissure': return [[x*4,0,0,12+x*4,8+x*4,15],[2+x*5,7,2,10+x*5,14+x*2,10]]
        if name in ('ring','tidal_pool'): return [[0,0,0,16,2,16],[x*11,2,0,x*11+5,9-z*3,16],[0,2,z*11,16,6,z*11+5]]
        h = {'isolated':12,'twin_peak':16-x*3,'cluster':(9+x*4 if y else 16),'cavern':11}[name]
        return [[0,0,1,16,4,15],[1,4,2,15,h-4,14],[2+x*3,h-4,3,11+x*3,h,12],[0,1,0,5,7,7]] if h>8 else []

    def uid(s): return str(uuid.uuid5(uuid.NAMESPACE_URL,s))
    manifest = []
    parts=[]
    states = {'reef_rock':{},'reef_cave':{}}
    proof = ['<meta charset=utf-8><title>Reef · 12</title><style>body{background:#102a30;color:#e2eee6;font:16px monospace;display:grid;grid-template-columns:repeat(3,1fr)}figure{background:#1b3940;padding:16px;margin:6px}svg{width:100%;image-rendering:pixelated}</style>']
    for index,(name,layout) in enumerate(plans.items()):
        blocks=[]
        cubes=[]
        faces=[]
        for code in layout.split():
            x,z,y=map(int,code[:3])
            cave=code.endswith('c')
            kind='reef_cave' if cave else 'reef_rock'
            boxes=geometry(name,x,z,y,cave)
            part=len(parts)+1
            blocks.append(dict(part=part,block=kind,offset=[x,y,z],boxes=boxes))
            parts.append(f'new Part({index},{x},{y},{z},{str(cave).lower()},new int[][]'+json.dumps(boxes).replace('[','{').replace(']','}')+')')
            elements=[]
            for i,box in enumerate(boxes):
                a,b,d,e,f,g=box
                assert 0<=a<e<=16 and 0<=b<f<=(32 if name=="sloped" and not x else 16) and 0<=d<g<=16
                t=(index+i+x+z)%3
                uv={k:dict(uv=[0,0,w,h],texture=t) for k,w,h in [('north',e-a,f-b),('south',e-a,f-b),('east',g-d,f-b),('west',g-d,f-b),('up',e-a,g-d),('down',e-a,g-d)]}
                if name=='sloped':
                    # Align strata in world pixel coordinates across adjacent slices.
                    for face,side in uv.items():
                        u = d if face in ('east','west') else a
                        v = d if face in ('up','down') else (16-f)%16
                        w,h = side['uv'][2:]
                        v = min(v,16-h)
                        side['uv']=[u,v,u+w,v+h]
                    for side in uv.values(): side['texture']=index%3
                    t=index%3
                # Keep the underside, walls and cave floor bare.
                top = t+3 if f>=4 and not (cave and f<=11) else t
                uv['up']['texture']=top
                elements.append({'from':box[:3],'to':box[3:],'faces':{k:dict(v,texture='#'+str(v['texture'])) for k,v in uv.items()}})
                A,B,D,E,F,G=[v+16*u for v,u in zip(box,[x,y,z]*2)]
                cubes.append(dict(name=code+'_'+str(i),uuid=uid(name+code+str(i)),type='cube',faces=uv,**{'from':[A,B,D],'to':[E,F,G]}))
                for u,v,w,r,s,h,shade in [(A,F,D,E-A,0,G-D,.05),(E,F,D,0,F-B,G-D,.44),(A,F,G,E-A,F-B,0,.17)]:
                    p,q=100+2.55*(u-w),123+1.2*(u+w)-2.55*v
                    dx,dy=(2.55,1.2) if r else (-2.55,1.2)
                    ax,ay=(0,2.55) if s else (-2.55,1.2)
                    rect=f'width="{r or h}" height="{s or h}"'
                    if name=='sloped':
                        tu,tv=uv['up' if not s else 'east' if not r else 'south']['uv'][:2]
                        p-=tu*dx+tv*ax
                        q-=tu*dy+tv*ay
                        rect+=f' x="{tu}" y="{tv}"'
                    faces.append((u+w+v,f'<g transform="matrix({dx} {dy} {ax} {ay} {p} {q})"><rect {rect} fill="url(#t{top if not s else t})"/><rect {rect} opacity="{shade}"/></g>'))
            model='block/reef/'+name+'_'+code
            emit(assets/('models/'+model+'.json'),dict(textures={'particle':ns+':block/reef_stone_0',**{str(i):ns+':block/'+s for i,s in enumerate(textures)}},elements=elements))
            states[kind][part]=ns+':'+model
        manifest.append(dict(id=name+'_reef',members=blocks))
        emit(art/(name+'.bbmodel'),dict(meta=dict(template['meta'],model_format='java_block'),name=name,resolution=dict(width=16,height=16),elements=cubes,outliner=[c['uuid'] for c in cubes],textures=[dict(name=s+'.png',id=str(i),uuid=uid(s),source=images[i],width=16,height=16) for i,s in enumerate(textures)]))
        proof.append(f'<figure>{index+1:02} · {name}<svg viewBox="0 28 200 180">'+''.join(s for _,s in sorted(faces))+'</svg></figure>')
    proof.insert(1,'<svg style="position:absolute;width:0"><defs>'+''.join(f'<pattern id="t{i}" width="16" height="16" patternUnits="userSpaceOnUse"><image width="16" height="16" href="{s}"/></pattern>' for i,s in enumerate(images))+'</defs></svg>')
    slope = next(m for m in manifest if m['id']=='sloped_reef')
    elevation = ['<figure>sloped · south<svg viewBox="-3 -3 38 38">']
    for m in slope['members']:
        x,y,z = m['offset']
        for a,b,d,e,f,g in sorted(m['boxes'],key=lambda box:box[5]):
            rect=f'x="{a+16*x}" y="{32-f-16*y}" width="{e-a}" height="{f-b}"'
            elevation.append(f'<rect {rect} fill="url(#t1)"/><rect {rect} opacity="{(16-g)*.045}"/>')
    proof.append(''.join(elevation)+'</svg></figure>')
    # Offline side elevation uses the existing FIDA audit projects without repackaging their entity assets.
    for key in ['lobster','browncrab']:
        path = Path(__file__).resolve().parents[3]/'Mari-Art/reference/model_previews'/('fida_'+key+'_audit.bbmodel')
        model = json.loads(path.read_bytes())
        floor = min(c['from'][1] for c in model['elements'])
        proof.append(f'<figure>FIDA · {key} · side elevation (unposed)<svg viewBox="-2 -3 28 23">')
        for c in model['elements']:
            x,y,z = c['from']
            a,b,d = c['to']
            proof.append(f'<rect x="{11.84-d}" y="{15-b+floor}" width="{d-z}" height="{b-y}" fill="#df9257" stroke="#582e26" stroke-width=".08"/>')
        for a,b,c,x,y,z in geometry('honeycomb',0,0,0,True):
            if a<=8<=x:
                proof.append(f'<rect x="{c}" y="{16-y}" width="{z-c}" height="{y-b}" fill="url(#t2)"/>')
        proof.append('</svg></figure>')
    emit(art/'preview.html','\n'.join(proof))
    emit('REEF_STRUCTURE_MANIFEST.json',dict(id=ns+':reef',front='south',structures=manifest))
    for kind,variants in states.items():
        default=next(iter(variants.values()))
        emit(assets/('blockstates/'+kind+'.json'),{'variants':{'part='+str(i):{'model':variants.get(i,default)} for i in range(len(parts)+2)}})
        emit(assets/('models/item/'+kind+'.json'),dict(parent=default,display={
            'gui':dict(rotation=[30,225,0],translation=[0,2,0],scale=[.72]*3),
            'ground':dict(translation=[0,3,0],scale=[.38]*3),
            **{view+'_'+hand:dict(rotation=[70,45,0] if view=='thirdperson' else [0,45,0],
                translation=[0,3,0],scale=[.45]*3) for view in ('firstperson','thirdperson') for hand in ('lefthand','righthand')}}))
    emit(res/'data/minecraft/tags/block/mineable/pickaxe.json',dict(replace=False,values=[ns+':'+k for k in states]))
    emit(root/'src/main/java/com'/ns/'ReefLayout.java','''package com.flavor_immersed_daily_mari;

// Generated by tools/content/reef.py. Part numbers persist in world saves.
final class ReefLayout {
    record Part(int group,int x,int y,int z,boolean cave,int[][] boxes) {}
    static final Part[] PARTS = {null,
        '''+',\n        '.join(parts)+'''
    };
}''')
    rows=[]
    for key in sorted(catalog.species):
        d=dict(catalog.species[key])
        role=d.get('reef_role')
        if role not in (None,'guest','crab','lobster') or (role in ('lobster','crab')) != (d['harvest']=='tongs'):
            raise ValueError('Mismatched reef role: '+key)
        d['modes']=([] if role=='lobster' else ['open'])+(['reef'] if role else [])+(['burrow'] if 'burrow_waters' in d else [])
        rows.append(d)
    assert len(rows)>=55 and sum(d.get('reef_role')=='lobster' for d in rows)==4 and sum(d.get('reef_role')=='crab' for d in rows)>=10
    emit('SHOAL_SPECIES_MATRIX.json',rows)
    emit('REEF_CAPTURE_MAPPING.json',[{k:d[k] for k in ('entity','ingredient','harvest','reef_role','modes')} for d in rows if 'reef_role' in d])
