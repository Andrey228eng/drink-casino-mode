package ru.drinkcraft;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid=DrinkCraft.ID,name="DrinkCraft & Casino",version=DrinkCraft.VERSION, acceptedMinecraftVersions="[1.12.2]", dependencies="required-after:forge@[14.23.5.2860,)")
public class DrinkCraft {
    public static final String ID="drinkcraft", VERSION="0.8.0";
    @Mod.Instance(ID) public static DrinkCraft INSTANCE;
    @SidedProxy(clientSide="ru.drinkcraft.ClientProxy",serverSide="ru.drinkcraft.CommonProxy") public static CommonProxy PROXY;
    public static final CreativeTabs TAB=new CreativeTabs(ID) { @Override public ItemStack getTabIconItem(){return new ItemStack(DRINK,1,1);} };
    public static final DrinkItem DRINK=new DrinkItem();
    public static final Item INGREDIENT=new IngredientItem();
    public static final Item BOOK=new BookItem();
    public static final RewardItem REWARD=new RewardItem();
    public static final Item TROPHY=new Item().setRegistryName(ID,"trophy").setUnlocalizedName(ID+".trophy").setCreativeTab(TAB).setMaxStackSize(1);
    public static final String[] STATIONS={"fermenter","distiller","aging_barrel","mixing_station"};
    public static final String[] GAMES={"slots","roulette","blackjack","wheel"};
    public static final MachineBlock[] MACHINES=new MachineBlock[4];
    public static final CasinoBlock[] CASINOS=new CasinoBlock[4];
    public static final CasinoFurniture CASINO_FURNITURE=new CasinoFurniture();
    public static final CasinoBarCounter BAR_COUNTER=new CasinoBarCounter();
    static {for(int i=0;i<4;i++){MACHINES[i]=new MachineBlock(i); CASINOS[i]=new CasinoBlock(i);}}
    @Mod.EventHandler public void preInit(FMLPreInitializationEvent event){
        GameRegistry.registerTileEntity(MachineTile.class,new ResourceLocation(ID,"machine"));
        GameRegistry.registerWorldGenerator(new Structures(),20);
        VillageWorkshop.register();
        VillageGarbage.register();
        WorldExtras extras=new WorldExtras();
        GameRegistry.registerWorldGenerator(extras,21);
        MinecraftForge.EVENT_BUS.register(extras);
        MinecraftForge.EVENT_BUS.register(new CasinoWorldgen());
        MinecraftForge.addGrassSeed(new ItemStack(SnackItems.CUCUMBER_SEEDS),2);
        NetworkRegistry.INSTANCE.registerGuiHandler(this,new GuiHandler());
        MinecraftForge.EVENT_BUS.register(new PlayerEvents());
        MinecraftForge.EVENT_BUS.register(new Equipment());
        EffectNetwork.register();
        PROXY.init();
    }
    @Mod.EventBusSubscriber(modid=ID) public static class Registration {
        @SubscribeEvent public static void entities(RegistryEvent.Register<net.minecraftforge.fml.common.registry.EntityEntry> e){StreetMobs.register(e.getRegistry());}
        @SubscribeEvent public static void recipes(RegistryEvent.Register<net.minecraft.item.crafting.IRecipe> e){CocktailRecipes.register(e.getRegistry());}
        @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> e){for(Block b:MACHINES)e.getRegistry().register(b);for(Block b:CASINOS)e.getRegistry().register(b);e.getRegistry().registerAll(PartyItems.BUSH,PartyItems.BIN,CASINO_FURNITURE,SnackItems.CROP,BAR_COUNTER);}
        @SubscribeEvent public static void items(RegistryEvent.Register<Item> e){
            e.getRegistry().registerAll(DRINK,INGREDIENT,BOOK,TROPHY,REWARD);
            e.getRegistry().registerAll(Equipment.ALL);
            e.getRegistry().registerAll(PartyItems.ALL);
            e.getRegistry().registerAll(SnackItems.ALL);
            e.getRegistry().register(new ItemBlock(PartyItems.BIN).setRegistryName(PartyItems.BIN.getRegistryName()));
            for(Block b:MACHINES)e.getRegistry().register(new ItemBlock(b).setRegistryName(b.getRegistryName()));
            for(Block b:CASINOS)e.getRegistry().register(new ItemBlock(b).setRegistryName(b.getRegistryName()));
            e.getRegistry().register(new ItemBlock(CASINO_FURNITURE).setRegistryName(CASINO_FURNITURE.getRegistryName()));
            e.getRegistry().register(new ItemBlock(BAR_COUNTER).setRegistryName(BAR_COUNTER.getRegistryName()));
        }
    }
    static class IngredientItem extends Item {
        IngredientItem(){setRegistryName(ID,"ingredient");setUnlocalizedName(ID+".ingredient");setCreativeTab(TAB);setHasSubtypes(true);}
        @Override public String getUnlocalizedName(ItemStack stack){return "item."+ID+".ingredient."+Catalog.safeIngredient(stack.getMetadata());}
        @Override public void getSubItems(CreativeTabs tab,NonNullList<ItemStack> items){if(isInCreativeTab(tab))for(int i=0;i<Catalog.INGREDIENTS.length;i++)items.add(new ItemStack(this,1,i));}
    }
}
