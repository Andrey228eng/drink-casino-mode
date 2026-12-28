"""Original 32-pixel item icons and 64x32 worn armour textures for DrinkCraft 0.4.0."""
from pathlib import Path
from PIL import Image, ImageDraw
import json
root=Path(__file__).parent/'src/main/resources/assets/drinkcraft'
items=root/'textures/items'; models=root/'models/item'; armor=root/'textures/models/armor'
armor.mkdir(parents=True,exist_ok=True)
OUT='#18252b'; NAVY='#263b48'; STEEL='#416271'; LIT='#7093a0'; WHITE='#b4d2cc'; GOLD='#b78d42'; GOLDHI='#f2d587'; GOLDLO='#745429'; TEAL='#36b2a1'; GLOW='#b4ffe1'; DARK='#102d33'; LEATHER='#523d30'; TAN='#885b38'; BRIGHT='#c58a56'; PURPLE='#8a6fc4'
def make(name,drawfn,hand=False):
 im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im);drawfn(d)
 im.save(items/f'{name}.png')
 (models/f'{name}.json').write_text(json.dumps({'parent':'item/handheld' if hand else 'item/generated','textures':{'layer0':'drinkcraft:items/'+name}},indent=2)+'\n')
def poly(d,pts,fill,edge=OUT):d.polygon(pts,fill=fill,outline=edge)
def box(d,coords,fill,edge=OUT):d.rectangle(coords,fill=fill,outline=edge)
def gem(d,x,y,c=TEAL):
 poly(d,[(x,y-3),(x+3,y),(x,y+3),(x-3,y)],c);d.point((x-1,y-1),fill=GLOW);d.point((x,y-2),fill=WHITE)
def bag(d,big=False):
 # 3D seam, loop, shoulder straps and layered pockets
 box(d,(11,2,20,7),GOLDLO);box(d,(13,3,18,6),NAVY);d.line((14,3,17,3),fill=GOLDHI)
 poly(d,[(5,10),(7,6),(23,6),(27,11),(27,27),(24,30),(7,30),(4,26),(4,12)],NAVY if big else LEATHER)
 poly(d,[(7,8),(23,8),(26,12),(24,16),(7,16),(5,12)],STEEL if big else TAN)
 d.line((8,9,22,9),fill=LIT if big else BRIGHT,width=2)
 box(d,(3,14,7,26),GOLDLO if big else TAN);box(d,(24,14,28,26),GOLDLO if big else TAN)
 d.line((5,16,5,24),fill=GOLDHI if big else BRIGHT);d.line((26,16,26,24),fill=GOLDHI if big else BRIGHT)
 box(d,(8,18,23,27),STEEL if big else TAN)
 box(d,(9,19,22,22),LIT if big else BRIGHT)
 for x in (9,21):
  box(d,(x,10,x+2,24),GOLDLO if big else LEATHER);d.line((x+1,11,x+1,22),fill=GOLDHI if big else BRIGHT)
 box(d,(13,13,18,18),GOLD);box(d,(14,14,17,16),DARK);d.line((14,13,17,13),fill=GOLDHI)
 if big:gem(d,16,24);d.line((8,28,23,28),fill=GOLD)
 else:d.line((11,24,20,24),fill=GOLDHI)
def lantern(d):
 poly(d,[(11,2),(20,2),(22,7),(19,10),(13,10),(10,7)],NAVY);box(d,(13,4,19,7),GOLDHI)
 poly(d,[(9,9),(22,9),(25,13),(23,25),(8,25),(6,13)],GOLDLO)
 box(d,(10,12,21,24),DARK);box(d,(12,13,19,22),TEAL);box(d,(14,14,17,21),GLOW);d.line((15,15,15,20),fill='#faffcd',width=2)
 for x in (8,21):box(d,(x,11,x+2,25),GOLD)
 poly(d,[(8,24),(23,24),(26,27),(23,29),(8,29),(5,27)],STEEL);d.line((8,26,23,26),fill=GOLDHI)
def pick(d):
 poly(d,[(4,27),(7,29),(25,11),(22,8)],LEATHER);d.line((6,26,23,9),fill=BRIGHT,width=2)
 poly(d,[(3,10),(8,5),(16,3),(25,7),(29,13),(28,20),(25,15),(21,11),(14,9),(7,11),(3,15)],GOLDLO)
 poly(d,[(4,10),(9,6),(16,4),(24,8),(28,13),(27,16),(23,11),(16,7),(9,9),(4,12)],GOLD)
 d.line((9,6,16,4,24,8),fill=GOLDHI,width=2);gem(d,22,10)
def sword(d):
 poly(d,[(7,23),(24,4),(29,2),(28,9),(11,27)],NAVY);poly(d,[(9,23),(25,5),(28,3),(27,8),(12,25)],TEAL)
 d.line((11,23,26,6),fill=GLOW,width=2);d.line((15,22,26,10),fill=STEEL)
 poly(d,[(5,19),(8,18),(14,25),(13,28)],GOLD);d.line((7,20,12,25),fill=GOLDHI,width=2)
 poly(d,[(8,25),(10,27),(5,31),(2,29)],LEATHER);d.line((7,26,4,29),fill=BRIGHT);gem(d,11,23)
def axe(d):
 poly(d,[(4,27),(7,30),(25,12),(22,9)],LEATHER);d.line((7,27,23,10),fill=BRIGHT,width=2)
 poly(d,[(12,5),(22,3),(29,8),(29,15),(22,21),(16,17),(17,13),(12,11)],STEEL)
 poly(d,[(12,5),(21,4),(28,8),(28,14),(23,18),(22,13),(20,8)],LIT)
 d.line((23,5,28,9,28,14,24,17),fill=WHITE,width=2);box(d,(18,8,22,13),GOLD);gem(d,21,11)
def helmet(d,mask=False):
 p=PURPLE if mask else TEAL
 poly(d,[(6,7),(10,3),(22,3),(26,7),(28,19),(24,26),(20,26),(18,20),(14,20),(12,26),(7,26),(4,19)],NAVY)
 poly(d,[(8,7),(11,5),(21,5),(24,8),(25,14),(7,14)],STEEL);d.line((11,5,21,5),fill=LIT,width=2)
 box(d,(7,14,24,17),GOLDLO);box(d,(8,15,14,16),p);box(d,(17,15,23,16),p)
 box(d,(14,18,17,24),GOLD)
 d.line((8,20,10,24),fill=LIT,width=2);d.line((23,20,21,24),fill=LIT,width=2);gem(d,16,9,p)
 if mask:
  for x in (8,19):box(d,(x,22,x+4,27),GOLDLO);d.line((x+1,23,x+1,26),fill=GOLDHI)
def chest(d):
 poly(d,[(3,7),(10,3),(13,6),(19,6),(22,3),(29,7),(29,15),(24,16),(24,28),(8,28),(8,16),(3,15)],NAVY)
 poly(d,[(4,8),(10,5),(13,9),(19,9),(22,5),(28,8),(26,13),(21,13),(21,26),(11,26),(11,13),(5,13)],STEEL)
 d.line((5,8,10,6,13,8),fill=GOLDHI,width=2);d.line((19,8,22,6,27,8),fill=GOLDHI,width=2)
 poly(d,[(11,14),(16,17),(21,14),(20,23),(16,25),(12,23)],NAVY);gem(d,16,18)
 d.line((11,26,21,26),fill=GOLD,width=2)
def legs(d):
 poly(d,[(7,4),(24,4),(25,14),(24,29),(17,29),(16,17),(15,29),(7,29),(6,14)],NAVY)
 box(d,(8,6,23,10),GOLD);gem(d,16,8)
 poly(d,[(8,12),(14,12),(15,17),(13,26),(8,26)],STEEL);poly(d,[(17,12),(23,12),(23,26),(18,26),(16,17)],STEEL)
 d.line((9,13,9,25),fill=LIT,width=2);d.line((18,13,18,25),fill=LIT,width=2);d.line((8,26,13,26),fill=TEAL,width=2);d.line((18,26,23,26),fill=TEAL,width=2)
def boots(d,runner=False):
 c=TAN if runner else STEEL
 for x in (3,17):
  poly(d,[(x,5),(x+10,5),(x+11,16),(x+11,23),(x+14,25),(x+14,28),(x,28),(x-1,24)],NAVY)
  box(d,(x+1,7,x+9,17),c);d.line((x+2,8,x+8,8),fill=GOLDHI,width=2)
  box(d,(x+1,11,x+9,13),GOLDLO);gem(d,x+5,16,TEAL)
  poly(d,[(x+1,20),(x+10,20),(x+13,25),(x+13,26),(x+1,26)],c)
  d.line((x+1,27,x+13,27),fill=GOLDHI)
  if runner:d.line((x+2,18,x+7,15),fill=GLOW,width=2)
def lens(d):
 poly(d,[(3,7),(9,3),(21,3),(27,8),(28,18),(22,25),(11,25),(4,19)],GOLDLO)
 poly(d,[(6,8),(11,5),(20,5),(25,9),(25,17),(21,22),(11,22),(6,18)],PURPLE)
 poly(d,[(9,10),(16,6),(23,10),(20,20),(12,20)],'#4d3e80');gem(d,16,14,PURPLE)
 d.line((9,8,13,6),fill=WHITE,width=2);poly(d,[(21,23),(24,21),(30,28),(28,31)],GOLD)
def staff(d):
 poly(d,[(3,29),(6,31),(25,12),(23,9)],NAVY);d.line((6,28,23,11),fill=GOLDHI,width=2)
 poly(d,[(21,12),(15,9),(15,4),(21,1),(28,4),(30,11),(26,17),(21,17)],GOLDLO)
 poly(d,[(18,6),(23,3),(28,7),(27,12),(22,14),(18,11)],TEAL)
 d.line((19,6,26,6,27,9),fill=GLOW,width=2);d.ellipse((21,7,25,11),fill=GLOW);d.arc((16,1,29,14),220,330,fill=GOLDHI,width=2)
make('wanderer_lantern',lantern);make('explorer_backpack',bag);make('master_backpack',lambda d:bag(d,True))
make('amber_pickaxe',pick,True);make('mist_blade',sword,True);make('cooper_axe',axe,True)
make('legend_helmet',helmet);make('legend_chestplate',chest);make('legend_leggings',legs);make('legend_boots',boots)
make('runner_boots',lambda d:boots(d,True));make('phantom_lens',lens);make('alchemist_mask',lambda d:helmet(d,True));make('wind_staff',staff,True)
# Minecraft humanoid model UV atlases: separately shaded faces for each cuboid.
def atlas(name,base,shade,light,accent):
 for layer in (1,2):
  im=Image.new('RGBA',(64,32));d=ImageDraw.Draw(im)
  def cuboid(u,v,w,h,depth):
   # top/bottom then left/front/right/back; outlines always within islands
   for x,y,a,b,c in [(u+depth,v,w,depth,light),(u+depth+w,v,w,depth,shade),(u,v+depth,depth,h,shade),(u+depth,v+depth,w,h,base),(u+depth+w,v+depth,depth,h,shade),(u+2*depth+w,v+depth,w,h,base)]:
    d.rectangle((x,y,x+a-1,y+b-1),fill=c)
    d.line((x,y,x+a-1,y),fill=light)
    d.line((x,y+b-1,x+a-1,y+b-1),fill=GOLDLO)
    if a>2 and b>4:d.line((x+1,y+1,x+1,y+b-2),fill=shade)
  if layer==1:
   # head, torso, arms, boots. Cut the visor face on the head, not the entire model.
   cuboid(0,0,8,8,8)
   d.rectangle((9,12,14,13),fill=DARK);d.point((10,12),fill=accent);d.point((13,12),fill=accent)
   d.line((8,11,15,11),fill=GOLDHI);d.line((11,8,12,8),fill=accent);d.line((11,14,12,15),fill=GOLD)
   cuboid(16,16,8,12,4);cuboid(40,16,4,12,4);cuboid(0,16,4,12,4)
   d.line((21,23,23,25,26,23),fill=GOLDHI);d.rectangle((23,24,24,26),fill=accent)
   for x in (4,44):d.line((x,21,x+3,21),fill=GOLDHI);d.line((x,29,x+3,29),fill=accent)
  else:
   cuboid(16,16,8,12,4);cuboid(0,16,4,12,4)
   d.line((20,21,27,21),fill=GOLDHI);d.rectangle((23,21,24,22),fill=accent)
   d.line((4,26,7,26),fill=accent);d.line((4,28,7,28),fill=GOLDHI)
  im.save(armor/f'{name}_layer_{layer}.png')
atlas('legend',STEEL,NAVY,LIT,TEAL)
atlas('travel',TAN,LEATHER,BRIGHT,GLOW)
atlas('alchemy', '#65537e','#372a50','#a88ec0',PURPLE)

# Keep the achievement suit in its streetwear variant after asset regeneration.
import runpy
runpy.run_path(str(Path(__file__).with_name('generate_outfit_assets.py')))

# Keep the original respirator icon/model texture when regenerating equipment.
from generate_gasmask_assets import generate as generate_gas_mask
generate_gas_mask()
