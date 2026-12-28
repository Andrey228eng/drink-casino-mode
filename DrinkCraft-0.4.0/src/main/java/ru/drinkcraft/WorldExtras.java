package ru.drinkcraft;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.storage.loot.*;
import net.minecraft.world.storage.loot.conditions.*;
import net.minecraft.world.storage.loot.functions.*;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class WorldExtras implements IWorldGenerator {
    // Loot is appended, never replaces original pools. Already-unpacked chests stay unchanged.
    @SubscribeEvent public void loot(LootTableLoadEvent e){
        ResourceLocation id=e.getName();if(!"minecraft".equals(id.getResourceDomain())||!id.getResourcePath().startsWith("chests/"))return;
        if(e.getTable().getPool("drinkcraft_extras")!=null)return;
        LootCondition[] none=new LootCondition[0];
        LootEntry[] entries={entry(PartyItems.SEED,20,1,3,-1,-1,"seeds"),entry(PartyItems.SCRAP,18,2,5,-1,-1,"scrap"),entry(PartyItems.CHIP,12,1,4,-1,-1,"chips"),entry(DrinkCraft.INGREDIENT,24,1,4,0,4,"ingredients"),entry(DrinkCraft.INGREDIENT,10,1,2,5,7,"seals"),entry(DrinkCraft.DRINK,9,1,1,0,79,"drink"),entry(PartyItems.PACKS[0],3,1,1,-1,-1,"violet_pack"),entry(PartyItems.PACKS[1],3,1,1,-1,-1,"green_pack"),entry(PartyItems.PACKS[2],3,1,1,-1,-1,"red_pack")};
        e.getTable().addPool(new LootPool(entries,new LootCondition[]{new RandomChance(.65f)},new RandomValueRange(1,1),new RandomValueRange(0,0),"drinkcraft_extras"));
    }
    private static LootEntry entry(Item item,int weight,int min,int max,int metaMin,int metaMax,String name){LootCondition[] none=new LootCondition[0];LootFunction count=new SetCount(none,new RandomValueRange(min,max));LootFunction[] funcs=metaMin<0?new LootFunction[]{count}:new LootFunction[]{count,new SetMetadata(none,new RandomValueRange(metaMin,metaMax))};return new LootEntryItem(item,weight,0,funcs,none,"drinkcraft_"+name);}
    public static boolean casinoCandidate(long seed,int cx,int cz){int rx=Math.floorDiv(cx,PartyRules.CASINO_SPACING),rz=Math.floorDiv(cz,PartyRules.CASINO_SPACING);Random r=new Random(seed+rx*341873128712L+rz*132897987541L+0xDC598F6L);int x=rx*PartyRules.CASINO_SPACING+r.nextInt(PartyRules.CASINO_RANGE),z=rz*PartyRules.CASINO_SPACING+r.nextInt(PartyRules.CASINO_RANGE);return cx==x&&cz==z&&r.nextInt(100)<PartyRules.CASINO_REGION_PERCENT;}
    @Override public void generate(Random r,int cx,int cz,World w,IChunkGenerator cg,IChunkProvider cp){
        if(w.provider.getDimension()!=0||!w.getWorldInfo().isMapFeaturesEnabled())return;
        int x=cx*16+8,z=cz*16+8;BlockPos center=new BlockPos(x,0,z);
        if(casinoCandidate(w.getSeed(),cx,cz)&&casinoSite(w,center)){casino(w,w.getHeight(center));return;}
        if(r.nextInt(40)==0)for(int i=0;i<4;i++){BlockPos at=w.getHeight(center.add(r.nextInt(11)-5,0,r.nextInt(11)-5));if(w.isAirBlock(at)&&w.getBlockState(at.down()).getBlock()==Blocks.GRASS&&w.getLight(at)>=9)w.setBlockState(at,PartyItems.BUSH.getDefaultState().withProperty(net.minecraft.block.BlockCrops.AGE,7),2);}
    }
    static boolean casinoSite(World w,BlockPos center){
        int y=w.getHeight(center).getY();if(y<60||y>112)return false;
        // Entire 13x13 footprint is inside the current chunk, and no existing structures/trees are removed.
        for(int dx=-6;dx<=6;dx++)for(int dz=-6;dz<=6;dz++){
            BlockPos p=center.add(dx,0,dz),top=w.getHeight(p);int h=top.getY();if(h<y-1||h>y+1||!w.isBlockLoaded(top))return false;
            Block b=w.getBlockState(top.down()).getBlock();if(b!=Blocks.GRASS&&b!=Blocks.DIRT&&b!=Blocks.SAND&&b!=Blocks.STONE)return false;
            for(int dy=y-1;dy<=y+7;dy++){BlockPos q=new BlockPos(p.getX(),dy,p.getZ());IBlockState s=w.getBlockState(q);Block block=s.getBlock();if(w.getTileEntity(q)!=null||s.getMaterial().isLiquid()||(!w.isAirBlock(q)&&block!=Blocks.GRASS&&block!=Blocks.DIRT&&block!=Blocks.SAND&&block!=Blocks.STONE&&block!=Blocks.TALLGRASS&&block!=Blocks.DOUBLE_PLANT))return false;}
        }return true;
    }
    private static void set(World w,BlockPos p,int x,int y,int z,Block block){w.setBlockState(p.add(x,y,z),block.getDefaultState(),2);}
    private static void meta(World w,BlockPos p,int x,int y,int z,Block block,int m){w.setBlockState(p.add(x,y,z),block.getStateFromMeta(m),2);}
    private static void casino(World w,BlockPos p){
        for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++){
            for(int y=0;y<=7;y++)set(w,p,x,y,z,Blocks.AIR);
            for(int y=-2;y<=0;y++)set(w,p,x,y,z,y==0?Blocks.PLANKS:Blocks.STONEBRICK);
            if(Math.abs(x)==6||Math.abs(z)==6){for(int y=1;y<=4;y++)if(z==-6&&Math.abs(x)<=1&&y<=3)set(w,p,x,y,z,Blocks.AIR);else if(y==1||y==4||Math.abs(x)==6&&Math.abs(z)==6||Math.abs(x)%3==0&&Math.abs(z)%3==0)set(w,p,x,y,z,Blocks.STONEBRICK);else meta(w,p,x,y,z,Blocks.STAINED_GLASS,13);}
            set(w,p,x,5,z,Blocks.DARK_OAK_STAIRS);if(Math.abs(x)<6&&Math.abs(z)<6)meta(w,p,x,5,z,Blocks.PLANKS,5);
            if(Math.abs(x)<=4&&Math.abs(z)<=4&&Math.abs(x)+Math.abs(z)>4)meta(w,p,x,1,z,Blocks.CARPET,13);
        }
        for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)if(Math.abs(x)==5||Math.abs(z)==5)set(w,p,x,6,z,Blocks.STONEBRICK);
        for(int x:new int[]{-4,4})for(int z:new int[]{-4,4}){set(w,p,x,4,z,Blocks.GLOWSTONE);set(w,p,x,3,z,Blocks.IRON_BARS);}
        for(int i=0;i<4;i++){int x=i%2==0?-4:4,z=i<2?-2:2;set(w,p,x,1,z,DrinkCraft.CASINOS[i]);}
        for(int x=-2;x<=2;x++)set(w,p,x,1,4,Blocks.DARK_OAK_FENCE);
        for(int x=-2;x<=2;x++)set(w,p,x,2,4,Blocks.WOODEN_SLAB);
        for(int x=-2;x<=2;x++)meta(w,p,x,4,-6,Blocks.WOOL,1);
        set(w,p,0,4,-6,Blocks.GOLD_BLOCK);set(w,p,-2,2,-5,Blocks.TORCH);set(w,p,2,2,-5,Blocks.TORCH);
        StreetMobs.Dealer dealer=new StreetMobs.Dealer(w);dealer.setPosition(p.getX()+.5,p.getY()+1,p.getZ()+5.5);dealer.rotationYaw=180;w.spawnEntity(dealer);
    }
}
