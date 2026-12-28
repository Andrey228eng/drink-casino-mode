package ru.drinkcraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Never enters the world entity list; hallucinations have no AI, collision, loot or damage. */
public final class ClientEffects {
    private Entity phantom;
    private World world;
    private int ticks,noticeTicks,kind;
    private String notice="";
    public void receive(int type,int strength){Minecraft mc=Minecraft.getMinecraft();if(mc.world==null||mc.player==null||!mc.player.isEntityAlive())return;
        if(type==IntoxicationRules.HICCUP){notice="Ик!";noticeTicks=45;return;}
        if(type==IntoxicationRules.HEARTBEAT){notice="Слышится странное сердцебиение…";noticeTicks=70;return;}
        if(type==IntoxicationRules.BUBBLES){notice="Всё вокруг как будто пузырится…";noticeTicks=60;for(int i=0;i<18;i++)mc.world.spawnParticle(EnumParticleTypes.PORTAL,mc.player.posX+(mc.player.getRNG().nextDouble()-.5)*2,mc.player.posY+1,mc.player.posZ+(mc.player.getRNG().nextDouble()-.5)*2,0,.1,0);return;}
        world=mc.world;kind=type;
        if(type==IntoxicationRules.FALSE_ITEM){phantom=new EntityItem(mc.world,0,0,0,new ItemStack(Items.DIAMOND,4));notice="Кажется, где-то блестят алмазы…";}
        else if(type==IntoxicationRules.CHICKEN){phantom=new EntityChicken(mc.world);notice="Откуда здесь курица?";}
        else {int n=mc.player.getRNG().nextInt(3);phantom=n==0?new EntityZombie(mc.world):n==1?new EntitySkeleton(mc.world):new EntityCreeper(mc.world);notice="Кажется, впереди кто-то есть…";}
        phantom.setNoGravity(true);Vec3d look=mc.player.getLookVec();double len=Math.sqrt(look.x*look.x+look.z*look.z);double dx=len<.01?0:look.x/len,dz=len<.01?1:look.z/len;double px=mc.player.posX,py=mc.player.posY,pz=mc.player.posZ;
        double ax=px+dx*2.7,ay=py+.05,az=pz+dz*2.7;boolean found=false;
        for(double dist:new double[]{4.5,3.5,2.4})for(double side:new double[]{0,1.3,-1.3}){if(found)break;double x=px+dx*dist-dz*side,z=pz+dz*dist+dx*side;for(int dy=-1;dy<=1;dy++){BlockPos floor=new BlockPos(x,py+dy-1,z);BlockPos foot=floor.up();if(!mc.world.isBlockLoaded(foot)||!mc.world.getBlockState(floor).isFullCube()||!mc.world.isAirBlock(foot)||!mc.world.isAirBlock(foot.up()))continue;ax=x;ay=foot.getY();az=z;found=true;break;}}
        phantom.setPosition(ax,ay,az);float yaw=(float)(Math.atan2(px-ax,az-pz)*180/Math.PI);phantom.rotationYaw=phantom.prevRotationYaw=yaw;phantom.prevPosX=ax;phantom.prevPosY=ay;phantom.prevPosZ=az;phantom.lastTickPosX=ax;phantom.lastTickPosY=ay;phantom.lastTickPosZ=az;
        ticks=strength>=65?140:110;noticeTicks=70;
    }
    @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;Minecraft mc=Minecraft.getMinecraft();if(mc.world==null||mc.player==null||!mc.player.isEntityAlive()){phantom=null;noticeTicks=0;world=null;return;}if(noticeTicks>0)noticeTicks--;if(phantom==null)return;if(world!=mc.world||--ticks<=0){if(world==mc.world){for(int i=0;i<10;i++)mc.world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL,phantom.posX+(i%3)*.17,phantom.posY+.7,phantom.posZ,0,.03,0);}phantom=null;return;}phantom.ticksExisted++;if(ticks%8==0)mc.world.spawnParticle(EnumParticleTypes.PORTAL,phantom.posX,phantom.posY+.65,phantom.posZ,0,.02,0);}
    @SubscribeEvent public void render(RenderWorldLastEvent e){Minecraft mc=Minecraft.getMinecraft();if(phantom==null||world!=mc.world||mc.getRenderViewEntity()==null||ticks<=0)return;Entity v=mc.getRenderViewEntity();float pt=e.getPartialTicks();double x=v.lastTickPosX+(v.posX-v.lastTickPosX)*pt,y=v.lastTickPosY+(v.posY-v.lastTickPosY)*pt,z=v.lastTickPosZ+(v.posZ-v.lastTickPosZ)*pt;
        GlStateManager.pushMatrix();try{GlStateManager.color(1f,1f,1f,1f);GlStateManager.enableDepth();RenderHelper.enableStandardItemLighting();mc.getRenderManager().renderEntity(phantom,phantom.posX-x,phantom.posY-y+(kind==IntoxicationRules.FALSE_ITEM?.06*Math.sin(ticks*.16):0),phantom.posZ-z,phantom.rotationYaw,pt,true);}catch(RuntimeException ex){org.apache.logging.log4j.LogManager.getLogger("DrinkCraft").warn("Hallucination renderer unavailable",ex);phantom=null;}finally{RenderHelper.disableStandardItemLighting();GlStateManager.color(1f,1f,1f,1f);GlStateManager.popMatrix();}
    }
    @SubscribeEvent public void overlay(RenderGameOverlayEvent.Post e){if(e.getType()!=RenderGameOverlayEvent.ElementType.ALL||noticeTicks<=0)return;Minecraft mc=Minecraft.getMinecraft();if(mc.gameSettings.hideGUI)return;int w=e.getResolution().getScaledWidth();mc.fontRenderer.drawStringWithShadow(notice,(w-mc.fontRenderer.getStringWidth(notice))/2,13,0xffd0b1e6);}
}
