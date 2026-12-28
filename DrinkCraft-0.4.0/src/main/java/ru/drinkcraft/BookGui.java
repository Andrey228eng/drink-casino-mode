package ru.drinkcraft;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;

public class BookGui extends GuiContainer {
    private final Menus.Book menu;private int page=0,achPage=0;private boolean achievements=false;
    private static final int PER_PAGE=6,PAGES=(Catalog.COUNT+PER_PAGE-1)/PER_PAGE,ACH_PER=3,ACH_PAGES=(Achievements.COUNT+ACH_PER-1)/ACH_PER;
    public BookGui(Menus.Book menu){super(menu);this.menu=menu;xSize=320;ySize=224;}
    @Override public void initGui(){super.initGui();buttonList.clear();buttonList.add(new GuiButton(100,guiLeft+8,guiTop+202,82,17,"Назад"));buttonList.add(new GuiButton(101,guiLeft+230,guiTop+202,82,17,"Далее"));buttonList.add(new GuiButton(102,guiLeft+93,guiTop+202,134,17,achievements?"Напитки":"Достижения"));}
    @Override protected void actionPerformed(GuiButton b)throws IOException{if(b.id==102){achievements=!achievements;return;}if(achievements){if(b.id==100)achPage=Math.max(0,achPage-1);if(b.id==101)achPage=Math.min(ACH_PAGES-1,achPage+1);}else{if(b.id==100)page=Math.max(0,page-1);if(b.id==101)page=Math.min(PAGES-1,page+1);}}
    @Override public void updateScreen(){super.updateScreen();for(GuiButton b:buttonList){if(b.id==102){b.enabled=true;b.displayString=achievements?"К напиткам":"Достижения";}else b.enabled=achievements?(b.id==100?achPage>0:achPage<ACH_PAGES-1):(b.id==100?page>0:page<PAGES-1);}}
    @Override public void drawScreen(int mx,int my,float pt){drawDefaultBackground();super.drawScreen(mx,my,pt);renderHoveredToolTip(mx,my);}
    @Override protected void drawGuiContainerBackgroundLayer(float pt,int mx,int my){int x=guiLeft,y=guiTop;drawRect(x,y,x+320,y+224,0xff443024);drawRect(x+3,y+3,x+317,y+221,0xffc7a46d);drawRect(x+5,y+5,x+315,y+219,0xff221d1a);drawRect(x+8,y+8,x+312,y+25,0xff49382b);}
    private void t(String s,int x,int y,int c){fontRenderer.drawString(s,x,y,c);}
    private void center(String s,int y,int c){t(s,(320-fontRenderer.getStringWidth(s))/2,y,c);}
    private String effect(Catalog.Drink d){String e=d.potion()==null?"Без бафа":I18n.format(d.potion().getName())+" "+(d.amp+1);String extra=d.id==21?" • видение курицы":d.id==22?" • призрак":d.id==23?" • свечение, прыжок":d.id==30?" • пузырьки":d.id==31?" • телепорт, тошнота":"";return e+" • "+(d.seconds*90/100)+" сек • +"+d.alcohol+"%"+extra;}
    private void drawAchievementPage(){int[] f=menu.fields,n={0};for(int i=0;i<Achievements.COUNT;i++)if(f[83+i]>0)n[0]++;center("Достижения  •  "+n[0]+" / "+Achievements.COUNT,12,0xfff4dfb1);t("Награды выдаются автоматически при наличии места.",9,30,0xffd9c8ac);t("Страница "+(achPage+1)+" / "+ACH_PAGES,9,42,0xffaaab91);
        for(int i=0;i<ACH_PER;i++){int id=achPage*ACH_PER+i;if(id>=Achievements.COUNT)break;int y=54+i*47,state=f[83+id];drawRect(9,y,311,y+44,state==2?0xff374236:state==1?0xff55472c:0xff2e2925);RenderHelper.enableGUIStandardItemLighting();itemRender.renderItemAndEffectIntoGUI(Equipment.icon(id),12,y+7);RenderHelper.disableStandardItemLighting();t(fontRenderer.trimStringToWidth(Achievements.TITLE[id],222),33,y+2,0xfff4dfb1);t(state==2?"✓":state==1?"!":"·",294,y+2,state==2?0xffa4d48a:0xffd19f68);t(fontRenderer.trimStringToWidth(Achievements.CONDITION[id],270),33,y+12,0xffc0b7a5);t(fontRenderer.trimStringToWidth(Equipment.NAMES[id]+(state==2?" · получено":state==1?" · ждёт места":""),270),33,y+22,0xffd5bd85);t(fontRenderer.trimStringToWidth(Equipment.ABILITIES[id],270),33,y+32,0xffaebfa2);}
    }
    @Override protected void drawGuiContainerForegroundLayer(int mx,int my){if(achievements){drawAchievementPage();return;}int[] f=menu.fields;center("Энциклопедия напитков",12,0xfff4dfb1);t("Коллекция: "+f[80]+" / 80 · стр. "+(page+1)+"/"+PAGES,9,30,0xffefe0c8);t("Опьянение: "+f[81]+"%",215,30,0xffd4ba91);drawRect(9,42,311,48,0xff493e35);drawRect(9,42,9+302*f[80]/80,48,0xffa4bd78);
        for(int i=0;i<PER_PAGE;i++){int id=page*PER_PAGE+i;if(id>=Catalog.COUNT)break;Catalog.Drink d=Catalog.DRINKS[id];int y=51+i*24;boolean opened=f[id]==1;drawRect(9,y,311,y+22,opened?0xff374236:0xff2e2925);RenderHelper.enableGUIStandardItemLighting();itemRender.renderItemAndEffectIntoGUI(DrinkItem.make(id,1),12,y+3);RenderHelper.disableStandardItemLighting();t(fontRenderer.trimStringToWidth((id+1)+". "+d.ru,247),33,y+2,opened?0xffe6edc2:0xffded0bc);t(fontRenderer.trimStringToWidth(effect(d),270),33,y+12,0xffaebfa2);t(opened?"✓":"·",294,y+2,opened?0xffa2d68c:0xff978775);}
    }
}
