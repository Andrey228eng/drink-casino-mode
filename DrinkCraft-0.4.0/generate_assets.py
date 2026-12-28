from pathlib import Path
import json,random,colorsys
from PIL import Image,ImageDraw
root=Path(__file__).parent/'src/main/resources/assets/drinkcraft'
for d in ['textures/items','textures/blocks','models/item','models/block','blockstates','recipes','lang']: (root/d).mkdir(parents=True,exist_ok=True)
def js(path,data): (root/path).write_text(json.dumps(data,ensure_ascii=False,indent=2),encoding='utf-8')
def model_item(n,tex=None):js(f'models/item/{n}.json',{'parent':'item/generated','textures':{'layer0':'drinkcraft:items/'+(tex or n)}})
ru=['Брага','Водка','Самогон','Пиво','Медовуха','Вино','Коньяк','Виски','Ром','Текила','Эль','Сидр','Портер','Ликёр','Настойка','Грог','Абсент','Саке','Вермут','Игристое']
en=['Braga','Vodka','Moonshine','Beer','Mead','Wine','Brandy','Whisky','Rum','Tequila','Ale','Cider','Porter','Liqueur','Tincture','Grog','Absinthe','Sake','Vermouth','Sparkling wine']
cr=['Кенгуру','Куриный танец','Крипер-шипун','Безумный бармен','Снежная ночь','Космическая брага','Голос леса','Шахтёрская удача','Ночное эхо','Молния','Радуга','Пьяный телепорт','Вулкан','Ледяное сердце','Золотая лихорадка','Пузырьки','Тень','Драконье пламя','Прыжок веры','Свечение','Сонная сова','Морской бриз','Туман','Дикая вишня','Лунная дорожка','Танец звёзд','Чёрный бархат','Зелёный вихрь','Солнечный луч','Секрет бармена']
ce=['Kangaroo','Chicken dance','Creeper hiss','Mad bartender','Snow night','Cosmic braga','Forest voice','Miner luck','Night echo','Lightning','Rainbow','Tipsy teleport','Volcano','Ice heart','Gold rush','Bubbles','Shadow','Dragon flame','Leap of faith','Glow','Sleepy owl','Sea breeze','Mist','Wild cherry','Moon trail','Star dance','Black velvet','Green vortex','Sunbeam','Bartender secret']
prefix=['Лунный','Медовый','Призрачный','Морозный','Огненный','Эндерский','Звёздный','Драконий','Радужный','Золотой'];ep=['Lunar','Honey','Ghost','Frost','Fire','Ender','Star','Dragon','Rainbow','Golden']
names=ru+cr+[('Древний · ' if j>=20 else '')+prefix[j%10]+' эликсир · '+ru[j%20] for j in range(30)];ens=en+ce+[('Ancient · ' if j>=20 else '')+ep[j%10]+' elixir · '+en[j%20] for j in range(30)];assert len(names)==80
base=[0xc6a14a,0xd3e6ee,0xe4d8b7,0xb67c26,0xecc646,0x842c4d,0xaa5828,0xc17a2b,0x9e5d35,0x91ce78,0xb96c2d,0xaedc67,0x5c3c36,0xbe679a,0x7ab5a0,0x529eba,0x67965b,0xf2e5d0,0x9a6a8b,0xf1d88e]
def rgb(n):return (n>>16,(n>>8)&255,n&255)
def mult(c,k):return tuple(min(255,int(x*k)) for x in c)
for i in range(80):
 c=rgb(base[i if i<20 else (i+5 if i<50 else i+10)%20]);im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im);s=i%4
 if 20<=i<50: # glass cocktail stem
  d.polygon([(3,3),(12,3),(11,8),(9,10),(8,10),(8,13),(11,13),(11,14),(4,14),(4,13),(7,13),(7,10),(5,8)],fill='#303944');d.polygon([(4,4),(11,4),(10,8),(8,9),(6,8)],fill=c);d.line((5,5,6,7),fill=mult(c,1.4));d.point((10,2),fill='#e8a057');d.line((11,1,9,4),fill='#91cf84')
 else:
  x1=4 if s==0 else 3;x2=11 if s==0 else 12;d.rectangle((6,1,9,2),fill='#855839');d.rectangle((6,3,9,5),fill='#344150');d.polygon([(6,5),(9,5),(x2,7),(x2,13),(x2-1,14),(x1+1,14),(x1,13),(x1,7)],fill='#293b45');d.rectangle((x1+1,8,x2-1,13),fill=mult(c,.8));d.rectangle((x1+1,8,x2-1,11),fill=c);d.line((x1+1,7,x1+1,11),fill=mult(c,1.5));d.rectangle((6,9,9,11),fill='#e9cfaa' if i<50 else '#ce9e47');d.point((7,10),fill=mult(c,.5));d.point((8,10),fill=mult(c,.5))
  if i>=50:d.point((12,3),fill='#ffdc78');d.point((13,2),fill='#fff5ca')
 im.save(root/f'textures/items/drink_{i}.png');model_item(f'drink_{i}')
ing=['Янтарное зерно','Лунный сахар','Звёздные дрожжи','Дикий хмель','Синеягода','Печать пивовара','Печать самогонщика','Печать погреба','Печать Нижнего мира','Печать великого бармена','Огненная пыль','Кристалл эха','Сердце дуба','Лунный лёд','Золотой цитрус','Сладкая вишня'];ie=['Amber grain','Moon sugar','Star yeast','Wild hops','Blueberry','Brewer seal','Distiller seal','Cellar seal','Nether seal','Master seal','Fire dust','Echo crystal','Oak heart','Moon ice','Golden citrus','Sweet cherry']
ics=['#e6b24f','#c4e6ed','#ffdf9a','#84ab49','#5878c9','#ad8444','#bcc1c8','#a96b90','#c45542','#efd062','#f2713d','#9969e4','#a67540','#91d6f2','#eac744','#b83753']
for i,col in enumerate(ics):
 im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
 if 5<=i<=9:d.ellipse((2,2,13,13),fill='#413038');d.ellipse((3,3,12,12),fill=col);d.rectangle((6,5,9,10),fill='#f3e5b9');d.point((7,7),fill='#5a4432')
 elif i in [1,11,13]:d.polygon([(7,1),(12,6),(10,13),(5,14),(2,8)],fill='#313b49');d.polygon([(7,2),(11,6),(9,12),(5,12),(3,8)],fill=col);d.line((7,3,5,8),fill='#f9ffff')
 else:
  for x,y in [(4,9),(8,5),(10,10)]:d.ellipse((x-2,y-2,x+2,y+2),fill='#402f36');d.ellipse((x-1,y-2,x+2,y+1),fill=col);d.point((x,y-1),fill='#f4deb2')
 im.save(root/f'textures/items/ingredient_{i}.png');model_item(f'ingredient_{i}')
for n in ['collection','trophy']:
 im=Image.new('RGBA',(16,16));d=ImageDraw.Draw(im)
 if n=='collection':d.rectangle((2,2,13,13),fill='#693c2c');d.rectangle((4,3,12,12),fill='#c19a55');d.rectangle((5,4,11,11),fill='#eadcb5');d.line((8,4,8,11),fill='#956a41');d.line((2,3,2,12),fill='#4c2b21')
 else:d.rectangle((3,2,12,7),fill='#d5a23b');d.rectangle((5,3,10,8),fill='#f6d378');d.rectangle((7,8,8,12),fill='#c18d26');d.rectangle((4,12,11,14),fill='#88623d');d.line((4,3,4,6),fill='#fff1a1')
 im.save(root/f'textures/items/{n}.png');model_item(n)
blocks=['fermenter','distiller','aging_barrel','mixing_station','slots','roulette','blackjack','wheel'];br=['Бродильная бочка','Перегонный аппарат','Бочка выдержки','Барная станция','Игровой автомат','Рулетка','Блэкджек','Колесо удачи'];be=['Fermenter','Distiller','Aging barrel','Mixing station','Slot machine','Roulette','Blackjack','Wheel of fortune']
for i,n in enumerate(blocks):
 random.seed(160+i);c=rgb([0x8c633f,0xa7643f,0x624f3c,0x76513b,0x8b2e3e,0x75452d,0x375d47,0x523c62][i]);im=Image.new('RGB',(16,16));d=ImageDraw.Draw(im)
 for y in range(16):
  for x in range(16):d.point((x,y),fill=mult(c,random.uniform(.75,1.2)))
 d.rectangle((0,0,15,15),outline=mult(c,.48));d.line((1,1,14,1),fill=mult(c,1.4))
 if i<3:
  for x in [3,7,11]:d.line((x,1,x,14),fill=mult(c,.52))
  for y in [4,11]:d.rectangle((0,y,15,y+1),fill='#595760');d.line((1,y,14,y),fill='#9f8c75')
  d.rectangle((6,7,9,9),fill='#dab066')
 elif i==4:
  d.rectangle((2,2,13,9),fill='#292a32',outline='#e3b940');d.rectangle((3,4,12,7),fill='#eee2c2');
  for x in [4,7,10]:d.rectangle((x,5,x+1,6),fill='#b74440')
  d.rectangle((5,11,10,12),fill='#e2b64b')
 elif i in [5,7]:
  d.ellipse((2,2,13,13),fill='#232c36',outline='#dcb44c')
  for angle,col in [(0,'#a2373e'),(90,'#278258'),(180,'#a2373e'),(270,'#334e7a')]:d.pieslice((3,3,12,12),angle,angle+90,fill=col)
  d.ellipse((6,6,9,9),fill='#e7bd60')
 elif i==6:
  d.rectangle((2,2,13,13),fill='#27553d',outline='#d2a74e');d.rectangle((4,4,6,9),fill='#ece2c6');d.rectangle((8,6,10,11),fill='#efe3c4');d.point((5,6),fill='#b43d40');d.point((9,8),fill='#252b30')
 else:d.rectangle((2,2,13,13),fill='#38373d',outline='#b58c53');d.rectangle((4,4,7,11),fill='#d6e0d9');d.rectangle((9,5,11,10),fill='#708594')
 im.save(root/f'textures/blocks/{n}.png')
 texture='drinkcraft:blocks/'+n
 # Custom table silhouettes, full cube stations with details. Model is original and textured on every face.
 if i in [3,5,6]:
  els=[]
  for frm,to in [([0,10,0],[16,16,16]),([1,0,1],[4,10,4]),([12,0,1],[15,10,4]),([1,0,12],[4,10,15]),([12,0,12],[15,10,15])]:els.append({'from':frm,'to':to,'faces':{face:{'texture':'#all'} for face in ['north','south','east','west','up','down']}})
  js(f'models/block/{n}.json',{'parent':'block/block','textures':{'all':texture,'particle':texture},'elements':els})
 else:js(f'models/block/{n}.json',{'parent':'block/cube_all','textures':{'all':texture}})
 js(f'models/item/{n}.json',{'parent':'drinkcraft:block/'+n});js(f'blockstates/{n}.json',{'variants':{'normal':{'model':'drinkcraft:'+n}}})
for lang,nms,ingredients,bs in [('ru_ru',names,ing,br),('en_us',ens,ie,be)]:
 lines=['itemGroup.drinkcraft='+('DrinkCraft — напитки и игры' if lang=='ru_ru' else 'DrinkCraft — Drinks & Games')]
 lines += [f'item.drinkcraft.drink.{i}.name={n}' for i,n in enumerate(nms)]
 lines += [f'item.drinkcraft.ingredient.{i}.name={n}' for i,n in enumerate(ingredients)]
 lines += [f'tile.drinkcraft.{n}.name={bn}' for n,bn in zip(blocks,bs)]
 lines += ['item.drinkcraft.collection.name='+('Энциклопедия напитков' if lang=='ru_ru' else 'Drink encyclopedia'),'item.drinkcraft.trophy.name='+('Кубок легендарного бармена' if lang=='ru_ru' else 'Legendary bartender trophy')]
 (root/f'lang/{lang}.lang').write_text('\n'.join(lines)+'\n',encoding='utf-8')
def ingitem(item,data=None):return {'item':item,**({'data':data} if data is not None else {})}
def recipe(name,pattern,key,result,count=1,data=None):js('recipes/'+name+'.json',{'type':'minecraft:crafting_shaped','pattern':pattern,'key':{k:ingitem(*v) if isinstance(v,tuple) else ingitem(v) for k,v in key.items()},'result':{'item':result,'count':count,**({'data':data} if data is not None else {})}})
D='drinkcraft:';M='minecraft:'
recipe('fermenter',['PPP','PBP','PPP'],{'P':(M+'planks',0),'B':M+'bucket'},D+'fermenter')
recipe('distiller',['IGI','IFI','IRI'],{'I':M+'iron_ingot','G':M+'glass','F':M+'furnace','R':M+'redstone'},D+'distiller')
recipe('aging_barrel',['LLL','LFL','LIL'],{'L':(M+'log',0),'F':D+'fermenter','I':M+'iron_ingot'},D+'aging_barrel')
recipe('mixing_station',['GIG','PCP','IRI'],{'G':M+'glass','I':M+'iron_ingot','P':(M+'planks',0),'C':M+'crafting_table','R':M+'redstone'},D+'mixing_station')
recipe('slots',['GRG','IPI','GIG'],{'G':M+'gold_ingot','R':M+'redstone','I':M+'iron_ingot','P':M+'piston'},D+'slots')
recipe('roulette',['GRG','PCP','IPI'],{'G':M+'gold_ingot','R':M+'redstone','P':(M+'planks',0),'C':M+'compass','I':M+'iron_ingot'},D+'roulette')
recipe('blackjack',['GPG','PCP','IPI'],{'G':M+'gold_ingot','P':(M+'planks',0),'C':M+'paper','I':M+'iron_ingot'},D+'blackjack')
recipe('wheel',['GRG','PDP','IPI'],{'G':M+'gold_ingot','R':M+'redstone','P':(M+'planks',0),'D':M+'diamond','I':M+'iron_ingot'},D+'wheel')
recipe('collection',['PGP','PBP',' P '],{'P':M+'paper','G':M+'gold_ingot','B':M+'book'},D+'collection')
for i,item in {0:'wheat',1:'sugar',2:'glowstone_dust',3:'reeds',4:'dye',10:'blaze_powder',11:'ender_pearl',12:'log',13:'packed_ice',14:'golden_carrot',15:'apple'}.items():
 meta={4:4,12:0}.get(i)
 js(f'recipes/ingredient_{i}.json',{'type':'minecraft:crafting_shapeless','ingredients':[ingitem(M+item,meta),ingitem(M+'redstone')],'result':{'item':D+'ingredient','data':i,'count':3 if i<5 else 2}})
