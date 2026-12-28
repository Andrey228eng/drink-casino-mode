package ru.drinkcraft;
import java.util.UUID;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.*;
import net.minecraft.world.*;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.minecraftforge.registries.IForgeRegistry;

public final class StreetMobs {
    static void register(IForgeRegistry<EntityEntry> r){
        r.register(EntityEntryBuilder.create().entity(Drunk.class).factory(Drunk::new).id(id("drunk"),0).name("drinkcraft.drunk").tracker(64,3,true).egg(0x28364d,0xe6dbca).build());
        r.register(EntityEntryBuilder.create().entity(Squirrel.class).factory(Squirrel::new).id(id("squirrel"),1).name("drinkcraft.squirrel").tracker(48,2,true).egg(0xb76a34,0xf1d2a7).build());
        r.register(EntityEntryBuilder.create().entity(Collector.class).factory(Collector::new).id(id("collector"),2).name("drinkcraft.collector").tracker(64,3,true).egg(0x566149,0xbbbb9f).build());
        r.register(EntityEntryBuilder.create().entity(Dealer.class).factory(Dealer::new).id(id("dealer"),3).name("drinkcraft.dealer").tracker(64,3,true).egg(0x26312c,0xbd9c5e).build());
        r.register(EntityEntryBuilder.create().entity(Bartender.class).factory(Bartender::new).id(id("bartender"),4).name("drinkcraft.bartender").tracker(64,3,true).egg(0x3c2731,0xe7d7b6).build());
    }
    static ResourceLocation id(String s){return new ResourceLocation(DrinkCraft.ID,s);}
    public static class Drunk extends EntityZombie {
        public Drunk(World w){super(w);}
        @Override protected void applyEntityAttributes(){super.applyEntityAttributes();getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getBaseValue()+1.5);}
        @Override protected void setEquipmentBasedOnDifficulty(DifficultyInstance d){setItemStackToSlot(EntityEquipmentSlot.MAINHAND,new ItemStack(PartyItems.BROKEN_BOTTLE));setDropChance(EntityEquipmentSlot.MAINHAND,.12f);}
        @Override public IEntityLivingData onInitialSpawn(DifficultyInstance d,IEntityLivingData old){IEntityLivingData result=super.onInitialSpawn(d,old);setChild(false);for(EntityEquipmentSlot slot:new EntityEquipmentSlot[]{EntityEquipmentSlot.HEAD,EntityEquipmentSlot.CHEST,EntityEquipmentSlot.LEGS,EntityEquipmentSlot.FEET})setItemStackToSlot(slot,ItemStack.EMPTY);setEquipmentBasedOnDifficulty(d);return result;}
        @Override protected void dropLoot(boolean recentlyHit,int looting,DamageSource source){super.dropLoot(recentlyHit,looting,source);if(recentlyHit&&rand.nextInt(3)==0)entityDropItem(new ItemStack(PartyItems.SCRAP),0);}
    }
    public static class Squirrel extends EntityMob {
        private UUID owner;private int life=1200;
        public Squirrel(World w){super(w);setSize(.48f,.65f);experienceValue=0;}
        @Override protected void initEntityAI(){tasks.addTask(0,new EntityAISwimming(this));tasks.addTask(1,new EntityAILeapAtTarget(this,.32f));tasks.addTask(2,new EntityAIAttackMelee(this,1.25,true));tasks.addTask(3,new EntityAIWanderAvoidWater(this,1.0));tasks.addTask(4,new EntityAIWatchClosest(this,EntityPlayer.class,8));tasks.addTask(5,new EntityAILookIdle(this));}
        @Override protected void applyEntityAttributes(){super.applyEntityAttributes();getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(6);getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(1);getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(.36);getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(18);}
        void target(EntityPlayer p){owner=p.getUniqueID();setAttackTarget(p);}
        @Override public boolean attackEntityAsMob(Entity e){if(owner==null||!(e instanceof EntityPlayer)||!owner.equals(e.getUniqueID()))return false;return super.attackEntityAsMob(e);}
        @Override public void onLivingUpdate(){super.onLivingUpdate();if(!world.isRemote){EntityPlayer p=owner==null?null:world.getPlayerEntityByUUID(owner);if(--life<=0||world.getDifficulty()==EnumDifficulty.PEACEFUL||(owner!=null&&(p==null||!p.isEntityAlive()||p.isSpectator()||p.capabilities.isCreativeMode||PlayerEvents.drunk(p)<=50||getDistanceSq(p)>32*32))){setDead();return;}if(p!=null)setAttackTarget(p);else if(owner==null){for(EntityPlayer nearby:world.getEntitiesWithinAABB(EntityPlayer.class,getEntityBoundingBox().grow(12),q->q.isEntityAlive()&&!q.isSpectator()&&!q.capabilities.isCreativeMode&&PlayerEvents.drunk(q)>50)){target(nearby);break;}}}}
        @Override protected SoundEvent getAmbientSound(){return SoundEvents.ENTITY_RABBIT_AMBIENT;}
        @Override protected SoundEvent getHurtSound(DamageSource s){return SoundEvents.ENTITY_RABBIT_HURT;}
        @Override protected SoundEvent getDeathSound(){return SoundEvents.ENTITY_RABBIT_DEATH;}
        @Override public void writeEntityToNBT(NBTTagCompound n){super.writeEntityToNBT(n);if(owner!=null)n.setUniqueId("dcOwner",owner);n.setInteger("dcLife",life);}
        @Override public void readEntityFromNBT(NBTTagCompound n){super.readEntityFromNBT(n);if(n.hasUniqueId("dcOwner"))owner=n.getUniqueId("dcOwner");if(n.hasKey("dcLife"))life=Math.max(0,Math.min(1200,n.getInteger("dcLife")));}
    }
    static void maybeSquirrel(EntityPlayer p){
        if(p.world.isRemote||p.isSpectator()||p.capabilities.isCreativeMode||p.world.getDifficulty()==EnumDifficulty.PEACEFUL||p.getRNG().nextInt(100)>=PartyRules.squirrelChance(PlayerEvents.drunk(p)))return;
        if(!p.world.getEntitiesWithinAABB(Squirrel.class,p.getEntityBoundingBox().grow(24),s->p.getUniqueID().equals(s.owner)).isEmpty())return;
        for(int i=0;i<12;i++){double angle=p.getRNG().nextDouble()*Math.PI*2;int dist=4+p.getRNG().nextInt(4);BlockPos foot=new BlockPos(p.posX+Math.cos(angle)*dist,p.posY,p.posZ+Math.sin(angle)*dist);for(int dy=-1;dy<=1;dy++){BlockPos at=foot.add(0,dy,0);if(!p.world.isBlockLoaded(at)||!p.world.getBlockState(at.down()).isSideSolid(p.world,at.down(),EnumFacing.UP)||!p.world.isAirBlock(at)||!p.world.isAirBlock(at.up()))continue;Squirrel s=new Squirrel(p.world);s.setPosition(at.getX()+.5,at.getY(),at.getZ()+.5);if(!p.world.getCollisionBoxes(s,s.getEntityBoundingBox()).isEmpty()||!p.world.checkNoEntityCollision(s.getEntityBoundingBox(),s))continue;s.target(p);if(p.world.spawnEntity(s)){PlayerEvents.msg(p,"Белка! Она не отстаёт…");return;}}}
    }
    public static abstract class Trader extends EntityVillager {
        enum Role { COLLECTOR, DEALER, BARTENDER }
        private MerchantRecipeList offers;
        private final Role role;
        Trader(World w,Role role){super(w);this.role=role;setNoAI(true);enablePersistence();}
        private static void offer(MerchantRecipeList list,ItemStack buy,ItemStack sell){list.add(new MerchantRecipe(buy,ItemStack.EMPTY,sell,0,Integer.MAX_VALUE));}
        private static ItemStack chips(int count){return new ItemStack(PartyItems.CHIP,count);}
        @Override public boolean processInteract(EntityPlayer p,EnumHand hand){if(hand!=EnumHand.MAIN_HAND||p.isSneaking()||!isEntityAlive()||isChild())return false;if(!world.isRemote&&getCustomer()==null){setCustomer(p);p.displayVillagerTradeGui(this);}return true;}
        @Override public MerchantRecipeList getRecipes(EntityPlayer p){
            if(offers!=null)return offers;
            offers=new MerchantRecipeList();
            if(role==Role.DEALER){
                net.minecraft.item.Item[] resources={Items.IRON_INGOT,Items.GOLD_INGOT,Items.EMERALD,Items.DIAMOND};
                for(int i=0;i<resources.length;i++){
                    offer(offers,chips(PartyRules.EXCHANGE[i]),new ItemStack(resources[i]));
                    offer(offers,new ItemStack(resources[i]),chips(CasinoTradeRules.RESOURCE_BUYBACK[i]));
                }
                net.minecraft.block.Block[] ores={Blocks.IRON_ORE,Blocks.GOLD_ORE,Blocks.EMERALD_ORE,Blocks.DIAMOND_ORE,Blocks.COAL_ORE,Blocks.REDSTONE_ORE,Blocks.LAPIS_ORE,Blocks.QUARTZ_ORE};
                for(int i=0;i<ores.length;i++)offer(offers,new ItemStack(ores[i]),chips(CasinoTradeRules.ORE_BUYBACK[i]));
                ItemStack[] extra={new ItemStack(Items.COAL,CasinoTradeRules.EXTRA_COUNT[0],0),new ItemStack(Items.REDSTONE,CasinoTradeRules.EXTRA_COUNT[1]),new ItemStack(Items.DYE,CasinoTradeRules.EXTRA_COUNT[2],4),new ItemStack(Items.QUARTZ,CasinoTradeRules.EXTRA_COUNT[3])};
                for(int i=0;i<extra.length;i++)offer(offers,extra[i],chips(CasinoTradeRules.EXTRA_CHIPS[i]));
            }else if(role==Role.BARTENDER){
                for(int i=0;i<CasinoTradeRules.BAR_DRINK_IDS.length;i++)offer(offers,chips(CasinoTradeRules.BAR_DRINK_PRICE[i]),DrinkItem.make(CasinoTradeRules.BAR_DRINK_IDS[i],1));
                for(int i=0;i<SnackItems.SNACKS.length;i++)offer(offers,chips(SnackRules.CHIP_PRICE[i]),new ItemStack(SnackItems.SNACKS[i]));
            }else{
                offer(offers,new ItemStack(PartyItems.SCRAP,2),chips(1));offer(offers,new ItemStack(Items.ROTTEN_FLESH,8),chips(1));offer(offers,new ItemStack(Items.BONE,8),chips(1));offer(offers,new ItemStack(Items.BOWL,6),chips(1));
            }
            return offers;
        }
        @Override public void setRecipes(MerchantRecipeList recipes){offers=recipes;}
        @Override public void useRecipe(MerchantRecipe recipe){recipe.incrementToolUses();playSound(SoundEvents.ENTITY_VILLAGER_YES,.8f,1);}
        @Override public void onLivingUpdate(){super.onLivingUpdate();if(!world.isRemote&&getCustomer()!=null&&(!getCustomer().isEntityAlive()||getDistanceSq(getCustomer())>64))setCustomer(null);}
        @Override public net.minecraft.util.text.ITextComponent getDisplayName(){return new net.minecraft.util.text.TextComponentTranslation("entity.drinkcraft."+role.name().toLowerCase(java.util.Locale.ROOT)+".name");}
    }
    public static class Collector extends Trader {public Collector(World w){super(w,Role.COLLECTOR);}}
    public static class Dealer extends Trader {public Dealer(World w){super(w,Role.DEALER);}}
    public static class Bartender extends Trader {public Bartender(World w){super(w,Role.BARTENDER);}}
    private StreetMobs(){}
}
