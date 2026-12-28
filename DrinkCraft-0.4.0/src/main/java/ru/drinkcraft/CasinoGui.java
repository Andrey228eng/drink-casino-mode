package ru.drinkcraft;

import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** An original compact felt-and-brass casino interface. All outcomes come from the server. */
public class CasinoGui extends GuiContainer {
    private static final int GOLD=0xffd5b375,CREAM=0xfff4e3ba,MUTED=0xff9aafa7,FELT=0xff183c32,RED=0xff963b45,BLACK=0xff252b36,GREEN=0xff265844;
    private static final String[] GAMES={"Игровой автомат","Европейская рулетка","Блэкджек","Колесо удачи"};
    private static final String[] MATERIALS={"Железо","Золото","Изумруды","Алмазы","Фишки"};
    private static final String[] SYMBOLS={"Алмаз","Изумруд","Золото","Редстоун","Лазурит","Звезда"};
    private static final ItemStack[] ICONS={new ItemStack(Items.DIAMOND),new ItemStack(Items.EMERALD),new ItemStack(Items.GOLD_INGOT),new ItemStack(Items.REDSTONE),new ItemStack(Items.DYE,1,4),new ItemStack(Items.NETHER_STAR)};
    private static final int[] WHEEL_ORDER={0,32,15,19,4,21,2,25,17,34,6,27,13,36,11,30,8,23,10,5,24,16,33,1,20,14,31,9,22,18,29,7,28,12,35,3,26};
    private static final String[] INSIDE={"Число","Пара в тройке","Пара по ряду","Тройка","Угол","Две тройки","Ноль + число","Трио с нулём","Первые 4"};
    private final Menus.Casino menu;
    private int seenSerial=0;
    private long spinUntil=0;
    public CasinoGui(Menus.Casino menu){super(menu);this.menu=menu;xSize=320;ySize=224;}
    private static final class FeltButton extends GuiButton {
        final int shade; boolean selected,winning;
        FeltButton(int id,int x,int y,int w,int h,String text,int shade){super(id,x,y,w,h,text);this.shade=shade;}
        @Override public void drawButton(Minecraft mc,int mx,int my,float partialTicks){if(!visible)return;hovered=mx>=x&&my>=y&&mx<x+width&&my<y+height;int edge=winning?0xfff7f0bc:selected?GOLD:hovered&&enabled?0xff8fcba5:0xff53665b;drawRect(x,y,x+width,y+height,edge);drawRect(x+1,y+1,x+width-1,y+height-1,enabled?shade:0xff283431);if(selected)drawRect(x+1,y+height-3,x+width-1,y+height-1,GOLD);drawCenteredString(mc.fontRenderer,displayString,x+width/2,y+(height-8)/2,enabled?CREAM:0xff8a9b91);}
    }
    private void b(int id,int x,int y,int w,int h,String text,int color){buttonList.add(new FeltButton(id,guiLeft+x,guiTop+y,w,h,text,color));}
    @Override public void initGui(){super.initGui();buttonList.clear();b(0,8,27,90,18,"Ресурс",GREEN);b(7,101,27,26,18,"−8",BLACK);b(1,129,27,18,18,"−",BLACK);b(2,186,27,18,18,"+",BLACK);b(8,206,27,28,18,"+8",BLACK);b(4,236,27,38,18,"64",GREEN);
        if(menu.kind==1){
            b(20,8,62,20,54,"0",GREEN);
            for(int col=0;col<12;col++)for(int row=0;row<3;row++){int n=col*3+3-row;b(20+n,29+col*21,62+row*18,20,17,""+n,RouletteRules.red(n)?RED:BLACK);}
            for(int row=0;row<3;row++)b(70+11-row,282,62+row*18,30,17,"2:1",GREEN);
            for(int d=0;d<3;d++)b(70+6+d,29+d*84,119,83,15,new String[]{"1–12","13–24","25–36"}[d],GREEN);
            int[] ids={74,72,70,71,73,75};String[] labels={"1–18","Чёт","Красное","Чёрное","Нечёт","19–36"};for(int i=0;i<6;i++)b(ids[i],8+i*51,137,50,16,labels[i],i==2?RED:i==3?BLACK:GREEN);
            for(int i=0;i<9;i++)b(10+i,8+(i%3)*102,156+(i/3)*14,100,13,INSIDE[i],BLACK);
        }else if(menu.kind==2){b(5,12,179,145,19,"Ещё карту",GREEN);b(6,163,179,145,19,"Остановиться",RED);}
        b(3,8,202,304,17,menu.kind==1?"Крутить рулетку":"Играть",0xff426044);
    }
    @Override protected void actionPerformed(GuiButton b)throws IOException{if(mc.playerController!=null)mc.playerController.sendEnchantPacket(menu.windowId,b.id);}
    private boolean spinning(){return menu.kind!=2&&System.currentTimeMillis()<spinUntil;}
    @Override public void updateScreen(){super.updateScreen();int[] f=menu.fields;if(f[14]!=seenSerial){if(f[14]!=0||seenSerial!=0)spinUntil=System.currentTimeMillis()+900;seenSerial=f[14];}boolean ready=f[3]!=1&&f[10]==0&&!spinning();int type=f[2],anchor=f[11];
        for(GuiButton raw:buttonList){FeltButton b=(FeltButton)raw;int id=b.id;b.selected=false;b.winning=false;b.enabled=ready;if(id==0)b.displayString=MATERIALS[Math.max(0,Math.min(MATERIALS.length-1,f[0]))];if(id==1||id==7)b.enabled&=f[1]>1;if(id==2||id==8||id==4)b.enabled&=f[1]<64;if(id==3)b.enabled&=f[8]>=f[1]&&(menu.kind!=1||RouletteRules.valid(type,anchor));if(id==5||id==6)b.enabled=f[3]==1&&f[10]==0;
            if(menu.kind==1){if(id>=20&&id<=56){int n=id-20;b.selected=RouletteRules.covers(type,anchor,n);b.winning=spinning()?n==WHEEL_ORDER[(int)(System.currentTimeMillis()/65%37)]:f[3]==2&&f[4]==n;b.enabled&=type>8||RouletteRules.valid(type,n);}if(id>=70&&id<=81)b.selected=type==id-70+9;if(id>=10&&id<=18)b.selected=type==id-10;}
        }
    }
    @Override public void drawScreen(int mouseX,int mouseY,float partialTicks){drawDefaultBackground();super.drawScreen(mouseX,mouseY,partialTicks);renderHoveredToolTip(mouseX,mouseY);}
    @Override protected void drawGuiContainerBackgroundLayer(float partialTicks,int mx,int my){int x=guiLeft,y=guiTop;drawRect(x,y,x+320,y+224,0xff3d2c20);drawRect(x+2,y+2,x+318,y+222,GOLD);drawRect(x+4,y+4,x+316,y+220,FELT);drawRect(x+5,y+5,x+315,y+24,0xff172c29);drawRect(x+8,y+24,x+312,y+25,GOLD);}
    private void t(String s,int x,int y,int c){fontRenderer.drawString(s,x,y,c);}
    private void center(String s,int y,int c){t(s,(320-fontRenderer.getStringWidth(s))/2,y,c);}
    private void framed(int x,int y,int w,int h,int fill){drawRect(x,y,x+w,y+h,GOLD);drawRect(x+1,y+1,x+w-1,y+h-1,fill);}
    private String result(){int[] f=menu.fields;if(f[10]==1)return "Ставки выключены в творческом режиме";if(spinning())return "Розыгрыш…";if(f[3]==1)return "Ваш ход • ставка "+f[9];if(f[3]==2)return f[7]>0?"Выплата: "+f[7]+" "+MATERIALS[f[13]]+" • ставка "+f[12]:"Проигрыш: "+f[12]+" "+MATERIALS[f[13]];return "Выберите ставку и начните игру";}
    @Override protected void drawGuiContainerForegroundLayer(int mx,int my){int[] f=menu.fields;center(GAMES[menu.kind],10,GOLD);framed(149,27,35,18,0xff131f1c);t(""+f[1],166-fontRenderer.getStringWidth(""+f[1])/2,32,CREAM);t("x"+f[8],279,32,MUTED);
        if(menu.kind==1)roulette();else {center(result(),48,f[7]>0&&!spinning()?0xffa4e7a5:CREAM);if(menu.kind==0)slots();else if(menu.kind==2)blackjack();else wheel();}
    }
    private void roulette(){int[] f=menu.fields;String selection=RouletteRules.NAMES[Math.max(0,Math.min(20,f[2]))]+" ×"+RouletteRules.multiplier(f[2]);String outcome=spinning()?"● …":f[3]==2?"Выпало "+f[4]+" | "+(f[7]>0?"+"+f[7]:"−"+f[12]):"Выберите поле";t(fontRenderer.trimStringToWidth(selection,170),8,49,CREAM);int w=fontRenderer.getStringWidth(outcome);t(outcome,312-w,49,f[7]>0&&!spinning()?0xff9de4a9:CREAM);}
    private void slots(){int[] f=menu.fields;int[] values={f[4],f[5],f[6]};for(int i=0;i<3;i++){int v=spinning()?(int)((System.currentTimeMillis()/95+i*2)%6):values[i];v=Math.max(0,Math.min(5,v));int x=45+i*83;framed(x,69,65,66,0xfff0dfb8);drawRect(x+5,74,x+60,129,0xffece6d0);if(f[3]!=0||spinning()){GlStateManager.pushMatrix();GlStateManager.translate(x+16,82,0);GlStateManager.scale(2,2,1);RenderHelper.enableGUIStandardItemLighting();itemRender.renderItemAndEffectIntoGUI(ICONS[v],0,0);RenderHelper.disableStandardItemLighting();GlStateManager.popMatrix();GlStateManager.color(1,1,1,1);t(SYMBOLS[v],x+(65-fontRenderer.getStringWidth(SYMBOLS[v]))/2,120,0xff38271c);}else t("?",x+29,95,0xff70513e);}
        center("Три одинаковых ×5  •  Пара ×2",147,CREAM);center("6 равновероятных символов",160,MUTED);}
    private void card(int x,int y,int card,boolean hidden){framed(x,y,30,36,hidden?0xff284f60:0xffeee6d4);if(hidden){drawRect(x+5,y+5,x+25,y+31,0xff5d9ba4);drawRect(x+9,y+9,x+21,y+27,0xff284f60);return;}int rank=Menus.Casino.rank(card);String name=rank==1?"Т":rank==11?"В":rank==12?"Д":rank==13?"К":""+rank;int suit=(card-1)/13;String symbol=new String[]{"♥","♦","♣","♠"}[suit];int color=suit<2?0xffad3945:0xff29343c;t(name,x+4,y+4,color);t(symbol,x+15,y+18,color);}
    private void hand(int y,int count,int offset){count=Math.max(0,Math.min(Menus.Casino.CARD_LIMIT,count));int step=count<2?0:Math.min(34,250/(count-1));for(int i=0;i<count;i++){int value=menu.fields[offset+i];card(14+i*step,y,value,value==0);}}
    private void blackjack(){int[] f=menu.fields;t("Дилер  •  "+(f[3]==1?f[5]+" + ?":f[5]),14,61,GOLD);hand(73,f[Menus.Casino.DEALER_COUNT],Menus.Casino.DEALER_CARDS);t("Ваши карты  •  "+f[4],14,112,GOLD);hand(124,f[Menus.Casino.PLAYER_COUNT],Menus.Casino.PLAYER_CARDS);center("Дилер до 17 • победа ×2 • ничья — возврат",166,MUTED);}
    private void wheel(){int sector=spinning()?(int)(System.currentTimeMillis()/100%10):Math.max(0,Math.min(9,menu.fields[4]));GlStateManager.color(1,1,1,1);mc.getTextureManager().bindTexture(new ResourceLocation(DrinkCraft.ID,"textures/gui/wheel.png"));drawModalRectWithCustomSizedTexture(18,60,0,0,128,128,128,128);if(menu.fields[3]!=0||spinning()){double ang=Math.toRadians(-90+36*sector);int x=82+(int)(51*Math.cos(ang)),y=124+(int)(51*Math.sin(ang));drawRect(x-4,y-4,x+5,y+5,0xfffff0b0);drawRect(x-2,y-2,x+3,y+3,0xffbe7c37);}t("10 секторов",160,76,GOLD);t("1–5: проигрыш",160,97,CREAM);t("6–7: возврат",160,112,CREAM);t("8–9: ×2",160,127,CREAM);t("10: ×3",160,142,CREAM);t("Сектор: "+(menu.fields[3]==0?"—":sector+1),160,163,CREAM);}
}
