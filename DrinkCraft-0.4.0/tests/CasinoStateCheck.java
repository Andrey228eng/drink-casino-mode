package ru.drinkcraft;
import net.minecraft.nbt.NBTTagCompound;

public final class CasinoStateCheck {
    public static void main(String[] args){
        CasinoWorldgen.State source=new CasinoWorldgen.State();
        long ready=CasinoLayout.key(-8,6),done=CasinoLayout.key(2,3),rejected=CasinoLayout.key(8,-7),partial=CasinoLayout.key(0,-19);
        for(int b:new int[]{1,2,4,8}){source.note(ready,b);source.note(done,b);source.note(rejected,b);}
        source.finish(done,true);source.finish(rejected,false);source.note(partial,1);source.note(partial,8);
        CasinoWorldgen.State restored=new CasinoWorldgen.State();restored.readFromNBT(source.writeToNBT(new NBTTagCompound()));
        restored.note(done,1);restored.note(rejected,8);restored.note(partial,2);restored.note(partial,4);
        net.minecraft.nbt.NBTTagList list=restored.writeToNBT(new NBTTagCompound()).getTagList("sites",10);
        if(list.tagCount()!=4)throw new AssertionError("saved site count");
        for(int i=0;i<list.tagCount();i++){NBTTagCompound row=list.getCompoundTagAt(i);long k=CasinoLayout.key(row.getInteger("x"),row.getInteger("z"));int v=row.getInteger("state");int expected=k==done?16:k==rejected?17:15;if(v!=expected)throw new AssertionError("persisted status "+v);}
        System.out.println("OK: casino generation state survives save/load; completed and rejected sites cannot regenerate.");
    }
}
