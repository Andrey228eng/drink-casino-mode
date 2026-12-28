package ru.drinkcraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.world.World;
public class BookItem extends Item {
    BookItem(){setRegistryName(DrinkCraft.ID,"collection");setUnlocalizedName("drinkcraft.collection");setCreativeTab(DrinkCraft.TAB);setMaxStackSize(1);}
    @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand hand){if(!w.isRemote)p.openGui(DrinkCraft.INSTANCE,8,w,0,0,0);return new ActionResult<>(EnumActionResult.SUCCESS,p.getHeldItem(hand));}
}
