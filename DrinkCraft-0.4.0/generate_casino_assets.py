"""Original hand-shaped pixel textures and low-poly 3D models for the casino."""
from PIL import Image,ImageDraw
from pathlib import Path
import json,random,math
root=Path(__file__).parent/'src/main/resources/assets/drinkcraft'
tex=root/'textures/blocks';tex.mkdir(exist_ok=True,parents=True)
random.seed(8472)
def wood(name,base,edge):
 im=Image.new('RGB',(32,32),base);d=ImageDraw.Draw(im)
 for y in range(32):
  for x in range(32):
   if random.random()<.30:d.point((x,y),fill=tuple(max(0,min(255,c+random.randint(-13,10))) for c in base))
 for y in [0,7,15,23,31]:d.line((0,y,31,y),fill=edge)
 im.save(tex/(name+'.png'))
def flat(name,base,edge,highlight):
 im=Image.new('RGB',(32,32),base);d=ImageDraw.Draw(im);d.rectangle((0,0,31,31),outline=edge,width=2);d.line((2,2,29,2),fill=highlight,width=1);im.save(tex/(name+'.png'))
wood('casino_wood',(84,46,30),(48,27,22)); flat('casino_gold','#bc8b40','#694b27','#f5d894');flat('casino_red','#76303e','#40232c','#a65d60');flat('casino_dark','#223b37','#122321','#3c5a50');flat('casino_felt','#326849','#264733','#4a8f60')
# slot screen, decorative (actual results are rendered inside the GUI)
im=Image.new('RGB',(32,32),'#2b1d1b');d=ImageDraw.Draw(im);d.rounded_rectangle((1,1,30,30),radius=3,fill='#562a35',outline='#e3b45e',width=2);d.rectangle((4,4,27,9),fill='#1d3331',outline='#e2bc73');d.rectangle((6,6,9,7),fill='#fbda7b');d.rectangle((13,6,18,7),fill='#fbda7b');d.rectangle((22,6,25,7),fill='#fbda7b');
for i in range(3):
 x=4+i*8;d.rectangle((x,12,x+7,22),fill='#eeddb5',outline='#6b4d39');d.polygon([(x+3,14),(x+6,17),(x+3,20),(x+1,17)],fill=['#c64848','#4dbb83','#4d93bd'][i])
d.rectangle((9,25,22,27),fill='#d39c4e');im.save(tex/'casino_slot_front.png')
# roulette top texture
im=Image.new('RGB',(32,32),'#28704e');d=ImageDraw.Draw(im);d.rectangle((0,0,31,31),outline='#a47842',width=2);d.ellipse((2,2,23,23),fill='#37271d',outline='#f1c677',width=2)
for i in range(12):d.pieslice((5,5,20,20),i*30,(i+1)*30,fill='#a03c44' if i%2 else '#202930',outline='#725332')
d.ellipse((10,10,15,15),fill='#c9974d');d.rectangle((24,3,29,24),fill='#214d39',outline='#e4c474');
for y in range(5,24,3):d.line((25,y,28,y),fill='#ddb86d')
d.rectangle((5,25,28,29),outline='#e1b977');im.save(tex/'casino_roulette_top.png')
im=Image.new('RGB',(32,32),'#2c6547');d=ImageDraw.Draw(im);d.rectangle((0,0,31,31),outline='#b98e54',width=2);d.arc((3,4,28,27),5,175,fill='#e8ca85',width=2);d.rounded_rectangle((10,7,17,18),radius=1,fill='#e7e2ca',outline='#423735');d.rounded_rectangle((17,10,24,21),radius=1,fill='#f3e8cd',outline='#423735');d.polygon([(12,13),(14,11),(16,13),(14,15)],fill='#b84240');d.rectangle((19,14,21,16),fill='#263e39');im.save(tex/'casino_blackjack_top.png')
im=Image.new('RGB',(32,32),'#352820');d=ImageDraw.Draw(im);d.ellipse((1,1,30,30),fill='#533c2a',outline='#e6ba64',width=2)
for i in range(10):d.pieslice((4,4,27,27),-108+i*36,-72+i*36,fill=['#963a48']*5 and (['#963a48']*5+['#5d8195']*2+['#438d6b']*2+['#e4bc61'])[i],outline='#2b2926')
d.ellipse((12,12,19,19),fill='#d2a054',outline='#f7d88e');im.save(tex/'casino_wheel_front.png')
# A box can specify individual face textures, with explicit UV mapping onto each face.
faces=['north','south','west','east','up','down']
def box(a,b,base,**custom):
 return {'from':a,'to':b,'faces':{f:{'texture':'#'+custom.get(f,base),'uv':[0,0,16,16]} for f in faces}}
common={'wood':'drinkcraft:blocks/casino_wood','gold':'drinkcraft:blocks/casino_gold','red':'drinkcraft:blocks/casino_red','dark':'drinkcraft:blocks/casino_dark','felt':'drinkcraft:blocks/casino_felt','slot':'drinkcraft:blocks/casino_slot_front','roulette':'drinkcraft:blocks/casino_roulette_top','blackjack':'drinkcraft:blocks/casino_blackjack_top','wheel':'drinkcraft:blocks/casino_wheel_front','particle':'drinkcraft:blocks/casino_wood'}
slots=[box([2,0,3],[14,2,14],'wood'),box([3,2,4],[13,7,13],'red'),box([2,7,3],[14,15,14],'wood',north='slot'),box([2,15,3],[14,16,14],'gold'),box([2,6,3],[14,7,14],'gold'),box([13,5,7],[15,11,8],'gold'),box([14,11,6],[16,13,9],'red'),box([4,3,2],[8,5,4],'dark')]
legs=[box([x,0,z],[x+2,9,z+2],'wood') for x in [2,12] for z in [2,12]]
table=legs+[box([0,8,0],[16,10,16],'wood'),box([0,10,0],[16,11,16],'gold')]
roulette=table+[box([1,11,1],[15,12,15],'felt',up='roulette')]
blackjack=table+[box([1,11,1],[15,12,15],'felt',up='blackjack')]
wheel=[box([2,0,3],[14,2,14],'wood'),box([6,2,7],[10,6,11],'gold'),box([2,5,6],[14,16,10],'wood',north='wheel',south='wheel'),box([1,7,7],[2,14,9],'gold'),box([14,7,7],[15,14,9],'gold'),box([7,14,5],[9,16,6],'gold')]
for name,elems in [('slots',slots),('roulette',roulette),('blackjack',blackjack),('wheel',wheel)]:
 (root/f'models/block/{name}.json').write_text(json.dumps({'parent':'block/block','ambientocclusion':False,'textures':common,'elements':elems},indent=2))
 (root/f'blockstates/{name}.json').write_text(json.dumps({'variants':{f'facing={face}':{'model':'drinkcraft:'+name,**({'y':rot} if rot else {})} for face,rot in [('north',0),('east',90),('south',180),('west',270)]}},indent=2))
# Wheel GUI texture; result pointer itself is drawn client-side.
p=root/'textures/gui';p.mkdir(exist_ok=True)
im=Image.new('RGBA',(128,128));d=ImageDraw.Draw(im);d.ellipse((1,1,126,126),fill='#3a261c',outline='#e3bd75',width=3);d.ellipse((7,7,120,120),fill='#be9653');colors=['#6c3640']*5+['#4c746d']*2+['#36764d']*2+['#c68d34']
for i,c in enumerate(colors):
 a=-108+i*36;d.pieslice((10,10,117,117),a,a+36,fill=c,outline='#b99860',width=1);theta=math.radians(-90+i*36);x=64+39*math.cos(theta);y=64+39*math.sin(theta);d.text((x,y),str(i+1),fill='#fff0bb',anchor='mm')
d.ellipse((47,47,80,80),fill='#38291f',outline='#efca80',width=2);d.ellipse((55,55,72,72),fill='#c18d40',outline='#f4d396',width=2);im.save(p/'wheel.png')
