import ru.drinkcraft.PartyRules;
import ru.drinkcraft.WorldExtras;
public class PartyRulesCheck {
    public static void main(String[] args){
        if(PartyRules.squirrelChance(0)!=0||PartyRules.squirrelChance(50)!=0||PartyRules.squirrelChance(51)!=10||PartyRules.squirrelChance(100)!=100)throw new AssertionError("Squirrel threshold");
        for(int i=1;i<=100;i++)if(i>50&&PartyRules.squirrelChance(i)<=PartyRules.squirrelChance(i-1))throw new AssertionError("Not monotonic");
        if(PartyRules.PACK_SIZE!=20||PartyRules.SMOKE_COOLDOWN!=100||PartyRules.rollSeconds(0)!=20||PartyRules.rollSeconds(1)!=30||PartyRules.rollSeconds(2)!=40)throw new AssertionError("smoke rules");
        if(PartyRules.dizzy(2,1200,0)||PartyRules.dizzy(3,599,0)||PartyRules.dizzy(3,600,1)||!PartyRules.dizzy(3,600,0))throw new AssertionError("dizziness");
        for(int i=1;i<PartyRules.EXCHANGE.length;i++)if(PartyRules.EXCHANGE[i]<=PartyRules.EXCHANGE[i-1])throw new AssertionError("exchange order");
        // A 32x32 region must now have exactly one candidate, even at negative coordinates.
        // Old eligible positions must not move: only the old 50% gate is removed.
        if(PartyRules.CASINO_SPACING!=32||PartyRules.CASINO_RANGE!=24||PartyRules.CASINO_REGION_PERCENT!=100)throw new AssertionError("Casino frequency");
        int found=0,regions=0,previous=0;
        for(long seed:new long[]{123456L,0L,-987654321L})for(int rx=-10;rx<10;rx++)for(int rz=-10;rz<10;rz++){
            java.util.Random legacy=new java.util.Random(seed+rx*341873128712L+rz*132897987541L+0xDC598F6L);
            int oldX=rx*32+legacy.nextInt(24),oldZ=rz*32+legacy.nextInt(24);
            if(legacy.nextInt(100)<50)previous++;
            if(!WorldExtras.casinoCandidate(seed,oldX,oldZ))throw new AssertionError("Candidate moved or missing");
            int count=0;
            for(int x=0;x<32;x++)for(int z=0;z<32;z++)if(WorldExtras.casinoCandidate(seed,rx*32+x,rz*32+z))count++;
            if(count!=1)throw new AssertionError("Expected one candidate per region, got "+count);
            found+=count;regions++;
        }
        if(found!=regions||previous<regions*.40||previous>regions*.60)throw new AssertionError("Casino rate comparison "+found+"/"+regions+" old "+previous);
        System.out.println("PartyRules OK: threshold and probability scaling, 100-tick cooldown, 20/30/40s roll durations, habit gate, exchange and "+found+"/"+regions+" casino candidates (previous gate: "+previous+"/"+regions+").");
    }
}
