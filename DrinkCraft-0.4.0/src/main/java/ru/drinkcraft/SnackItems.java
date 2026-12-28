package ru.drinkcraft;

import java.util.List;
import net.minecraft.block.BlockCrops;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Edible snacks use the normal hunger/saturation system. No intoxication
 * changes, no potion effects and no changes to the existing drink catalogue. */
public final class SnackItems {
    public static final CucumberCrop CROP=new CucumberCrop();
    public static final SnackFood CUCUMBER=new SnackFood("cucumber",2,.3f,false);
    public static final Item CUCUMBER_SEEDS=Equipment.setup(new ItemSeeds(CROP,Blocks.FARMLAND),"cucumber_seeds");
    public static final SnackFood[] SNACKS=new SnackFood[SnackRules.IDS.length];
    public static final Item[] ALL=new Item[SnackRules.IDS.length+2];
    static {
        for(int i=0;i<SNACKS.length;i++)ALL[i]=SNACKS[i]=new SnackFood(SnackRules.IDS[i],SnackRules.HUNGER[i],SnackRules.SATURATION[i],SnackRules.bowl(i));
        ALL[SNACKS.length]=CUCUMBER;ALL[SNACKS.length+1]=CUCUMBER_SEEDS;
    }
    static final class SnackFood extends ItemFood {
        private final boolean bowl;
        SnackFood(String name,int hunger,float saturation,boolean bowl){super(hunger,saturation,false);Equipment.setup(this,name);this.bowl=bowl;if(bowl)setMaxStackSize(16);}
        @Override public ItemStack onItemUseFinish(ItemStack stack,World world,EntityLivingBase entity){
            ItemStack result=super.onItemUseFinish(stack,world,entity);
            if(!bowl||!(entity instanceof EntityPlayer)||((EntityPlayer)entity).capabilities.isCreativeMode)return result;
            if(result.isEmpty())return new ItemStack(Items.BOWL);
            if(!world.isRemote)PlayerEvents.give((EntityPlayer)entity,new ItemStack(Items.BOWL));
            return result;
        }
        @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack stack,World world,List<String> lines,ITooltipFlag flag){
            lines.add(new net.minecraft.util.text.TextComponentTranslation("tooltip.drinkcraft.snack_hunger",getHealAmount(stack)).getFormattedText());
        }
    }
    static final class CucumberCrop extends BlockCrops {
        CucumberCrop(){setRegistryName(DrinkCraft.ID,"cucumber_crop");setUnlocalizedName(DrinkCraft.ID+".cucumber_crop");}
        @Override protected Item getSeed(){return CUCUMBER_SEEDS;}
        @Override protected Item getCrop(){return CUCUMBER;}
    }
    private SnackItems(){}
}
