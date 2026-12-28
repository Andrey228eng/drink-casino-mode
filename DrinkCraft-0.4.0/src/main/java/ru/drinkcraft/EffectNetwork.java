package ru.drinkcraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import net.minecraftforge.fml.relauncher.Side;
/** One-way, server-to-client. No client can request effects on another player. */
public final class EffectNetwork {
    private static final SimpleNetworkWrapper CHANNEL=NetworkRegistry.INSTANCE.newSimpleChannel("drinkcraft_fx");
    public static void register(){CHANNEL.registerMessage(Handler.class,Packet.class,0,Side.CLIENT);}
    public static void send(EntityPlayer player,int kind,int strength){if(player instanceof EntityPlayerMP)CHANNEL.sendTo(new Packet(kind,strength),(EntityPlayerMP)player);}
    public static class Packet implements IMessage {
        int kind,strength;
        public Packet(){}
        Packet(int kind,int strength){this.kind=kind;this.strength=strength;}
        public void toBytes(ByteBuf b){b.writeByte(kind);b.writeByte(strength);}
        public void fromBytes(ByteBuf b){kind=b.readUnsignedByte();strength=b.readUnsignedByte();}
    }
    public static class Handler implements IMessageHandler<Packet,IMessage> {
        @Override public IMessage onMessage(Packet m,MessageContext ctx){if(ctx.side==Side.CLIENT&&m.kind<=IntoxicationRules.BUTTERFLIES)DrinkCraft.PROXY.receiveEffect(m.kind,Math.max(0,Math.min(100,m.strength)));return null;}
    }
}
