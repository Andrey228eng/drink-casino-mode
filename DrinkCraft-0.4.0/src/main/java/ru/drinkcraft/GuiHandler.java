package ru.drinkcraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;
public class GuiHandler implements IGuiHandler {
    static Menus.Base menu(int id,EntityPlayer p,World w,int x,int y,int z){BlockPos pos=new BlockPos(x,y,z);if(id>=0&&id<4&&w.getBlockState(pos).getBlock()==DrinkCraft.MACHINES[id])return new Menus.Machine(p,w,pos,id);if(id>=4&&id<8&&w.getBlockState(pos).getBlock()==DrinkCraft.CASINOS[id-4])return new Menus.Casino(p,w,pos,id-4);if(id==8)return new Menus.Book(p,w);if(id==9&&GearRules.validOpen(y,x)){net.minecraft.item.ItemStack s=p.inventory.getStackInSlot(x);if(s.getItem() instanceof BackpackItem&&((BackpackItem)s.getItem()).size==y)return new BackpackMenu(p,w,x,y);}return null;}
    @Override public Object getServerGuiElement(int id,EntityPlayer p,World w,int x,int y,int z){return menu(id,p,w,x,y,z);}
    @Override public Object getClientGuiElement(int id,EntityPlayer p,World w,int x,int y,int z){return DrinkCraft.PROXY.gui(id,p,w,x,y,z);}
}
