package ru.drinkcraft;

import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.*;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Achievement-only equipment. Old reward IDs remain registered for existing saves. */
public final class Equipment {
    static final Item.ToolMaterial ALLOY=EnumHelper.addToolMaterial("DRINKCRAFT_AMBER",3,2100,10.5f,4f,19);
    static final ItemArmor.ArmorMaterial LEGEND=EnumHelper.addArmorMaterial("DRINKCRAFT_LEGEND","drinkcraft:legend",45,new int[]{4,7,9,4},20,SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND,3f);
    static final ItemArmor.ArmorMaterial TRAVEL=EnumHelper.addArmorMaterial("DRINKCRAFT_TRAVEL","drinkcraft:travel",34,new int[]{3,5,7,3},16,SoundEvents.ITEM_ARMOR_EQUIP_IRON,1.5f);
    static final ItemArmor.ArmorMaterial ALCHEMY=EnumHelper.addArmorMaterial("DRINKCRAFT_ALCHEMY","drinkcraft:alchemy",35,new int[]{3,5,7,3},16,SoundEvents.ITEM_ARMOR_EQUIP_IRON,2f);
    public static final Item LANTERN=setup(new Relic(0),"wanderer_lantern");
    public static final BackpackItem BAG=(BackpackItem)setup(new BackpackItem(18),"explorer_backpack");
    public static final Item PICKAXE=setup(new AmberPickaxe(),"amber_pickaxe");
    public static final Item SWORD=setup(new MistSword(),"mist_blade");
    public static final BackpackItem MASTER_BAG=(BackpackItem)setup(new BackpackItem(36),"master_backpack");
    public static final Item HELMET=setup(new GearArmor(LEGEND,EntityEquipmentSlot.HEAD,0),"legend_helmet");
    public static final Item CHEST=setup(new GearArmor(LEGEND,EntityEquipmentSlot.CHEST,0),"legend_chestplate");
    public static final Item LEGS=setup(new GearArmor(LEGEND,EntityEquipmentSlot.LEGS,0),"legend_leggings");
    public static final Item BOOTS=setup(new GearArmor(LEGEND,EntityEquipmentSlot.FEET,0),"legend_boots");
    public static final Item AXE=setup(new CooperAxe(),"cooper_axe");
    public static final Item RUNNER=setup(new GearArmor(TRAVEL,EntityEquipmentSlot.FEET,1),"runner_boots");
    public static final Item LENS=setup(new Relic(1),"phantom_lens");
    public static final Item MASK=setup(new GearArmor(ALCHEMY,EntityEquipmentSlot.HEAD,2),"alchemist_mask");
    public static final Item STAFF=setup(new Relic(2),"wind_staff");
    public static final Item[] ALL={LANTERN,BAG,PICKAXE,SWORD,MASTER_BAG,HELMET,CHEST,LEGS,BOOTS,AXE,RUNNER,LENS,MASK,STAFF};
    public static final String[] NAMES={"Фонарь странника","Рюкзак старателя","Янтарная кирка","Клинок тумана","Рюкзак мастера","Комплект дворовой легенды (4 части)","Топор бондаря","Сандалии скорохода","Линза миражей","Противогаз","Посох ветра"};
    public static final String[] ABILITIES={"ПКМ: ночное зрение 45 сек","18 дополнительных слотов, ПКМ","Быстрая добыча, +2 опыта с руды","Замедляет монстров; лечение 1 сердца","36 дополнительных слотов, ПКМ","24 брони; полный сет: огнестойкость","ПКМ: спешка II на 12 сек","Скорость +20%, −60% урона от падения","ПКМ: видение в игре, КД 15 сек","Периодически снимает тошноту","ПКМ: отталкивает враждебных мобов"};
    static Item setup(Item item,String name){return item.setRegistryName(DrinkCraft.ID,name).setUnlocalizedName(DrinkCraft.ID+"."+name).setCreativeTab(DrinkCraft.TAB);}
    public static ItemStack[] reward(int id){
        switch(id){
            case 0:return stack(LANTERN);case 1:return stack(BAG);case 2:return stack(PICKAXE);case 3:return stack(SWORD);case 4:return stack(MASTER_BAG);
            case 5:return new ItemStack[]{new ItemStack(HELMET),new ItemStack(CHEST),new ItemStack(LEGS),new ItemStack(BOOTS)};
            case 6:return stack(AXE);case 7:return stack(RUNNER);case 8:return stack(LENS);case 9:return stack(MASK);case 10:return stack(STAFF);default:return new ItemStack[0];
        }
    }
    private static ItemStack[] stack(Item i){return new ItemStack[]{new ItemStack(i)};}
    public static ItemStack icon(int id){return id==5?new ItemStack(CHEST):reward(id)[0];}
    static boolean ready(EntityPlayer p,String key,int secs){
        NBTTagCompound n=PlayerEvents.data(p);long now=p.world.getTotalWorldTime(),until=n.getLong("gearCd."+key);
        if(until>now&&until-now<100000){p.sendStatusMessage(new TextComponentString("§eПерезарядка: "+((until-now+19)/20)+" сек."),true);return false;}
        n.setLong("gearCd."+key,now+20L*secs);return true;
    }
    private static boolean worn(EntityPlayer p,EntityEquipmentSlot slot,Item item){return p.getItemStackFromSlot(slot).getItem()==item;}
    static boolean fullSet(EntityPlayer p){return worn(p,EntityEquipmentSlot.HEAD,HELMET)&&worn(p,EntityEquipmentSlot.CHEST,CHEST)&&worn(p,EntityEquipmentSlot.LEGS,LEGS)&&worn(p,EntityEquipmentSlot.FEET,BOOTS);}
    public static void tick(EntityPlayer p){
        if(p.world.isRemote||p.ticksExisted%20!=0||!p.isEntityAlive())return;
        if(fullSet(p))p.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE,50,0,true,false));
        if(worn(p,EntityEquipmentSlot.HEAD,MASK)&&p.isPotionActive(MobEffects.NAUSEA))p.removePotionEffect(MobEffects.NAUSEA);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public void oreBonus(BlockEvent.BreakEvent e){
        EntityPlayer p=e.getPlayer();
        // Award only when vanilla already awarded ore experience. No bonus from Silk Touch / creative.
        net.minecraft.block.Block block=e.getState().getBlock();
        boolean ore=block==Blocks.COAL_ORE||block==Blocks.DIAMOND_ORE||block==Blocks.EMERALD_ORE||block==Blocks.LAPIS_ORE||block==Blocks.REDSTONE_ORE||block==Blocks.LIT_REDSTONE_ORE||block==Blocks.QUARTZ_ORE;
        if(ore&&!e.isCanceled()&&!p.world.isRemote&&!p.capabilities.isCreativeMode&&p.getHeldItemMainhand().getItem()==PICKAXE&&e.getExpToDrop()>0)e.setExpToDrop(e.getExpToDrop()+2);
    }
    @SubscribeEvent public void onFall(LivingFallEvent e){if(!e.getEntityLiving().world.isRemote&&e.getEntityLiving() instanceof EntityPlayer&&worn((EntityPlayer)e.getEntityLiving(),EntityEquipmentSlot.FEET,RUNNER))e.setDamageMultiplier(e.getDamageMultiplier()*.4f);}
    static class AmberPickaxe extends ItemPickaxe {
        AmberPickaxe(){super(ALLOY);}
        @Override public boolean getIsRepairable(ItemStack a,ItemStack b){return b.getItem()==Items.PRISMARINE_CRYSTALS||super.getIsRepairable(a,b);}
        @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack s,World w,List<String> l,ITooltipFlag f){l.add("§6Янтарный сплав • 2100 прочности");l.add("§7+2 опыта при добыче руды с опытом");l.add("§7Ремонт: кристаллы призмарина");}
    }
    static class MistSword extends ItemSword {
        MistSword(){super(ALLOY);}
        @Override public boolean getIsRepairable(ItemStack a,ItemStack b){return b.getItem()==Items.PRISMARINE_CRYSTALS||super.getIsRepairable(a,b);}
        @Override public boolean hitEntity(ItemStack s,EntityLivingBase target,EntityLivingBase attacker){
            if(!attacker.world.isRemote&&attacker instanceof EntityPlayer&&target instanceof IMob){
                target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,60,1));EntityPlayer p=(EntityPlayer)attacker;
                long now=p.world.getTotalWorldTime();NBTTagCompound n=PlayerEvents.data(p);
                if(n.getLong("mistHeal")<=now&&p.getHealth()<p.getMaxHealth()){p.heal(2f);n.setLong("mistHeal",now+200);}
            }return super.hitEntity(s,target,attacker);
        }
        @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack s,World w,List<String> l,ITooltipFlag f){l.add("§bЗамедление II у враждебных мобов: 3 сек");l.add("§7Лечит 1 сердце при ударе по ним, КД 10 сек");l.add("§7Ремонт: кристаллы призмарина");}
    }
    static class CooperAxe extends ItemAxe {
        CooperAxe(){super(ALLOY,9f,-3.0f);}
        @Override public boolean getIsRepairable(ItemStack a,ItemStack b){return b.getItem()==Items.PRISMARINE_CRYSTALS||super.getIsRepairable(a,b);}
        @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand h){if(!w.isRemote&&ready(p,"axe",45))p.addPotionEffect(new PotionEffect(MobEffects.HASTE,240,1));return new ActionResult<>(EnumActionResult.SUCCESS,p.getHeldItem(h));}
        @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack s,World w,List<String> l,ITooltipFlag f){l.add("§6Мощный инструмент бондаря");l.add("§7ПКМ: спешка II (12 сек), КД 45 сек");l.add("§7Ремонт: кристаллы призмарина");}
    }
    static class GearArmor extends ItemArmor {
        private final int type;
        GearArmor(ArmorMaterial material,EntityEquipmentSlot slot,int type){super(material,0,slot);this.type=type;}
        @SideOnly(Side.CLIENT) @Override public net.minecraft.client.model.ModelBiped getArmorModel(EntityLivingBase entity,ItemStack stack,EntityEquipmentSlot slot,net.minecraft.client.model.ModelBiped original){if(slot!=EntityEquipmentSlot.HEAD)return original;if(type==0)return PartyClient.capModel(original);if(type==2)return PartyClient.maskModel(original);return original;}
        @Override public String getArmorTexture(ItemStack stack,net.minecraft.entity.Entity entity,EntityEquipmentSlot slot,String layer){if(slot!=EntityEquipmentSlot.HEAD)return null;return type==0?"drinkcraft:textures/models/armor/flat_cap.png":type==2?"drinkcraft:textures/models/armor/gas_mask.png":null;}
        @Override public boolean getIsRepairable(ItemStack a,ItemStack b){return b.getItem()==Items.PRISMARINE_CRYSTALS||super.getIsRepairable(a,b);}
        @Override public com.google.common.collect.Multimap<String,net.minecraft.entity.ai.attributes.AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot){
            com.google.common.collect.Multimap<String,net.minecraft.entity.ai.attributes.AttributeModifier> m=super.getItemAttributeModifiers(slot);
            if(type==1&&slot==EntityEquipmentSlot.FEET)m.put(net.minecraft.entity.SharedMonsterAttributes.MOVEMENT_SPEED.getName(),new net.minecraft.entity.ai.attributes.AttributeModifier(java.util.UUID.fromString("94ce86fb-d73e-4e8d-922d-ca0d5f522209"),"DrinkCraft runner",.20,2));
            return m;
        }
        @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack s,World w,List<String> l,ITooltipFlag f){
            l.add(type==0?"§6Дворовая легенда: 4 части → огнестойкость":type==1?"§b+20% к скорости, −60% урона от падения":"§aСнимает тошноту раз в секунду");
            l.add("§7Ремонт: кристаллы призмарина");
        }
    }
    static class Relic extends Item {
        final int type;
        Relic(int type){this.type=type;setMaxStackSize(1);}
        @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand h){
            ItemStack s=p.getHeldItem(h);if(w.isRemote)return new ActionResult<>(EnumActionResult.SUCCESS,s);
            if(type==0&&ready(p,"lantern",60)){p.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION,900,0));w.playSound(null,p.getPosition(),SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE,SoundCategory.PLAYERS,.6f,1.2f);}
            else if(type==1&&ready(p,"lens",15))PlayerEvents.vision(p,IntoxicationRules.visionType(p.getRNG().nextInt()),false);
            else if(type==2&&ready(p,"staff",25)){
                for(EntityLivingBase mob:w.getEntitiesWithinAABB(EntityLivingBase.class,p.getEntityBoundingBox().grow(5),ent->ent instanceof IMob)){
                    double x=p.posX-mob.posX,z=p.posZ-mob.posZ;if(x*x+z*z<.01)x=.1;mob.knockBack(p,1.65f,x,z);
                }
                p.addPotionEffect(new PotionEffect(MobEffects.SPEED,100,1));if(w instanceof WorldServer)((WorldServer)w).spawnParticle(EnumParticleTypes.CLOUD,p.posX,p.posY+1,p.posZ,40,1.4,.4,1.4,.15);
                w.playSound(null,p.getPosition(),SoundEvents.ENTITY_ENDERDRAGON_FLAP,SoundCategory.PLAYERS,.7f,1.4f);
            }return new ActionResult<>(EnumActionResult.SUCCESS,s);
        }
        @SideOnly(Side.CLIENT) @Override public void addInformation(ItemStack s,World w,List<String> l,ITooltipFlag f){l.add(type==0?"§eПКМ: ночное зрение 45 сек, КД 60 сек":type==1?"§dПКМ: игровое видение, КД 15 сек":"§bПКМ: волна ветра на враждебных мобов");if(type==2)l.add("§7Скорость II 5 сек, КД 25 сек");}
    }
}
