package ru.drinkcraft;
/** Pure inventory/award invariants, shared by live menus and tests. */
public final class GearRules {
    private GearRules(){}
    public static boolean validBagSize(int size){return size==18||size==36;}
    public static int lockedSlot(int size,int hotbar){return size+27+hotbar;}
    public static boolean validOpen(int size,int hotbar){return validBagSize(size)&&hotbar>=0&&hotbar<9;}
    public static boolean canClick(int size,int hotbar,int slot,boolean swap,int number){
        return validOpen(size,hotbar)&&slot!=lockedSlot(size,hotbar)&&slot<size+36&&(slot>=0||slot==-999||slot==-1)&&(!swap||(number>=0&&number<9&&number!=hotbar));
    }
    public static int gearPieces(int achievement){return achievement<0||achievement>=11?0:achievement==5?4:1;}
    public static boolean canAward(int achievement,int freeSlots,boolean unlocked,boolean claimed){return unlocked&&!claimed&&gearPieces(achievement)>0&&freeSlots>=gearPieces(achievement);}
}
