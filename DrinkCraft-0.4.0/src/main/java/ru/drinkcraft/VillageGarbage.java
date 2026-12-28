package ru.drinkcraft;
import java.util.List;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.*;
import net.minecraft.world.gen.structure.template.TemplateManager;
import net.minecraftforge.fml.common.registry.VillagerRegistry;
/** Small village street fixture, not a second workshop building. */
public final class VillageGarbage extends StructureVillagePieces.Village {
    private boolean npc;private int bins;
    public VillageGarbage(){}
    VillageGarbage(StructureVillagePieces.Start start,int depth,StructureBoundingBox box,EnumFacing face){super(start,depth);boundingBox=box;setCoordBaseMode(face);}
    public static void register(){MapGenStructureIO.registerStructureComponent(VillageGarbage.class,"DrinkCraftGarbage");VillagerRegistry.instance().registerVillageCreationHandler(new Handler());}
    public static final class Handler implements VillagerRegistry.IVillageCreationHandler {
        @Override public StructureVillagePieces.PieceWeight getVillagePieceWeight(Random r,int size){return new StructureVillagePieces.PieceWeight(VillageGarbage.class,60,1);}
        @Override public Class<?> getComponentClass(){return VillageGarbage.class;}
        @Override public StructureVillagePieces.Village buildComponent(StructureVillagePieces.PieceWeight weight,StructureVillagePieces.Start start,List<StructureComponent> parts,Random r,int x,int y,int z,EnumFacing face,int depth){if(weight.villagePiecesSpawned>=1)return null;for(StructureComponent part:parts)if(part instanceof VillageGarbage)return null;StructureBoundingBox box=StructureBoundingBox.getComponentToAddBoundingBox(x,y,z,0,0,0,5,4,5,face);if(!canVillageGoDeeper(box)||StructureComponent.findIntersecting(parts,box)!=null)return null;return new VillageGarbage(start,depth,box,face);}
    }
    @Override protected void writeStructureToNBT(NBTTagCompound n){super.writeStructureToNBT(n);n.setBoolean("dcNpc",npc);n.setInteger("dcBins",bins);}
    @Override protected void readStructureFromNBT(NBTTagCompound n,TemplateManager m){super.readStructureFromNBT(n,m);npc=n.getBoolean("dcNpc");bins=n.getInteger("dcBins");}
    @Override public boolean addComponentParts(World w,Random r,StructureBoundingBox clip){if(averageGroundLvl<0){averageGroundLvl=getAverageGroundLevel(w,clip);if(averageGroundLvl<0)return true;boundingBox.offset(0,averageGroundLvl-boundingBox.minY,0);}
        for(int x=0;x<5;x++)for(int z=0;z<5;z++){for(int y=1;y<=3;y++){if(y==1&&((x==1||x==3)&&z==2))continue;setBlockState(w,Blocks.AIR.getDefaultState(),x,y,z,clip);}setBlockState(w,Blocks.COBBLESTONE.getDefaultState(),x,0,z,clip);replaceAirAndLiquidDownwards(w,Blocks.COBBLESTONE.getDefaultState(),x,-1,z,clip);}
        for(int x=0;x<5;x++)setBlockState(w,Blocks.OAK_FENCE.getDefaultState(),x,1,4,clip);
        for(int x:new int[]{1,3}){BlockPos at=new BlockPos(getXWithOffset(x,2),getYWithOffset(1),getZWithOffset(x,2));int bit=x==1?1:2;if((bins&bit)==0&&clip.isVecInside(at)){setBlockState(w,PartyItems.BIN.getDefaultState().withProperty(PartyItems.Bin.FULL,true),x,1,2,clip);bins|=bit;}}
        if(!npc){BlockPos at=new BlockPos(getXWithOffset(2,3),getYWithOffset(1),getZWithOffset(2,3));if(clip.isVecInside(at)){StreetMobs.Collector villager=new StreetMobs.Collector(w);villager.setPosition(at.getX()+.5,at.getY(),at.getZ()+.5);if(w.spawnEntity(villager))npc=true;}}
        return true;
    }
}
