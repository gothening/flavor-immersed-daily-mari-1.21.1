"""Compile bilingual native Patchouli pages and offline proofs."""
from pathlib import Path
from catalog import vanilla_archive
from zipfile import ZipFile
import base64, json, re, io
from PIL import Image

root=Path(__file__).resolve().parents[2]
ns='flavor_immersed_daily_mari'
res=root/'src/main/resources'
assets=res/'assets'/ns
data=res/'data'/ns
book=ns+':coastal_guide'
vanilla=ZipFile(vanilla_archive(root))
def put(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf8',newline='\n')
import sys
mods=Path(sys.argv[1])
argo='flavor_immersed_daily_argo'
upstream={argo:ZipFile(next(mods.glob(argo+'-*.jar'))),
          'flavor_immersed_daily':ZipFile(next(mods.glob('flavor_immersed_daily-*.jar'))),
          'fidworkblock':ZipFile(next(mods.glob('flavor_immersed_daily-*.jar'))),
          'minecraft':vanilla}
def resource(id,folder,ext):
    domain,path=id.split(':')
    key='assets/'+domain+'/'+folder+'/'+path+ext
    if domain in upstream:return upstream[domain].read(key)
    for base in [res,root/'src/generated/resources']:
        if (base/key).exists():return (base/key).read_bytes()
    raise FileNotFoundError(key)
def model(id):return json.loads(resource(id,'models','.json'))
def texture(id):return Image.open(io.BytesIO(resource(id,'textures','.png'))).convert('RGBA')
def full(id):return id if ':' in id else ns+':'+id
cover=texture(ns+':item/coastal_guide')
sand='seaweed_sand'
hole=sand+'_with_air_hole'
arch=next(s for s in json.loads((root/'REEF_STRUCTURE_MANIFEST.json').read_bytes())['structures'] if s['id']=='arch_reef')
mapping={}
grid=[list('  '),list('  ')]
for k,m in enumerate(arch['members']):
    x,y,z=m['offset']
    assert z==0 and grid[1-y][x]==' '
    grid[1-y][x]=str(k)
    mapping[str(k)]=full(m['block'])+'[part='+str(m['part'])+']'
structure=dict(pattern=[[''.join(row)] for row in grid],mapping=mapping)
def render_sand(id,legacy=False):
    obj=model(ns+':block/'+id)
    faces={face:Image.new('RGBA',(16,16)) for face in ('south','up')}
    if id=='seaweed_dirt':
        faces['up']=texture(obj['textures']['top'])
        faces['south']=texture(obj['textures']['side'])
    for element in obj.get('elements',[]):
        x,y,z=element['from']
        u,v,w=element['to']
        for face,canvas in faces.items():
            if face not in element['faces']:continue
            key=element['faces'][face]['texture'][1:]
            src=obj['textures'][key]
            if legacy and key in ('green','edge'):src='minecraft:block/moss_block'
            rect=(x,z,u,w) if face=='up' else (x,16-v,u,16-y)
            canvas.paste(texture(src).crop(rect),rect)
    # Orthographic projection of the three visible UV planes.
    img=Image.new('RGBA',(256,256))
    for i in range(256):
        for j in range(256):
            x=(i+.5)/8-16
            y=(j+.5)/8
            if abs(x)/2<=y<16-abs(x)/2:
                c=faces['up'].getpixel((int(y+x/2),int(y-x/2)))
            elif 16-abs(x)/2<=y<32-abs(x)/2:
                c=faces['south'].getpixel((int(x%16),int(y-16+abs(x)/2)))
                c=tuple(int(a*(.79 if x>0 else .92)) for a in c[:3])+(255,)
            else:continue
            img.putpixel((i,j),c)
    return img,faces
dirt,_=render_sand('seaweed_dirt')
dirt.save(root/'art/seaweed_dirt.png')
renders={full('seaweed_dirt'):dirt}
sheet=Image.new('RGB',(864,576),'#132e39')
for row,legacy in enumerate([True,False]):
    for col,id in enumerate([sand,hole]):
        cube,planes=render_sand(id,legacy)
        sheet.paste(cube,(16+col*278,16+288*row),cube)
        if not legacy:renders[full(id)]=cube
        sheet.paste(planes['up'].resize((128,128),0),(580+140*col,12+288*row))
    sheet.paste(planes['south'].resize((128,128),0),(580,150+288*row))
    sheet.paste(texture('minecraft:block/sand').resize((128,128),0),(720,150+288*row))
sheet.save(root/'art/sand_comparison.png')
reef=(root/'art/reef/preview.html').read_text('utf8')
arch_view=re.search(r'<figure>[^<]*· arch(<svg.*?</svg>)',reef,re.S)[1]
def badge(id):
    domain,path=id.split(':')
    obj=model(domain+':item/'+path)
    if id in renders:img=renders[id]
    else:
        while 'textures' not in obj and 'parent' in obj:
            parent=obj['parent']
            obj=model(parent if ':' in parent else 'minecraft:'+parent)
        tex=obj.get('textures',{})
        layer=next((tex[k] for k in ('layer0','all','wool','carpet','cross','particle','0','side','top') if k in tex),None)
        if not layer or layer.startswith('#'):raise ValueError(id)
        img=texture(layer if ':' in layer else 'minecraft:'+layer)
    return image(img).replace('<img ',f'<img alt="" ')
lines=(root/'content/guide_bilingual.txt').read_text('utf8').splitlines()
icons=['seaweed_sand','raw_snow_crab','coastal_tongs','seaweed_sand_with_air_hole','reef_cave','raw_blue_swimming_crab','raw_arctic_surf_clam','specimen_common_starfish','seaweed_sand','golden_leather_fern','laver','seafood_congee','seaweed_egg_drop_soup']
def rid(i): return icons[i] if ':' in icons[i] else ns+':'+icons[i]
def fmt(text):
    text=re.sub(r'\*\*(.*?)\*\*',r'$(bold)\1$()',text)
    return re.sub(r'\*(.*?)\*',r'$(italic)\1$()',text).replace('~','$(br)')
def image(im):
    buf=io.BytesIO();im.save(buf,format='PNG')
    return '<img src="data:image/png;base64,'+base64.b64encode(buf.getvalue()).decode()+'">'
def show(t):
    return t.replace('$(br)','<br>').replace('$(bold)','<b>').replace('$(italic)','<b>').replace('$()','</b>')
from html import escape
from functools import lru_cache
from hashlib import sha1

def wrap(text,width):
    result=[]
    for part in text.split('$(br)'):
        line=''
        used=0
        for token in re.findall(r'[!-~]+|.',part):
            w=sum(10 if ord(c)>127 else 2 if c in "i.,!:;'|" else 3 if c=='l' else 4 if c in ' tI' else 7 if c in '@~' else 6 for c in token)
            assert w<=width,token
            if used+w>width:
                carry=line[-1:] if token in '。；，、！？' else ''
                result.append((line[:-1] if carry else line).rstrip())
                line=carry
                used=10 if carry else 0
            if token==' ' and not line:continue
            line+=token
            used+=w
        result.append(line.rstrip())
    return result

def paginate(blocks):
    # Minimize page count first, then balance unused space across the entry.
    @lru_cache(None)
    def best(start):
        if start==len(blocks):return 0,[]
        height=count=0
        options=[]
        for end in range(start,len(blocks)):
            id,caption,h=blocks[end]
            height+=h
            count+=bool(id)
            if height>152 or count>5:break
            cost,tail=best(end+1)
            options.append((100000+(152-height)**2+cost,[blocks[start:end+1]]+tail))
        assert options,blocks[start]
        return min(options,key=lambda x:x[0])
    return best(0)[1]

def layout(group):
    parts=[]
    fields={}
    y=0
    for j,(id,text,h) in enumerate(group):
        if id:
            parts.append(dict(type='patchouli:item',item='#slot'+str(j),x=0,y=y,link_recipe=False))
            fields['slot'+str(j)]=id
        parts.append(dict(type='patchouli:text',text='#copy'+str(j),x=21 if id else 0,y=y,max_width=95 if id else 116,line_height=9))
        fields['copy'+str(j)]=text
        y+=h
    key='rows_'+sha1(json.dumps(parts,sort_keys=True).encode()).hexdigest()[:12]
    for language in ('en_us','zh_cn'):
        put(folder.parent/language/'templates'/(key+'.json'),dict(components=parts))
    return dict(type=full(key),**fields)

def compile_entry(body):
    blocks=[]
    pages=[]
    for line in body+['/']:
        code,_,payload=line.partition(' ')
        if code.startswith(('!','%','/')):
            pages.extend(layout(group) for group in paginate(blocks))
            blocks.clear()
            if code=='/':continue
            text=payload.split('|')[locale]
            assert len(wrap(text,112))<=4,text
            if code=='%':
                pages.append(dict(type='patchouli:multiblock',name=labels['block.'+ns+'.reef_cave'],multiblock=structure,enable_visualize=False,text=text))
            else:pages.append(dict(type='patchouli:entity',entity=full(code[1:]),scale=1.0,text=text))
        elif line.count('|')==3:
            values=payload.split('|')
            title,desc=values[locale::2]
            lines=wrap(title,93)+wrap(desc,93)
            blocks.append((full(code),'$(br)'.join(lines),9*len(lines)+5))
        else:
            text=line.split('|')[locale].replace('*','').replace('~','$(br)')
            lines=wrap(text,114)
            blocks.append((None,'$(br)'.join(lines),9*len(lines)+4))
    return pages

def proof(page):
    def at(x,y,w,content):
        return f'<div style="left:{x*3}px;top:{y*3}px;width:{w*3}px">{content}</div>'
    if 'recipe' in page:
        recipe=badge('minecraft:book')+' + '+badge(full('raw_laver'))+' → '+image(cover)
        return at(0,23,116,'<center>'+recipe+'</center>')+at(0,100,116,'<br>'.join(wrap(page['text'],112)))
    if 'entity' in page:
        name=labels['entity.'+page['entity'].replace(':','.')]
        note=['实体模型仅在游戏内显示','Model shown in game'][locale]
        return at(0,29,116,f'<center>{name}<br><small>{note}</small></center>')+at(0,115,116,'<br>'.join(wrap(page['text'],112)))
    if 'multiblock' in page:
        return at(6,0,104,arch_view)+at(0,115,116,'<br>'.join(wrap(page['text'],112)))
    parts=json.loads((folder/'templates'/(page['type'].split(':')[1]+'.json')).read_bytes())['components']
    html=''
    for c in parts:
        if 'item' in c:
            html+=at(c['x'],c['y'],16,badge(page[c['item'][1:]]))
        else:
            text=escape(page[c['text'][1:]]).replace('$(br)','<br>')
            if c['x']:text='<strong>'+text.replace('<br>','</strong><br>',1)
            html+=at(c['x'],c['y'],c['max_width'],text)
    return html

html=['''<!doctype html><meta charset=utf-8><title>Mari · 赶海指南</title><style>
body{background:#12343a;color:#f2ddaf;max-width:850px;margin:auto;padding:30px;font:17px/1.6 Georgia,serif}
main{display:grid;grid-template-columns:repeat(auto-fit,410px);gap:5px;margin-bottom:30px}
article{background:#f7eccf;color:#3e3029;padding:22px 30px;box-shadow:inset 0 0 26px #b7986455}
section{position:relative;width:348px;height:468px;font:18px/27px Arial,"Microsoft YaHei",sans-serif}
section>div{position:absolute;white-space:nowrap}strong,h3{color:#136167}h3{margin:0 0 12px}
img{width:48px;image-rendering:pixelated;vertical-align:middle}svg{width:100%;image-rendering:pixelated}
a{color:#abe5db}small{opacity:.7}article>small{float:right}</style>
<a href="#zh_cn">中文</a> · <a href="#en_us">English</a>
<p>按游戏模板坐标排版，字体与方块物品变换以实机为准。Offline proof · Fonts and block transforms may differ.</p>''']
html.append(reef[reef.index('<svg'):reef.index('</svg>')+6])
for locale,lang in enumerate(['zh_cn','en_us']):
    title,*intro=[s.split('|')[locale] for s in lines[:4]]
    landing='$(br)'.join(map(fmt,intro))
    langfile=assets/'lang'/(lang+'.json')
    labels=json.loads(langfile.read_bytes())
    labels['item.'+ns+'.coastal_guide']=title
    labels['guide.'+ns+'.landing']=landing
    for row in json.loads((root/'REEF_CAPTURE_MAPPING.json').read_bytes()):
        key='entity.'+row['entity'].replace(':','.')+'.description'
        if key not in labels: continue
        if row['reef_role']=='lobster':labels[key]=labels['guide.'+ns+'.habitat.reef']
        if row['reef_role']=='crab':
            labels[key]=labels[key].replace('使用捕捞网。','瞄准活体使用赶海钳，受击后会加速逃跑。').replace('Catch with a Coastal Net.','Aim tongs at the crab. It flees faster when hurt.')
    put(langfile,labels)
    html.append(f'<h1 id="{lang}">'+image(cover)+title+'</h1><article>'+show(landing.replace('$(br2)','$(br)$(br)'))+'</article>')
    folder=assets/'patchouli_books/coastal_guide'/lang
    entries=[]
    cats=[]
    for s in lines[4:]:
        txt=s.split('|')[locale] if s.startswith(('#','@')) else s
        if s.startswith('#'):cats.append(txt.lstrip('#'))
        elif s.startswith('@'):entries.append((len(cats),txt.lstrip('@'),[]))
        else:entries[-1][2].append(txt)

    assert len(entries)==13 and len(cats)==6
    count=0
    for i,(cat,name,body) in enumerate(entries):
        category='chapter_'+str(cat)
        if not i or entries[i-1][0]!=cat:
            desc='$(br)'.join(e[1] for e in entries if e[0]==cat)
            put(folder/'categories'/(category+'.json'),dict(name=cats[cat-1],description=desc,sortnum=cat,icon=rid(i)))
            html.append('<h2>'+cats[cat-1]+'</h2>'+show(desc))
        pages=compile_entry(body)
        if i==12:
            pages.append(dict(type='patchouli:crafting',recipe=book,text=['指南遗失后，可用书和紫菜食材重新合成。','Replace a lost guide with a book and laver ingredient.'][locale]))
        put(folder/'entries'/f'lesson_{i+1:02}.json',dict(name=name,category=ns+':'+category,sortnum=i,icon=rid(i),pages=pages))
        html.append('<main>')
        for page in pages:
            count+=1
            html.append(f'<article><small>{count:02}</small><h3>{name}</h3><section>'+proof(page)+'</section></article>')
        html.append('</main>')
    print(lang,count)
(root/'art/coastal_guide.html').write_text('\n'.join(html),encoding='utf8')
