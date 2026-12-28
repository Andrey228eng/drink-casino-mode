package ru.drinkcraft;

/** Deterministic, block-aligned plan. The 25x21 lot is inset from the edges of
 * four chunks so generation never needs to request a fifth chunk. */
public final class CasinoLayout {
    public static final int HALF_X=12, HALF_Z=10, WALL_X=11, FRONT=-7, BACK=9, TOP=15;
    public static final int SLOT=0, ROULETTE=1, BLACKJACK=2, WHEEL=3, BAR=4, CRAFT=5;
    public static final int DEALER_X=6, DEALER_Z=7, CASH_Z=6, CASH_MIN_X=5, CASH_MAX_X=7;
    public static final int BAR_COUNTER_X=9,BAR_COUNTER_Z=-5,BARTENDER_X=10,BARTENDER_Z=-5;
    public static final int NORTH=0,EAST=1,SOUTH=2,WEST=3;
    public static final class Station {
        public final int kind,x,z,face,wingAxis;
        Station(int kind,int x,int z,int face,int wingAxis){this.kind=kind;this.x=x;this.z=z;this.face=face;this.wingAxis=wingAxis;}
        public boolean hasWings(){return wingAxis!=0;}
        public int wingX(int side){return x+(wingAxis==1?side:0);}
        public int wingZ(int side){return z+(wingAxis==2?side:0);}
    }
    private static final Station[] STATIONS={
        new Station(SLOT,-9,-4,EAST,0),new Station(SLOT,-9,-1,EAST,0),new Station(SLOT,-9,2,EAST,0),
        new Station(ROULETTE,-5,0,NORTH,1),new Station(BLACKJACK,5,-3,NORTH,1),new Station(BLACKJACK,5,3,NORTH,1),
        new Station(WHEEL,-6,7,NORTH,0),new Station(BAR,9,-3,WEST,2),new Station(CRAFT,9,-1,WEST,0)
    };
    public static Station[] stations(){return STATIONS.clone();}
    public static int center(int anchorChunk){return anchorChunk*16+16;}
    public static boolean inLot(int x,int y,int z){return Math.abs(x)<=HALF_X&&Math.abs(z)<=HALF_Z&&y>=-5&&y<=TOP;}
    public static boolean inHall(int x,int z){return Math.abs(x)<WALL_X&&z>FRONT&&z<BACK;}
    public static boolean aisle(int x,int z){return Math.abs(x)<=1&&z>=FRONT+1&&z<=BACK-1;}
    /** These four bits are recorded only by the actual population callback. */
    public static int populatedBit(int anchorX,int anchorZ,int cx,int cz){int dx=cx-anchorX,dz=cz-anchorZ;if(dx<0||dx>1||dz<0||dz>1)return 0;return 1<<(dx+2*dz);}
    public static final int ALL_CHUNKS=15,DONE=16,REJECTED=17;
    public static int note(int state,int bit){return state>=DONE?state:state|(bit&ALL_CHUNKS);}
    public static long key(int x,int z){return ((long)x<<32)|(z&0xffffffffL);}
    public static int keyX(long key){return (int)(key>>32);}
    public static int keyZ(long key){return (int)key;}
    // One-block I and five-block N keep the six letters legible in 23 columns.
    private static final String[] SIGN={
        "111 010 111 1 10001 111",
        "100 101 100 1 11001 101",
        "100 111 111 1 10101 101",
        "100 101 001 1 10011 101",
        "111 101 111 1 10001 111"
    };
    public static boolean signPixel(int x,int row){return x>=-11&&x<=11&&row>=0&&row<5&&SIGN[row].charAt(x+11)=='1';}
    private CasinoLayout(){}
}
