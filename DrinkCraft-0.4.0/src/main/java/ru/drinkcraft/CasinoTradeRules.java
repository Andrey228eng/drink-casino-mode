package ru.drinkcraft;

/** All rates are game-item transactions. Debit and credit are deliberately
 * different so buying an ingot/gem and selling it back cannot create chips. */
public final class CasinoTradeRules {
    // Same order as PartyRules.EXCHANGE: iron, gold, emerald, diamond.
    public static final int[] RESOURCE_BUYBACK={3,6,12,18};
    // Iron, gold, emerald, diamond, coal, redstone, lapis, nether quartz ores.
    public static final int[] ORE_BUYBACK={2,5,10,16,1,2,2,2};
    // Additional mined products: coal, redstone dust, lapis dye, quartz.
    public static final int[] EXTRA_COUNT={4,8,4,4};
    public static final int[] EXTRA_CHIPS={1,1,1,1};
    // Ordinary drinks, including common cocktails. Rare/late-game elixirs
    // are intentionally not sold, preserving the exploration collection.
    public static final int[] BAR_DRINK_IDS={0,1,2,3,4,5,7,8,10,11,13,14,20,21,24,27};
    public static final int[] BAR_DRINK_PRICE={2,6,9,3,4,5,11,7,4,3,6,6,7,7,8,9};
    private CasinoTradeRules(){}
}
