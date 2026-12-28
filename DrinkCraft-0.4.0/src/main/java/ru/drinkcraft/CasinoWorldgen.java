package ru.drinkcraft;

import java.util.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** A multi-chunk structure is generated only after all four footprint chunks
 * have actually been populated by this version AND are currently loaded.
 * No provideChunk/getChunkFromChunkCoords, no chunk tickets, no retro-generation. */
public final class CasinoWorldgen {
    private static final String DATA_ID="drinkcraft_grand_casino_v1";
    public static final class State extends WorldSavedData {
        private final HashMap<Long,Integer> states=new HashMap<>();
        private final LinkedHashSet<Long> ready=new LinkedHashSet<>();
        public State(){this(DATA_ID);}
        public State(String name){super(name);}
        void note(long key,int bit){int old=states.getOrDefault(key,0),next=CasinoLayout.note(old,bit);if(next==old)return;states.put(key,next);if(next==CasinoLayout.ALL_CHUNKS)ready.add(key);markDirty();}
        void finish(long key,boolean built){states.put(key,built?CasinoLayout.DONE:CasinoLayout.REJECTED);ready.remove(key);markDirty();}
        @Override public void readFromNBT(NBTTagCompound n){states.clear();ready.clear();NBTTagList list=n.getTagList("sites",10);for(int i=0;i<list.tagCount();i++){NBTTagCompound e=list.getCompoundTagAt(i);long key=CasinoLayout.key(e.getInteger("x"),e.getInteger("z"));int value=e.getInteger("state");if(value<1||value>CasinoLayout.REJECTED)continue;states.put(key,value);if(value==CasinoLayout.ALL_CHUNKS)ready.add(key);}}
        @Override public NBTTagCompound writeToNBT(NBTTagCompound n){NBTTagList list=new NBTTagList();for(Map.Entry<Long,Integer> e:states.entrySet()){NBTTagCompound row=new NBTTagCompound();row.setInteger("x",CasinoLayout.keyX(e.getKey()));row.setInteger("z",CasinoLayout.keyZ(e.getKey()));row.setInteger("state",e.getValue());list.appendTag(row);}n.setTag("sites",list);return n;}
    }
    private static State state(World w){MapStorage storage=w.getPerWorldStorage();State s=(State)storage.getOrLoadData(State.class,DATA_ID);if(s==null){s=new State();storage.setData(DATA_ID,s);}return s;}
    /** Call from IWorldGenerator for every populated overworld chunk. */
    static boolean note(World w,int cx,int cz){
        if(w.isRemote||w.provider.getDimension()!=0)return false;boolean overlaps=false;
        for(int ax=cx-1;ax<=cx;ax++)for(int az=cz-1;az<=cz;az++)if(WorldExtras.casinoCandidate(w.getSeed(),ax,az)){overlaps=true;state(w).note(CasinoLayout.key(ax,az),CasinoLayout.populatedBit(ax,az,cx,cz));}
        return overlaps;
    }
    private static boolean loaded(WorldServer w,int x,int z){for(int dx=0;dx<2;dx++)for(int dz=0;dz<2;dz++){Chunk chunk=w.getChunkProvider().getLoadedChunk(x+dx,z+dz);if(chunk==null||!chunk.isLoaded()||!chunk.isTerrainPopulated())return false;}return true;}
    @SubscribeEvent public void tick(TickEvent.WorldTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.world instanceof WorldServer)||e.world.provider.getDimension()!=0||!e.world.getWorldInfo().isMapFeaturesEnabled()||e.world.getTotalWorldTime()%20!=0)return;
        WorldServer w=(WorldServer)e.world;State s=state(w);int tries=Math.min(8,s.ready.size());
        while(tries-->0&&!s.ready.isEmpty()){
            Iterator<Long> it=s.ready.iterator();long key=it.next();it.remove();int x=CasinoLayout.keyX(key),z=CasinoLayout.keyZ(key);
            if(!loaded(w,x,z)){s.ready.add(key);continue;}
            int floor=CasinoBuilding.site(w,x,z);if(floor<0){s.finish(key,false);continue;}
            CasinoBuilding.build(w,x,z,floor);s.finish(key,true);
            // At most one large build per second; avoid a burst of chunk updates.
            break;
        }
    }
}
