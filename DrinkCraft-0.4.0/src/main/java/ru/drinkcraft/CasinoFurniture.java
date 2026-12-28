package ru.drinkcraft;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/** A counter section routes interaction to an adjacent real machine or nearby
 * cashier. No separate RNG, balance, escrow, inventory or trade state. */
public final class CasinoFurniture extends Block {
    public enum Mode implements IStringSerializable { TABLE,BAR,CASH,WHEEL;
        @Override public String getName(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    public static final PropertyDirection TARGET=PropertyDirection.create("target",EnumFacing.Plane.HORIZONTAL);
    public static final PropertyEnum<Mode> MODE=PropertyEnum.create("mode",Mode.class);
    private static final AxisAlignedBB TABLE_BOUNDS=new AxisAlignedBB(0,0,0,1,.75,1);
    CasinoFurniture(){super(Material.WOOD);setRegistryName(DrinkCraft.ID,"casino_furniture");setUnlocalizedName(DrinkCraft.ID+".casino_furniture");setCreativeTab(DrinkCraft.TAB);setHardness(2.5f);setResistance(5);setDefaultState(blockState.getBaseState().withProperty(TARGET,EnumFacing.NORTH).withProperty(MODE,Mode.TABLE));}
    @Override protected BlockStateContainer createBlockState(){return new BlockStateContainer(this,TARGET,MODE);}
    @Override public IBlockState getStateFromMeta(int m){return getDefaultState().withProperty(TARGET,EnumFacing.getHorizontal(m&3)).withProperty(MODE,Mode.values()[(m>>2)&3]);}
    @Override public int getMetaFromState(IBlockState s){return s.getValue(TARGET).getHorizontalIndex()|(s.getValue(MODE).ordinal()<<2);}
    @Override public IBlockState withRotation(IBlockState s,Rotation r){return s.withProperty(TARGET,r.rotate(s.getValue(TARGET)));}
    @Override public IBlockState withMirror(IBlockState s,Mirror m){return withRotation(s,m.toRotation(s.getValue(TARGET)));}
    @Override public boolean isOpaqueCube(IBlockState s){return false;}
    @Override public boolean isFullCube(IBlockState s){return false;}
    @Override public AxisAlignedBB getBoundingBox(IBlockState s,IBlockAccess w,BlockPos p){return s.getValue(MODE)==Mode.TABLE?TABLE_BOUNDS:FULL_BLOCK_AABB;}
    @Override public IBlockState getStateForPlacement(World w,BlockPos p,EnumFacing face,float hitX,float hitY,float hitZ,int meta,EntityLivingBase placer){
        EnumFacing preferred=face.getAxis().isHorizontal()?face.getOpposite():placer.getHorizontalFacing();
        for(EnumFacing d:new EnumFacing[]{preferred,EnumFacing.NORTH,EnumFacing.EAST,EnumFacing.SOUTH,EnumFacing.WEST}){
            BlockPos neighbor=p.offset(d);if(!w.isBlockLoaded(neighbor))continue;Block b=w.getBlockState(neighbor).getBlock();
            if(b==DrinkCraft.MACHINES[3])return getDefaultState().withProperty(TARGET,d).withProperty(MODE,Mode.BAR);
            if(b==DrinkCraft.CASINOS[1]||b==DrinkCraft.CASINOS[2])return getDefaultState().withProperty(TARGET,d);
        }
        return getDefaultState().withProperty(TARGET,preferred).withProperty(MODE,getStateFromMeta(meta).getValue(MODE));
    }
    @Override public boolean onBlockActivated(World w,BlockPos p,IBlockState s,EntityPlayer player,EnumHand hand,EnumFacing face,float x,float y,float z){
        if(player.isSneaking()||hand!=EnumHand.MAIN_HAND)return false;
        Mode mode=s.getValue(MODE);
        BlockPos target=p.offset(s.getValue(TARGET));if(mode==Mode.WHEEL)target=target.down(3);if(!w.isBlockLoaded(target))return false;
        if(mode==Mode.CASH){
            if(w.isRemote)return true;
            // bounded to the back of this specific counter; normal villager customer locking applies.
            List<StreetMobs.Dealer> dealers=w.getEntitiesWithinAABB(StreetMobs.Dealer.class,new AxisAlignedBB(target).grow(1.25,1,0.65),d->d.isEntityAlive()&&d.getDistanceSq(player)<=64);
            StreetMobs.Dealer closest=null;double best=Double.MAX_VALUE;for(StreetMobs.Dealer dealer:dealers){double dist=dealer.getDistanceSq(target.getX()+.5,target.getY()+.5,target.getZ()+.5);if(dist<best){best=dist;closest=dealer;}}
            if(closest!=null)closest.processInteract(player,hand);else player.sendStatusMessage(new net.minecraft.util.text.TextComponentTranslation("message.drinkcraft.cashier_closed"),true);return true;
        }
        Block core=w.getBlockState(target).getBlock();int gui=-1;
        if(mode==Mode.BAR&&core==DrinkCraft.MACHINES[3])gui=3;
        else if(mode==Mode.WHEEL&&core==DrinkCraft.CASINOS[3])gui=7;
        else if(mode==Mode.TABLE&&(core==DrinkCraft.CASINOS[1]||core==DrinkCraft.CASINOS[2]))gui=4+((CasinoBlock)core).kind;
        if(gui<0)return false;
        if(!w.isRemote&&player.getDistanceSqToCenter(target)<=64)player.openGui(DrinkCraft.INSTANCE,gui,w,target.getX(),target.getY(),target.getZ());return true;
    }
}
