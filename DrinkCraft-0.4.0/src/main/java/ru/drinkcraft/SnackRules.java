package ru.drinkcraft;

/** Food stats are Minecraft hunger points, not real-world nutrition. */
public final class SnackRules {
    public static final String[] IDS={"pickled_cucumber","pickled_mushrooms","sprat_sandwich","sandwich","sausage","cheese","shashlik","olivier"};
    public static final int[] HUNGER={3,4,7,8,5,4,9,10};
    public static final float[] SATURATION={.4f,.5f,.65f,.65f,.5f,.5f,.7f,.8f};
    public static final int[] CHIP_PRICE={1,2,4,4,2,2,5,5};
    public static boolean bowl(int index){return index==1||index==7;}
    private SnackRules(){}
}
