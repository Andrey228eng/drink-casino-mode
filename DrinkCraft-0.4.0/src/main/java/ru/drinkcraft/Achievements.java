package ru.drinkcraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;

/** Personal achievement and claim ledger, separate from the original collection rewards. */
public final class Achievements {
    public static final int COUNT=11, FIRST=0,MUG=1,BADGE=2,SHAKER=3,CLOCK=4,CROWN=5,SPOON=6,WORKSHOP=7,SPECTRAL=8,MINT=9,BOTTLE=10;
    public static final String[] TITLE={"Первый глоток","Начинающий бармен","Знаток напитков","Алхимик вкуса","Хозяин таверны","Легенда барного искусства","Коктейль собственного приготовления","Четыре мастерские","Мираж","Вот это смешал!","Золотая находка"};
    public static final String[] CONDITION={"Попробовать первый напиток","Открыть 8 напитков","Открыть 20 напитков","Открыть 40 напитков","Открыть 60 напитков","Открыть все 80 напитков","Создать коктейль в верстаке или на барной станции","Забрать напиток с каждого из 4 станков","Увидеть первое игровое видение","Испытать неприятную реакцию","Создать или попробовать легендарный напиток"};
    public static final String[] ITEM_RU={"Памятная подставка","Медная кружка","Знак бармена","Серебряный шейкер","Часы мастера","Корона великого бармена","Ложка миксолога","Медаль четырёх мастерских","Призрачный амулет","Мятный талисман","Золотая бутылка"};
    public static final String[] ITEM_EN={"Commemorative Coaster","Copper Mug","Bartender Badge","Silver Shaker","Master Clock","Legendary Crown","Mixologist Spoon","Four Workshops Medal","Phantom Charm","Mint Talisman","Golden Bottle"};
    public static final String[] ABILITY={"ПКМ: частицы и счётчик коллекции","ПКМ: −10% игрового опьянения, КД 60 сек","ПКМ: спешка I на 30 сек, КД 90 сек","В инвентаре: +1 качество коктейля","В инвентаре: производство на 20% быстрее","ПКМ: удача II и сопротивление I на 45 сек, КД 180 сек","В инвентаре: коктейли на 10% быстрее","ПКМ: сопротивление I на 30 сек, КД 90 сек","ПКМ: безопасное видение, КД 30 сек","ПКМ: убрать тошноту, КД 120 сек","ПКМ: удача I на 30 сек, КД 90 сек"};
    public static int safe(int i){return Math.max(0,Math.min(COUNT-1,i));}
    public static boolean qualifies(int i,int drinks,int stationMask,boolean hallucinated,boolean vomited,boolean legendary){switch(i){case FIRST:return drinks>=1;case MUG:return drinks>=8;case BADGE:return drinks>=20;case SHAKER:return drinks>=40;case CLOCK:return drinks>=60;case CROWN:return drinks>=80;case SPOON:return (stationMask&8)!=0;case WORKSHOP:return (stationMask&15)==15;case SPECTRAL:return hallucinated;case MINT:return vomited;case BOTTLE:return legendary;default:return false;}}
    public static int state(EntityPlayer p,int i){NBTTagCompound n=PlayerEvents.data(p);return n.getBoolean("gearClaimed"+i)?2:n.getBoolean("achUnlocked"+i)?1:0;}
    public static boolean hasItem(EntityPlayer p,int meta){for(ItemStack s:p.inventory.mainInventory)if(s.getItem()==DrinkCraft.REWARD&&s.getMetadata()==meta)return true;ItemStack off=p.getHeldItemOffhand();return off.getItem()==DrinkCraft.REWARD&&off.getMetadata()==meta;}
    public static void crafted(EntityPlayer p,int machine,int quality){NBTTagCompound n=PlayerEvents.data(p);n.setInteger("stationMask",n.getInteger("stationMask")|(1<<machine));if(quality==4)n.setBoolean("legendary",true);check(p);}
    public static int productionTicks(EntityPlayer p,int machine,int base){return hasItem(p,CLOCK)?Math.max(20,base*80/100):machine==3&&hasItem(p,SPOON)?Math.max(20,base*90/100):base;}
    public static int quality(EntityPlayer p,int machine,int q){return machine==3&&hasItem(p,SHAKER)?Math.min(4,q+1):q;}
    public static void check(EntityPlayer p){if(p.world.isRemote)return;NBTTagCompound n=PlayerEvents.data(p);int count=PlayerEvents.count(p),mask=n.getInteger("stationMask");for(int i=0;i<COUNT;i++){
        if(!n.getBoolean("achUnlocked"+i)&&(qualifies(i,count,mask,n.getBoolean("hallucinated"),n.getBoolean("vomited"),n.getBoolean("legendary"))||(i==SPOON&&n.getBoolean("handMixed")))){n.setBoolean("achUnlocked"+i,true);PlayerEvents.msg(p,"§6Достижение: §e"+TITLE[i]+"!");p.sendStatusMessage(new TextComponentString("§6★ "+TITLE[i]),true);p.world.playSound(null,p.getPosition(),SoundEvents.ENTITY_PLAYER_LEVELUP,SoundCategory.PLAYERS,.6f,1.1f);}
        if(n.getBoolean("achUnlocked"+i)&&!n.getBoolean("gearClaimed"+i)){
            ItemStack[] gear=Equipment.reward(i);int free=0;for(ItemStack st:p.inventory.mainInventory)if(st.isEmpty())free++;
            if(GearRules.canAward(i,free,true,false)&&gear.length==GearRules.gearPieces(i)){
                // All pieces fit: insert directly in free slots as one server-thread transaction.
                for(ItemStack item:gear){int index=p.inventory.getFirstEmptyStack();p.inventory.setInventorySlotContents(index,item);}
                p.inventory.markDirty();n.setBoolean("gearClaimed"+i,true);PlayerEvents.msg(p,"§bСнаряжение получено: §e"+Equipment.NAMES[i]);
            }
        }
        if(n.getBoolean("achUnlocked"+i)&&!n.getBoolean("achClaimed"+i)){
            // Never drop a unique reward into the world when the inventory is full.
            if(p.inventory.getFirstEmptyStack()<0)continue;
            ItemStack reward=new ItemStack(DrinkCraft.REWARD,1,i);p.inventory.addItemStackToInventory(reward);if(!reward.isEmpty())continue;
            n.setBoolean("achClaimed"+i,true);PlayerEvents.msg(p,"§aПредмет получен: §e"+ITEM_RU[i]);
            // Maintain backward compatibility: old collection resources must not be paid a second time.
            if(i>=MUG&&i<=CROWN){int old=i-1;if(!n.getBoolean("reward"+old)){n.setBoolean("reward"+old,true);switch(i){case MUG:PlayerEvents.give(p,new ItemStack(Items.GOLD_INGOT,4));break;case BADGE:PlayerEvents.give(p,new ItemStack(Items.DIAMOND,2));break;case SHAKER:PlayerEvents.give(p,new ItemStack(DrinkCraft.INGREDIENT,4,7));break;case CLOCK:PlayerEvents.give(p,new ItemStack(DrinkCraft.INGREDIENT,4,9));break;case CROWN:PlayerEvents.give(p,new ItemStack(DrinkCraft.TROPHY));PlayerEvents.give(p,new ItemStack(Items.NETHER_STAR));PlayerEvents.give(p,new ItemStack(Items.DIAMOND,16));break;default:break;}}}
        }
    }}
}
