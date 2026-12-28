package ru.drinkcraft;
/** Per-village eligibility, not a per-chunk roll. Forge removes zero-limit weights. */
public final class VillageRules {
    private VillageRules(){}
    public static final int APPEAR_PERCENT=75, EMPTY_PERCENT=100-APPEAR_PERCENT;
    public static final int BASEMENT_DEPTH=9, BASEMENT_PERCENT=50, VAULT_PERCENT=25;
    public static int basementDepth(int roll){if(roll<0||roll>=100)throw new IllegalArgumentException("roll");return roll<BASEMENT_PERCENT?BASEMENT_DEPTH:0;}
    public static boolean vault(int roll){if(roll<0||roll>=100)throw new IllegalArgumentException("roll");return roll<VAULT_PERCENT;}
    public static int localY(int surfaceRelativeY,int basementDepth){return surfaceRelativeY+basementDepth;}
    public static int limit(int roll){if(roll<0||roll>=100)throw new IllegalArgumentException("roll");return roll<EMPTY_PERCENT?0:1;}
}
