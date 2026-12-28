package ru.drinkcraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
public class CasinoBlock extends Block {
    public static final PropertyDirection FACING=PropertyDirection.create("facing",EnumFacing.Plane.HORIZONTAL);
    private static final AxisAlignedBB TABLE=new AxisAlignedBB(0,0,0,1,.75,1), MACHINE=new AxisAlignedBB(1/16.0,0,1/16.0,15/16.0,1,15/16.0);
    final int kind;
    CasinoBlock(int kind){super(Material.WOOD);this.kind=kind;setRegistryName(DrinkCraft.ID,DrinkCraft.GAMES[kind]);setUnlocalizedName(DrinkCraft.ID+"."+DrinkCraft.GAMES[kind]);setCreativeTab(DrinkCraft.TAB);setHardness(3);setResistance(6);setDefaultState(blockState.getBaseState().withProperty(FACING,EnumFacing.NORTH));}
    @Override protected BlockStateContainer createBlockState(){return new BlockStateContainer(this,FACING);}
    @Override public IBlockState getStateFromMeta(int meta){return getDefaultState().withProperty(FACING,EnumFacing.getHorizontal(meta&3));}
    @Override public int getMetaFromState(IBlockState state){return state.getValue(FACING).getHorizontalIndex();}
    @Override public IBlockState getStateForPlacement(World w,BlockPos pos,EnumFacing facing,float hitX,float hitY,float hitZ,int meta,EntityLivingBase placer){return getDefaultState().withProperty(FACING,placer.getHorizontalFacing().getOpposite());}
    @Override public IBlockState withRotation(IBlockState state,Rotation rotation){return state.withProperty(FACING,rotation.rotate(state.getValue(FACING)));}
    @Override public IBlockState withMirror(IBlockState state,Mirror mirror){return withRotation(state,mirror.toRotation(state.getValue(FACING)));}
    @Override public boolean isOpaqueCube(IBlockState s){return false;}
    @Override public boolean isFullCube(IBlockState s){return false;}
    @Override public AxisAlignedBB getBoundingBox(IBlockState s,IBlockAccess w,BlockPos p){return kind==1||kind==2?TABLE:MACHINE;}
    @Override public boolean onBlockActivated(World w,BlockPos pos,IBlockState state,EntityPlayer p,EnumHand hand,EnumFacing face,float x,float y,float z){if(!w.isRemote)p.openGui(DrinkCraft.INSTANCE,4+kind,w,pos.getX(),pos.getY(),pos.getZ());return true;}
}
