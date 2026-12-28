package ru.drinkcraft;
import java.util.List;
import java.util.Random;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.*;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.*;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class PartyItems {
    static Item item(String name){return Equipment.setup(new Item(),name);}
    public static final Item CHIP=item("casino_chip"), SCRAP=item("scrap"), LEAF=item("dream_leaf"), BROKEN_BOTTLE=Equipment.setup(new Item().setMaxStackSize(1),"broken_bottle");
    public static final Block BUSH=new Bush(), BIN=new Bin();
    public static final Item SEED=Equipment.setup(new ItemSeeds(BUSH,Blocks.FARMLAND),"dream_seed");
    public static final Item[] PACKS={new Pack("cigarette_violet",0,12),new Pack("cigarette_green",1,16),new Pack("cigarette_red",2,20)};
    public static final Item ROLL=Equipment.setup(new Roll(),"dream_roll");
    public static final Item CIGARETTE=new Item().setRegistryName(DrinkCraft.ID,"cigarette_visual").setUnlocalizedName("drinkcraft.cigarette_visual");
    public static final Item[] ALL={CHIP,SCRAP,LEAF,BROKEN_BOTTLE,SEED,PACKS[0],PACKS[1],PACKS[2],ROLL,CIGARETTE};
    static boolean smoke(World w,EntityPlayer p,EnumHand h,int color,int seconds){
        if(w.isRemote)return false;
        NBTTagCompound n=PlayerEvents.data(p);
        if(n.getInteger("smokeCooldown")>0)return false;
        n.setInteger("smokeCooldown",PartyRules.SMOKE_COOLDOWN);
        for(Item pack:PACKS)p.getCooldownTracker().setCooldown(pack,PartyRules.SMOKE_COOLDOWN);
        p.getCooldownTracker().setCooldown(ROLL,PartyRules.SMOKE_COOLDOWN);
        p.swingArm(h);
        EffectNetwork.send(p,IntoxicationRules.SMOKE_MAIN+(h==EnumHand.OFF_HAND?1:0),0);
        EffectNetwork.send(p,IntoxicationRules.NEON_VIOLET+color,seconds);
        EffectNetwork.send(p,IntoxicationRules.BUTTERFLIES,seconds);
        if(w instanceof WorldServer)((WorldServer)w).spawnParticle(EnumParticleTypes.SMOKE_NORMAL,p.posX,p.posY+p.getEyeHeight(),p.posZ,8,.16,.12,.16,.025);
        return true;
    }
    static final class Pack extends Item {
        final int color,seconds;
        Pack(String name,int color,int seconds){this.color=color;this.seconds=seconds;Equipment.setup(this,name);setMaxStackSize(1);setMaxDamage(PartyRules.PACK_SIZE);}
        @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand h){ItemStack s=p.getHeldItem(h);if(smoke(w,p,h,color,seconds)&&!p.capabilities.isCreativeMode){if(s.getItemDamage()+1>=PartyRules.PACK_SIZE)s.shrink(1);else s.setItemDamage(s.getItemDamage()+1);}return new ActionResult<>(EnumActionResult.SUCCESS,s);}
        @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack s,World w,List<String> lines,ITooltipFlag f){lines.add("§7В пачке: "+(PartyRules.PACK_SIZE-s.getItemDamage())+"/"+PartyRules.PACK_SIZE);lines.add("§dИгровая инверсия и миражи: "+seconds+" сек. • КД 5 сек.");}
    }
    static final class Roll extends Item {
        Roll(){setHasSubtypes(true);}
        @Override public String getUnlocalizedName(ItemStack s){return "item.drinkcraft.dream_roll."+PartyRules.rollColor(s.getMetadata());}
        @Override public void getSubItems(CreativeTabs tab,NonNullList<ItemStack> list){if(isInCreativeTab(tab))for(int i=0;i<3;i++)list.add(new ItemStack(this,1,i));}
        @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand h){ItemStack s=p.getHeldItem(h);if(smoke(w,p,h,PartyRules.rollColor(s.getMetadata()),PartyRules.rollSeconds(s.getMetadata()))&&!p.capabilities.isCreativeMode)s.shrink(1);return new ActionResult<>(EnumActionResult.SUCCESS,s);}
        @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack s,World w,List<String> lines,ITooltipFlag f){lines.add("§dИгровая инверсия и миражи: "+PartyRules.rollSeconds(s.getMetadata())+" сек. • КД 5 сек.");}
    }
    static final class Bush extends BlockCrops {
        Bush(){setRegistryName(DrinkCraft.ID,"dream_bush");setUnlocalizedName("drinkcraft.dream_bush");setTickRandomly(true);}
        @Override protected Item getSeed(){return SEED;}
        @Override protected Item getCrop(){return LEAF;}
        @Override protected boolean canSustainBush(IBlockState s){return s.getBlock()==Blocks.FARMLAND||s.getBlock()==Blocks.GRASS||s.getBlock()==Blocks.DIRT;}
        @Override public boolean canBlockStay(World w,BlockPos p,IBlockState s){return canSustainBush(w.getBlockState(p.down()))&&(w.getLight(p)>=8||w.canSeeSky(p));}
        @Override public boolean canUseBonemeal(World w,Random r,BlockPos p,IBlockState s){return false;}
        @Override public void grow(World w,Random r,BlockPos p,IBlockState s){}
        @Override public void grow(World w,BlockPos p,IBlockState s){}
        @Override public void getDrops(NonNullList<ItemStack> drops,IBlockAccess w,BlockPos p,IBlockState s,int fortune){Random r=w instanceof World?((World)w).rand:new Random();drops.add(new ItemStack(SEED,isMaxAge(s)?1+r.nextInt(2):1));if(isMaxAge(s))drops.add(new ItemStack(LEAF,1+r.nextInt(3)));}
    }
    static final class Bin extends Block {
        static final PropertyBool FULL=PropertyBool.create("full");
        Bin(){super(Material.IRON);setRegistryName(DrinkCraft.ID,"trash_bin");setUnlocalizedName("drinkcraft.trash_bin");setHardness(1.5f);setResistance(4);setCreativeTab(DrinkCraft.TAB);setDefaultState(blockState.getBaseState().withProperty(FULL,false));}
        @Override protected BlockStateContainer createBlockState(){return new BlockStateContainer(this,FULL);}
        @Override public IBlockState getStateFromMeta(int m){return getDefaultState().withProperty(FULL,(m&1)!=0);}
        @Override public int getMetaFromState(IBlockState s){return s.getValue(FULL)?1:0;}
        @Override public boolean onBlockActivated(World w,BlockPos pos,IBlockState s,EntityPlayer p,EnumHand hand,EnumFacing face,float x,float y,float z){if(!w.isRemote){if(s.getValue(FULL)){w.setBlockState(pos,getDefaultState(),3);PlayerEvents.give(p,new ItemStack(SCRAP,2+w.rand.nextInt(3)));}else p.sendStatusMessage(new TextComponentString("Мусорка пуста"),true);}return true;}
    }
    private PartyItems(){}
}
