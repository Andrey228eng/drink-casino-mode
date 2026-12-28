package ru.drinkcraft;
import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class RewardItem extends Item {
    RewardItem(){setRegistryName(DrinkCraft.ID,"reward");setUnlocalizedName(DrinkCraft.ID+".reward");setHasSubtypes(true);setMaxStackSize(1);setCreativeTab(DrinkCraft.TAB);}
    @Override public String getUnlocalizedName(ItemStack stack){return "item.drinkcraft.reward."+Achievements.safe(stack.getMetadata());}
    @Override public void getSubItems(CreativeTabs tab,NonNullList<ItemStack> items){if(isInCreativeTab(tab))for(int i=0;i<Achievements.COUNT;i++)items.add(new ItemStack(this,1,i));}
    private static void particles(EntityPlayer p){if(p.world instanceof WorldServer)((WorldServer)p.world).spawnParticle(EnumParticleTypes.VILLAGER_HAPPY,p.posX,p.posY+1,p.posZ,18,.4,.5,.4,.04);}
    @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand hand){ItemStack stack=p.getHeldItem(hand);int id=Achievements.safe(stack.getMetadata());if(w.isRemote)return new ActionResult<>(EnumActionResult.SUCCESS,stack);
        if(id==Achievements.SHAKER||id==Achievements.CLOCK||id==Achievements.SPOON){PlayerEvents.msg(p,Achievements.ABILITY[id]);return new ActionResult<>(EnumActionResult.SUCCESS,stack);}
        NBTTagCompound n=PlayerEvents.data(p);long now=w.getTotalWorldTime(),until=n.getLong("rewardCooldown"+id);if(until>now&&until-now<100000){p.sendStatusMessage(new TextComponentString("§eГотовность через "+((until-now+19)/20)+" сек."),true);return new ActionResult<>(EnumActionResult.SUCCESS,stack);}int cooldown;
        switch(id){
            case Achievements.FIRST:particles(p);p.sendStatusMessage(new TextComponentString("§6Коллекция: "+PlayerEvents.count(p)+" / 80"),true);cooldown=10;break;
            case Achievements.MUG:if(PlayerEvents.drunk(p)==0){PlayerEvents.msg(p,"Персонаж уже трезв.");return new ActionResult<>(EnumActionResult.SUCCESS,stack);}n.setInteger("drunk",Math.max(0,PlayerEvents.drunk(p)-10));p.sendStatusMessage(new TextComponentString("§aОпьянение: "+PlayerEvents.drunk(p)+"%"),true);ModSounds.world(p,0,.7f);cooldown=60;break;
            case Achievements.BADGE:p.addPotionEffect(new PotionEffect(MobEffects.HASTE,600,0));cooldown=90;break;
            case Achievements.CROWN:p.addPotionEffect(new PotionEffect(MobEffects.LUCK,900,1));p.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,900,0));particles(p);cooldown=180;break;
            case Achievements.WORKSHOP:p.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE,600,0));cooldown=90;break;
            case Achievements.SPECTRAL:PlayerEvents.vision(p,IntoxicationRules.visionType(p.getRNG().nextInt()),false);cooldown=30;break;
            case Achievements.MINT:p.removePotionEffect(MobEffects.NAUSEA);p.sendStatusMessage(new TextComponentString("§aТошнота снята."),true);cooldown=120;break;
            case Achievements.BOTTLE:p.addPotionEffect(new PotionEffect(MobEffects.LUCK,600,0));particles(p);cooldown=90;break;
            default:return new ActionResult<>(EnumActionResult.SUCCESS,stack);
        }
        n.setLong("rewardCooldown"+id,now+cooldown*20L);return new ActionResult<>(EnumActionResult.SUCCESS,stack);
    }
    @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack stack,World world,List<String> lines,ITooltipFlag f){int id=Achievements.safe(stack.getMetadata());lines.add("§6Достижение: "+Achievements.TITLE[id]);lines.add("§7"+Achievements.ABILITY[id]);}
}
