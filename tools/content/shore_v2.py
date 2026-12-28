"""M4A-1 native sprite definitions. Each pair is one hex x,y pixel."""
from art import *
import sys,io,shutil
from PIL import ImageDraw
from zipfile import ZipFile

OUT=PROJECT/'art/shore_v2'
V1=OUT/'v1'
V1.mkdir(exist_ok=True)
meta=read(ROOT/'shore_sources.json')
if not (V1/'sources.json').exists():
    for row in meta:
        p=ROOT/(row['id']+'.png')
        assert hashlib.sha256(p.read_bytes()).hexdigest()==row['sha256']
        shutil.copy(p,V1/p.name)
    shutil.copy(ROOT/'shore_sources.json',V1/'sources.json')
original=read(V1/'sources.json')
old={r['id']:r for r in original}
refs={p.stem:p for p in PROJECT.parent.glob('Flavor-Immersed-Daily*/src/main/resources/assets/*/textures/item/*.png')}
sprites={}
def palette(name,colors):
    global pal
    pal=['#'+s for s in colors.split()]
    start(name)
def start(n):
    global im,pen
    im=Image.new('RGBA',(16,16))
    sprites[n]=im
    pen=ImageDraw.Draw(im)
def pts(path):
    return [(int(x,16),int(y,16)) for x,y in zip(path[::2],path[1::2],strict=True)]
def line(color,paths,w=1):
    for path in paths.split():
        pen.line(pts(path),pal[color],w)
def fold(path,highlight,crease,mid=2):
    pen.polygon(pts(path),pal[mid],pal[0])
    line(3,highlight)
    line(1,crease)
def stem(paths):
    for path in paths.split():
        xy=pts(path)
        pen.line([(x,min(15,y+1)) for x,y in xy],pal[0])
        pen.line(xy,pal[2])
def frond(path,length,step=2,wide=1):
    xy=pts(path)
    pen.line(xy,pal[0],2)
    pen.line(xy,pal[2])
    (x,y),(u,v)=xy
    for k in range(2,y-v-1,step):
        a=round(x+(u-x)*k/(y-v))
        b=y-k
        size=min(length,y-v-k)
        for sign in (-1,1):
            pen.line([(a,b),(a+sign*size,b-2)],pal[1 if sign>0 else 3],wide)
            pen.point((a+sign*size,b-2),pal[2])
palette('golden_leather_fern','374723 617727 8da635 c1d85a')
frond('7e24',2,3,2)
frond('8ed3',2,3,2)
frond('8f71',3,3,2)
stem('8e4919 8eacfa')
line(3,'173849 fbca')
palette('mangrove_fern','17392a 286543 438859 81ad65')
frond('7f43',2)
frond('7f90',2)
frond('8ed5',2)
stem('7d2a18 8cbafa')
pen.line([(5,11),(3,8),(2,6)],'#955132')
pen.line([(10,8),(12,5),(12,3)],'#b16638')

palette('sea_lettuce','21552a 39802b 6db633 b5db50')
fold('0a0624363252658170a0b3e2f5c8d9cb8e5c','062436 3284 8193 a0b3e2','062958 518a a5aa8d c8ac')
line(3,'397a 85a8 6b9d')
fold('094956879f5e3c1d0c','094956','1b496c')
start('raw_sea_lettuce')
fold('1323355163729391b3a798bd8d382615','13233551 7393','2569 568a')
fold('4595b4d5e7d9ebbc8d6947','4595 b4c7','97c8 7aab')
fold('18374768768aab9d6e3c2c','183747 6876','396b 598b')

palette('green_tide_algae','26492a 436f34 689945 9dbd5d')
stem('014355536290 0245392a0b 40829587b9d7d4f3 5f5a7764555679988c6f bfddeaf9 1f3b6455380a c0b4a6b9aeef')
line(3,'103449 749597 0f293847 698bcc efdbd7')
start('raw_green_tide_algae')
stem('1855587babc9c7a5877846 3b4874b4d7cb9d6b39685b 25456283874a4d')
line(3,'355475 596885 8bba 9dcb')
palette('green_laver','0a4935 147857 24af71 76db99')
fold('102043536497b5c3e3f58a9c6d4b28380805','0043 5386 b5c3f3','123668 7a8c b6d5')
fold('e9d8b99c7d7faefdebf9','f9d8b9 9c7d','eacb9e')
line(0,'576868 1a4a')
start('raw_green_laver')
fold('26547284b3d5e89b7c4a','265472 84b3','37598a b4a796')
fold('28386a9987b6d7cb9d5d3b','286a9987b6','395b8bba')
line(3,'b6c8b9a8 5b7c')

palette('laver','30152d 54203d 863051 c06078')
fold('0a175652413125425457897c','172537 4153','294976')
fold('5845628093b2a5a77c6d','628093b2','64957b')
fold('6df4e7f9cbaafdcf8e','c8f4 e7f9','8cb9 ddcf')
stem('0f3b7a 2f4968')
start('raw_laver')
fold('1936524162746391979b4c','3652 6274','396a 7497')
fold('3977879394b2d4c7d9a97c','778793 b2d4','5a8896 b5b88b')
fold('2c497a9adbebbd7e','497a 9adb','5c8cbd')
palette('funori','5d1b2a 8f2630 c34043 ef7660')
stem('1f59846361 3956290704 572415 8f7a96938f cfbb9ac7c4e1 c7f6 bbbcfe 8421')
line(3,'3956 0704 8491 c4e1 f6e7')
start('raw_funori')
stem('5e585442 58383715 3722 6d8a8793 8a6444 6ebac6d5 b9d8e7 b9a6a5 5d484523')
line(3,'2445 6477 8784 bac7')
palette('agar_seaweed','62252a a13e2b d56338 f69954')
def twig(x,y,h,side):
    for k in range(h):
        a=x+side*k//3
        b=y-k
        pen.point((a,b),pal[1])
        if k%3==0:
            for s in (-1,1):
                pen.line([(a,b),(a+2*s,b-2),(a+2*s,b-3)],pal[2])
                pen.point((a+3*s,b-2),pal[3])
twig(5,15,13,-1);twig(8,14,12,1);twig(13,15,8,0)
stem('2f7a87 6d1958 8ed9')
start('raw_agar_seaweed')
twig(6,12,8,-1);twig(8,12,10,0);twig(10,11,6,1)
stem('5e8b96 6e4868 8db9d8')
palette('thunberg_sargassum','42311a 796025 99832e d2ad46')
def weed(main,branches,leaves):
    line(0,main,2);line(2,main);line(1,branches)
    for path in leaves.split():
        pen.line(pts(path),pal[2],2)
        pen.point(pts(path)[-1],pal[3])
weed('4f6a698580','5d2b09 692514 77a6e2 85b463 6cb9fc','2b29 3c1c 3523 5745 8462 97b7 b4d4 d3c1 9ab8 b9ea dbef')
start('raw_thunberg_sargassum')
weed('2e59b4c2','4b3966 698aabed 887483 97c8e7','3826 4835 6674 8893 9ab8 abcb b587 c8e6 b4d3 6b9c')
palette('brown_bubble_algae','523a24 81572c b28037 d7a851')
for x,y,r in [(3,3,3),(12,2,2),(8,7,4),(2,11,2),(12,12,3),(6,14,1)]:
    pen.ellipse((x-r,y-r,x+r,y+r),pal[1],pal[0])
    pen.ellipse((x-r+1,y-r+1,x+r-1,y+1),pal[2])
    pen.arc((x-r+1,y-r+1,x+r-1,y+r-1),190,274,pal[3])
palette('coralline_algae','883f59 c56c79 ef9395 ffd0b7')
for s in '2f6663 673704 65a4b1 8f9ac7d3 9a6774 c7f7 c7e9 ce9877'.split():
    line(1,s,2);line(2,s)
    for x,y in pts(s): pen.point((x,y),pal[3])
palette('chondrus','45202f 753546 9f4958 d3827a')
def forks(paths):
    for s in paths.split():
        line(0,s,4);line(2,s,3);line(3,s)
forks('2f688551 692604 6aaba8d5e1 a8a5 8fcdf9')
start('raw_chondrus')
forks('5d694423 696183 6c9ab6b4 99d8e6')
palette('feather_algae','103f32 1e6549 36895a 69b681')
frond('5f30',3);frond('9fd2',2);frond('1e05',1)
palette('petalonia','563921 8a5f27 b78838 e3b954')
def ribbons(paths):
    for path in paths.split():
        line(0,path,3);line(2,path,2);line(3,path)
ribbons('5f3a3510 5f785451 8faa97b2b0 dfcbf5e2')
start('raw_petalonia')
ribbons('1a4873b3c5 3d7aa7d7e9 6e9eceeb 49554a')

for i,(name,source) in enumerate([('seaweed_egg_drop_soup','fish_maw_tofu_soup'),('garlic_fern','stir_fried_clams'),('stir_fried_fern_with_pork','stir_fried_clams')]):
    start(name)
    plate=Image.open(refs[source]).convert('RGBA')
    assert plate.size==(16,16)
    for y in range(16):
        for x in range(16):
            if y>= (5 if not i else 8):
                im.putpixel((x,y),plate.getpixel((x,y)))
    if i==0:
        pen.ellipse((3,5,12,10),'#eabc56')
        pen.line([(3,8),(4,7),(6,7),(7,6),(9,6)],'#fff5bd',2)
        pen.line([(5,9),(7,8),(9,9),(11,8)],'#ffdf77',2)
        pen.line([(9,7),(11,6),(12,7)],'#462538')
        pen.line([(9,8),(10,8),(11,9)],'#692947')
        pen.line([(4,9),(5,10)],'#582440')
        pen.point([(7,7),(8,8),(6,9)],'#59802c')
    else:
        pen.ellipse((2,5,13,11),'#344423')
        for k,path in enumerate('39669a 2a69a7c8 4857b6 6bba c95a 54847a 5a9877 8986b4'.split()):
            pen.line(pts(path),['#5f872a','#385e25','#80a637'][k%3],2)
            pen.line(pts(path),'#a6ba48' if k%2 else '#709632')
        if i==1:
            pen.point([(4,8),(5,7),(8,5),(8,6),(11,8),(7,10),(10,9)],'#ffea9e')
        else:
            for s in ['385657','6b8999','a5c6d7']:
                pen.line(pts(s),'#833923',3)
                pen.line(pts(s),'#ca6c3d',2)
                pen.line(pts(s),'#efad72')
            pen.line(pts('4b6777'),'#8bad36',2)
            pen.line(pts('7998c8'),'#a7bc49')

assert len(sprites)==26
def contact():
    entries=[(r['id'],ROOT/(r['id']+'.png')) for r in original]
    sheet(entries,ROOT/'shore_contact.png','MARI    /    Coastal flora    •    Native 16px    /    II')
    moss=[k for k,p in entries if k.endswith('_moss_block')]
    tiles=Image.new('RGB',(3*344,564),'#19232a')
    for i,k in enumerate(moss):
        tex=Image.open(ROOT/(k+'.png')).resize((64,64),0)
        for n,y in [(3,34),(5,238)]:
            for u in range(n):
                for v in range(n): tiles.paste(tex,(i*344+12+64*u,y+64*v))
        ImageDraw.Draw(tiles).text((i*344+12,10),k)
    tiles.save(OUT/'moss.png')
    reef=Image.open(PROJECT/'src/main/resources/assets'/NS/'textures/block/reef_stone_0.png').convert('RGBA')
    html=['<meta charset=utf-8><style>body{background:#19232a;color:#edf3e4;font:15px monospace}section{display:flex;gap:18px;align-items:center;margin:22px}div{image-rendering:pixelated;width:112px;height:112px;background-size:112px}b{width:200px}.tile{width:224px}.sea{background-color:#317389;background-blend-mode:normal,multiply}.corner{transform:skewY(-18deg) scaleX(.72)}.floor{transform:skewX(-30deg) scaleY(.56)}.pair{transform:skewY(18deg) scaleX(.72);margin-left:-49px}</style><h2>Coastal · II</h2>Original / revised / adjacent / submerged / floor / corner']
    import base64
    def uri(img):
        f=io.BytesIO();img.save(f,format='PNG')
        return 'url(data:image/png;base64,'+base64.b64encode(f.getvalue()).decode()+')'
    rock=uri(reef)
    for name in ['sea_spleenwort',*sprites]:
        img=Image.open(ROOT/(name+'.png')).convert('RGBA')
        html.append('<section><b>'+name+'</b>')
        for cls in ['original','new','tile','sea','floor','corner','pair']:
            src=uri(Image.open(V1/(name+'.png'))) if cls=='original' else uri(img)
            if cls not in ('original','new'): src+=','+rock
            html.append(f'<div class="{cls}" style="background-image:{src}"></div>')
        if 'fern' in name and name in ('golden_leather_fern','mangrove_fern') or name=='sea_spleenwort':
            html.append(f'<div style="position:relative"><div style="position:absolute;background-image:{uri(img)};transform:skewY(20deg) scaleX(.88)"></div><div style="position:absolute;background-image:{uri(img)};transform:skewY(-20deg) scaleX(.47)"></div></div>')
        html.append('</section>')
    (OUT/'comparison.html').write_text('\n'.join(html),encoding='utf8')

if __name__=='__main__':
    paths=[]
    for name,img in sprites.items():
        path=ROOT/(name+'.png')
        paths.append((name,path))
        assert img.getbbox() and img.size==(16,16)
        if '--apply' in sys.argv:
            assert hashlib.sha256(path.read_bytes()).hexdigest() in (old[name]['sha256'],next(r['sha256'] for r in meta if r['id']==name))
            source=refs['fish_maw_tofu_soup'] if name=='seaweed_egg_drop_soup' else refs['stir_fried_clams'] if name in ('garlic_fern','stir_fried_fern_with_pork') else V1/(name+'.png')
            row=save(name,img,source,'M4A-1 native grid / '+name)
            row['status']='REVISION_2'
            meta[meta.index(next(r for r in meta if r['id']==name))]=row
        else: img.save(OUT/(name+'.png'))
    if '--apply' in sys.argv:
        for row in meta:
            for key in ('source','output'):
                path=Path(row[key])
                if not path.exists():
                    path=PROJECT/Path(*path.parts[path.parts.index(PROJECT.name)+1:])
                row[key]=str(path)
        dump(ROOT/'shore_sources.json',meta)
        contact()
    else: sheet([(n,OUT/p.name) for n,p in paths],OUT/'proof.png','MARI / II')

