package ru.drinkcraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
@Mod.EventBusSubscriber(modid=DrinkCraft.ID,value=Side.CLIENT)
public class ClientProxy extends CommonProxy {
    private final ClientEffects effects=new ClientEffects();
    private final PartyClient party=new PartyClient();
    @Override public void init(){net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(effects);net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(party);PartyClient.registerRenderers();}
    @Override public void receiveEffect(int type,int strength){net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(()->{if(type<=IntoxicationRules.BUBBLES)effects.receive(type,strength);else party.receive(type,strength);});}
    @SubscribeEvent public static void registerModels(ModelRegistryEvent e){
        for(int i=0;i<Catalog.COUNT;i++)model(DrinkCraft.DRINK,i,"drink_"+i);
        for(int i=0;i<Catalog.INGREDIENTS.length;i++)model(DrinkCraft.INGREDIENT,i,"ingredient_"+i);
        for(int i=0;i<Achievements.COUNT;i++)model(DrinkCraft.REWARD,i,"reward_"+i);
        for(Item item:SnackItems.ALL)model(item,0,item.getRegistryName().getResourcePath());
        model(Item.getItemFromBlock(DrinkCraft.BAR_COUNTER),0,"bar_counter");
        for(Item item:Equipment.ALL)model(item,0,item.getRegistryName().getResourcePath());
        for(Item item:PartyItems.ALL)if(item!=PartyItems.ROLL)model(item,0,item.getRegistryName().getResourcePath());
        for(int i=0;i<3;i++)model(PartyItems.ROLL,i,"dream_roll_"+i);
        model(Item.getItemFromBlock(PartyItems.BIN),0,"trash_bin");
        model(Item.getItemFromBlock(DrinkCraft.CASINO_FURNITURE),0,"casino_furniture");
        model(DrinkCraft.BOOK,0,"collection");model(DrinkCraft.TROPHY,0,"trophy");
        for(int i=0;i<4;i++){model(Item.getItemFromBlock(DrinkCraft.MACHINES[i]),0,DrinkCraft.STATIONS[i]);model(Item.getItemFromBlock(DrinkCraft.CASINOS[i]),0,DrinkCraft.GAMES[i]);}
    }
    private static void model(Item item,int meta,String path){ModelLoader.setCustomModelResourceLocation(item,meta,new ModelResourceLocation(DrinkCraft.ID+":"+path,"inventory"));}
    @Override public Object gui(int id,EntityPlayer p,World w,int x,int y,int z){Menus.Base menu=GuiHandler.menu(id,p,w,x,y,z);if(menu==null)return null;if(menu instanceof BackpackMenu)return new BackpackGui((BackpackMenu)menu);if(menu instanceof Menus.Casino)return new CasinoGui((Menus.Casino)menu);if(menu instanceof Menus.Book)return new BookGui((Menus.Book)menu);return new DrinkGui(menu);}
}
