from zipfile import ZipFile
import json
from catalog import NS

def plants(project,gen,rows,outputs,put):
    asset=gen/'assets'/NS
    data=gen/'data'/NS
    if len(set(x['id'] for x in rows))!=len(rows): raise ValueError('Duplicate coastal block')
    kinds={v['id']:v['kind'] for v in rows}
    for key,kind in kinds.items():
        if kind in ('moss','carpet'):
            prefix,sep,suffix=key.rpartition('_')
            if not sep or kinds.get(prefix+'_block')!='moss' or kinds.get(prefix+'_carpet')!='carpet':
                raise ValueError('Missing moss pair: '+key)
    calls=[]
    with ZipFile(next((project/'build/moddev/artifacts').glob('*minecraft-resources.jar'))) as jar:
        lichen=jar.read('assets/minecraft/blockstates/glow_lichen.json').decode()
    for row in rows:
        n=row['id']
        kind=row['kind']
        if kind not in ('algae','moss','carpet','fern') or row['climate'] not in ('warm','cool','any','marsh'):
            raise ValueError(n)
        calls.append('        ShorePlants.define("%s", "%s", "%s");'%(n,kind,row['climate']))
        key=NS+':block/'+n
        tex=key.replace('_carpet','_block')
        if kind!='carpet':
            outputs[asset/'textures/block'/(n+'.png')]=(project/'content/art'/(n+'.png')).read_bytes()
        state={'variants':{'':{'model':key}}}
        if kind=='algae':
            state=json.loads(lichen.replace('minecraft:block/glow_lichen',key))
        parent,slot={'moss':('cube_all','all'),'carpet':('carpet','wool'),'fern':('cross','cross'),'algae':('glow_lichen','glow_lichen')}[kind]
        model=dict(parent='minecraft:block/'+parent,textures={slot:tex,'particle':tex})
        item=dict(parent=key)
        if kind in ('algae','fern'):
            model['render_type']='minecraft:cutout'
            item=dict(parent='minecraft:item/generated',textures={'layer0':tex})
        put(asset/'blockstates'/(n+'.json'),state)
        put(asset/'models/block'/(n+'.json'),model)
        put(asset/'models/item'/(n+'.json'),item)
        conditions=[dict(condition='minecraft:survives_explosion')]
        if kind in ('algae','fern'):
            conditions.append(dict(condition='minecraft:match_tool',predicate={'items':'#'+NS+':shore_shears'}))
        put(data/'loot_table/blocks'/(n+'.json'),dict(type='minecraft:block',pools=[dict(rolls=1,conditions=conditions,entries=[dict(type='minecraft:item',name=NS+':'+n)])]))
        if kind=='carpet':
            put(data/'recipe'/(n+'.json'),dict(type='minecraft:crafting_shaped',pattern=['MM'],key={'M':{'item':NS+':'+n.replace('_carpet','_block')}},result=dict(id=NS+':'+n,count=3)))
    put(data/'tags/block/shore_moss_replaceable.json',{'values':['minecraft:'+v for v in ('sand','stone','dirt','grass_block','gravel','mud','clay')]})
    put(data/'tags/item/shore_shears.json',{'values':['minecraft:shears',{'id':'#c:tools/shear','required':False},{'id':'#c:tools/shears','required':False}]})
    put(gen/'data/minecraft/tags/block/mineable/hoe.json',{'values':[NS+':'+x['id'] for x in rows if x['kind'] in ('moss','carpet')]})
    outputs[project/'src/generated/java/com'/NS/'GeneratedPlants.java']=('package com.'+NS+';\n\nfinal class GeneratedPlants {\n    static void register() {\n'+'\n'.join(calls)+'\n    }\n}\n').encode()
