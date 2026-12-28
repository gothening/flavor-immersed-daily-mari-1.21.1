"""Audit the packaged guide without loading Minecraft."""
from pathlib import Path
from catalog import vanilla_archive
from zipfile import ZipFile
from hashlib import sha256
import json,re,io
from PIL import Image

root=Path(__file__).resolve().parents[2]
version=re.search(r'^mod_version=(.*)$',(root/'gradle.properties').read_text(),re.M)[1]
ns='flavor_immersed_daily_mari'
base='assets/'+ns+'/'
data='data/'+ns+'/'
jar=root/'build/libs'/(ns+'-1.21.1-'+version+'.jar')
z=ZipFile(jar)
assert z.testzip() is None and len(z.namelist())==len(set(z.namelist()))
read=lambda n:json.loads(z.read(n))
for n in z.namelist():
    if n.endswith('.json'): read(n)
    if n.endswith('.class'):
        blob=z.read(n)
        assert int.from_bytes(blob[6:8],'big')==65
        if b'vazkii/patchouli/' in blob:assert n.endswith('/ForagingBook$Reader.class')
        if b'net/minecraft/client/' in blob:assert n.split('/')[-1].startswith(('SurfClient','CoastalClient','MariDisplayRenderer'))
    assert not n.startswith('vazkii/')
book=read(data+'patchouli_books/coastal_guide/book.json')
assert book['custom_book_item']==ns+':coastal_guide' and not book['show_progress']
recipe=read(data+'recipe/coastal_guide.json')
assert recipe['neoforge:conditions']==[{'type':'neoforge:mod_loaded','modid':'patchouli'}]
assert recipe['result']==dict(id=book['custom_book_item'],count=1)
assert 'modId="patchouli"\ntype="optional"' in z.read('META-INF/neoforge.mods.toml').decode().replace('\r','')
assert Image.open(io.BytesIO(z.read(base+'textures/item/coastal_guide.png'))).size==(16,16)
source=(root/'content/guide_bilingual.txt').read_text('utf8').splitlines()
def plain(s):return re.sub(r'\$\(.*?\)|[~*\s]','',s)
import sys
mods=Path(sys.argv[1])
archives={ns:z,'minecraft':ZipFile(vanilla_archive(root)),
          'flavor_immersed_daily_argo':ZipFile(next(mods.glob('flavor_immersed_daily_argo-*.jar'))),
          'flavor_immersed_daily':ZipFile(next(mods.glob('flavor_immersed_daily-*.jar'))),
          'fidworkblock':ZipFile(next(mods.glob('flavor_immersed_daily-*.jar')))}
def asset(id,folder,ext='.json'):
    domain,part=id.split(':') if ':' in id else ('minecraft',id)
    return archives[domain].read(f'assets/{domain}/{folder}/{part}{ext}')
checked=set()
def check_model(id):
    if id in checked or id.startswith(('builtin/','minecraft:builtin/')):return
    checked.add(id)
    obj=json.loads(asset(id,'models'))
    if 'parent' in obj:check_model(obj['parent'])
    for ref in obj.get('textures',{}).values():
        if not ref.startswith('#'):
            Image.open(io.BytesIO(asset(ref,'textures','.png'))).verify()
def item(id):
    domain,path=id.split(':')
    check_model(domain+':item/'+path)
    seen.add(id)
def reef(mb):
    states={}
    for key,val in mb['mapping'].items():
        block,part=val[:-1].split('[')
        variant=json.loads(asset(block,'blockstates'))['variants'][part]
        check_model(variant['model'])
        states[key]=(block.split(':')[1],int(part.split('=')[1]))
    actual={(x,y,z):states[key] for y,layer in enumerate(reversed(mb['pattern'])) for z,line in enumerate(layer) for x,key in enumerate(line) if key!=' '}
    arch=next(v for v in json.loads((root/'REEF_STRUCTURE_MANIFEST.json').read_bytes())['structures'] if v['id']=='arch_reef')
    assert actual=={tuple(m['offset']):(m['block'],m['part']) for m in arch['members']}
assert not any(not n.endswith('/') and n.startswith(base+'textures/guide/') for n in z.namelist())
for part in ('side','top'):
    assert Image.open(io.BytesIO(asset(ns+':block/seaweed_sand_'+part,'textures','.png'))).size==(16,16)
manifest=['# Coastal Guide · '+version,'','|语言 / 条目|页|展示资源|','|---|---|---|']
coverage=[]
entities={s['entity'] for s in json.loads((root/'SHOAL_SPECIES_MATRIX.json').read_bytes())}
for index,lang in enumerate(['zh_cn','en_us']):
    loc=read(base+'lang/'+lang+'.json')
    assert loc[book['name']]==source[0].split('|')[index]
    head=base+'patchouli_books/coastal_guide/'+lang+'/'
    files=lambda k:sorted(n for n in z.namelist() if n.startswith(head+k+'/') and n.endswith('.json'))
    assert len(files('entries'))==13 and len(files('categories'))==6
    for path in files('templates'):
        assert read(path)==read(path.replace('/'+lang+'/', '/en_us/'))==read(path.replace('/'+lang+'/', '/zh_cn/'))
    actual=loc[book['landing_text']]
    pages=[]
    seen=set()
    expected=source[1:4].copy()
    ids=[]
    for line in source[4:]:
        if line.startswith(('#','@','/')):continue
        if line.count('|')==3:
            key,values=line.split(' ',1)
            ids.append(key if ':' in key else ns+':'+key)
            expected.extend(values.split('|')[index::2])
        else:
            expected.append((line.split(' ',1)[1] if line.startswith(('!','%')) else line).split('|')[index])
    expected[:3]=[line.split('|')[index] for line in expected[:3]]
    listed=[]
    for path in files('categories')+files('entries'):
        row=read(path)
        assert not set(row)&{'advancement','flag','secret','priority','read_by_default'}
        if 'category' in row:
            assert head+'categories/'+row['category'].split(':')[1]+'.json' in z.namelist()
        for obj in [row]+row.get('pages',[]):
            for key in ('icon','item'):
                val=obj.get(key,'')
                if val.startswith(ns+':'):assert base+'models/item/'+val.split(':')[1]+'.json' in z.namelist(),val
        assert 'minecraft:clock' not in str(row)
        displayed=set()
        for page in row.get('pages',[]):
            assert 'advancement' not in page and 'flag' not in page
            if 'recipe' not in page:actual+=page.get('text','')
            pages.append(page['type'])
            if 'recipe' in page:assert page['recipe']==ns+':coastal_guide'
            if 'entity' in page:assert 'entity.'+page['entity'].replace(':','.') in loc
            assert 'images' not in page
            refs=[]
            if page['type'].startswith(ns+':'):
                template=read(head+'templates/'+page['type'].split(':')[1]+'.json')
                components=template['components']
                bottom=0
                for j,c in enumerate(components):
                    if c['type']=='patchouli:item':
                        assert c['x']==0 and c['y']>=bottom
                        label=components[j+1]
                        assert label['x']==21 and label['y']==c['y']
                        assert label['text']==c['item'].replace('slot','copy')
                        ref=page[c['item'][1:]]
                        assert ref not in displayed
                        displayed.add(ref)
                        listed.append(ref)
                        item(ref)
                        refs.append(ref)
                    else:
                        assert c['type']=='patchouli:text' and c['x']+c['max_width']<=116
                        assert c['y']>=bottom
                        caption=page[c['text'][1:]]
                        assert not re.search(r'[a-z_]+:[a-z_]+',caption)
                        assert not c['x'] or '$(br)' in caption
                        bottom=c['y']+len(caption.split('$(br)'))*9
                        assert bottom<=152
                        actual+=caption
                assert len(refs)<=5
            elif 'multiblock' in page:
                reef(page['multiblock'])
                refs.extend(page['multiblock']['mapping'].values())
            elif 'recipe' in page:
                refs.extend([i['item'] for i in recipe['ingredients']]+[page['recipe']])
                for id in refs:item(id)
            elif 'entity' in page:
                assert page['entity'] in entities
                refs.append(page['entity'])
            else:assert page['type']=='patchouli:text'
            manifest.append(f"|{lang} · {row['name']}|{len(pages)}|"+' · '.join(refs or ['Text'])+'|')
        item(row['icon'])
    coverage.append(seen)
    assert listed==ids
    assert plain(actual)==plain(''.join(expected))
    print(lang,len(pages),'pages',len(listed),'rows matched in order')
print(jar.name,sha256(jar.read_bytes()).hexdigest())
assert coverage[0]==coverage[1]
print('Unique item IDs',len(seen),'models',len(checked))
(root/'art/guide_inventory.md').write_text('\n'.join(manifest)+'\n',encoding='utf8')
