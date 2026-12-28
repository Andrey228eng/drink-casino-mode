package ru.drinkcraft;
import java.util.*;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

public final class Catalog {
    public static final int COUNT=80;
    public static final String[] INGREDIENTS={"Янтарное зерно","Лунный сахар","Звёздные дрожжи","Дикий хмель","Синеягода","Печать пивовара","Печать самогонщика","Печать погреба","Печать Нижнего мира","Печать великого бармена","Огненная пыль","Кристалл эха","Сердце дуба","Лунный лёд","Золотой цитрус","Сладкая вишня"};
    public static final String[] EN_INGREDIENTS={"Amber grain","Moon sugar","Star yeast","Wild hops","Blueberry","Brewer seal","Distiller seal","Cellar seal","Nether seal","Master seal","Fire dust","Echo crystal","Oak heart","Moon ice","Golden citrus","Sweet cherry"};
    public static final String[] QUALITY={"Испорченный","Обычный","Хороший","Превосходный","Легендарный"};
    public static int safeIngredient(int n){return Math.max(0,Math.min(INGREDIENTS.length-1,n));}
    public static int safe(int n){return Math.max(0,Math.min(COUNT-1,n));}
    public static final String[] EFFECTS={"speed","haste","strength","resistance","regeneration","night_vision","fire_resistance","jump_boost","invisibility","water_breathing","luck","absorption","levitation","slow_falling","health_boost","nausea"};
    public static final class Drink {
        public final int id, machine, alcohol, seconds, effect, amp, group, seal, parent, flavor, ticks, color;
        public final String ru,en;
        Drink(int id,String ru,String en,int machine,int alcohol,int seconds,int effect,int amp,int group,int seal,int parent,int flavor,int ticks,int color){this.id=id;this.ru=ru;this.en=en;this.machine=machine;this.alcohol=alcohol;this.seconds=seconds;this.effect=effect;this.amp=amp;this.group=group;this.seal=seal;this.parent=parent;this.flavor=flavor;this.ticks=ticks;this.color=color;}
        public List<ItemStack> costs(){
            List<ItemStack> list=new ArrayList<>();
            if(machine==3){
                // Game-item recipe: the base drink supplies the bottle; the
                // sugar, flavor and optional seal are consumed exactly once.
                list.add(new ItemStack(DrinkCraft.DRINK,1,parent));
                list.add(new ItemStack(Items.SUGAR));
                list.add(new ItemStack(DrinkCraft.INGREDIENT,1,flavor));
            }else{
                list.add(new ItemStack(Items.GLASS_BOTTLE));
                if(parent>=0)list.add(new ItemStack(DrinkCraft.DRINK,1,parent));
                else {list.add(new ItemStack(DrinkCraft.INGREDIENT,2,0));list.add(new ItemStack(DrinkCraft.INGREDIENT,1,2));}
                list.add(new ItemStack(DrinkCraft.INGREDIENT,1,flavor));
            }
            if(seal>=0)list.add(new ItemStack(DrinkCraft.INGREDIENT,1,seal));
            // Merge duplicate entries to prevent partial consumption when one ingredient occurs twice.
            List<ItemStack> merged=new ArrayList<>();for(ItemStack s:list){boolean found=false;for(ItemStack other:merged)if(ItemStack.areItemsEqual(s,other)){other.grow(s.getCount());found=true;break;}if(!found)merged.add(s.copy());}return merged;
        }
        public Potion potion(){return Potion.REGISTRY.getObject(new ResourceLocation("minecraft",EFFECTS[effect]));}
    }
    public static final Drink[] DRINKS=new Drink[COUNT];
    static {
        // Recipes are deliberately fantastical: collectible materials, not real-world processes.
        String[] ru={"Брага","Водка","Самогон","Пиво","Медовуха","Вино","Коньяк","Виски","Ром","Текила","Эль","Сидр","Портер","Ликёр","Настойка","Грог","Абсент","Саке","Вермут","Игристое"};
        String[] en={"Braga","Vodka","Moonshine","Beer","Mead","Wine","Brandy","Whisky","Rum","Tequila","Ale","Cider","Porter","Liqueur","Tincture","Grog","Absinthe","Sake","Vermouth","Sparkling wine"};
        int[] m={0,1,1,0,0,0,2,2,1,1,0,0,2,3,3,3,1,0,2,2};
        int[] p={-1,0,0,-1,-1,-1,5,3,0,4,-1,-1,3,5,1,8,2,-1,5,5};
        int[] e={0,3,2,1,4,5,3,2,0,7,1,0,11,9,10,6,8,4,5,7};
        int[] alc={15,25,32,10,12,14,24,25,23,26,12,9,16,19,21,18,30,16,17,14};
        int[] colors={0xc6a14a,0xd3e6ee,0xe4d8b7,0xb67c26,0xecc646,0x842c4d,0xaa5828,0xc17a2b,0x9e5d35,0x91ce78,0xb96c2d,0xaedc67,0x5c3c36,0xbe679a,0x7ab5a0,0x529eba,0x67965b,0xf2e5d0,0x9a6a8b,0xf1d88e};
        for(int i=0;i<20;i++)DRINKS[i]=new Drink(i,ru[i],en[i],m[i],alc[i],40+(i%5)*15,e[i],i==2?1:0,i%5,i==1||i==2?6:i==6||i==7?7:i==10||i==12?5:-1,p[i],i%5,300+80*i,colors[i]);
        String[] prefix={"Лунный","Медовый","Призрачный","Морозный","Огненный","Эндерский","Звёздный","Драконий","Радужный","Золотой"};
        String[] ep={"Lunar","Honey","Ghost","Frost","Fire","Ender","Star","Dragon","Rainbow","Golden"};
        String[] cocktails={"Кенгуру","Куриный танец","Крипер-шипун","Безумный бармен","Снежная ночь","Космическая брага","Голос леса","Шахтёрская удача","Ночное эхо","Молния","Радуга","Пьяный телепорт","Вулкан","Ледяное сердце","Золотая лихорадка","Пузырьки","Тень","Драконье пламя","Прыжок веры","Свечение","Сонная сова","Морской бриз","Туман","Дикая вишня","Лунная дорожка","Танец звёзд","Чёрный бархат","Зелёный вихрь","Солнечный луч","Секрет бармена"};
        String[] ce={"Kangaroo","Chicken dance","Creeper hiss","Mad bartender","Snow night","Cosmic braga","Forest voice","Miner luck","Night echo","Lightning","Rainbow","Tipsy teleport","Volcano","Ice heart","Gold rush","Bubbles","Shadow","Dragon flame","Leap of faith","Glow","Sleepy owl","Sea breeze","Mist","Wild cherry","Moon trail","Star dance","Black velvet","Green vortex","Sunbeam","Bartender secret"};
        for(int i=20;i<50;i++){int j=i-20,b=j%20;DRINKS[i]=new Drink(i,cocktails[j],ce[j],3,14+j%14,25+j%5*12,(j==0?7:j==5?12:j==12?6:j%13),j%7==0?1:0,(j+2)%5,j>=24?9:j>=18?8:j>=10?7:-1,b,10+j%6,700+j*30,colors[(b+5)%20]);}
        for(int i=50;i<80;i++){int j=i-50,b=j%20,t=j/10;int seal=t==0?7:t==1?8:9;int base=t==0?b:t==1?20+j:50+(j-20);String name=(t==2?"Древний · ":"")+prefix[j%10]+" эликсир · "+ru[b];String eng=(t==2?"Ancient · ":"")+ep[j%10]+" elixir · "+en[b];DRINKS[i]=new Drink(i,name,eng,t==1?1:2,18+j%15,50+(j%5)*15,(j+3)%13,j%4==0?1:0,(j+1)%5,seal,base,10+j%6,1100+j*45,colors[(b+10)%20]);}
    }
}
