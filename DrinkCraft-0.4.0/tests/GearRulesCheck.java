import ru.drinkcraft.GearRules;
public class GearRulesCheck {
 public static void main(String[] args) {
    for(int size:new int[]{18,36})for(int hotbar=0;hotbar<9;hotbar++){
        if(!GearRules.validOpen(size,hotbar))throw new AssertionError("bag capacity");
        int lock=GearRules.lockedSlot(size,hotbar);
        for(int s=0;s<size+36;s++){
            if(GearRules.canClick(size,hotbar,s,false,0)!=(s!=lock))throw new AssertionError("locked slot clickable");
            for(int n=-1;n<=40;n++){
                boolean expected=s!=lock&&n>=0&&n<9&&n!=hotbar;
                if(GearRules.canClick(size,hotbar,s,true,n)!=expected)throw new AssertionError("swap guard");
            }
        }
        if(GearRules.canClick(size,hotbar,size+36,false,0)||GearRules.canClick(size,hotbar,-3,false,0))throw new AssertionError("bounds");
    }
    if(GearRules.validOpen(27,0)||GearRules.validOpen(36,9)||GearRules.validOpen(-1,-1))throw new AssertionError("bad bag");
    for(int id=0;id<11;id++){
        int pieces=id==5?4:1;
        if(GearRules.gearPieces(id)!=pieces||GearRules.canAward(id,pieces-1,true,false)||!GearRules.canAward(id,pieces,true,false)||GearRules.canAward(id,pieces,true,true)||GearRules.canAward(id,pieces,false,false))throw new AssertionError("award state "+id);
    }
    System.out.println("GearRules OK: both capacities, all hotbar locks, click/swap bounds, 11 once-only award conditions; full set requires 4 free slots.");
 }
}
