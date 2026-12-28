package ru.drinkcraft;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

/** The grand casino is assembled exclusively inside the verified 25x21 lot. */
final class CasinoBuilding {
    private static final EnumFacing[] FACES={EnumFacing.NORTH,EnumFacing.EAST,EnumFacing.SOUTH,EnumFacing.WEST};
    private final WorldServer world;
    private final BlockPos origin;
    private CasinoBuilding(WorldServer world,BlockPos origin){this.world=world;this.origin=origin;}

    private static boolean ground(Block b){return b==Blocks.GRASS||b==Blocks.DIRT||b==Blocks.SAND||b==Blocks.STONE||b==Blocks.GRAVEL;}
    private static boolean clearable(Block b){return b==Blocks.AIR||ground(b)||b==Blocks.TALLGRASS||b==Blocks.DOUBLE_PLANT||b==Blocks.YELLOW_FLOWER||b==Blocks.RED_FLOWER||b==Blocks.SNOW_LAYER||b==Blocks.DEADBUSH;}
    static int site(WorldServer w,int ax,int az){
        int x0=CasinoLayout.center(ax),z0=CasinoLayout.center(az),low=256,high=0,entry=256;
        for(int x=-CasinoLayout.HALF_X;x<=CasinoLayout.HALF_X;x++)for(int z=-CasinoLayout.HALF_Z;z<=CasinoLayout.HALF_Z;z++){
            int wx=x0+x,wz=z0+z;Chunk chunk=w.getChunkProvider().getLoadedChunk(Math.floorDiv(wx,16),Math.floorDiv(wz,16));
            if(chunk==null||!chunk.isTerrainPopulated())return -1;
            int top=chunk.getHeightValue(wx&15,wz&15);
            if(top<60||top>112||!ground(w.getBlockState(new BlockPos(wx,top-1,wz)).getBlock()))return -1;
            low=Math.min(low,top);high=Math.max(high,top);
            if(z==-CasinoLayout.HALF_Z&&Math.abs(x)<=2)entry=Math.min(entry,top);
        }
        if(high-low>3||high-entry>1)return -1;
        int floor=high-1;
        // Don't erase other builds, trees, water, containers or modded blocks.
        for(int x=-CasinoLayout.HALF_X;x<=CasinoLayout.HALF_X;x++)for(int z=-CasinoLayout.HALF_Z;z<=CasinoLayout.HALF_Z;z++)
            for(int y=-4;y<=CasinoLayout.TOP;y++){
                BlockPos p=new BlockPos(x0+x,floor+y,z0+z);
                IBlockState state=w.getBlockState(p);
                if(!clearable(state.getBlock())||state.getMaterial().isLiquid()||state.getBlock().hasTileEntity(state))return -1;
            }
        return floor;
    }
    static void build(WorldServer w,int ax,int az,int floor){new CasinoBuilding(w,new BlockPos(CasinoLayout.center(ax),floor,CasinoLayout.center(az))).build();}
    private void put(int x,int y,int z,IBlockState s){
        if(!CasinoLayout.inLot(x,y,z))throw new IllegalArgumentException("Casino block outside lot");
        world.setBlockState(origin.add(x,y,z),s,2);
    }
    private void block(int x,int y,int z,Block b){put(x,y,z,b.getDefaultState());}
    private void meta(int x,int y,int z,Block b,int i){put(x,y,z,b.getStateFromMeta(i));}
    private void gold(int x,int y,int z){meta(x,y,z,Blocks.STAINED_HARDENED_CLAY,4);}
    private void plank(int x,int y,int z){meta(x,y,z,Blocks.PLANKS,5);}
    private void stair(int x,int y,int z,EnumFacing f){put(x,y,z,Blocks.DARK_OAK_STAIRS.getDefaultState().withProperty(BlockStairs.FACING,f));}
    private void carpet(int x,int z,int color){meta(x,1,z,Blocks.CARPET,color);}
    private void rug(int a,int b,int c,int d){for(int x=a;x<=b;x++)for(int z=c;z<=d;z++)carpet(x,z,x==a||x==b||z==c||z==d?4:13);}
    private void build(){
        // Foundation and entrance plaza.
        for(int x=-12;x<=12;x++)for(int z=-10;z<=10;z++){
            for(int y=-4;y<0;y++)block(x,y,z,Blocks.STONEBRICK);
            for(int y=1;y<=CasinoLayout.TOP;y++)if(!world.isAirBlock(origin.add(x,y,z)))block(x,y,z,Blocks.AIR);
            if(Math.abs(x)<=11&&z>=-7&&z<=9)plank(x,0,z);else block(x,0,z,Blocks.STONEBRICK);
        }
        for(int x=-2;x<=2;x++)for(int z=-10;z<=-8;z++)carpet(x,z,Math.abs(x)==2?4:14);
        // Rich red masonry, ivory columns and tall amber windows.
        for(int x=-11;x<=11;x++)for(int z=-7;z<=9;z++){
            if(Math.abs(x)!=11&&z!=-7&&z!=9)continue;
            boolean corner=Math.abs(x)==11&&(z==-7||z==9);
            boolean pillar=corner||((z==-7||z==9)&&x%5==0)||Math.abs(x)==11&&(z+7)%4==0;
            boolean entrance=z==-7&&Math.abs(x)<=2;
            for(int y=1;y<=6;y++){
                if(entrance&&y<=3){block(x,y,z,Blocks.AIR);continue;}
                if(pillar)block(x,y,z,Blocks.QUARTZ_BLOCK);
                else if(y==1)block(x,y,z,Blocks.RED_NETHER_BRICK);
                else if(y==6)gold(x,y,z);
                else if((z==-7||z==9)?Math.abs(x)%5==2||Math.abs(x)%5==3:(z+7)%4==2)meta(x,y,z,Blocks.STAINED_GLASS,1);
                else block(x,y,z,Blocks.RED_NETHER_BRICK);
            }
        }
        // Open, five-wide portico: no door state that could trap a visitor.
        for(int x=-4;x<=4;x++)for(int z=-9;z<=-7;z++)plank(x,4,z);
        for(int x:new int[]{-4,4})for(int y=1;y<=3;y++)block(x,y,-9,Blocks.QUARTZ_BLOCK);
        for(int x:new int[]{-3,3}){block(x,1,-10,Blocks.QUARTZ_BLOCK);block(x,2,-10,Blocks.GLOWSTONE);meta(x,3,-10,Blocks.WOODEN_SLAB,5);}
        for(int x=5;x<=10;x++)for(int side:new int[]{-1,1})meta(x*side,1,-9,Blocks.LEAVES,4);
        for(int z=-5;z<=7;z++)for(int side:new int[]{-1,1})meta(12*side,1,z,Blocks.LEAVES,4);
        // Layered dark roof; stairs face inwards so the slope rises toward the ridge.
        for(int tier=0;tier<4;tier++){
            int h=12-tier,front=-8+tier,back=10-tier,y=7+tier;
            for(int x=-h;x<=h;x++)for(int z=front;z<=back;z++){
                if(z==front)stair(x,y,z,EnumFacing.SOUTH);
                else if(z==back)stair(x,y,z,EnumFacing.NORTH);
                else if(x==-h)stair(x,y,z,EnumFacing.EAST);
                else if(x==h)stair(x,y,z,EnumFacing.WEST);
                else plank(x,y,z);
            }
        }
        for(int x:new int[]{-10,10})plank(x,8,-8);
        for(int x=-12;x<=12;x++)for(int y=9;y<=15;y++){
            if(Math.abs(x)==12||y==9||y==15)gold(x,y,-8);
            else if(CasinoLayout.signPixel(x,14-y))block(x,y,-8,Blocks.SEA_LANTERN);
            else meta(x,y,-8,Blocks.CONCRETE,15);
        }
        // Red central runner and distinct rugs for each game zone.
        for(int z=-6;z<=8;z++)for(int x=-2;x<=2;x++)carpet(x,z,Math.abs(x)==2?4:14);
        rug(-10,-8,-5,3);rug(-7,-3,-2,2);
        rug(3,7,-5,-1);rug(3,7,1,5);rug(-8,-4,6,8);
        for(int x=8;x<=10;x++)for(int z=-5;z<=0;z++)carpet(x,z,14);
        for(int x=8;x<=10;x++)for(int z=2;z<=5;z++)carpet(x,z,14);
        // Real game and drink blocks: no mockups, decorative wings use the same GUI.
        for(CasinoLayout.Station s:CasinoLayout.stations()){
            if(s.kind<=CasinoLayout.WHEEL)put(s.x,1,s.z,DrinkCraft.CASINOS[s.kind].getDefaultState().withProperty(CasinoBlock.FACING,FACES[s.face]));
            else if(s.kind==CasinoLayout.BAR)block(s.x,1,s.z,DrinkCraft.MACHINES[3]);
            else block(s.x,1,s.z,Blocks.CRAFTING_TABLE);
            if(s.hasWings())for(int side:new int[]{-1,1}){
                EnumFacing target=s.wingAxis==1?(side<0?EnumFacing.EAST:EnumFacing.WEST):(side<0?EnumFacing.SOUTH:EnumFacing.NORTH);
                furniture(s.wingX(side),s.wingZ(side),s.kind==CasinoLayout.BAR?CasinoFurniture.Mode.BAR:CasinoFurniture.Mode.TABLE,target);
            }
            if(s.kind==CasinoLayout.ROULETTE||s.kind==CasinoLayout.BLACKJACK)for(int dx:new int[]{-1,1})for(int dz:new int[]{-2,2})stair(s.x+dx,1,s.z+dz,dz<0?EnumFacing.NORTH:EnumFacing.SOUTH);
            if(s.kind==CasinoLayout.SLOT)stair(s.x+1,1,s.z,EnumFacing.EAST);
        }
        // Bright wall-mounted wheel motif behind the playable wheel.
        for(int x=-2;x<=2;x++)for(int y=-2;y<=2;y++){
            if(Math.abs(x)==2&&Math.abs(y)==2)continue;
            if(x==0&&y==0)put(-6,4,8,DrinkCraft.CASINO_FURNITURE.getDefaultState().withProperty(CasinoFurniture.MODE,CasinoFurniture.Mode.WHEEL).withProperty(CasinoFurniture.TARGET,EnumFacing.NORTH));
            else meta(-6+x,4+y,8,Blocks.STAINED_HARDENED_CLAY,(x+y+8)%3==0?14:(x-y+8)%3==0?4:13);
        }
        // Bar shelves and a separate lounge, leaving the central aisle open.
        for(int z=-4;z<=-2;z++){plank(10,1,z);if(z==-2)block(10,2,z,Blocks.FLOWER_POT);}
        put(CasinoLayout.BAR_COUNTER_X,1,CasinoLayout.BAR_COUNTER_Z,DrinkCraft.BAR_COUNTER.getDefaultState().withProperty(CasinoBarCounter.TARGET,EnumFacing.EAST));
        // Clear the bartender's standing space, including the carpet.
        block(CasinoLayout.BARTENDER_X,1,CasinoLayout.BARTENDER_Z,Blocks.AIR);
        block(CasinoLayout.BARTENDER_X,2,CasinoLayout.BARTENDER_Z,Blocks.AIR);
        block(10,2,-4,Blocks.BREWING_STAND);
        stair(9,1,3,EnumFacing.NORTH);stair(9,1,5,EnumFacing.SOUTH);block(9,1,4,Blocks.DARK_OAK_FENCE);meta(9,2,4,Blocks.WOODEN_SLAB,5);
        // Cashier: each part of the counter opens the real nearby trader.
        for(int x=CasinoLayout.CASH_MIN_X;x<=CasinoLayout.CASH_MAX_X;x++)furniture(x,CasinoLayout.CASH_Z,CasinoFurniture.Mode.CASH,EnumFacing.SOUTH);
        for(int x=4;x<=8;x++)gold(x,3,8);
        for(int x:new int[]{4,8}){block(x,2,8,Blocks.QUARTZ_BLOCK);block(x,4,8,Blocks.GLOWSTONE);}
        for(int x:new int[]{-6,6})for(int z:new int[]{-3,3}){
            block(x,6,z,Blocks.DARK_OAK_FENCE);block(x,5,z,Blocks.GLOWSTONE);
            for(EnumFacing f:EnumFacing.Plane.HORIZONTAL){meta(x+f.getFrontOffsetX(),5,z+f.getFrontOffsetZ(),Blocks.STAINED_GLASS,4);}
        }
        for(int z:new int[]{-5,0,5})for(int x:new int[]{-10,10})block(x,4,z,Blocks.GLOWSTONE);
        StreetMobs.Dealer dealer=new StreetMobs.Dealer(world);
        dealer.setLocationAndAngles(origin.getX()+CasinoLayout.DEALER_X+.5,origin.getY()+1,origin.getZ()+CasinoLayout.DEALER_Z+.5,180,0);
        world.spawnEntity(dealer);
        StreetMobs.Bartender bartender=new StreetMobs.Bartender(world);
        bartender.setLocationAndAngles(origin.getX()+CasinoLayout.BARTENDER_X+.5,origin.getY()+1,origin.getZ()+CasinoLayout.BARTENDER_Z+.5,90,0);
        world.spawnEntity(bartender);
    }
    private void furniture(int x,int z,CasinoFurniture.Mode mode,EnumFacing target){
        put(x,1,z,DrinkCraft.CASINO_FURNITURE.getDefaultState().withProperty(CasinoFurniture.MODE,mode).withProperty(CasinoFurniture.TARGET,target));
    }
}
