"""Generate original 32x32 food/crop sprites and a 64x64 villager skin."""
from pathlib import Path
from PIL import Image, ImageDraw
import json
import random

A=Path(__file__).resolve().parents[1]/'src/main/resources/assets/drinkcraft'
R=random.Random(80)
def save(im,rel):
    path=A/rel
    path.parent.mkdir(parents=True,exist_ok=True)
    im.save(path)
def js(rel,obj):
    (A/rel).write_text(json.dumps(obj,indent=2,ensure_ascii=False)+'\n')
def canvas():
    im=Image.new('RGBA',(32,32))
    return im,ImageDraw.Draw(im)
def poly(d,points,color,edge=None):
    d.polygon(points,fill=color,outline=edge)
def ell(d,b,color,edge=None):
    d.ellipse(b,fill=color,outline=edge)
def line(d,pts,color,w=1):
    d.line(pts,fill=color,width=w)
def text_model(name):
    js(f'models/item/{name}.json',{'parent':'item/generated','textures':{'layer0':f'drinkcraft:items/{name}'}})
def finish(im,name):
    save(im,f'textures/items/{name}.png')
    text_model(name)
def cucumber(d,pickled=False):
    col=('#8c9f39','#b5bb51','#556329','#d6d782') if pickled else ('#3d8b41','#66b94d','#24572c','#a0d16c')
    body=[(6,23),(5,19),(8,15),(12,11),(18,6),(23,4),(27,6),(28,10),(25,15),(19,21),(13,26),(8,27)]
    poly(d,body,'#283a23','#182a19')
    poly(d,[(7,21),(7,18),(11,14),(18,7),(23,5),(26,7),(26,10),(22,15),(17,20),(11,25),(8,25)],col[0])
    line(d,[(9,19),(13,14),(20,8),(24,7)],col[1],3)
    line(d,[(10,24),(16,21),(23,14),(26,11)],col[2],2)
    for x,y in [(9,20),(12,16),(15,14),(18,10),(21,13),(15,20),(23,8),(11,23)]:d.point((x,y),fill=col[3])
    line(d,[(25,5),(27,3)],'#685333',2)
im,d=canvas();cucumber(d);finish(im,'cucumber')
im,d=canvas();cucumber(d,True)
# Two briny cross-section slices overlap the whole pickle.
for x,y in [(19,23),(24,20)]:
    ell(d,(x-4,y-4,x+4,y+4),'#3e5324','#283318')
    ell(d,(x-3,y-3,x+3,y+3),'#aabd63')
    ell(d,(x-2,y-2,x+2,y+2),'#e0db8a')
    for dx,dy in [(-1,0),(1,1),(0,-1)]:d.point((x+dx,y+dy),fill='#777a3d')
finish(im,'pickled_cucumber')
im,d=canvas()
for x,y in [(8,19),(15,11),(23,18),(14,24),(22,26),(7,10)]:
    ell(d,(x-3,y-2,x+3,y+2),'#654d2e','#352c21')
    ell(d,(x-2,y-2,x+1,y),'#e3cf83')
    d.point((x+1,y+1),fill='#8b7b46')
finish(im,'cucumber_seeds')
def bowl(d,base='#854925',rim='#c38846'):
    ell(d,(3,10,29,25),'#493020')
    poly(d,[(3,16),(6,25),(12,29),(21,29),(27,24),(29,16)],base,'#493020')
    poly(d,[(6,20),(9,25),(21,27),(25,24),(27,19)],'#a86a38')
    ell(d,(3,8,29,20),rim,'#493020')
    ell(d,(5,10,27,18),'#63401f')
def mushroom(d,x,y):
    # Cream stem and golden brown cap, one pixel dark edge.
    poly(d,[(x-2,y),(x+2,y),(x+2,y+5),(x-2,y+5)],'#e5d7a8','#8e7653')
    poly(d,[(x-5,y-1),(x-4,y-4),(x-2,y-5),(x+2,y-5),(x+4,y-3),(x+5,y),(x+3,y+1),(x-3,y+1)],'#966237','#533822')
    line(d,[(x-3,y-3),(x-1,y-4),(x+1,y-4)],'#cc9a5d',1)
im,d=canvas();bowl(d)
mushroom(d,10,14);mushroom(d,20,12);mushroom(d,17,18);mushroom(d,24,16)
line(d,[(6,20),(12,23),(22,23),(26,20)],'#d39a55',1)
finish(im,'pickled_mushrooms')
def toast(d):
    poly(d,[(3,15),(5,10),(13,6),(21,7),(28,12),(30,17),(27,24),(8,25),(3,21)],'#65371d','#37251a')
    poly(d,[(5,14),(7,10),(14,8),(21,9),(27,12),(28,17),(25,21),(8,22),(5,19)],'#c8924b')
    poly(d,[(7,13),(14,9),(21,10),(25,13),(26,17),(24,19),(9,20),(7,18)],'#f1cd83')
    for x,y in [(10,14),(14,12),(21,14),(13,18),(23,17),(9,17)]:d.point((x,y),fill='#b58346')
    line(d,[(6,21),(9,23),(24,22),(27,20)],'#9e5d2f',1)
def fish(d,x,y):
    poly(d,[(x,y),(x+7,y-4),(x+12,y-4),(x+14,y-2),(x+12,y+1),(x+7,y+2),(x+2,y+2),(x-2,y+4),(x-3,y+1),(x-2,y-2)],'#5d675f','#34433d')
    line(d,[(x+2,y),(x+7,y-3),(x+11,y-3)],'#c9d4b8',1)
    line(d,[(x+3,y+1),(x+8,y),(x+11,y)],'#b0ac86',1)
    d.point((x+12,y-2),fill='#222724')
im,d=canvas();toast(d);fish(d,7,15);fish(d,13,20)
for x,y in [(6,19),(24,13),(24,21)]:line(d,[(x-1,y),(x+1,y-1)],'#4c8b3c',2)
finish(im,'sprat_sandwich')
im,d=canvas();toast(d)
poly(d,[(5,16),(23,13),(28,17),(25,21),(9,23)],'#548348','#365b2c')
poly(d,[(7,13),(23,12),(27,16),(23,20),(18,19),(15,23),(9,20)],'#eaca55','#9b6c24')
for x,y in [(11,14),(16,15),(21,14)]:
    ell(d,(x-3,y-2,x+3,y+2),'#ab534e','#6b342f');d.point((x,y),fill='#f3c9a0')
poly(d,[(7,12),(12,8),(21,8),(28,12),(29,15),(26,17),(8,17),(5,15)],'#a96a2e','#61391c')
poly(d,[(8,11),(13,9),(20,9),(26,12),(26,14),(8,14)],'#e9bc6d')
line(d,[(8,12),(15,10),(21,11)],'#f9daa1',1)
finish(im,'sandwich')
im,d=canvas()
poly(d,[(5,21),(5,16),(18,6),(24,4),(28,7),(28,12),(14,26),(9,27)],'#71362e','#3d2620')
poly(d,[(7,20),(7,16),(20,7),(24,6),(26,8),(26,11),(14,23),(10,24)],'#a85a4c')
line(d,[(8,17),(18,9),(23,7)],'#ce8975',2)
line(d,[(12,25),(24,14)],'#602e2a',2)
for x,y in [(11,18),(15,14),(19,12),(23,9)]:line(d,[(x,y),(x+1,y-1)],'#e6b29a',1)
for x,y in [(20,23),(25,19)]:
    ell(d,(x-5,y-5,x+5,y+5),'#753d33','#462d29')
    ell(d,(x-4,y-4,x+4,y+4),'#bd7166')
    for dx,dy in [(-2,-1),(1,-2),(0,1),(2,2),(-2,2)]:d.point((x+dx,y+dy),fill='#f5c7ae')
finish(im,'sausage')
im,d=canvas()
poly(d,[(4,15),(15,4),(28,13),(28,24),(4,27)],'#6a451e','#53341e')
poly(d,[(5,16),(16,6),(27,13),(20,19)],'#f6d567','#b27d28')
poly(d,[(5,17),(20,20),(27,14),(27,23),(6,26)],'#dfaa3f','#995e24')
for x,y,r in [(12,19,2),(22,19,2),(9,23,1),(19,24,1),(17,13,2)]:
    ell(d,(x-r,y-r,x+r,y+r),'#c18a32')
    d.point((x,y-1),fill='#ac7125')
line(d,[(7,16),(16,8),(23,12)],'#fff0a0',1)
finish(im,'cheese')
im,d=canvas()
line(d,[(4,28),(28,3)],'#563622',3)
line(d,[(4,27),(27,4)],'#d3a573',1)
for x,y in [(9,23),(15,17),(21,11)]:
    poly(d,[(x-5,y-1),(x-1,y-5),(x+5,y-3),(x+5,y+1),(x+1,y+5),(x-4,y+4)],'#633728','#39271c')
    poly(d,[(x-3,y-2),(x-1,y-4),(x+3,y-2),(x+3,y+1),(x,y+3),(x-3,y+2)],'#b56a42')
    line(d,[(x-2,y-2),(x+2,y-1)],'#e1a16d',1)
    line(d,[(x-1,y+2),(x+3,y+1)],'#703f2b',1)
for x,y in [(12,20),(18,14)]:poly(d,[(x-3,y-1),(x-1,y-3),(x+2,y),(x+1,y+2)],'#73863e','#405323')
finish(im,'shashlik')
im,d=canvas();bowl(d,'#d2d3bd','#f2f0d7')
# Porcelain shadow and colorful diced salad, not a featureless blob.
poly(d,[(4,14),(7,23),(12,26),(21,26),(26,22),(28,15)],'#c6cbb6','#747d75')
ell(d,(5,8,27,19),'#dedcb7','#8c9585')
for y in range(10,20,2):
    for x in range(7,26,3):
        if ((x-16)/11)**2+((y-14)/6)**2<1:
            color=R.choice(['#f5e6ae','#d0b882','#df985c','#75a057','#b76563','#f1e7c8'])
            d.rectangle((x,y,x+2,y+1),fill=color)
            d.point((x,y),fill='#f2e7c5')
line(d,[(7,20),(12,24),(21,24),(25,21)],'#faf7e3',1)
finish(im,'olivier')
# Eight visibly different crop stages, growing upward from farmland.
for age in range(8):
    im,d=canvas()
    h=4+age*3
    for side in (-1,1):
        tip=(16+side*(4+age),30-h//2)
        line(d,[(16,31),(16,31-h//2),tip],'#447c32',2)
        for i in range(1+age//2):
            x=16+side*(2+i*2);y=29-i*3
            pts=[(x,y),(x+side*4,y-2),(x+side*5,y-5),(x+side,y-4)]
            poly(d,pts,'#4e9a43','#285f30')
            line(d,[(x,y-1),(x+side*3,y-3)],'#87bd58')
    line(d,[(16,31),(15,31-h),(18,28-h)],'#39783a',2)
    if age>=4:
        ell(d,(12,30-h,17,34-h),'#e4d35c','#a5943c')
    if age>=5:
        for x,y in [(9,25),(20,20)][:age-4]:
            poly(d,[(x,y),(x+2,y-2),(x+4,y),(x+3,y+7),(x+1,y+8),(x-1,y+6)],'#579f3f','#26582b')
            line(d,[(x+1,y+1),(x+1,y+6)],'#a3cd68')
    save(im,f'textures/blocks/cucumber_crop_{age}.png')
    js(f'models/block/cucumber_crop_{age}.json',{'parent':'block/cross','textures':{'cross':f'drinkcraft:blocks/cucumber_crop_{age}'}})
js('blockstates/cucumber_crop.json',{'variants':{f'age={i}':{'model':f'drinkcraft:cucumber_crop_{i}'} for i in range(8)}})
# Bartender skin: painted UV regions for a villager head, glazed nose,
# white shirt, burgundy waistcoat and apron with brass buttons.
skin=Image.new('RGBA',(64,64),'#4d3039');d=ImageDraw.Draw(skin)
d.rectangle((0,0,31,19),fill='#af805f')
d.rectangle((8,0,23,7),fill='#5b4034')
d.rectangle((0,8,7,17),fill='#9d6d51')
d.rectangle((8,8,15,17),fill='#caa07a')
d.rectangle((16,8,23,17),fill='#aa7758')
d.rectangle((24,8,31,17),fill='#9c7055')
d.rectangle((9,10,14,10),fill='#654330')
for x in (9,13):
    d.rectangle((x,12,x+1,13),fill='#e8e4d4');d.point((x,12),fill='#45694a')
d.rectangle((11,16,13,16),fill='#7c503e')
d.rectangle((24,0,31,5),fill='#c49a76')
d.rectangle((26,2,27,5),fill='#d3a881')
d.rectangle((16,20,43,37),fill='#e9e2d6')
d.rectangle((22,26,29,37),fill='#783747')
d.rectangle((24,26,27,32),fill='#f5ead8')
d.polygon([(24,27),(27,27),(27,29),(25,28),(24,29)],fill='#402331')
d.rectangle((16,38,43,63),fill='#57323a')
d.rectangle((6,44,13,61),fill='#402932')
d.rectangle((6,45,13,52),fill='#843e4b')
d.rectangle((7,49,12,59),fill='#c6bda8')
d.rectangle((7,50,12,50),fill='#f1eadb')
for y in (46,48):d.point((10,y),fill='#e4b965')
d.rectangle((44,22,63,38),fill='#e0d9ce')
d.rectangle((44,31,63,34),fill='#b78969')
d.rectangle((0,22,15,37),fill='#43333a')
d.rectangle((0,33,15,37),fill='#292329')
save(skin,'textures/entity/bartender.png')
# Distinct gold/brass bar menu plaque, facing the visitor. The sides and
# countertop use the existing casino palette so the new counter fits the room.
im,d=canvas()
d.rectangle((0,0,31,31),fill='#b99242')
d.rectangle((2,2,29,29),fill='#593137')
d.rectangle((3,3,28,28),outline='#be9453')
letters={'B':['110','101','110','101','110'],'A':['010','101','111','101','101'],'R':['110','101','110','101','101']}
for index,char in enumerate('BAR'):
    for y,row in enumerate(letters[char]):
        for x,c in enumerate(row):
            if c=='1':d.rectangle((5+index*8+x*2,4+y*2,6+index*8+x*2,5+y*2),fill='#f5daa0')
# stylized glass and token on plaque
d.rectangle((8,17,14,25),fill='#c5a14f',outline='#eddb9c')
d.rectangle((9,18,13,20),fill='#f5e4bd')
d.rectangle((15,18,17,23),outline='#ebd195')
ell(d,(20,17,26,25),'#e2af55','#fbe4ab')
d.rectangle((23,19,23,23),fill='#a36f35')
save(im,'textures/blocks/bar_counter_menu.png')
def box(lo,hi,texture,south=None):
    return {'from':lo,'to':hi,'faces':{f:{'texture':'#'+(south if f=='south' and south else texture)} for f in ('north','south','west','east','up','down')}}
js('blockstates/bar_counter.json',{'variants':{f'target={f}':{'model':'drinkcraft:bar_counter','y':y} for f,y in [('north',0),('east',90),('south',180),('west',270)]}})
js('models/block/bar_counter.json',{
    'parent':'block/block','ambientocclusion':False,
    'textures':{'wood':'drinkcraft:blocks/casino_wood','gold':'drinkcraft:blocks/casino_gold','dark':'drinkcraft:blocks/casino_dark','menu':'drinkcraft:blocks/bar_counter_menu','particle':'drinkcraft:blocks/casino_wood'},
    'elements':[box([1,0,1],[15,11,15],'wood'),box([0,11,0],[16,13,16],'gold'),box([0,13,0],[16,16,16],'dark'),box([1,2,15],[15,11,16],'gold','menu')]
})
js('models/item/bar_counter.json',{'parent':'drinkcraft:block/bar_counter'})
