"""Original 32x32 inventory icons and wearable outfit UV textures.
The four legacy legend_* IDs are deliberately unchanged for save compatibility.
"""
from pathlib import Path
from PIL import Image,ImageDraw
root=Path(__file__).parent/'src/main/resources/assets/drinkcraft/textures'
O='#272b36';BLUE='#28364d';BHI='#455b79';BD='#16233a';W='#eeeae0';WS='#c7cbd0';WD='#939ba5';TAN='#9a6b45';BROWN='#5f3d29';H='#a78261';HD='#635349';HC='#d0b38b'
def poly(d,coords,fill,outline=O):d.polygon(coords,fill=fill,outline=outline)
def rect(d,coords,fill,outline=None):d.rectangle(coords,fill=fill,outline=outline)
def icon(filename,fn):
 im=Image.new('RGBA',(32,32));fn(ImageDraw.Draw(im));im.save(root/'items'/f'{filename}.png')
def cap(d):
 poly(d,[(4,14),(7,8),(13,5),(21,5),(27,9),(28,15),(25,19),(8,19),(3,17)],HD)
 poly(d,[(5,14),(8,9),(14,7),(23,7),(26,10),(27,14),(24,17),(8,17)],H)
 d.line((8,10,14,8,17,14),fill=HC,width=2);d.line((17,7,17,14,25,11),fill=HD)
 d.line((9,15,17,14,24,16),fill=HC)
 poly(d,[(4,17),(14,15),(27,17),(29,19),(25,21),(9,20)],HD);d.line((7,18,24,19),fill=H,width=2)
 rect(d,(16,6,18,7),HC,HD)
def shirt(d):
 poly(d,[(7,4),(12,4),(13,10),(19,10),(20,4),(25,4),(26,12),(23,15),(24,28),(8,28),(9,15),(6,12)],W)
 d.line((8,5,8,12,10,15,9,26),fill=WS,width=2);d.line((24,5,24,12,22,15,23,26),fill=WD,width=2)
 d.line((12,10,14,12,18,12,20,10),fill=WD);d.line((10,26,22,26),fill=WS)
 d.line((12,16,12,24),fill='#dddcd5');d.line((20,16,20,24),fill='#dddcd5')
def pants(d):
 poly(d,[(7,3),(24,3),(26,12),(25,29),(18,29),(16,16),(14,29),(6,29),(6,12)],BLUE)
 rect(d,(8,4,23,7),BD);d.line((8,7,23,7),fill=BHI)
 d.line((16,8,16,15),fill=BD,width=2)
 for x in (7,9,11):d.line((x,9,x,26),fill=W)
 for x in (20,22,24):d.line((x,9,x,26),fill=W)
 d.line((7,27,13,27),fill=BHI);d.line((18,27,24,27),fill=BHI)
def sandals(d,runner=False):
 for x in (2,17):
  poly(d,[(x+2,5),(x+10,5),(x+11,16),(x+10,21),(x+14,24),(x+14,27),(x,27),(x,23),(x+1,19)],W)
  rect(d,(x+2,6,x+10,8),WS);d.line((x+3,10,x+3,18),fill=WD)
  poly(d,[(x,24),(x+9,21),(x+14,24),(x+14,28),(x,28)],TAN)
  d.line((x+1,27,x+13,27),fill=BROWN,width=2)
  d.line((x+2,18,x+10,23),fill=BROWN,width=3);d.line((x+8,18,x+12,24),fill=BROWN,width=3)
  d.line((x+3,19,x+9,23),fill=H);d.line((x+9,19,x+12,22),fill=H)
  if runner:rect(d,(x+5,18,x+7,20),'#c9a753',O)
icon('legend_helmet',cap);icon('legend_chestplate',shirt);icon('legend_leggings',pants);icon('legend_boots',sandals)
icon('runner_boots',lambda d:sandals(d,True))
armor=root/'models/armor'
# Standard 1.12 Biped UV islands. Transparency on chest arms is deliberate.
def layer1(path,runner=False):
 im=Image.new('RGBA',(64,32));d=ImageDraw.Draw(im)
 # Head/flat cap: top of head and upper face bands, leaving skin visible.
 if not runner:
  rect(d,(8,0,15,7),H);d.line((8,0,15,7),fill=HD);d.line((15,0,8,7),fill=HD)
  d.line((11,0,11,7),fill=HC);d.line((8,3,15,3),fill=HC);rect(d,(11,3,12,4),HC)
  for u in (0,8,16,24):
   rect(d,(u,8,u+7,11),H);d.line((u,8,u+7,8),fill=HC);d.line((u,11,u+7,11),fill=HD)
  rect(d,(8,12,15,12),HD)
  # Torso, with a transparent neck, skinny straps, open arms, shaded sides.
  # Body front at 20,20 and back at 32,20.
  for u in (20,32):
   rect(d,(u,22,u+7,31),W);rect(d,(u,20,u+1,21),W);rect(d,(u+6,20,u+7,21),W)
   d.line((u,23,u,30),fill=WS);d.line((u+7,23,u+7,30),fill=WD)
   d.line((u+1,31,u+6,31),fill=WS)
  for u in (16,28):
   rect(d,(u,23,u+3,31),WS);d.line((u+3,24,u+3,31),fill=WD)
  # Only straps on the top surface of the torso.
  rect(d,(20,16,21,19),WS);rect(d,(26,16,27,19),WS)
 # Leg model boots: socks above open brown sandals, sole and wide crossed straps.
 for u in (0,4,8,12):
  rect(d,(u,26,u+3,30),W);d.line((u,26,u+3,26),fill=WS);d.line((u,29,u+3,29),fill=BROWN)
  d.point((u+1,28),fill=TAN);d.point((u+2,30),fill=TAN)
  rect(d,(u,31,u+3,31),BROWN)
 if runner:
  for u in (4,12):d.point((u+1,29),fill='#dfbd68')
 im.save(path)
def layer2(path):
 im=Image.new('RGBA',(64,32));d=ImageDraw.Draw(im)
 for u,w in ((16,4),(20,8),(28,4),(32,8)):
  rect(d,(u,28,u+w-1,31),BLUE);d.line((u,28,u+w-1,28),fill=BHI);d.line((u,29,u+w-1,29),fill=BD)
 for u in (0,4,8,12):
  rect(d,(u,20,u+3,31),BLUE);d.line((u,20,u+3,20),fill=BHI);d.line((u,31,u+3,31),fill=BD)
 # Three white side stripes on the two leg side UV faces.
 for u in (0,8):
  for a in range(3):d.line((u+a,21,u+a,30),fill=W if a!=1 else WS)
 im.save(path)
layer1(armor/'legend_layer_1.png');layer2(armor/'legend_layer_2.png')
layer1(armor/'travel_layer_1.png',True)
