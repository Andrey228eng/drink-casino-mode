package ru.drinkcraft;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockShulkerBox;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class BackpackItem extends Item {
    final int size;
    BackpackItem(int size){this.size=size;setMaxStackSize(1);}
    static boolean allowed(ItemStack s){return s.getItem()!=DrinkCraft.BOOK&&!(s.getItem() instanceof BackpackItem)&&!(Block.getBlockFromItem(s.getItem()) instanceof BlockShulkerBox);}
    static NonNullList<ItemStack> contents(ItemStack s,int size){
        NonNullList<ItemStack> result=NonNullList.withSize(size,ItemStack.EMPTY);
        NBTTagCompound n=s.getTagCompound();if(n!=null&&n.hasKey("BackpackItems",10))ItemStackHelper.loadAllItems(n.getCompoundTag("BackpackItems"),result);
        return result;
    }
    @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand hand){
        ItemStack s=p.getHeldItem(hand);if(hand!=EnumHand.MAIN_HAND)return new ActionResult<>(EnumActionResult.PASS,s);
        if(!w.isRemote)p.openGui(DrinkCraft.INSTANCE,9,w,p.inventory.currentItem,size,0);
        return new ActionResult<>(EnumActionResult.SUCCESS,s);
    }
    @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack s,World w,List<String> l,ITooltipFlag f){
        int used=0;for(ItemStack in:contents(s,size))if(!in.isEmpty())used++;
        l.add("§6Дополнительные слоты: "+used+" / "+size);l.add("§7ПКМ в главной руке — открыть");l.add("§7Предметы хранятся внутри рюкзака");
        l.add("§8Без вложенных сумок, шалкеров и книги");
    }
}
