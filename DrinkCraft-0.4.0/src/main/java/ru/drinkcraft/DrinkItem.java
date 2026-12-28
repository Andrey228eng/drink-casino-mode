package ru.drinkcraft;
import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class DrinkItem extends Item {
    DrinkItem(){setRegistryName(DrinkCraft.ID,"drink");setUnlocalizedName(DrinkCraft.ID+".drink");setCreativeTab(DrinkCraft.TAB);setHasSubtypes(true);setMaxStackSize(16);}
    @Override public String getUnlocalizedName(ItemStack stack){return "item.drinkcraft.drink."+Catalog.safe(stack.getMetadata());}
    @Override public void getSubItems(CreativeTabs tab,NonNullList<ItemStack> items){if(isInCreativeTab(tab))for(int i=0;i<Catalog.COUNT;i++)items.add(make(i,1));}
    public static ItemStack make(int id,int quality){ItemStack s=new ItemStack(DrinkCraft.DRINK,1,Catalog.safe(id));NBTTagCompound tag=new NBTTagCompound();tag.setInteger("quality",Math.max(0,Math.min(4,quality)));s.setTagCompound(tag);return s;}
    public static int quality(ItemStack s){return s.hasTagCompound()?Math.max(0,Math.min(4,s.getTagCompound().getInteger("quality"))):1;}
    @Override public int getMaxItemUseDuration(ItemStack s){return 32;}
    @Override public EnumAction getItemUseAction(ItemStack s){return EnumAction.DRINK;}
    @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand hand){p.setActiveHand(hand);return new ActionResult<>(EnumActionResult.SUCCESS,p.getHeldItem(hand));}
    @Override public ItemStack onItemUseFinish(ItemStack s,World w,EntityLivingBase entity){
        if(!(entity instanceof EntityPlayer))return s;EntityPlayer p=(EntityPlayer)entity;
        if(!w.isRemote)PlayerEvents.drink(p,Catalog.DRINKS[Catalog.safe(s.getMetadata())],quality(s));
        if(!p.capabilities.isCreativeMode){s.shrink(1);if(s.isEmpty())return new ItemStack(Items.GLASS_BOTTLE);if(!w.isRemote)PlayerEvents.give(p,new ItemStack(Items.GLASS_BOTTLE));}return s;
    }
    @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack s,World w,List<String> lines,ITooltipFlag f){Catalog.Drink d=Catalog.DRINKS[Catalog.safe(s.getMetadata())];lines.add("§7"+Catalog.QUALITY[quality(s)]+" • "+(d.seconds*(70+quality(s)*20)/100)+" сек.");lines.add(quality(s)==0?"§cНеприятная реакция":("§b"+net.minecraft.client.resources.I18n.format(d.potion()==null?"effect.none":d.potion().getName())+" "+(d.amp+1)));lines.add("§8Игровое опьянение +"+d.alcohol);}
}
