package ru.drinkcraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.model.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;


/** All effects are client-only, time-bounded and reset on disconnect or death. */
public final class PartyClient {
    private static final ResourceLocation BUTTERFLY=StreetMobs.id("textures/entity/dream_butterfly.png");
    private static final ResourceLocation DRUNK=StreetMobs.id("textures/entity/drunk.png"),SQUIRREL=StreetMobs.id("textures/entity/squirrel.png"),COLLECTOR=StreetMobs.id("textures/entity/collector.png"),DEALER=StreetMobs.id("textures/entity/dealer.png"),BARTENDER=StreetMobs.id("textures/entity/bartender.png");
    private int neonTicks,neonColor,butterflyTicks,smokeTicks;private EnumHand smokeHand;private World world;
    static void registerRenderers(){
        RenderingRegistry.registerEntityRenderingHandler(StreetMobs.Drunk.class,manager->new RenderZombie(manager){@Override protected ResourceLocation getEntityTexture(EntityZombie e){return DRUNK;}});
        RenderingRegistry.registerEntityRenderingHandler(StreetMobs.Squirrel.class,manager->new RenderLiving<StreetMobs.Squirrel>(manager,new SquirrelModel(),.25f){@Override protected ResourceLocation getEntityTexture(StreetMobs.Squirrel e){return SQUIRREL;}});
        RenderingRegistry.registerEntityRenderingHandler(StreetMobs.Collector.class,manager->new RenderVillager(manager){@Override protected ResourceLocation getEntityTexture(EntityVillager e){return COLLECTOR;}});
        RenderingRegistry.registerEntityRenderingHandler(StreetMobs.Dealer.class,manager->new RenderVillager(manager){@Override protected ResourceLocation getEntityTexture(EntityVillager e){return DEALER;}});
        RenderingRegistry.registerEntityRenderingHandler(StreetMobs.Bartender.class,manager->new RenderVillager(manager){@Override protected ResourceLocation getEntityTexture(EntityVillager e){return BARTENDER;}});
    }
    void receive(int type,int strength){Minecraft mc=Minecraft.getMinecraft();if(mc.world==null||mc.player==null||!mc.player.isEntityAlive())return;if(world!=mc.world){neonTicks=butterflyTicks=smokeTicks=0;}world=mc.world;
        if(type>=IntoxicationRules.NEON_VIOLET&&type<=IntoxicationRules.NEON_RED){neonColor=type-IntoxicationRules.NEON_VIOLET;neonTicks=20*Math.max(1,Math.min(60,strength));}
        else if(type==IntoxicationRules.SMOKE_MAIN||type==IntoxicationRules.SMOKE_OFF){smokeTicks=30;smokeHand=type==IntoxicationRules.SMOKE_MAIN?EnumHand.MAIN_HAND:EnumHand.OFF_HAND;}
        else if(type==IntoxicationRules.BUTTERFLIES)butterflyTicks=20*Math.max(1,Math.min(60,strength));
    }
    @SubscribeEvent public void tick(TickEvent.ClientTickEvent e){if(e.phase!=TickEvent.Phase.END)return;Minecraft mc=Minecraft.getMinecraft();if(mc.world!=world||mc.player==null||!mc.player.isEntityAlive()){neonTicks=butterflyTicks=smokeTicks=0;world=null;return;}if(mc.isGamePaused())return;if(neonTicks>0)neonTicks--;if(butterflyTicks>0)butterflyTicks--;if(smokeTicks>0)smokeTicks--;}
    @SubscribeEvent public void hand(RenderSpecificHandEvent e){Minecraft mc=Minecraft.getMinecraft();if(smokeTicks<=0||world!=mc.world||e.getHand()!=smokeHand||mc.player==null)return;ItemStack current=e.getItemStack();if(!current.isEmpty()&&!(current.getItem() instanceof PartyItems.Pack)&&current.getItem()!=PartyItems.ROLL)return;
        e.setCanceled(true);boolean right=(smokeHand==EnumHand.MAIN_HAND)==(mc.player.getPrimaryHand()==EnumHandSide.RIGHT);float sign=right?1:-1;float phase=MathHelper.clamp((30-smokeTicks+e.getPartialTicks())/30f,0,1);float lift=MathHelper.sin(phase*(float)Math.PI);GlStateManager.pushMatrix();try{
            GlStateManager.translate(sign*(.55f-.43f*lift),-.56f+.38f*lift,-.72f);GlStateManager.rotate(sign*(-36+42*lift),0,1,0);GlStateManager.rotate(-55+32*lift,1,0,0);GlStateManager.scale(.8f,.8f,.8f);
            Render<?> renderer=mc.getRenderManager().getEntityRenderObject(mc.player);if(renderer instanceof RenderPlayer&&!mc.player.isInvisible()){GlStateManager.pushMatrix();try{GlStateManager.translate(sign*.08f,-.45f,.13f);GlStateManager.rotate(-55,1,0,0);GlStateManager.rotate(sign*15,0,0,1);mc.getTextureManager().bindTexture(mc.player.getLocationSkin());if(right)((RenderPlayer)renderer).renderRightArm(mc.player);else ((RenderPlayer)renderer).renderLeftArm(mc.player);}finally{GlStateManager.popMatrix();}}
            mc.getRenderItem().renderItem(new ItemStack(PartyItems.CIGARETTE),mc.player,right?ItemCameraTransforms.TransformType.FIRST_PERSON_RIGHT_HAND:ItemCameraTransforms.TransformType.FIRST_PERSON_LEFT_HAND,!right);
        }finally{GlStateManager.popMatrix();}
    }
    @SubscribeEvent public void overlay(RenderGameOverlayEvent.Post e){if(e.getType()!=RenderGameOverlayEvent.ElementType.ALL)return;Minecraft mc=Minecraft.getMinecraft();if(mc.world!=world||mc.player==null||mc.gameSettings.hideGUI)return;int w=e.getResolution().getScaledWidth(),h=e.getResolution().getScaledHeight();
        // Destination-color blending computes inverted pixels without a shader dependency.
        // Save/restore all altered state; the effect is steady, not flashing.
        if(neonTicks>0){float[][] colors={{1,.27f,.98f},{.33f,1,.28f},{1,.27f,.30f}};float[] c=colors[neonColor];GlStateManager.disableDepth();GlStateManager.depthMask(false);GlStateManager.disableTexture2D();GlStateManager.enableBlend();GlStateManager.disableAlpha();try{
            GlStateManager.tryBlendFuncSeparate(775,0,1,0);Tessellator t=Tessellator.getInstance();BufferBuilder b=t.getBuffer();b.begin(7,DefaultVertexFormats.POSITION_COLOR);b.pos(0,h,0).color(c[0],c[1],c[2],1).endVertex();b.pos(w,h,0).color(c[0],c[1],c[2],1).endVertex();b.pos(w,0,0).color(c[0],c[1],c[2],1).endVertex();b.pos(0,0,0).color(c[0],c[1],c[2],1).endVertex();t.draw();
        }finally{GlStateManager.tryBlendFuncSeparate(770,771,1,0);GlStateManager.enableAlpha();GlStateManager.disableBlend();GlStateManager.enableTexture2D();GlStateManager.depthMask(true);GlStateManager.enableDepth();GlStateManager.color(1,1,1,1);}}
        if(butterflyTicks>0){mc.getTextureManager().bindTexture(BUTTERFLY);GlStateManager.enableBlend();GlStateManager.tryBlendFuncSeparate(770,771,1,0);float time=(mc.player.ticksExisted+e.getPartialTicks())*.045f;try{for(int i=0;i<5;i++){float angle=time+i*1.25f;float x=w*(.5f+.34f*MathHelper.sin(angle)),y=h*(.45f+.25f*MathHelper.cos(angle*1.3f));float flap=.5f+.5f*Math.abs(MathHelper.sin(time*8+i));GlStateManager.pushMatrix();try{GlStateManager.translate(x,y,0);GlStateManager.scale(flap,1,1);GlStateManager.color(.95f,1f-.08f*(i%3),1f,.88f);Gui.drawModalRectWithCustomSizedTexture(-12,-12,0,0,24,24,24,24);}finally{GlStateManager.popMatrix();}}}finally{GlStateManager.color(1,1,1,1);GlStateManager.disableBlend();}}
    }
    static class SquirrelModel extends ModelBase {
        final ModelRenderer body,head,tail,tailTip;final ModelRenderer[] legs=new ModelRenderer[4];
        SquirrelModel(){textureWidth=64;textureHeight=32;body=new ModelRenderer(this,0,0);body.addBox(-2.5f,-3,-4,5,5,8);body.setRotationPoint(0,18,0);head=new ModelRenderer(this,26,0);head.addBox(-2,-3,-3,4,4,4);head.setRotationPoint(0,16,-4);head.addBox(-2.2f,-5,-1,1,2,1);head.addBox(1.2f,-5,-1,1,2,1);tail=new ModelRenderer(this,0,14);tail.addBox(-2,-7,0,4,8,4);tail.setRotationPoint(0,18,3);tailTip=new ModelRenderer(this,18,16);tailTip.addBox(-2,-4,-1,4,4,4);tailTip.setRotationPoint(0,-6,2);tail.addChild(tailTip);for(int i=0;i<4;i++){legs[i]=new ModelRenderer(this,38,12);legs[i].addBox(-1,0,-1,2,3,2);legs[i].setRotationPoint(i%2==0?-1.7f:1.7f,21,i<2?-2.8f:2.8f);}}
        @Override public void render(Entity e,float limb,float amount,float age,float yaw,float pitch,float scale){head.rotateAngleY=yaw*.01745f;head.rotateAngleX=pitch*.01745f;tail.rotateAngleX=.4f+MathHelper.cos(age*.2f)*.15f;for(int i=0;i<4;i++)legs[i].rotateAngleX=MathHelper.cos(limb*1.1f+(i==0||i==3?0:(float)Math.PI))*1.15f*amount;body.render(scale);head.render(scale);tail.render(scale);for(ModelRenderer leg:legs)leg.render(scale);}
    }
    private static FlatCap cap;
    static ModelBiped capModel(ModelBiped original){if(cap==null)cap=new FlatCap();cap.setModelAttributes(original);cap.setVisible(false);cap.bipedHead.showModel=true;return cap;}
    static class FlatCap extends ModelBiped {
        FlatCap(){super(0,0,64,64);bipedHead=new ModelRenderer(this,0,0);bipedHead.addBox(-4.5f,-8.6f,-4.5f,9,3,9,.05f);ModelRenderer crown=new ModelRenderer(this,0,14);crown.addBox(-4,-9.6f,-3.5f,8,2,8);bipedHead.addChild(crown);ModelRenderer visor=new ModelRenderer(this,0,26);visor.addBox(-4,-6.8f,-6.3f,8,1,4);bipedHead.addChild(visor);ModelRenderer button=new ModelRenderer(this,0,36);button.addBox(-.5f,-10.0f,0,1,1,1);bipedHead.addChild(button);bipedHeadwear=new ModelRenderer(this,0,0);}
    }
    private static GasMask mask;
    static ModelBiped maskModel(ModelBiped original){if(mask==null)mask=new GasMask();mask.setModelAttributes(original);mask.setVisible(false);mask.bipedHead.showModel=true;return mask;}
    /** Original full-face respirator, broad visor, rubber straps and twin cartridges. */
    static class GasMask extends ModelBiped {
        GasMask(){super(0,0,128,64);bipedHead=new ModelRenderer(this,0,0);bipedHeadwear=new ModelRenderer(this,0,0);
            part(bipedHead,0,0,-4.5f,-5.7f,-4.5f,9,2,9);
            part(bipedHead,0,14,-4,-8.1f,-5.4f,8,7,2);
            part(bipedHead,31,14,-3.5f,-7.4f,-5.95f,7,4,1);
            part(bipedHead,55,14,-2,-3.7f,-6.6f,4,4,2);
            part(bipedHead,71,14,-1,-2.5f,-7.1f,2,2,1);
            for(int side:new int[]{-1,1}){
                ModelRenderer filter=new ModelRenderer(this,0,30);filter.setRotationPoint(side*3.8f,-2.8f,-5.6f);filter.rotateAngleY=side*0.32f;
                filter.addBox(-2,-2,-1.7f,4,4,2);part(filter,15,30,-1.5f,-1.5f,-2.5f,3,3,1);
                part(filter,26,30,-2,-1.5f,-2.1f,4,3,1);part(filter,40,30,-1.5f,-2,-2.1f,3,4,1);
                bipedHead.addChild(filter);
            }
        }
        private void part(ModelRenderer parent,int u,int v,float x,float y,float z,int w,int h,int d){ModelRenderer p=new ModelRenderer(this,u,v);p.addBox(x,y,z,w,h,d);parent.addChild(p);}
    }

}
