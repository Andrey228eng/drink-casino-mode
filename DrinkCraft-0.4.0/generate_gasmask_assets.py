"""Original pixel-art respirator icon and armor UVs; no show artwork or logos."""
from pathlib import Path
from PIL import Image, ImageDraw
ROOT=Path(__file__).parent/'src/main/resources/assets/drinkcraft/textures'

def generate():
    im=Image.new('RGBA',(32,32));d=ImageDraw.Draw(im)
    # Full-face rubber mask, pale blue-gray visor, dual pink cartridges.
    d.polygon([(7,5),(12,2),(20,2),(25,5),(27,13),(25,23),(20,29),(12,29),(7,23),(5,13)],fill='#323a3b',outline='#172225')
    d.polygon([(9,6),(13,4),(20,4),(24,7),(25,15),(21,19),(11,19),(7,15)],fill='#657c80',outline='#1e2b30')
    d.polygon([(10,8),(13,6),(20,6),(22,8),(23,13),(20,16),(12,16),(9,13)],fill='#a5c2c7',outline='#4c6a73')
    d.line((11,8,17,7,14,12),fill='#e8f4ec',width=2);d.line((19,15,22,12),fill='#688e96',width=1)
    d.polygon([(11,17),(21,17),(23,22),(19,27),(13,27),(9,22)],fill='#414d4c',outline='#202b2c')
    d.rectangle((13,20,18,24),fill='#252e30',outline='#87908a');d.line((14,21,17,21),fill='#616f70');d.line((14,23,17,23),fill='#616f70')
    for x in (2,22):
        d.polygon([(x+2,16),(x+6,16),(x+9,19),(x+9,24),(x+6,27),(x+2,27),(x,24),(x,19)],fill='#863e6a',outline='#342736')
        d.polygon([(x+2,17),(x+6,17),(x+8,19),(x+8,23),(x+6,25),(x+2,25),(x+1,23),(x+1,19)],fill='#d780b1',outline='#ae598e');d.line((x+3,18,x+6,18),fill='#f8b4d6');d.line((x+2,24,x+6,24),fill='#b85f94')
        d.rectangle((x+3,20,x+5,22),fill='#e0a1c5')
    im.save(ROOT/'items/alchemist_mask.png')
    # ModelRenderer box UV: top/bottom and strip of side/front/back faces.
    atlas=Image.new('RGBA',(128,64));a=ImageDraw.Draw(atlas)
    def box(u,v,w,h,z,base,front=None,top=None,side=None):
        colors=[side or base,front or base,side or base,base]
        a.rectangle((u+z,v,u+z+w-1,v+z-1),fill=top or base)
        a.rectangle((u+z+w,v,u+z+w+w-1,v+z-1),fill=base)
        x=u
        for width,color in zip((z,w,z,w),colors):
            a.rectangle((x,v+z,x+width-1,v+z+h-1),fill=color);x+=width
    box(0,0,9,2,9,'#292f31',top='#424b48',side='#3a4141')
    box(0,14,8,7,2,'#303a3a',front='#3d4b4c',top='#566261',side='#293235')
    box(31,14,7,4,1,'#7898a0',front='#a3c2c7',top='#c8e3df',side='#5e7d86')
    a.line((32,15,35,15),fill='#e5f3ee');a.point((33,16),fill='#d6e8e4');a.line((32,18,38,18),fill='#658a96')
    box(55,14,4,4,2,'#303737',front='#475252',top='#6c7670',side='#293233')
    box(71,14,2,2,1,'#24292b',front='#1c272a',top='#737e7b',side='#46504e');a.line((72,15,73,15),fill='#909c97')
    box(0,30,4,4,2,'#8e4e74',front='#c778a5',top='#b66b97',side='#744261')
    box(15,30,3,3,1,'#b46494',front='#efabd0',top='#f3bdd9',side='#9b4e7a');a.point((17,32),fill='#fbe0eb')
    box(26,30,4,3,1,'#b46893',front='#d88bb5',top='#e7a5c7',side='#9a557f')
    box(40,30,3,4,1,'#b46893',front='#d88bb5',top='#e7a5c7',side='#9a557f')
    atlas.save(ROOT/'models/armor/gas_mask.png')

if __name__=='__main__':generate()
