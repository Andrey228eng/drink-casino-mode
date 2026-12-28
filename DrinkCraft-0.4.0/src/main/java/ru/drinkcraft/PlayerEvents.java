package ru.drinkcraft;
import java.util.*;
import net.minecraft.entity.player.*;
import net.minecraft.init.*;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.*;
import net.minecraft.util.*;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraft.entity.item.EntityItem;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class PlayerEvents {
    static NBTTagCompound data(EntityPlayer p){NBTTagCompound root=p.getEntityData();if(!root.hasKey(EntityPlayer.PERSISTED_NBT_TAG,10))root.setTag(EntityPlayer.PERSISTED_NBT_TAG,new NBTTagCompound());NBTTagCompound per=root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);if(!per.hasKey("DrinkCraft",10))per.setTag("DrinkCraft",new NBTTagCompound());return per.getCompoundTag("DrinkCraft");}
    static boolean has(EntityPlayer p,int id){return data(p).getBoolean("d"+id);}
    static int count(EntityPlayer p){int n=0;for(int i=0;i<Catalog.COUNT;i++)if(has(p,i))n++;return n;}
    static int drunk(EntityPlayer p){return Math.max(0,Math.min(100,data(p).getInteger("drunk")));}
    static void msg(EntityPlayer p,String s){p.sendMessage(new TextComponentString("§6[DrinkCraft] §r"+s));}
    static void give(EntityPlayer p,ItemStack s){if(s.isEmpty())return;p.inventory.addItemStackToInventory(s);if(!s.isEmpty())p.dropItem(s,false);}
    static void hiccup(EntityPlayer p){ModSounds.world(p,1,.75f);EffectNetwork.send(p,IntoxicationRules.HICCUP,drunk(p));}
    static void vision(EntityPlayer p,int type,boolean genuine){if(p.world.isRemote||!(p instanceof EntityPlayerMP))return;EffectNetwork.send(p,type,Math.max(35,drunk(p)));ModSounds.personal(p,3,.8f);NBTTagCompound n=data(p);if(genuine){n.setBoolean("hallucinated",true);n.setInteger("fxCooldown",IntoxicationRules.interval(drunk(p),p.getRNG().nextInt()));Achievements.check(p);}}
    static void joke(EntityPlayer p,int type){if(type==0)hiccup(p);else if(type==1){EffectNetwork.send(p,IntoxicationRules.BUBBLES,drunk(p));if(p.world instanceof WorldServer)((WorldServer)p.world).spawnParticle(EnumParticleTypes.VILLAGER_HAPPY,p.posX,p.posY+1,p.posZ,10,.4,.5,.4,.04);}else{EffectNetwork.send(p,IntoxicationRules.HEARTBEAT,drunk(p));ModSounds.personal(p,3,.65f);}}
    static void drink(EntityPlayer p,Catalog.Drink d,int quality){
        NBTTagCompound n=data(p);int before=drunk(p),after=Math.min(100,before+d.alcohol+(quality==0?8:0));long now=p.world.getTotalWorldTime();
        boolean mixed=before>=25&&n.hasKey("lastGroup")&&n.getInteger("lastGroup")!=d.group&&now-n.getLong("lastSip")>=0&&now-n.getLong("lastSip")<160;
        n.setInteger("habitDrinks",Math.min(PartyRules.HABIT_DRINKS,n.getInteger("habitDrinks")+1));n.setInteger("drySeconds",0);n.setLong("lastSip",now);n.setInteger("lastGroup",d.group);n.setInteger("drunk",after);ModSounds.world(p,0,.8f);
        if(!has(p,d.id)){n.setBoolean("d"+d.id,true);msg(p,"Новый напиток: §e"+d.ru+" §7("+count(p)+"/80)");}
        if(quality==4)n.setBoolean("legendary",true);
        Potion effect=d.potion();if(effect!=null&&quality>0){int duration=d.seconds*20*(70+quality*20)/100;PotionEffect old=p.getActivePotionEffect(effect);if(old==null||old.getAmplifier()<=d.amp)p.addPotionEffect(new PotionEffect(effect,duration,d.amp));}
        if((mixed||after>=80||quality==0)&&n.getInteger("retchCooldown")<=0){vomit(p);n.setInteger("drunk",Math.max(0,after-15));n.setBoolean("vomited",true);n.setInteger("retchCooldown",4);}
        boolean specialVision=false;
        if(d.id==21){vision(p,IntoxicationRules.CHICKEN,true);specialVision=true;}
        if(d.id==22){vision(p,IntoxicationRules.GHOST,true);specialVision=true;}
        if(d.id==23){p.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST,160,1));p.addPotionEffect(new PotionEffect(MobEffects.GLOWING,160,0));}
        if(d.id==30){joke(p,1);}
        if(d.id==31){p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA,160,0));p.addPotionEffect(new PotionEffect(MobEffects.SPEED,160,2));if(!p.isRiding()){double ox=p.posX,oy=p.posY,oz=p.posZ;for(int tries=0;tries<6;tries++){double x=ox+(p.getRNG().nextDouble()-.5)*8,z=oz+(p.getRNG().nextDouble()-.5)*8;if(!p.world.isBlockLoaded(new net.minecraft.util.math.BlockPos(x,oy,z)))continue;if(p.attemptTeleport(x,oy,z)){p.world.playSound(null,p.getPosition(),SoundEvents.ENTITY_ENDERMEN_TELEPORT,SoundCategory.PLAYERS,.6f,1.1f);break;}}}}
        // Guaranteed initial cues, not dependent on a rare random roll.
        if(!specialVision&&IntoxicationRules.firstVision(before,after))vision(p,IntoxicationRules.visionType(p.getRNG().nextInt()),true);
        else if(!specialVision&&IntoxicationRules.firstJoke(before,after)){hiccup(p);n.setInteger("fxCooldown",4);}
        if(after>=100){p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,100,2));msg(p,"§cПерсонаж едва держится на ногах!");}
        applyBlindness(p,drunk(p));
        Achievements.check(p);p.sendStatusMessage(new TextComponentString("§eОпьянение: "+drunk(p)+"%"),true);
    }
    /** Vanilla 12-second blindness, refreshed only above 85%; it expires naturally
     * on sobering, without deleting another mod or potion's blindness. */
    private static void applyBlindness(EntityPlayer p,int level){
        if(p.world.isRemote||p.isSpectator()||!IntoxicationRules.blind(level))return;
        PotionEffect old=p.getActivePotionEffect(MobEffects.BLINDNESS);
        if(IntoxicationRules.renewBlind(level,old==null?0:old.getDuration(),old==null?0:old.getAmplifier()))p.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS,IntoxicationRules.BLIND_TICKS,0));
    }
    private static void vomit(EntityPlayer p){p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA,120,0));p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,80,1));p.getFoodStats().setFoodLevel(Math.max(0,p.getFoodStats().getFoodLevel()-2));ModSounds.world(p,2,.75f);if(p.world instanceof WorldServer)((WorldServer)p.world).spawnParticle(EnumParticleTypes.SLIME,p.posX,p.posY+1.3,p.posZ,30,.5,.2,.5,.09);msg(p,"§aОй! Персонажа стошнило.");}
    static boolean hasBook(EntityPlayer p){for(ItemStack s:p.inventory.mainInventory)if(s.getItem()==DrinkCraft.BOOK)return true;return p.getHeldItemOffhand().getItem()==DrinkCraft.BOOK;}
    static void ensureBook(EntityPlayer p){if(p.world.isRemote)return;NBTTagCompound n=data(p);if(hasBook(p)){n.setBoolean("bookGranted",true);n.setBoolean("bookPending",false);return;}p.inventory.addItemStackToInventory(new ItemStack(DrinkCraft.BOOK));if(hasBook(p)){p.inventory.markDirty();n.setBoolean("bookGranted",true);n.setBoolean("bookPending",false);msg(p,"Энциклопедия напитков добавлена в инвентарь.");}else n.setBoolean("bookPending",true);}
    @SubscribeEvent public void onCrafted(net.minecraftforge.fml.common.gameevent.PlayerEvent.ItemCraftedEvent e){
        if(!e.player.world.isRemote&&e.crafting.getItem()==DrinkCraft.DRINK&&e.crafting.getMetadata()>=0&&e.crafting.getMetadata()<Catalog.COUNT&&Catalog.DRINKS[e.crafting.getMetadata()].machine==3){
            // A crafted cocktail counts as the mixologist achievement, but doesn't
            // pretend the player used a fourth machine for the workshops milestone.
            data(e.player).setBoolean("handMixed",true);Achievements.check(e.player);
        }
    }
    @SubscribeEvent public void onLogin(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent e){CocktailRecipes.unlock(e.player);if(!data(e.player).getBoolean("bookGranted")||data(e.player).getBoolean("bookPending"))ensureBook(e.player);Achievements.check(e.player);}
    @SubscribeEvent public void onRespawn(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent e){ensureBook(e.player);Achievements.check(e.player);}
    @SubscribeEvent public void protectBook(PlayerDropsEvent e){if(e.getEntityPlayer().world.isRemote)return;Iterator<EntityItem> drops=e.getDrops().iterator();while(drops.hasNext()){EntityItem item=drops.next();if(item.getItem().getItem()==DrinkCraft.BOOK){drops.remove();data(e.getEntityPlayer()).setBoolean("bookPending",true);}}}
    @SubscribeEvent public void clone(PlayerEvent.Clone e){NBTTagCompound previous=data(e.getOriginal());NBTTagCompound current=data(e.getEntityPlayer());current.merge(previous.copy());if(e.isWasDeath()){current.setInteger("drunk",0);current.setInteger("fxCooldown",0);current.setInteger("retchCooldown",0);current.setInteger("drySeconds",0);current.setInteger("smokeCooldown",0);}}
    @SubscribeEvent public void tick(TickEvent.PlayerTickEvent e){if(e.phase!=TickEvent.Phase.END||e.player.world.isRemote)return;EntityPlayer p=e.player;NBTTagCompound n=data(p);if(n.getInteger("smokeCooldown")>0)n.setInteger("smokeCooldown",n.getInteger("smokeCooldown")-1);if(p.ticksExisted%20!=0||!p.isEntityAlive())return;if(n.getBoolean("bookPending"))ensureBook(p);int v=drunk(p);int cooldown=Math.max(0,n.getInteger("fxCooldown")-1);n.setInteger("fxCooldown",cooldown);n.setInteger("retchCooldown",Math.max(0,n.getInteger("retchCooldown")-1));
        if(v>0){if(p.ticksExisted%IntoxicationRules.DECAY_INTERVAL_TICKS==0){v=IntoxicationRules.decay(v);n.setInteger("drunk",v);p.sendStatusMessage(new TextComponentString("§eОпьянение: "+v+"%"),true);}if(v>=60)p.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,45,0));}
        applyBlindness(p,v);
        if(v>=IntoxicationRules.COMEDY_LEVEL&&cooldown==0){int phase=n.getInteger("fxPhase");n.setInteger("fxPhase",(phase+1)%12);if(v>=IntoxicationRules.VISION_LEVEL&&(phase%2==0||!n.getBoolean("hallucinated")))vision(p,IntoxicationRules.visionType(p.getRNG().nextInt()),true);else{joke(p,Math.floorMod(phase,3));n.setInteger("fxCooldown",IntoxicationRules.interval(v,p.getRNG().nextInt()));}}
        // These counters advance only while the player is alive and online.
        if(!p.isSpectator()&&!p.capabilities.isCreativeMode){
            int dry=Math.min(PartyRules.DRY_SECONDS*2,n.getInteger("drySeconds")+1);n.setInteger("drySeconds",dry);if(dry>=PartyRules.DRY_SECONDS*2&&drunk(p)==0)n.setInteger("habitDrinks",0);
            int dizzy=Math.max(0,n.getInteger("dizzyCooldown")-1);n.setInteger("dizzyCooldown",dizzy);
            if(PartyRules.dizzy(n.getInteger("habitDrinks"),dry,drunk(p))&&dizzy==0){p.addPotionEffect(new PotionEffect(MobEffects.NAUSEA,100,0));n.setInteger("dizzyCooldown",60);p.sendStatusMessage(new TextComponentString("§7У персонажа закружилась голова…"),true);}
            if(p.ticksExisted%300==0)StreetMobs.maybeSquirrel(p);
        }
        Equipment.tick(p);Achievements.check(p);
    }
}
