package ru.drinkcraft;
import java.util.Random;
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
        if(CasinoWorldgen.note(w,cx,cz))return;
        if(r.nextInt(40)==0)for(int i=0;i<4;i++){BlockPos at=w.getHeight(center.add(r.nextInt(11)-5,0,r.nextInt(11)-5));if(w.isAirBlock(at)&&w.getBlockState(at.down()).getBlock()==Blocks.GRASS&&w.getLight(at)>=9)w.setBlockState(at,PartyItems.BUSH.getDefaultState().withProperty(net.minecraft.block.BlockCrops.AGE,7),2);}
    }
}
