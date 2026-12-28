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

/** Five distinct, chunk-contained structures. Only natural terrain is replaced. */
public class Structures implements IWorldGenerator {
    private static final int R=5;
    @Override public void generate(Random r,int chunkX,int chunkZ,World w,IChunkGenerator cg,IChunkProvider cp){
        int dim=w.provider.getDimension();if(dim!=0&&dim!=-1)return;
        int x=chunkX*16+8,z=chunkZ*16+8,kind;
        if(dim==-1){if(r.nextInt(45)!=0)return;kind=3;}
        else{int chance=r.nextInt(480);if(chance<18)kind=0;else if(chance<36)kind=1;else if(chance<39)kind=2;else if(chance==39)kind=4;else return;}
        BlockPos at;
        if(kind==3){at=findNether(w,x,z,r);if(at==null)return;nether(w,at,r);}
        else if(kind==2||kind==4){int top=ground(w,x,z-6)+1;if(top<64||top>140)return;int y=top-(kind==2?13+r.nextInt(5):24+r.nextInt(7));if(y<12)return;at=new BlockPos(x,y,z);if(!underground(w,at)||!shaftSafe(w,at,top))return;dungeon(w,at,kind,r);shaft(w,at,top);}
        else {at=findSurface(w,x,z);if(at==null)return;house(w,at,kind,r);}
    }
    private static boolean vegetation(IBlockState s){Block b=s.getBlock();return s.getMaterial().isReplaceable()||b==Blocks.LEAVES||b==Blocks.LEAVES2||b==Blocks.LOG||b==Blocks.LOG2||b==Blocks.VINE||b==Blocks.SNOW_LAYER;}
    private static boolean naturalGround(Block b){return b==Blocks.GRASS||b==Blocks.DIRT||b==Blocks.STONE||b==Blocks.SAND||b==Blocks.GRAVEL||b==Blocks.SANDSTONE||b==Blocks.CLAY||b==Blocks.HARDENED_CLAY||b==Blocks.STAINED_HARDENED_CLAY||b==Blocks.COBBLESTONE||b==Blocks.SNOW||b==Blocks.COAL_ORE||b==Blocks.IRON_ORE||b==Blocks.GOLD_ORE||b==Blocks.REDSTONE_ORE||b==Blocks.LAPIS_ORE||b==Blocks.DIAMOND_ORE||b==Blocks.EMERALD_ORE;}
    private static int ground(World w,int x,int z){int y=w.getHeight(new BlockPos(x,0,z)).getY()-1;for(int tries=0;y>0&&tries<22;y--,tries++){BlockPos p=new BlockPos(x,y,z);IBlockState s=w.getBlockState(p);if(s.getMaterial().isLiquid()||w.getTileEntity(p)!=null)return -1;if(naturalGround(s.getBlock()))return y;if(!w.isAirBlock(p)&&!vegetation(s))return -1;}return -1;}
    private static BlockPos findSurface(World w,int x,int z){int high=0,low=256;
        for(int dx=-R;dx<=R;dx++)for(int dz=-R;dz<=R;dz++){int y=ground(w,x+dx,z+dz);if(y<62||y>138)return null;high=Math.max(high,y);low=Math.min(low,y);}
        if(high-low>6)return null;BlockPos o=new BlockPos(x,high+1,z);
        for(int dx=-R;dx<=R;dx++)for(int dz=-R;dz<=R;dz++)for(int dy=0;dy<=10;dy++){BlockPos q=o.add(dx,dy,dz);IBlockState s=w.getBlockState(q);if(w.getTileEntity(q)!=null||s.getMaterial().isLiquid()||(!w.isAirBlock(q)&&!vegetation(s)))return null;}
        return o;
    }
    private static boolean underground(World w,BlockPos o){for(int x=-R;x<=R;x++)for(int z=-R;z<=R;z++)for(int y=-1;y<=5;y++){BlockPos q=o.add(x,y,z);IBlockState s=w.getBlockState(q);if(w.getTileEntity(q)!=null||s.getMaterial().isLiquid()||s.getBlock()==Blocks.BEDROCK||(!w.isAirBlock(q)&&!naturalGround(s.getBlock())))return false;}return true;}
    private static boolean shaftSafe(World w,BlockPos o,int top){for(int y=o.getY();y<top;y++){BlockPos p=new BlockPos(o.getX(),y,o.getZ()-6);for(BlockPos q:new BlockPos[]{p,p.north()}){IBlockState s=w.getBlockState(q);if(w.getTileEntity(q)!=null||s.getMaterial().isLiquid()||s.getBlock()==Blocks.BEDROCK||(!w.isAirBlock(q)&&!naturalGround(s.getBlock())&&!vegetation(s)))return false;}}
        for(int x=-1;x<=1;x++)for(int y=0;y<=3;y++){BlockPos p=new BlockPos(o.getX()+x,top+y,o.getZ()-7);if(w.getTileEntity(p)!=null||w.getBlockState(p).getMaterial().isLiquid()||(!w.isAirBlock(p)&&!vegetation(w.getBlockState(p))))return false;}return true;}
    private static BlockPos findNether(World w,int x,int z,Random r){int start=85-r.nextInt(22);for(int y=start;y>=32;y--){BlockPos o=new BlockPos(x,y,z);if(!w.isAirBlock(o)||!w.getBlockState(o.down()).isFullCube()||!w.isAirBlock(o.add(0,0,-6)))continue;boolean safe=true;for(int dx=-R;dx<=R&&safe;dx++)for(int dz=-R;dz<=R&&safe;dz++){int depth=1;while(depth<=5&&w.isAirBlock(o.add(dx,-depth,dz)))depth++;IBlockState ground=w.getBlockState(o.add(dx,-depth,dz));if(depth>5||!ground.isFullCube()||ground.getMaterial().isLiquid()){safe=false;break;}for(int dy=-1;dy<=7;dy++){BlockPos q=o.add(dx,dy,dz);IBlockState s=w.getBlockState(q);Block b=s.getBlock();if(w.getTileEntity(q)!=null||s.getMaterial().isLiquid()||(!w.isAirBlock(q)&&b!=Blocks.NETHERRACK&&b!=Blocks.SOUL_SAND&&b!=Blocks.QUARTZ_ORE&&b!=Blocks.GRAVEL&&b!=Blocks.MAGMA&&b!=Blocks.GLOWSTONE&&b!=Blocks.NETHER_BRICK)){safe=false;break;}}}if(safe)return o;}return null;}
    private static void set(World w,BlockPos p,Block b){w.setBlockState(p,b.getDefaultState(),2);}
    private static void set(World w,BlockPos p,Block b,int meta){w.setBlockState(p,b.getStateFromMeta(meta),2);}
    private static void s(World w,BlockPos o,int x,int y,int z,Block b){set(w,o.add(x,y,z),b);}
    private static void m(World w,BlockPos o,int x,int y,int z,Block b,int meta){set(w,o.add(x,y,z),b,meta);}
    private static void clear(World w,BlockPos o,int x1,int x2,int z1,int z2,int h){for(int x=x1;x<=x2;x++)for(int z=z1;z<=z2;z++)for(int y=0;y<=h;y++)s(w,o,x,y,z,Blocks.AIR);}
    private static void base(World w,BlockPos o,int x1,int x2,int z1,int z2,Block b){for(int x=x1;x<=x2;x++)for(int z=z1;z<=z2;z++){for(int y=-1;y>=-7;y--){BlockPos p=o.add(x,y,z);if(y< -1&&w.getBlockState(p).isFullCube()&&!vegetation(w.getBlockState(p)))break;set(w,p,b);}}}
    private static void loot(World w,BlockPos p,int kind,Random r){set(w,p,Blocks.CHEST);TileEntity te=w.getTileEntity(p);if(te instanceof TileEntityChest){TileEntityChest t=(TileEntityChest)te;t.setInventorySlotContents(3,new ItemStack(DrinkCraft.INGREDIENT,8+r.nextInt(7),5+kind));t.setInventorySlotContents(7,new ItemStack(DrinkCraft.INGREDIENT,3+r.nextInt(5),10+r.nextInt(6)));int drink=kind==0?3:kind==1?2:kind==2?6:kind==3?62:79;t.setInventorySlotContents(12,DrinkItem.make(drink,kind>=3?3:1));t.setInventorySlotContents(18,new ItemStack(DrinkCraft.INGREDIENT,4,0));t.markDirty();}}
    private static void spawn(World w,BlockPos p,String mob){set(w,p,Blocks.MOB_SPAWNER);TileEntity te=w.getTileEntity(p);if(te instanceof TileEntityMobSpawner){((TileEntityMobSpawner)te).getSpawnerBaseLogic().setEntityId(new ResourceLocation("minecraft",mob));te.markDirty();}}
    private static void shaft(World w,BlockPos o,int top){for(int y=o.getY();y<top;y++){BlockPos p=new BlockPos(o.getX(),y,o.getZ()-6);set(w,p.north(),Blocks.STONEBRICK);w.setBlockState(p,Blocks.LADDER.getStateFromMeta(3),2);}BlockPos entrance=new BlockPos(o.getX(),top,o.getZ()-7);for(int i=-1;i<=1;i+=2){set(w,entrance.add(i,0,0),Blocks.STONEBRICK);set(w,entrance.add(i,1,0),Blocks.COBBLESTONE_WALL);}for(int i=-1;i<=1;i++)set(w,entrance.add(i,2,0),Blocks.STONE_BRICK_STAIRS);set(w,entrance,Blocks.STONEBRICK,3);}
    private static void house(World w,BlockPos o,int kind,Random r){
        clear(w,o,-5,5,-5,5,10);boolean brewery=kind==0;int width=brewery?4:3,length=4,wood=brewery?1:0;Block stone=brewery?Blocks.STONEBRICK:Blocks.COBBLESTONE;Block stairs=brewery?Blocks.SPRUCE_STAIRS:Blocks.OAK_STAIRS;
        base(w,o,-width,width,-4,4,stone);base(w,o,-1,1,-5,-5,stone);
        for(int x=-width;x<=width;x++)for(int z=-length;z<=length;z++){m(w,o,x,0,z,Blocks.PLANKS,wood);boolean edge=Math.abs(x)==width||Math.abs(z)==length;if(!edge)continue;for(int y=1;y<=4;y++){boolean door=z==-length&&x==0&&y<=2;boolean beam=(Math.abs(x)==width&&Math.abs(z)==length)||(Math.abs(z)==length&&Math.abs(x)==2)||(Math.abs(x)==width&&z==0);boolean window=!door&&!beam&&y>=2&&y<=3&&(Math.abs(z)==length?Math.abs(x)==1:Math.abs(z)==2);if(door)s(w,o,x,y,z,Blocks.AIR);else if(y==1)s(w,o,x,y,z,stone);else if(beam)m(w,o,x,y,z,Blocks.LOG,wood);else if(window)m(w,o,x,y,z,Blocks.STAINED_GLASS,brewery?12:4);else m(w,o,x,y,z,Blocks.PLANKS,wood);}}
        // Stepped overhanging gable roof, with triangular end infill and chimney.
        for(int x=-width-1;x<=width+1;x++){int y=5+(width+1-Math.abs(x));for(int z=-5;z<=5;z++){if(x==0)m(w,o,x,y,z,Blocks.PLANKS,wood);else m(w,o,x,y,z,stairs,x<0?0:1);}if(Math.abs(x)<=width)for(int z:new int[]{-4,4})for(int h=5;h<y;h++)m(w,o,x,h,z,Blocks.PLANKS,wood);}
        for(int x=-1;x<=1;x++)m(w,o,x,0,-5,Blocks.PLANKS,wood);s(w,o,0,0,-4,Blocks.PLANKS);for(int dy=-1;dy>=-6;dy--){BlockPos step=o.add(0,dy,-6);if(!w.isAirBlock(step)||!w.getBlockState(step.south()).isFullCube())break;w.setBlockState(step,Blocks.LADDER.getStateFromMeta(2),2);}s(w,o,-1,1,-5,Blocks.OAK_FENCE);s(w,o,1,1,-5,Blocks.OAK_FENCE);s(w,o,-1,2,-5,Blocks.TORCH);s(w,o,1,2,-5,Blocks.TORCH);
        for(int y=1;y<=8;y++)s(w,o,width-1,y,3,Blocks.BRICK_BLOCK);s(w,o,width-1,9,3,Blocks.STONE_SLAB);
        s(w,o,-width+1,1,2,DrinkCraft.MACHINES[brewery?0:1]);s(w,o,-width+2,1,2,Blocks.CRAFTING_TABLE);s(w,o,width-1,1,-1,Blocks.FURNACE);s(w,o,width-1,1,1,Blocks.CAULDRON);s(w,o,-width+1,1,-2,Blocks.BOOKSHELF);s(w,o,0,1,3,Blocks.OAK_FENCE);m(w,o,0,2,3,Blocks.WOODEN_SLAB,wood);s(w,o,-width+1,2,3,Blocks.TORCH);loot(w,o.add(1,1,3),kind,r);
        if(brewery){for(int z=-2;z<=1;z++)s(w,o,-width+1,1,z,DrinkCraft.MACHINES[0]);}else{s(w,o,1,1,1,DrinkCraft.MACHINES[1]);s(w,o,2,1,2,Blocks.HAY_BLOCK);}
    }
    private static void dungeon(World w,BlockPos o,int kind,Random r){boolean vault=kind==4;clear(w,o,-5,5,-5,5,5);
        for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)for(int y=-1;y<=5;y++){boolean edge=Math.abs(x)==5||Math.abs(z)==5;if(y==-1||y==5||edge){if(z==-5&&x==0&&y>=0&&y<=2){s(w,o,x,y,z,Blocks.AIR);continue;}int meta=r.nextInt(5)==0?1:r.nextInt(4)==0?2:0;m(w,o,x,y,z,Blocks.STONEBRICK,meta);}}
        // Interior pillars, wine racks and deliberately unlit spawner chamber.
        for(int x:new int[]{-3,3})for(int z:new int[]{-3,2})for(int y=0;y<=4;y++)m(w,o,x,y,z,Blocks.STONEBRICK,y==1||y==3?3:0);
        for(int x=-4;x<=4;x++)if(x!=0){s(w,o,x,0,-1,Blocks.STONEBRICK);s(w,o,x,1,-1,Blocks.IRON_BARS);}for(int x=-4;x<=4;x++)m(w,o,x,3,-1,Blocks.STONEBRICK,0);
        for(int x:new int[]{-4,4})for(int z=0;z<=3;z++)s(w,o,x,0,z,vault?Blocks.OBSIDIAN:DrinkCraft.MACHINES[2]);
        for(int x=-2;x<=2;x++)m(w,o,x,0,4,Blocks.STONEBRICK,vault?3:0);s(w,o,-2,1,4,Blocks.IRON_BARS);s(w,o,2,1,4,Blocks.IRON_BARS);
        spawn(w,o.add(0,0,1),vault?"skeleton":"zombie");loot(w,o.add(0,1,4),kind,r);s(w,o,-2,0,3,DrinkCraft.MACHINES[vault?3:2]);
        if(vault){s(w,o,-1,0,3,Blocks.GOLD_BLOCK);s(w,o,1,0,3,Blocks.GOLD_BLOCK);s(w,o,-4,0,-3,Blocks.OBSIDIAN);s(w,o,4,0,-3,Blocks.OBSIDIAN);}else{for(int z=-4;z<=-2;z++)s(w,o,4,0,z,Blocks.PLANKS);m(w,o,-4,0,-3,Blocks.STONEBRICK,3);}
        // No glowstone, torches, jack-o-lanterns or other light sources in the room.
    }
    private static void nether(World w,BlockPos o,Random r){clear(w,o,-5,5,-5,5,7);base(w,o,-4,4,-4,4,Blocks.NETHER_BRICK);
        for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++)for(int y=0;y<=5;y++){boolean corner=Math.abs(x)==4&&Math.abs(z)==4;boolean outer=Math.abs(x)==4||Math.abs(z)==4;if(y==0)s(w,o,x,y,z,Blocks.NETHER_BRICK);else if(y==5)s(w,o,x,y,z,Blocks.RED_NETHER_BRICK);else if(outer){boolean door=z==-4&&Math.abs(x)<=1&&y<=3;if(door)s(w,o,x,y,z,Blocks.AIR);else if(corner||y==1||y==4)s(w,o,x,y,z,Blocks.NETHER_BRICK);else s(w,o,x,y,z,Blocks.NETHER_BRICK_FENCE);}}
        for(int x=-4;x<=4;x++)for(int z:new int[]{-4,4})if((x&1)==0)s(w,o,x,6,z,Blocks.RED_NETHER_BRICK);for(int z=-4;z<=4;z++)for(int x:new int[]{-4,4})if((z&1)==0)s(w,o,x,6,z,Blocks.RED_NETHER_BRICK);
        for(int x=-1;x<=1;x++){s(w,o,x,0,-5,Blocks.NETHER_BRICK);s(w,o,x,4,-5,Blocks.RED_NETHER_BRICK);}s(w,o,-2,1,2,DrinkCraft.MACHINES[1]);s(w,o,-3,1,2,Blocks.NETHER_BRICK_FENCE);s(w,o,3,1,2,Blocks.MAGMA);s(w,o,3,2,2,Blocks.IRON_BARS);s(w,o,3,3,2,Blocks.GLOWSTONE);loot(w,o.add(0,1,3),3,r);
    }
}
