package ru.drinkcraft;
import java.util.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
public class MachineTile extends TileEntity {
    int job=-1,quality=1;long end=0;String owner="";
    boolean ready(){return job>=0&&job<Catalog.COUNT&&world!=null&&world.getTotalWorldTime()>=end;}
    int remaining(){return job<0?0:(int)Math.max(0,Math.min(32767,(end-world.getTotalWorldTime()+19)/20));}
    boolean start(EntityPlayer p,Catalog.Drink d,int station){if(world.isRemote||job>=0||d.machine!=station)return false;
        List<ItemStack> costs=d.costs();if(!p.capabilities.isCreativeMode){for(ItemStack s:costs)if(inventoryCount(p,s)<s.getCount()){PlayerEvents.msg(p,"Не хватает: "+s.getDisplayName());return false;}for(ItemStack s:costs)take(p,s,s.getCount());}
        int roll=world.rand.nextInt(100);quality=roll<5?0:roll<48?1:roll<78?2:roll<96?3:4;if(station==2)quality=Math.min(4,quality+1);quality=Achievements.quality(p,station,quality);
        job=d.id;owner=p.getUniqueID().toString();end=world.getTotalWorldTime()+Achievements.productionTicks(p,station,d.ticks);markDirty();return true;
    }
    boolean collect(EntityPlayer p){if(world.isRemote||!ready()||!owner.equals(p.getUniqueID().toString()))return false;ItemStack result=DrinkItem.make(job,quality);int station=Catalog.DRINKS[job].machine,q=quality;clear();PlayerEvents.give(p,result);Achievements.crafted(p,station,q);return true;}
    void clear(){job=-1;end=0;owner="";quality=1;markDirty();}
    static int inventoryCount(EntityPlayer p,ItemStack target){int n=0;for(ItemStack s:p.inventory.mainInventory)if(ItemStack.areItemsEqual(s,target))n+=s.getCount();return n;}
    static void take(EntityPlayer p,ItemStack target,int n){for(int i=0;i<p.inventory.mainInventory.size()&&n>0;i++){ItemStack s=p.inventory.mainInventory.get(i);if(ItemStack.areItemsEqual(s,target)){int k=Math.min(n,s.getCount());s.shrink(k);n-=k;}}p.inventory.markDirty();}
    @Override public NBTTagCompound writeToNBT(NBTTagCompound n){super.writeToNBT(n);n.setInteger("job",job);n.setInteger("quality",quality);n.setLong("end",end);n.setString("owner",owner);return n;}
    @Override public void readFromNBT(NBTTagCompound n){super.readFromNBT(n);job=n.hasKey("job")?n.getInteger("job"):-1;if(job<0||job>=Catalog.COUNT)job=-1;quality=Math.max(0,Math.min(4,n.getInteger("quality")));end=n.getLong("end");owner=n.getString("owner");}
}
