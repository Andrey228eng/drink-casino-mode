package ru.drinkcraft;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

/** Physical sales counter. Opens an actual merchant, not a local fake shop.
 * The customer lock, item deductions and output are managed by vanilla trade. */
public final class CasinoBarCounter extends Block {
    public static final PropertyDirection TARGET=PropertyDirection.create("target",EnumFacing.Plane.HORIZONTAL);
    CasinoBarCounter(){super(Material.WOOD);setRegistryName(DrinkCraft.ID,"bar_counter");setUnlocalizedName(DrinkCraft.ID+".bar_counter");setCreativeTab(DrinkCraft.TAB);setHardness(2.5f);setResistance(5);setDefaultState(blockState.getBaseState().withProperty(TARGET,EnumFacing.EAST));}
    @Override protected BlockStateContainer createBlockState(){return new BlockStateContainer(this,TARGET);}
    @Override public IBlockState getStateFromMeta(int m){return getDefaultState().withProperty(TARGET,EnumFacing.getHorizontal(m&3));}
    @Override public int getMetaFromState(IBlockState s){return s.getValue(TARGET).getHorizontalIndex();}
    @Override public IBlockState getStateForPlacement(World w,BlockPos p,EnumFacing f,float x,float y,float z,int meta,EntityLivingBase placer){return getDefaultState().withProperty(TARGET,placer.getHorizontalFacing());}
    @Override public IBlockState withRotation(IBlockState s,Rotation r){return s.withProperty(TARGET,r.rotate(s.getValue(TARGET)));}
    @Override public IBlockState withMirror(IBlockState s,Mirror m){return withRotation(s,m.toRotation(s.getValue(TARGET)));}
    @Override public boolean isOpaqueCube(IBlockState s){return false;}
    @Override public boolean isFullCube(IBlockState s){return false;}
    @Override public boolean onBlockActivated(World w,BlockPos p,IBlockState s,EntityPlayer player,EnumHand hand,EnumFacing face,float x,float y,float z){
        if(player.isSneaking()||hand!=EnumHand.MAIN_HAND)return false;
        BlockPos target=p.offset(s.getValue(TARGET));if(!w.isBlockLoaded(target))return false;
        if(!w.isRemote){
            List<StreetMobs.Bartender> bartenders=w.getEntitiesWithinAABB(StreetMobs.Bartender.class,new AxisAlignedBB(target).grow(.65,1,.65),b->b.isEntityAlive()&&b.getDistanceSq(player)<=64);
            StreetMobs.Bartender closest=null;double best=Double.MAX_VALUE;
            for(StreetMobs.Bartender b:bartenders){double d=b.getDistanceSq(target.getX()+.5,target.getY()+.5,target.getZ()+.5);if(d<best){best=d;closest=b;}}
            if(closest!=null)closest.processInteract(player,hand);
            else player.sendStatusMessage(new TextComponentTranslation("message.drinkcraft.bar_closed"),true);
        }
        return true;
    }
}
