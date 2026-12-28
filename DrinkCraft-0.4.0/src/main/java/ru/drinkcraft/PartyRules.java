package ru.drinkcraft;
/** Pure game rules; numbers describe only fictional Minecraft mechanics. */
public final class PartyRules {
    public static final int SMOKE_COOLDOWN=100, PACK_SIZE=20, DRY_SECONDS=600, HABIT_DRINKS=3;
    public static final int CASINO_SPACING=32, CASINO_RANGE=24, CASINO_REGION_PERCENT=100;
    public static final int[] EXCHANGE={4,8,16,24};
    public static int squirrelChance(int level){return level<=50?0:10+(Math.min(100,level)-51)*90/49;}
    public static int rollSeconds(int meta){return 20+10*Math.max(0,Math.min(2,meta));}
    public static int rollColor(int meta){return Math.max(0,Math.min(2,meta));}
    public static boolean dizzy(int drinks,int soberSeconds,int drunk){return drinks>=HABIT_DRINKS&&soberSeconds>=DRY_SECONDS&&drunk==0;}
    private PartyRules(){}
}
