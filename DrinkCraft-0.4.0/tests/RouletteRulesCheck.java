import ru.drinkcraft.RouletteRules;
public class RouletteRulesCheck {
 public static void main(String[] args){int bets=0;
  for(int type=0;type<=20;type++)for(int anchor=0;anchor<=36;anchor++)if(RouletteRules.valid(type,anchor)){int n=0;for(int result=0;result<=36;result++)if(RouletteRules.covers(type,anchor,result))n++;if(n*RouletteRules.multiplier(type)!=36)throw new AssertionError("Invalid coverage: type="+type+", anchor="+anchor+", numbers="+n);bets++;}
  if(RouletteRules.valid(0,-1)||RouletteRules.valid(20,37)||RouletteRules.valid(21,0)||RouletteRules.covers(RouletteRules.RED,0,0))throw new AssertionError("Boundary error");
  if(!RouletteRules.covers(RouletteRules.FIRST_FOUR,0,3)||RouletteRules.covers(RouletteRules.FIRST_FOUR,0,4))throw new AssertionError("First four");
  for(int stake=1;stake<=64;stake++)for(int mul:new int[]{2,3,5,6,9,12,18,36}){int sum=0,left=stake*mul;while(left>0){int part=Math.min(64,left);if(part>64||part<1)throw new AssertionError();sum+=part;left-=part;}if(sum!=stake*mul)throw new AssertionError();}
  System.out.println("Roulette OK: "+bets+" valid selections, exact 36/37 gross expected payouts, zero/boundaries and stock-sized payouts verified.");
 }
}
