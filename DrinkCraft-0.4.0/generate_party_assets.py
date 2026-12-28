"""Original pixel-art assets for the 0.6.0 update; no external game or TV assets."""
from pathlib import Path
from PIL import Image,ImageDraw
import json,random
R=Path(__file__).parent/'src/main/resources/assets/drinkcraft'
T=R/'textures'
for sub in ['items','blocks','entity','models/armor']:(T/sub).mkdir(parents=True,exist_ok=True)
def js(path,obj):
 p=R/path;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n')
def icon(name,draw,size=32):
 im=Image.new('RGBA',(size,size));draw(ImageDraw.Draw(im));im.save(T/'items'/f'{name}.png')
def model(name,texture=None):js(f'models/item/{name}.json',{'parent':'item/generated','textures':{'layer0':'drinkcraft:items/'+(texture or name)}})
def polygon(d,pts,fill,outline='#342e32'):d.polygon(pts,fill=fill,outline=outline)
def chip(d):
 d.ellipse((2,6,29,25),fill='#752730',outline='#2b2023');d.ellipse((2,3,29,22),fill='#bf4e54',outline='#47262f',width=2);d.ellipse((8,7,23,19),fill='#ece0b9',outline='#735c50');d.ellipse((12,8,19,17),fill='#d39a45');
 for x,y in [(4,9),(8,4),(22,4),(27,9),(5,18),(22,20)]:d.rectangle((x,y,x+2,y+2),fill='#f8ecc4')
def scrap(d):
 polygon(d,[(5,10),(10,4),(19,7),(27,12),(25,26),(8,28),(3,21)],'#a5a18e');polygon(d,[(5,10),(11,12),(16,7),(20,16),(26,12),(23,25),(8,25)],'#6e716a');d.line((8,13,16,19,22,17),fill='#d3c7ac',width=3);d.rectangle((10,20,13,23),fill='#b27843')
def leaf(d):
 polygon(d,[(4,27),(8,16),(5,9),(13,11),(16,3),(20,10),(27,7),(25,17),(17,23),(14,27)],'#62a65c','#264b3c');d.line((6,27,17,17,22,12),fill='#c5e0a1',width=2);d.line((15,18,11,13),fill='#a3d08b');d.line((17,17,19,9),fill='#bace9a')
def seed(d):
 for x,y in [(7,9),(18,6),(15,19),(23,17),(5,22)]:
  d.ellipse((x,y,x+7,y+6),fill='#8a694e',outline='#403c30');d.point((x+2,y+1),fill='#e8cc92')
def bottle(d):
 polygon(d,[(3,25),(9,17),(15,13),(15,5),(21,3),(23,8),(20,13),(29,15),(24,17),(27,21),(18,22),(11,29)],'#5a927d','#244b43');d.line((7,25,11,20,18,16,19,7),fill='#b7edd5',width=2);d.line((10,29,18,22,24,21),fill='#34725b',width=2);d.line((20,13,24,15,20,17),fill='#e1f4e3')
def pack(d,color):
 polygon(d,[(7,4),(23,4),(27,9),(26,29),(6,29),(5,8)],'#ebe7d8');polygon(d,[(5,11),(24,11),(26,9),(26,28),(6,28)],color);d.rectangle((8,15,22,22),fill='#e9e3ce');d.line((10,17,20,17),fill='#55575b',width=2);d.line((10,20,16,20),fill='#777572');d.line((7,7,23,7),fill='#ada99b',width=2);d.line((22,12,22,27),fill='#9d9a89')
def roll(d,color,plain=False):
 polygon(d,[(4,23),(8,16),(25,4),(29,8),(26,13),(9,27)],'#dfddd2');d.line((8,22,25,8),fill='#fff5e0',width=2);polygon(d,[(4,23),(8,19),(12,23),(9,28)],'#b88852');d.line((24,6,28,8),fill=color,width=3);d.point((27,8),fill='#ffc079')
for n,fun in [('casino_chip',chip),('scrap',scrap),('dream_leaf',leaf),('dream_seed',seed),('broken_bottle',bottle)]:icon(n,fun);model(n)
for i,(n,c) in enumerate([('violet','#8150a0'),('green','#447a52'),('red','#aa4b48')]):
 icon('cigarette_'+n,lambda d,c=c:pack(d,c));model('cigarette_'+n);icon('dream_roll_'+str(i),lambda d,c=c:roll(d,c));model('dream_roll_'+str(i))
icon('cigarette_visual',lambda d:roll(d,'#d05d36',True));model('cigarette_visual')
# Flat cap inventory silhouette, beige-grey textile and forward visor.
def cap(d):
 polygon(d,[(2,17),(4,11),(10,7),(17,5),(23,6),(27,10),(28,15),(25,19),(8,20),(3,18)],'#716b63');polygon(d,[(4,15),(7,10),(14,6),(21,7),(26,10),(27,14),(22,17),(7,18)],'#b3a99b');d.line((7,12,14,8,19,15),fill='#d9d0c0',width=1);d.line((19,7,20,15,26,13),fill='#92877a');d.line((5,16,16,16,25,15),fill='#8b8176',width=2);polygon(d,[(17,17),(27,14),(30,17),(26,21),(18,21),(12,20)],'#897e72');d.line((19,18,28,17),fill='#b1a596',width=1);d.point((17,6),fill='#e4ddcf')
icon('legend_helmet',cap)
# Dedicated cap model uses a woven textile palette, independent of legacy armor UV.
im=Image.new('RGBA',(64,64));d=ImageDraw.Draw(im);rng=random.Random(44)
for y in range(64):
 for x in range(64):
  n=rng.randrange(-7,8);base=172 if y<26 else 143 if y<36 else 150;d.point((x,y),fill=(base+n,base-7+n,base-16+n,255))
for x in [9,20,29]:d.line((x,14,x,25),fill='#93897c')
im.save(T/'models/armor/flat_cap.png')
# Bush growth stages, crossed cutout plants. Fresh stage extends outward as it grows.
for age in range(8):
 im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im);height=3+age*12//7;d.line((8,15,8,15-height),fill='#4c6b36',width=2)
 for i in range(1+age//2):
  y=13-i*3;x=8;w=min(7,2+age//2+i%2)
  if y<15-height-1:break
  d.polygon([(x,y),(x-w,y-1),(x-w,y-3),(x-2,y-2),(x,y+1)],fill='#397b48');d.line((x-1,y,x-w+1,y-2),fill='#8bbf64');d.polygon([(x,y),(x+w-1,y-2),(x+w-1,y-4),(x+2,y-3),(x,y+1)],fill='#529e54')
 if age>=6:
  d.point((7,3),fill='#d5bcf4');d.point((5,5),fill='#ad80d6');d.point((11,5),fill='#d5bcf4')
 im.save(T/'blocks'/f'dream_bush_{age}.png');js(f'models/block/dream_bush_{age}.json',{'parent':'block/cross','textures':{'cross':f'drinkcraft:blocks/dream_bush_{age}'}})
js('blockstates/dream_bush.json',{'variants':{f'age={age}':{'model':f'drinkcraft:dream_bush_{age}'} for age in range(8)}})
# Metal waste bin cube (different lids for full and empty). Original textures.
for name,base,top in [('trash_bin_side','#63716c',False),('trash_bin_top','#59665d',True),('trash_bin_full','#5e6860',True)]:
 im=Image.new('RGB',(16,16),base);d=ImageDraw.Draw(im);d.rectangle((0,0,15,15),outline='#343d3a');d.rectangle((1,1,14,14),outline='#89938b')
 if top:
  d.rectangle((3,3,12,12),fill='#323935');d.rectangle((5,5,10,10),fill='#737a70')
  if name.endswith('full'):d.rectangle((3,4,8,8),fill='#d4c7ac');d.rectangle((7,6,12,11),fill='#936b4b')
 else:
  for x in (3,6,9,12):d.line((x,3,x,13),fill='#49554e');d.line((x+1,3,x+1,13),fill='#89968d')
 im.save(T/'blocks'/f'{name}.png')
for full in (False,True):
 name='trash_bin_full' if full else 'trash_bin';js(f'models/block/{name}.json',{'parent':'block/cube_bottom_top','textures':{'side':'drinkcraft:blocks/trash_bin_side','bottom':'drinkcraft:blocks/trash_bin_side','top':'drinkcraft:blocks/'+('trash_bin_full' if full else 'trash_bin_top')}})
js('blockstates/trash_bin.json',{'variants':{'full=false':{'model':'drinkcraft:trash_bin'},'full=true':{'model':'drinkcraft:trash_bin_full'}}});js('models/item/trash_bin.json',{'parent':'drinkcraft:block/trash_bin'})
# Original 64x64 zombie humanoid: weathered face, light tank top, dark track pants.
im=Image.new('RGBA',(64,64));d=ImageDraw.Draw(im)
d.rectangle((0,0,31,15),fill='#c39a79');d.rectangle((0,0,31,6),fill='#5e493d');d.rectangle((0,8,31,9),fill='#685045');d.rectangle((8,10,15,15),fill='#c59c80');d.rectangle((9,10,10,11),fill='#4f3c35');d.rectangle((13,10,14,11),fill='#4f3c35');d.rectangle((9,13,14,15),fill='#796052');d.rectangle((11,13,12,13),fill='#4e3933');d.rectangle((8,10,10,10),fill='#a75956');d.rectangle((13,10,15,10),fill='#a75956')
for box in [(40,16,55,31),(32,48,47,63)]:d.rectangle(box,fill='#bc926f');d.rectangle((box[0],box[1],box[2],box[1]+4),fill='#d1a283')
d.rectangle((16,16,39,31),fill='#e5ded2');d.rectangle((22,20,25,22),fill='#c39a79');d.line((20,23,20,31),fill='#a9a69d');d.line((27,23,27,31),fill='#b3ae9f');d.rectangle((20,29,27,31),fill='#c9c4b8')
for x,y in [(0,16),(16,48)]:
 d.rectangle((x,y,x+15,y+15),fill='#28384e');d.rectangle((x,y+13,x+15,y+15),fill='#534335');
 for a in range(3):d.line((x+a,y+5,x+a,y+13),fill='#ebe8df');d.line((x+8+a,y+5,x+8+a,y+13),fill='#ebe8df')
im.save(T/'entity/drunk.png')
# Squirrel UV with russet fur, beige muzzle, dark eyes and fluffy shaded tail.
im=Image.new('RGBA',(64,32));d=ImageDraw.Draw(im);rng=random.Random(22)
for y in range(32):
 for x in range(64):
  n=rng.randrange(-9,10);d.point((x,y),fill=(max(0,177+n),95+n,48+n,255))
d.rectangle((8,8,12,12),fill='#efce9e');d.rectangle((30,4,33,7),fill='#e7b781');d.point((30,5),fill='#211c1a');d.point((33,5),fill='#211c1a');d.point((31,7),fill='#56362b');d.line((0,18,14,18),fill='#e2a76e',width=2);d.line((18,20,31,20),fill='#d9a06a',width=2);im.save(T/'entity/squirrel.png')
# Distinct village merchant clothing textures. Standard villager UV layout.
for name,robe,trim in [('collector','#68794b','#a1b47b'),('dealer','#25413c','#d9b469')]:
 im=Image.new('RGBA',(64,64));d=ImageDraw.Draw(im);d.rectangle((0,0,31,19),fill='#bf9775');d.rectangle((8,10,15,19),fill='#cba57f');d.rectangle((9,11,14,11),fill='#674936');d.point((10,12),fill='#326345');d.point((13,12),fill='#326345');d.rectangle((24,0,31,5),fill='#bd977a');d.rectangle((16,20,39,38),fill=robe);d.rectangle((0,20,15,36),fill=robe);d.rectangle((40,20,63,38),fill=robe);d.rectangle((0,38,39,63),fill=robe);d.line((20,24,27,24),fill=trim,width=2);d.line((23,26,23,37),fill=trim,width=1);d.rectangle((20,34,27,35),fill=trim);d.rectangle((0,28,15,30),fill='#564a3e');im.save(T/'entity'/f'{name}.png')
# Original magical butterfly with symmetric iridescent wings.
im=Image.new('RGBA',(24,24));d=ImageDraw.Draw(im)
for side in (-1,1):
 def pts(a):return [(12+side*x,y) for x,y in a]
 polygon(d,pts([(1,12),(3,4),(8,1),(11,3),(10,9),(7,13),(10,15),(8,20),(4,18),(1,14)]),'#7255b0','#432d7a');polygon(d,pts([(2,11),(4,5),(8,3),(9,5),(7,9),(4,12)]),'#cc8fec','#8258b9');polygon(d,pts([(2,14),(6,13),(8,15),(7,18),(4,17)]),'#72e0d1','#467d9a');d.point((12+side*7,6),fill='#fff1bc');d.point((12+side*5,15),fill='#fff1bc')
d.line((12,8,12,16),fill='#f5c780',width=2);d.line((12,9,9,6),fill='#fcdf9a');d.line((12,9,15,6),fill='#fcdf9a');im.save(T/'entity/dream_butterfly.png')
# Fictional game recipes: more Dream Leaves -> longer visual effect.
for i in range(3):js(f'recipes/dream_roll_{i}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':'minecraft:paper'}]+[{'item':'drinkcraft:dream_leaf'}]*(i+1),'result':{'item':'drinkcraft:dream_roll','data':i,'count':1}})
lang={
 'ru_ru':{'item.drinkcraft.casino_chip.name':'Фишка казино','item.drinkcraft.scrap.name':'Мусор','item.drinkcraft.dream_leaf.name':'Лист миражей','item.drinkcraft.dream_seed.name':'Семена куста миражей','item.drinkcraft.broken_bottle.name':'Разбитая бутылка','item.drinkcraft.cigarette_violet.name':'Сигареты «Сирень»','item.drinkcraft.cigarette_green.name':'Сигареты «Мята»','item.drinkcraft.cigarette_red.name':'Сигареты «Багрянец»','item.drinkcraft.cigarette_visual.name':'Сигарета','item.drinkcraft.dream_roll.0.name':'Самокрутка I','item.drinkcraft.dream_roll.1.name':'Самокрутка II','item.drinkcraft.dream_roll.2.name':'Самокрутка III','tile.drinkcraft.dream_bush.name':'Куст миражей','tile.drinkcraft.trash_bin.name':'Мусорка','entity.drinkcraft.drunk.name':'Алкаш','entity.drinkcraft.squirrel.name':'Белка','entity.drinkcraft.collector.name':'Сборщик мусора','entity.drinkcraft.dealer.name':'Крупье'},
 'en_us':{'item.drinkcraft.casino_chip.name':'Casino chip','item.drinkcraft.scrap.name':'Scrap','item.drinkcraft.dream_leaf.name':'Dream leaf','item.drinkcraft.dream_seed.name':'Dream bush seeds','item.drinkcraft.broken_bottle.name':'Broken bottle','item.drinkcraft.cigarette_violet.name':'Lilac cigarettes','item.drinkcraft.cigarette_green.name':'Mint cigarettes','item.drinkcraft.cigarette_red.name':'Crimson cigarettes','item.drinkcraft.cigarette_visual.name':'Cigarette','item.drinkcraft.dream_roll.0.name':'Dream roll I','item.drinkcraft.dream_roll.1.name':'Dream roll II','item.drinkcraft.dream_roll.2.name':'Dream roll III','tile.drinkcraft.dream_bush.name':'Dream bush','tile.drinkcraft.trash_bin.name':'Trash bin','entity.drinkcraft.drunk.name':'Drunk','entity.drinkcraft.squirrel.name':'Squirrel','entity.drinkcraft.collector.name':'Scrap collector','entity.drinkcraft.dealer.name':'Dealer'}}
for locale,values in lang.items():
 p=R/'lang'/f'{locale}.lang';lines=[l for l in p.read_text().splitlines() if l.split('=',1)[0] not in values];p.write_text('\n'.join(lines+['']+[f'{k}={v}' for k,v in values.items()])+'\n')
