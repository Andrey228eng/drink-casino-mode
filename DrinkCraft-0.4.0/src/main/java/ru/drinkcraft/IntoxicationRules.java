package ru.drinkcraft;
/** Gameplay numbers, not intended to represent real-world intoxication. */
public final class IntoxicationRules {
    public static final int COMEDY_LEVEL=20,VISION_LEVEL=35,SEVERE_LEVEL=65;
    public static final int HICCUP=0,GHOST=1,FALSE_ITEM=2,CHICKEN=3,HEARTBEAT=4,BUBBLES=5,
        NEON_VIOLET=6,NEON_GREEN=7,NEON_RED=8,SMOKE_MAIN=9,SMOKE_OFF=10,BUTTERFLIES=11;
    public static boolean firstVision(int before,int after){return before<VISION_LEVEL&&after>=VISION_LEVEL;}
    public static boolean firstJoke(int before,int after){return before<COMEDY_LEVEL&&after>=COMEDY_LEVEL;}
    public static int interval(int level,int random){return level>=SEVERE_LEVEL?4+Math.floorMod(random,3):6+Math.floorMod(random,4);}
    public static int visionType(int random){return 1+Math.floorMod(random,3);}
}
