package ru.drinkcraft;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

/** Standalone Nether structures only. Overworld cellars are part of village workshops. */
public class Structures implements IWorldGenerator {
    private static final int R=5;
    @Override public void generate(Random r,int chunkX,int chunkZ,World w,IChunkGenerator cg,IChunkProvider cp){
        if(w.provider.getDimension()!=-1||r.nextInt(45)!=0)return;
        BlockPos at=findNether(w,chunkX*16+8,chunkZ*16+8,r);
        if(at!=null)nether(w,at,r);
    }
    private static boolean vegetation(IBlockState s){Block b=s.getBlock();return s.getMaterial().isReplaceable()||b==Blocks.LEAVES||b==Blocks.LEAVES2||b==Blocks.LOG||b==Blocks.LOG2||b==Blocks.VINE||b==Blocks.SNOW_LAYER;}
    private static BlockPos findNether(World w,int x,int z,Random r){int start=85-r.nextInt(22);for(int y=start;y>=32;y--){BlockPos o=new BlockPos(x,y,z);if(!w.isAirBlock(o)||!w.getBlockState(o.down()).isFullCube()||!w.isAirBlock(o.add(0,0,-6)))continue;boolean safe=true;for(int dx=-R;dx<=R&&safe;dx++)for(int dz=-R;dz<=R&&safe;dz++){int depth=1;while(depth<=5&&w.isAirBlock(o.add(dx,-depth,dz)))depth++;IBlockState ground=w.getBlockState(o.add(dx,-depth,dz));if(depth>5||!ground.isFullCube()||ground.getMaterial().isLiquid()){safe=false;break;}for(int dy=-1;dy<=7;dy++){BlockPos q=o.add(dx,dy,dz);IBlockState s=w.getBlockState(q);Block b=s.getBlock();if(w.getTileEntity(q)!=null||s.getMaterial().isLiquid()||(!w.isAirBlock(q)&&b!=Blocks.NETHERRACK&&b!=Blocks.SOUL_SAND&&b!=Blocks.QUARTZ_ORE&&b!=Blocks.GRAVEL&&b!=Blocks.MAGMA&&b!=Blocks.GLOWSTONE&&b!=Blocks.NETHER_BRICK)){safe=false;break;}}}if(safe)return o;}return null;}
    private static void set(World w,BlockPos p,Block b){w.setBlockState(p,b.getDefaultState(),2);}
    private static void set(World w,BlockPos p,Block b,int meta){w.setBlockState(p,b.getStateFromMeta(meta),2);}
    private static void s(World w,BlockPos o,int x,int y,int z,Block b){set(w,o.add(x,y,z),b);}
    private static void m(World w,BlockPos o,int x,int y,int z,Block b,int meta){set(w,o.add(x,y,z),b,meta);}
    private static void clear(World w,BlockPos o,int x1,int x2,int z1,int z2,int h){for(int x=x1;x<=x2;x++)for(int z=z1;z<=z2;z++)for(int y=0;y<=h;y++)s(w,o,x,y,z,Blocks.AIR);}
    private static void base(World w,BlockPos o,int x1,int x2,int z1,int z2,Block b){for(int x=x1;x<=x2;x++)for(int z=z1;z<=z2;z++){for(int y=-1;y>=-7;y--){BlockPos p=o.add(x,y,z);if(y< -1&&w.getBlockState(p).isFullCube()&&!vegetation(w.getBlockState(p)))break;set(w,p,b);}}}
    static void loot(World w,BlockPos p,int kind,Random r){set(w,p,Blocks.CHEST);TileEntity te=w.getTileEntity(p);if(te instanceof TileEntityChest){TileEntityChest t=(TileEntityChest)te;t.setInventorySlotContents(3,new ItemStack(DrinkCraft.INGREDIENT,8+r.nextInt(7),5+kind));t.setInventorySlotContents(7,new ItemStack(DrinkCraft.INGREDIENT,3+r.nextInt(5),10+r.nextInt(6)));int drink=kind==0?3:kind==1?2:kind==2?6:kind==3?62:79;t.setInventorySlotContents(12,DrinkItem.make(drink,kind>=3?3:1));t.setInventorySlotContents(18,new ItemStack(DrinkCraft.INGREDIENT,4,0));t.markDirty();}}
    static void spawn(World w,BlockPos p,String mob){set(w,p,Blocks.MOB_SPAWNER);TileEntity te=w.getTileEntity(p);if(te instanceof TileEntityMobSpawner){((TileEntityMobSpawner)te).getSpawnerBaseLogic().setEntityId(mob.indexOf(':')>=0?new ResourceLocation(mob):new ResourceLocation("minecraft",mob));te.markDirty();}}
    private static void nether(World w,BlockPos o,Random r){clear(w,o,-5,5,-5,5,7);base(w,o,-4,4,-4,4,Blocks.NETHER_BRICK);
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)for(int y=0;y<=5;y++){boolean corner=Math.abs(x)==4&&Math.abs(z)==4;boolean outer=Math.abs(x)==4||Math.abs(z)==4;if(y==0)s(w,o,x,y,z,Blocks.NETHER_BRICK);else if(y==5)s(w,o,x,y,z,Blocks.RED_NETHER_BRICK);else if(outer){boolean door=z==-4&&Math.abs(x)<=1&&y<=3;if(door)s(w,o,x,y,z,Blocks.AIR);else if(corner||y==1||y==4)s(w,o,x,y,z,Blocks.NETHER_BRICK);else s(w,o,x,y,z,Blocks.NETHER_BRICK_FENCE);}}
        for(int x=-4;x<=4;x++)for(int z:new int[]{-4,4})if((x&1)==0)s(w,o,x,6,z,Blocks.RED_NETHER_BRICK);for(int z=-4;z<=4;z++)for(int x:new int[]{-4,4})if((z&1)==0)s(w,o,x,6,z,Blocks.RED_NETHER_BRICK);
        for(int x=-1;x<=1;x++){s(w,o,x,0,-5,Blocks.NETHER_BRICK);s(w,o,x,4,-5,Blocks.RED_NETHER_BRICK);}s(w,o,-2,1,2,DrinkCraft.MACHINES[1]);s(w,o,-3,1,2,Blocks.NETHER_BRICK_FENCE);s(w,o,3,1,2,Blocks.MAGMA);s(w,o,3,2,2,Blocks.IRON_BARS);s(w,o,3,3,2,Blocks.GLOWSTONE);loot(w,o.add(0,1,3),3,r);
    }
}
