package ru.drinkcraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid=DrinkCraft.ID)
public final class ModSounds {
    public static final String[] NAMES={"gulp","hiccup","retch","vision","slots","roulette","card","wheel"};
    public static final SoundEvent[] EVENTS=new SoundEvent[NAMES.length];
    static{for(int i=0;i<NAMES.length;i++){ResourceLocation id=new ResourceLocation(DrinkCraft.ID,NAMES[i]);EVENTS[i]=new SoundEvent(id).setRegistryName(id);}}
    @SubscribeEvent public static void register(RegistryEvent.Register<SoundEvent> e){e.getRegistry().registerAll(EVENTS);}
    public static void world(EntityPlayer p,int sound,float volume){if(!p.world.isRemote)p.world.playSound(null,p.getPosition(),EVENTS[sound],SoundCategory.PLAYERS,volume,1f);}
    public static void personal(EntityPlayer p,int sound,float volume){if(p instanceof net.minecraft.entity.player.EntityPlayerMP)((net.minecraft.entity.player.EntityPlayerMP)p).connection.sendPacket(new net.minecraft.network.play.server.SPacketSoundEffect(EVENTS[sound],SoundCategory.PLAYERS,p.posX,p.posY+1,p.posZ,volume,1f));}
}
