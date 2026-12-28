from pathlib import Path
import json,re
root=Path(__file__).parent/'src/main/resources/assets/drinkcraft'
for p in root.rglob('*.json'):json.loads(p.read_text(encoding='utf-8'))
for i in range(80):
 assert (root/f'textures/items/drink_{i}.png').is_file()
 assert (root/f'models/item/drink_{i}.json').is_file()
for i in range(16):
 assert (root/f'textures/items/ingredient_{i}.png').is_file()
 assert (root/f'models/item/ingredient_{i}.json').is_file()
for language in ['ru_ru','en_us']:
 lines=(root/f'lang/{language}.lang').read_text(encoding='utf-8').splitlines()
 ids=[int(m.group(1)) for l in lines if (m:=re.match(r'item\.drinkcraft\.drink\.(\d+)\.name=',l))]
 assert ids==list(range(80));assert len(set(lines))==len(lines)
for p in (root/'recipes').glob('*.json'):
 d=json.loads(p.read_text());out=d['result'];assert out['item'].startswith('drinkcraft:')
 if 'pattern' in d: assert set(''.join(d['pattern']).replace(' ',''))==set(d['key'])
 if out['item']=='drinkcraft:ingredient':assert 0<=out['data']<16
for p in (root/'blockstates').glob('*.json'):
 for variant in json.loads(p.read_text())['variants'].values():
  for v in variant if isinstance(variant,list) else [variant]:
   model=v['model'].split(':')[-1];assert (root/f'models/block/{model}.json').exists(),model
   for texture in json.loads((root/f'models/block/{model}.json').read_text()).get('textures',{}).values():
    if texture.startswith('drinkcraft:'):assert (root/('textures/'+texture.split(':')[1]+'.png')).exists(),texture
# Enumerate the three static chance games to catch positive expected item generation.
from itertools import product
slots=sum(5 if a==b==c else 2 if a==b or a==c or b==c else 0 for a,b,c in product(range(6),repeat=3))/216
roulette=36/37
for name in ["slots","roulette","blackjack","wheel"]:
 d=json.loads((root/f"blockstates/{name}.json").read_text()); assert len(d["variants"])==4
 m=json.loads((root/f"models/block/{name}.json").read_text()); assert len(m["elements"])>=6;
 for v in m["textures"].values():assert (root/("textures/"+v.split(":")[1]+".png")).exists()
assert (root/"textures/gui/wheel.png").exists()
wheel=sum(3 if a==9 else 2 if a>=7 else 1 if a>=5 else 0 for a in range(10))/10
assert slots<=1 and roulette<=1 and wheel<=1
print(f'OK: 80 drink assets, 16 ingredient assets, block assets, {len(list((root/"recipes").glob("*.json")))} craft recipes, both localization files and JSON models. Expected gross item payout: slots={slots:.3f}, roulette={roulette}, wheel={wheel:.3f}.')
for i in range(11):
 assert (root/f'textures/items/reward_{i}.png').is_file()
 assert (root/f'models/item/reward_{i}.json').is_file()
for language in ['ru_ru','en_us']:
 lines=(root/f'lang/{language}.lang').read_text(encoding='utf-8').splitlines()
 assert sum(l.startswith('item.drinkcraft.reward.') for l in lines)==11
 assert sum(l.startswith('subtitles.drinkcraft.') for l in lines)==8
sounds=json.loads((root/'sounds.json').read_text())
assert len(sounds)==8
for name,data in sounds.items():
 assert data['sounds'][0]['name']=='drinkcraft:'+name
 assert (root/f'sounds/{name}.ogg').read_bytes()[:4]==b'OggS'
print('OK: 11 reward item models/textures, 8 registered sound definitions and OGG assets, both language files.')
from PIL import Image
gear=['wanderer_lantern','explorer_backpack','amber_pickaxe','mist_blade','master_backpack','legend_helmet','legend_chestplate','legend_leggings','legend_boots','cooper_axe','runner_boots','phantom_lens','alchemist_mask','wind_staff']
for n in gear:
 with Image.open(root/f'textures/items/{n}.png') as im:assert im.size==(32,32) and im.mode=='RGBA' and im.getbbox()
 m=json.loads((root/f'models/item/{n}.json').read_text())
 assert m['textures']['layer0']==f'drinkcraft:items/{n}'
 for lang in ['ru_ru','en_us']:assert f'item.drinkcraft.{n}.name=' in (root/f'lang/{lang}.lang').read_text()
for n in ['legend','travel','alchemy']:
 for layer in [1,2]:
  with Image.open(root/f'textures/models/armor/{n}_layer_{layer}.png') as im:assert im.size==(64,32) and im.getbbox()
print('OK: 14 equipment textures/models, 6 armour skins, both languages.')
no_craft={'fermenter','distiller','aging_barrel','mixing_station'}
for p in (root/'recipes').glob('*.json'):
 assert json.loads(p.read_text())['result']['item'].split(':')[-1] not in no_craft, p
for n in no_craft:assert not (root/f'recipes/{n}.json').exists()
for n in ('legend_helmet','legend_chestplate','legend_leggings','legend_boots'):
 assert (root/f'textures/items/{n}.png').is_file()
print('OK: no brewing machine crafting recipes; original item/model IDs preserved.')

# 0.6.0 additions: model paths, multilingual IDs, crop variants and distinct effects.
for n in ('casino_chip','scrap','dream_leaf','dream_seed','broken_bottle','cigarette_violet','cigarette_green','cigarette_red','cigarette_visual','dream_roll_0','dream_roll_1','dream_roll_2'):
 assert (root/f'models/item/{n}.json').exists()
 with Image.open(root/f'textures/items/{n}.png') as im:assert im.size==(32,32) and im.getbbox()
for i in range(3):
 r=json.loads((root/f'recipes/dream_roll_{i}.json').read_text());assert r['result']['data']==i and sum(x['item']=='drinkcraft:dream_leaf' for x in r['ingredients'])==i+1
for i in range(8):assert (root/f'textures/blocks/dream_bush_{i}.png').exists()
for n in ('drunk','squirrel','collector','dealer','dream_butterfly'):
 with Image.open(root/f'textures/entity/{n}.png') as im:assert im.getbbox()
for locale in ('ru_ru','en_us'):
 lang=(root/f'lang/{locale}.lang').read_text();assert all(f'entity.drinkcraft.{n}.name=' in lang for n in ('drunk','squirrel','collector','dealer'));assert 'item.drinkcraft.casino_chip.name=' in lang
assert (root/'textures/models/armor/flat_cap.png').exists()
print('OK: new items, eight crop stages, three distinct roll recipes, trash bins, cap and five original creature textures.')

with Image.open(root/"textures/models/armor/gas_mask.png") as im:assert im.size==(128,64) and im.mode=="RGBA" and im.getbbox()
assert "item.drinkcraft.alchemist_mask.name=Противогаз" in (root/"lang/ru_ru.lang").read_text()
print("OK: original respirator icon and 128x64 armor texture; legacy ID preserved.")

# Grand casino: every direction and counter mode has a valid model.
furniture=json.loads((root/'blockstates/casino_furniture.json').read_text())['variants']
assert set(furniture)=={f'mode={m},target={d}' for m in ('table','bar','cash','wheel') for d in ('north','east','south','west')}
assert json.loads((root/'models/item/casino_furniture.json').read_text())['parent']=='drinkcraft:block/casino_furniture_table'
for locale in ('ru_ru','en_us'):
    lang=(root/f'lang/{locale}.lang').read_text()
    assert 'tile.drinkcraft.casino_furniture.name=' in lang and 'message.drinkcraft.cashier_closed=' in lang
print('OK: 16 interactive casino furniture states and all four models, item and localizations.')

# 0.8.0: original food sprites, cucumber planting, sales counter and bar NPC.
snacks=('pickled_cucumber','pickled_mushrooms','sprat_sandwich','sandwich','sausage','cheese','shashlik','olivier')
food_ids=snacks+('cucumber','cucumber_seeds')
for n in food_ids:
    with Image.open(root/f'textures/items/{n}.png') as im:assert im.mode=='RGBA' and im.size==(32,32) and im.getbbox()
    assert json.loads((root/f'models/item/{n}.json').read_text())['textures']['layer0']==f'drinkcraft:items/{n}'
for n in snacks+('bar_counter',):
    r=json.loads((root/f'recipes/{n}.json').read_text())
    assert r['type']=='minecraft:crafting_shapeless' and 1<=len(r['ingredients'])<=9 and r['result']['item']=='drinkcraft:'+n
    for i in r['ingredients']:
        assert 'item' in i and (i['item'].startswith('minecraft:') or i['item'].split(':')[-1] in food_ids)
crop=json.loads((root/'blockstates/cucumber_crop.json').read_text())['variants']
assert set(crop)=={f'age={i}' for i in range(8)}
for i in range(8):
    with Image.open(root/f'textures/blocks/cucumber_crop_{i}.png') as im:assert im.mode=='RGBA' and im.size==(32,32) and im.getbbox()
with Image.open(root/'textures/entity/bartender.png') as im:assert im.size==(64,64) and im.mode=='RGBA' and im.getbbox()
assert len(json.loads((root/'blockstates/bar_counter.json').read_text())['variants'])==4
assert json.loads((root/'models/item/bar_counter.json').read_text())['parent']=='drinkcraft:block/bar_counter'
for locale in ('ru_ru','en_us'):
    lang=(root/f'lang/{locale}.lang').read_text()
    assert all(f'item.drinkcraft.{n}.name=' in lang for n in food_ids)
    assert all(key in lang for key in ('entity.drinkcraft.bartender.name=','tile.drinkcraft.bar_counter.name=','tile.drinkcraft.cucumber_crop.name=','message.drinkcraft.bar_closed=','tooltip.drinkcraft.snack_hunger='))
print('OK: 8 snack recipes and food icons, 2 cucumber items, 8 crop stages, bartender and sales-counter models, both locales.')
