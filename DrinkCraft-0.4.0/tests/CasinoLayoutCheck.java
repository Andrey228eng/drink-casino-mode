import ru.drinkcraft.CasinoLayout;
import java.util.*;

public final class CasinoLayoutCheck {
    private static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    public static void main(String[] args){
        for(int anchor:new int[]{-100,-1,0,1,100}){
            int c=CasinoLayout.center(anchor);
            for(int d=-12;d<=12;d++)check(Math.floorDiv(c+d,16)>=anchor&&Math.floorDiv(c+d,16)<=anchor+1,"footprint");
            check(Math.floorDiv(c-12,16)==anchor&&Math.floorDiv(c+12,16)==anchor+1,"both chunk columns");
        }
        int state=0;
        for(int[] p:new int[][]{{1,1},{0,1},{1,0},{0,1},{0,0}})state=CasinoLayout.note(state,CasinoLayout.populatedBit(-7,12,-7+p[0],12+p[1]));
        check(state==CasinoLayout.ALL_CHUNKS,"four independent population bits");
        check(CasinoLayout.note(CasinoLayout.DONE,1)==CasinoLayout.DONE,"done persistent");
        check(CasinoLayout.note(CasinoLayout.REJECTED,8)==CasinoLayout.REJECTED,"rejected persistent");
        check(CasinoLayout.populatedBit(0,0,-1,0)==0,"outside footprint");
        long key=CasinoLayout.key(-70,-1234);check(CasinoLayout.keyX(key)==-70&&CasinoLayout.keyZ(key)==-1234,"signed chunk keys");
        int[] counts=new int[6];Set<String> occupied=new HashSet<>();
        for(CasinoLayout.Station s:CasinoLayout.stations()){
            counts[s.kind]++;reserve(occupied,s.x,s.z);
            if(s.hasWings())for(int side:new int[]{-1,1}){reserve(occupied,s.wingX(side),s.wingZ(side));check(Math.abs(s.wingX(side)-s.x)+Math.abs(s.wingZ(side)-s.z)==1,"wing adjacency");}
        }
        check(Arrays.equals(counts,new int[]{3,1,2,1,1,1}),"games, bar and craft");
        for(int x=CasinoLayout.CASH_MIN_X;x<=CasinoLayout.CASH_MAX_X;x++)reserve(occupied,x,CasinoLayout.CASH_Z);
        reserve(occupied,CasinoLayout.DEALER_X,CasinoLayout.DEALER_Z);
        reserve(occupied,CasinoLayout.BAR_COUNTER_X,CasinoLayout.BAR_COUNTER_Z);
        reserve(occupied,CasinoLayout.BARTENDER_X,CasinoLayout.BARTENDER_Z);
        check(CasinoLayout.BARTENDER_X==CasinoLayout.BAR_COUNTER_X+1&&CasinoLayout.BARTENDER_Z==CasinoLayout.BAR_COUNTER_Z,"bar counter targets bartender");
        for(int row=0;row<5;row++){int count=0;for(int x=-11;x<=11;x++)if(CasinoLayout.signPixel(x,row))count++;check(count>=8,"readable illuminated sign");}
        check(!CasinoLayout.signPixel(12,0)&&!CasinoLayout.signPixel(0,5),"sign bounds");
        System.out.println("OK: 25x21 lot, four chunks, population masks, nine stations, all wings, cashier, bartender, unobstructed aisle, sign.");
    }
    private static void reserve(Set<String> occupied,int x,int z){check(CasinoLayout.inHall(x,z),"inside hall");check(!CasinoLayout.aisle(x,z),"aisle clear");check(occupied.add(x+","+z),"no overlap");}
}
