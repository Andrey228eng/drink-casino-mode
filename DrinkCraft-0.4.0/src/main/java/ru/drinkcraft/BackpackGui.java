package ru.drinkcraft;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

public final class BackpackGui extends GuiContainer {
    private final BackpackMenu menu;
    BackpackGui(BackpackMenu menu){super(menu);this.menu=menu;xSize=184;ySize=menu.playerY+84;}
    @Override public void drawScreen(int x,int y,float p){drawDefaultBackground();super.drawScreen(x,y,p);renderHoveredToolTip(x,y);}
    @Override protected void drawGuiContainerBackgroundLayer(float p,int mx,int my){
        int x=guiLeft,y=guiTop;drawRect(x,y,x+xSize,y+ySize,0xff3d3027);drawRect(x+2,y+2,x+xSize-2,y+ySize-2,0xffd0ad6e);drawRect(x+4,y+4,x+xSize-4,y+ySize-4,0xff242725);drawRect(x+7,y+7,x+xSize-7,y+22,0xff4b493c);
        for(Slot s:menu.inventorySlots){int a=x+s.xPos,b=y+s.yPos;drawRect(a-1,b-1,a+17,b+17,s.slotNumber==menu.locked?0xffd4a961:0xff665446);drawRect(a,b,a+16,b+16,s.slotNumber==menu.locked?0xff59472d:0xff363b37);}
    }
    @Override protected void drawGuiContainerForegroundLayer(int x,int y){
        fontRenderer.drawString(menu.size==18?"Рюкзак старателя":"Рюкзак мастера",11,10,0xfff2dcb2);
        fontRenderer.drawString("Инвентарь",12,menu.playerY-11,0xffd1c5ae);
        fontRenderer.drawString(menu.size+" слотов • Shift + ЛКМ",12,ySize-9,0xffb9b29d);
    }
}
