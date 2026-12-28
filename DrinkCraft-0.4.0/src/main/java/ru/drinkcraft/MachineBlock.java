package ru.drinkcraft;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
public class MachineBlock extends Block {
    final int kind;
    MachineBlock(int kind){super(Material.WOOD);this.kind=kind;setRegistryName(DrinkCraft.ID,DrinkCraft.STATIONS[kind]);setUnlocalizedName(DrinkCraft.ID+"."+DrinkCraft.STATIONS[kind]);setCreativeTab(DrinkCraft.TAB);setHardness(2.5f);setResistance(6f);}
    @Override public boolean isOpaqueCube(IBlockState s){return kind!=3;}
    @Override public boolean isFullCube(IBlockState s){return kind!=3;}
    @Override public boolean hasTileEntity(IBlockState s){return true;}
    @Override public TileEntity createTileEntity(World w,IBlockState s){return new MachineTile();}
    @Override public boolean onBlockActivated(World w,BlockPos pos,IBlockState state,EntityPlayer p,EnumHand hand,EnumFacing face,float x,float y,float z){if(!w.isRemote)p.openGui(DrinkCraft.INSTANCE,kind,w,pos.getX(),pos.getY(),pos.getZ());return true;}
    @Override public void breakBlock(World w,BlockPos pos,IBlockState s){if(!w.isRemote&&w.getTileEntity(pos) instanceof MachineTile){MachineTile t=(MachineTile)w.getTileEntity(pos);if(t.ready())spawnAsEntity(w,pos,DrinkItem.make(t.job,t.quality));t.clear();}super.breakBlock(w,pos,s);}
}
