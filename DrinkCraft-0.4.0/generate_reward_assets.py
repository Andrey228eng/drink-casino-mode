"""Original 16x16 pixel-art award icons for DrinkCraft."""
from pathlib import Path
from PIL import Image, ImageDraw
import json
root=Path(__file__).parent/'src/main/resources/assets/drinkcraft'
# Each character is a color; outlines and highlights are hand-placed per silhouette.
designs=[
("9e572b","cf9253","ffdd8f",["................","................","................","................","....oooooooo....","...obbbbbbho....","..obbhbbbbhbo...","..obbbbbbbbbo...","..obbbbbbbbbo...","...obbbbbbbo....","....oooooooo....","................","................","................","................","................"]),
("9b502d","c68140","ffda84",["................","................","...ooooooo......","...ohhhhhbo.....","...obbbbboooo...","...ohbbbbo..o...","...ohbbbbo..o...","...ohbbbbo.oo...","...ohbbbbooo....","...ohbbbbo......","...obbbbbo......","...ooooooo......","................","................","................","................"]),
("96702b","d6ad46","ffe6a2",["................",".......oo.......","......obbo......",".....obhbbo.....","...oobhhhboo....","..obbbbbbbbbo...","...obhhhhbbo....","....obhbbbo.....","....obbbhbo.....","....obboobo.....","....obo..obo....","....oo....oo....","................","................","................","................"]),
("54626e","a1b4bd","e0f6ff",["................","......oooo......",".....ohbbbo.....",".....obbbbo.....","....oooooooo....","....ohbbbbbo....",".....ohbbbo.....",".....ohbbbo.....",".....ohbbbo.....",".....ohbbbo.....",".....obbbbo.....","......oooo......","................","................","................","................"]),
("8b542a","dfac58","fff2bd",["................","......oooo......",".....obhhbo.....","....oooooooo....","...ohhhhhhhbo...","..ohbbbbbbbbo...","..ohbbohbbbbo...","..ohbbobbbbbo...","..ohbboobbbbo...","..ohbbbbbbbbo...","...obbbbbbbo....","....ooooooo.....","................","................","................","................"]),
("a56a13","f0c349","fff39b",["................","................","..oo...oo...oo..","..obo..obo..obo.","..obboobbooobbo.","..obhhhhhhhhbbo.","..obbhbhbhbhbbo.","...obbbbbbbbbo..","...ohhhhhhhhbo..","...ooooooooooo..","................","................","................","................","................","................"]),
("586e73","a8c8d0","e4ffff",["................","..........ooo...",".........ohhbo..",".........ohhbo..",".........obbo...","........obo.....",".......obo......","......obo.......",".....obo........","....obo.........","...obo..........","..obo...........","..oo............","................","................","................"]),
("365878","7099c5","e5d28d",["................","....obboobbo....","....obboobbo....",".....oboobo.....","......obbo......",".....oooooo.....","....ohhhh hbo...".replace(" ","h"),"...ohbbbbbhbo...","...ohbhohbhbo...","...ohbbbbbhbo...","....ohhhhbo.....",".....ooooo......","................","................","................","................"]),
("4e3772","9f83d6","d9d2ff",["................",".......oo.......","......ohbo......",".....obhhbo.....","....obhhhhbo....","...obhbhbhhbo...","...obhhbhhhbo...","....obhhhhbo....",".....obhhbo.....","......obbo......",".......oo.......","................","................","................","................","................"]),
("305c46","65b98c","d3ffd9",["................",".......oo.......","......ohbo......",".....obhhbo.....","....obhbhhbo....","...obhhbhhhbo...","...obhbobhbbo...","....obhbhhbo....",".....obbbbo.....","......obbo......",".......oo.......","................","................","................","................","................"]),
("9d6319","e9b23c","fff5a2",["................","......oooo......","......ohbo......","......ohbo......",".....oohboo.....","....ohbbbbo.....","....ohhhhbo.....","....ohbhhbo.....","....ohhhhbo.....","....ohbbbbo.....","....obbbbbo.....",".....ooooo......","................","................","................","................"])
]
for i,(outline,base,hi,rows) in enumerate(designs):
 im=Image.new('RGBA',(16,16)); palette={'o':'#'+outline,'b':'#'+base,'h':'#'+hi}
 draw=ImageDraw.Draw(im)
 for y,row in enumerate(rows):
  for x,c in enumerate(row):
   if x<16 and c in palette:draw.point((x,y),fill=palette[c])
 im.save(root/f'textures/items/reward_{i}.png')
 (root/f'models/item/reward_{i}.json').write_text(json.dumps({'parent':'item/generated','textures':{'layer0':f'drinkcraft:items/reward_{i}'}},indent=2)+'\n')
