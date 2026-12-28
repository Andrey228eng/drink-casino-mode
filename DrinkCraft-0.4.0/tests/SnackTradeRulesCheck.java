import ru.drinkcraft.CasinoTradeRules;
import ru.drinkcraft.Catalog;
import ru.drinkcraft.PartyRules;
import ru.drinkcraft.SnackRules;
import java.util.*;

public final class SnackTradeRulesCheck {
    private static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    public static void main(String[] args){
        check(SnackRules.IDS.length==8,"eight snacks");
        check(new HashSet<>(Arrays.asList(SnackRules.IDS)).size()==8,"unique snack names");
        check(SnackRules.HUNGER.length==8&&SnackRules.SATURATION.length==8&&SnackRules.CHIP_PRICE.length==8,"matching food and price tables");
        int bowls=0;
        for(int i=0;i<8;i++){
            check(SnackRules.HUNGER[i]>0&&SnackRules.HUNGER[i]<=20,"vanilla hunger amount");
            check(SnackRules.SATURATION[i]>0&&SnackRules.SATURATION[i]<=1,"saturation");
            check(SnackRules.CHIP_PRICE[i]>0&&SnackRules.CHIP_PRICE[i]<=64,"food price");
            if(SnackRules.bowl(i))bowls++;
        }
        check(bowls==2&&SnackRules.bowl(1)&&SnackRules.bowl(7),"two bowl foods");
        check(CasinoTradeRules.RESOURCE_BUYBACK.length==PartyRules.EXCHANGE.length,"both exchange directions");
        for(int i=0;i<PartyRules.EXCHANGE.length;i++){
            check(CasinoTradeRules.RESOURCE_BUYBACK[i]>0&&CasinoTradeRules.RESOURCE_BUYBACK[i]<PartyRules.EXCHANGE[i],"no buy/sell arbitrage");
            check(CasinoTradeRules.ORE_BUYBACK[i]<CasinoTradeRules.RESOURCE_BUYBACK[i],"raw ore below same refined resource");
        }
        check(CasinoTradeRules.ORE_BUYBACK.length==8,"all eight ore blocks");
        for(int value:CasinoTradeRules.ORE_BUYBACK)check(value>=1&&value<=64,"ore offer");
        check(CasinoTradeRules.EXTRA_COUNT.length==4&&CasinoTradeRules.EXTRA_CHIPS.length==4,"mined product offers");
        for(int i=0;i<CasinoTradeRules.EXTRA_COUNT.length;i++)check(CasinoTradeRules.EXTRA_COUNT[i]>0&&CasinoTradeRules.EXTRA_COUNT[i]<=64&&CasinoTradeRules.EXTRA_CHIPS[i]>0&&CasinoTradeRules.EXTRA_CHIPS[i]<=64,"valid extra offer quantity");
        check(CasinoTradeRules.BAR_DRINK_IDS.length==16&&CasinoTradeRules.BAR_DRINK_PRICE.length==16,"16 drink offers");
        Set<Integer> ids=new HashSet<>();
        for(int i=0;i<CasinoTradeRules.BAR_DRINK_IDS.length;i++){
            int id=CasinoTradeRules.BAR_DRINK_IDS[i];check(id>=0&&id<50&&id<Catalog.COUNT&&ids.add(id),"unique existing non-elixir drink");
            check(CasinoTradeRules.BAR_DRINK_PRICE[i]>0&&CasinoTradeRules.BAR_DRINK_PRICE[i]<=64,"drink price");
        }
        check(ids.containsAll(Arrays.asList(0,1,2,3)),"braga, vodka, moonshine, beer");
        System.out.println("OK: 8 snacks, two bowl foods, 16 bar drinks, 8 ore blocks, 4 mined products, no direct resource buy/sell arbitrage.");
    }
}
