package ru.drinkcraft;
import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class Menus {
    public static abstract class Base extends Container {
        final EntityPlayer player; final World world; final BlockPos pos; final int kind;
        final int[] fields, sent;
        Base(EntityPlayer p,World w,BlockPos pos,int kind,int n){player=p;world=w;this.pos=pos;this.kind=kind;fields=new int[n];sent=new int[n];Arrays.fill(sent,Integer.MIN_VALUE);}
        @Override public void addListener(IContainerListener l){super.addListener(l);refresh();for(int i=0;i<fields.length;i++)l.sendWindowProperty(this,i,fields[i]);}
        void refresh(){}
        @Override public void detectAndSendChanges(){super.detectAndSendChanges();refresh();for(int i=0;i<fields.length;i++)if(sent[i]!=fields[i]){for(IContainerListener l:listeners)l.sendWindowProperty(this,i,fields[i]);sent[i]=fields[i];}}
        @Override public void updateProgressBar(int id,int value){if(id>=0&&id<fields.length)fields[id]=value;}
        boolean at(EntityPlayer p,Block b){return p==player&&p.isEntityAlive()&&p.world==world&&world.isBlockLoaded(pos)&&world.getBlockState(pos).getBlock()==b&&p.getDistanceSqToCenter(pos)<=64;}
    }
    public static class Machine extends Base {
        final List<Catalog.Drink> recipes=new ArrayList<>();int select=0;
        Machine(EntityPlayer p,World w,BlockPos pos,int kind){super(p,w,pos,kind,6);for(Catalog.Drink d:Catalog.DRINKS)if(d.machine==kind)recipes.add(d);fields[1]=-1;}
        MachineTile tile(){return world.getTileEntity(pos) instanceof MachineTile?(MachineTile)world.getTileEntity(pos):null;}
        @Override public boolean canInteractWith(EntityPlayer p){return at(p,DrinkCraft.MACHINES[kind])&&tile()!=null;}
        @Override void refresh(){if(world.isRemote)return;MachineTile t=tile();fields[0]=select;fields[1]=t==null?-1:t.job;fields[2]=t==null?0:t.remaining();fields[3]=t!=null&&t.owner.equals(player.getUniqueID().toString())?1:0;fields[4]=t!=null&&t.ready()?1:0;int affordable=1;for(ItemStack s:recipes.get(select).costs())if(MachineTile.inventoryCount(player,s)<s.getCount())affordable=0;fields[5]=affordable;}
        @Override public boolean enchantItem(EntityPlayer p,int button){if(world.isRemote||!canInteractWith(p))return false;MachineTile t=tile();switch(button){case 0:select=(select+recipes.size()-1)%recipes.size();break;case 1:select=(select+1)%recipes.size();break;case 2:t.start(p,recipes.get(select),kind);break;case 3:t.collect(p);break;default:return false;}detectAndSendChanges();return true;}
    }
    public static class Book extends Base {
        Book(EntityPlayer p,World w){super(p,w,BlockPos.ORIGIN,8,Catalog.COUNT+3+Achievements.COUNT);}
        @Override public boolean canInteractWith(EntityPlayer p){return p==player&&p.isEntityAlive()&&(p.getHeldItemMainhand().getItem()==DrinkCraft.BOOK||p.getHeldItemOffhand().getItem()==DrinkCraft.BOOK);}
        @Override void refresh(){if(world.isRemote)return;for(int i=0;i<Catalog.COUNT;i++)fields[i]=PlayerEvents.has(player,i)?1:0;fields[80]=PlayerEvents.count(player);fields[81]=PlayerEvents.drunk(player);fields[82]=PlayerEvents.data(player).getBoolean("vomited")?1:0;for(int i=0;i<Achievements.COUNT;i++)fields[83+i]=Achievements.state(player,i);}
    }
    public static class Casino extends Base {
        static final Item[] STAKE_ITEMS={Items.IRON_INGOT,Items.GOLD_INGOT,Items.EMERALD,Items.DIAMOND,PartyItems.CHIP};
        static final Random RNG=new java.security.SecureRandom();
        static final int CARD_LIMIT=12, PLAYER_COUNT=15, DEALER_COUNT=16, PLAYER_CARDS=17, DEALER_CARDS=29;
        int material=4,amount=1,choice=0,anchor=0,round=0,a=0,b=0,c=0,payout=0,escrow=0,escrowMaterial=0,lastAmount=0,roundSerial=0;
        long last=-20;
        final ArrayList<Integer> deck=new ArrayList<>(), playerCards=new ArrayList<>(), dealerCards=new ArrayList<>();
        Casino(EntityPlayer p,World w,BlockPos pos,int kind){super(p,w,pos,kind,41);fields[1]=1;}
        @Override public boolean canInteractWith(EntityPlayer p){return at(p,DrinkCraft.CASINOS[kind]);}
        @Override void refresh(){if(world.isRemote)return;
            fields[0]=material;fields[1]=amount;fields[2]=choice;fields[3]=round;fields[4]=a;
            fields[5]=kind==2&&round==1&&!dealerCards.isEmpty()?cardValue(dealerCards.get(0)):b;
            fields[6]=c;fields[7]=payout;fields[8]=MachineTile.inventoryCount(player,new ItemStack(STAKE_ITEMS[material]));fields[9]=escrow;fields[10]=player.capabilities.isCreativeMode?1:0;fields[11]=anchor;fields[12]=lastAmount;fields[13]=escrowMaterial;fields[14]=roundSerial;
            fields[PLAYER_COUNT]=playerCards.size();fields[DEALER_COUNT]=dealerCards.size();
            for(int i=0;i<CARD_LIMIT;i++){fields[PLAYER_CARDS+i]=i<playerCards.size()?playerCards.get(i):0;fields[DEALER_CARDS+i]=i<dealerCards.size()&&(round!=1||i==0)?dealerCards.get(i):0;}
        }
        void settle(int multiplier){int reward=escrow*multiplier;if(escrow>0&&reward>0){int remaining=reward;while(remaining>0){int part=Math.min(64,remaining);PlayerEvents.give(player,new ItemStack(STAKE_ITEMS[escrowMaterial],part));remaining-=part;}}payout=reward;escrow=0;round=2;}
        static int rank(int card){return (card-1)%13+1;}
        static int cardValue(int card){int n=rank(card);return n==1?11:Math.min(10,n);}
        static int total(List<Integer> cards){int result=0,aces=0;for(int card:cards){result+=cardValue(card);if(rank(card)==1)aces++;}while(result>21&&aces>0){result-=10;aces--;}return result;}
        void addPlayer(){if(!deck.isEmpty()&&playerCards.size()<CARD_LIMIT)playerCards.add(deck.remove(deck.size()-1));a=total(playerCards);}
        void addDealer(){if(!deck.isEmpty()&&dealerCards.size()<CARD_LIMIT)dealerCards.add(deck.remove(deck.size()-1));b=total(dealerCards);}
        void stand(){while(b<17&&!deck.isEmpty()&&dealerCards.size()<CARD_LIMIT)addDealer();settle(a>21?0:b>21||a>b?2:a==b?1:0);}
        void resetDeck(){deck.clear();playerCards.clear();dealerCards.clear();for(int i=1;i<=52;i++)deck.add(i);Collections.shuffle(deck,RNG);}
        @Override public boolean enchantItem(EntityPlayer p,int button){
            if(world.isRemote||!canInteractWith(p)||p.capabilities.isCreativeMode)return false;
            if(round==1){if(kind!=2)return false;if(button==5){ModSounds.personal(p,6,.7f);addPlayer();if(a>21)settle(0);else if(a==21||playerCards.size()>=CARD_LIMIT)stand();}else if(button==6)stand();else return false;detectAndSendChanges();return true;}
            if(button==0){material=(material+1)%STAKE_ITEMS.length;}
            else if(button==1){amount=Math.max(1,amount-1);}
            else if(button==2){amount=Math.min(64,amount+1);}
            else if(button==4){amount=64;}
            else if(button==7){amount=Math.max(1,amount-8);}
            else if(button==8){amount=Math.min(64,amount+8);}
            else if(kind==1&&button>=10&&button<=18){choice=button-10;if(!RouletteRules.valid(choice,anchor))anchor=RouletteRules.firstAnchor(choice);}
            else if(kind==1&&button>=20&&button<=56){int n=button-20;if(choice>8)choice=0;if(!RouletteRules.valid(choice,n))return false;anchor=n;}
            else if(kind==1&&button>=70&&button<=81){choice=button-70+9;anchor=0;}
            else if(button==3){
                long now=world.getTotalWorldTime();if(now<last+10)return false;
                if(amount<1||amount>64||(kind==1&&!RouletteRules.valid(choice,anchor)))return false;
                ItemStack stake=new ItemStack(STAKE_ITEMS[material],amount);if(MachineTile.inventoryCount(p,stake)<amount){PlayerEvents.msg(p,"Недостаточно предметов для ставки.");return false;}
                last=now;MachineTile.take(p,stake,amount);escrow=amount;lastAmount=amount;escrowMaterial=material;payout=0;a=b=c=0;roundSerial=(roundSerial+1)%30000;
                ModSounds.personal(p,4+kind,.75f);
                switch(kind){
                    case 0:a=RNG.nextInt(6);b=RNG.nextInt(6);c=RNG.nextInt(6);settle(a==b&&b==c?5:a==b||b==c||a==c?2:0);break;
                    case 1:a=RNG.nextInt(37);settle(RouletteRules.covers(choice,anchor,a)?RouletteRules.multiplier(choice):0);break;
                    case 2:round=1;resetDeck();addPlayer();addDealer();addPlayer();addDealer();if(a==21||b==21)stand();break;
                    case 3:a=RNG.nextInt(10);settle(a==9?3:a>=7?2:a>=5?1:0);break;
                    default:settle(0);
                }
            }else return false;detectAndSendChanges();return true;
        }
        @Override public void onContainerClosed(EntityPlayer p){super.onContainerClosed(p);if(!world.isRemote&&escrow>0){escrow=0;round=0;PlayerEvents.msg(p,"Незавершённая ставка проиграна при закрытии стола.");}}
    }
}
