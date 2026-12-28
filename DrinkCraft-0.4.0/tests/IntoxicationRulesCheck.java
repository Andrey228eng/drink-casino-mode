import ru.drinkcraft.IntoxicationRules;
public class IntoxicationRulesCheck {
 public static void main(String[] args) {
  if(!IntoxicationRules.firstVision(34,35)||IntoxicationRules.firstVision(35,36)||IntoxicationRules.firstVision(0,34)||!IntoxicationRules.firstJoke(19,20)||IntoxicationRules.firstJoke(20,21))throw new AssertionError("thresholds");
  if(IntoxicationRules.blind(85)||!IntoxicationRules.blind(86)||IntoxicationRules.BLIND_TICKS!=240||!IntoxicationRules.renewBlind(86,0,0)||!IntoxicationRules.renewBlind(100,20,0)||IntoxicationRules.renewBlind(85,0,0)||IntoxicationRules.renewBlind(100,21,0)||IntoxicationRules.renewBlind(100,10,1))throw new AssertionError("Blindness rules");
  if(IntoxicationRules.DECAY_INTERVAL_TICKS!=100||IntoxicationRules.decay(100)!=99||IntoxicationRules.decay(1)!=0||IntoxicationRules.decay(0)!=0)throw new AssertionError("Decay rules");
  int level=100;for(int i=0;i<100;i++)level=IntoxicationRules.decay(level);if(level!=0)throw new AssertionError("100 decay steps");
  for(int n=-10000;n<=10000;n++) {
   int early=IntoxicationRules.interval(35,n),late=IntoxicationRules.interval(65,n),type=IntoxicationRules.visionType(n);
   if(early<6||early>9||late<4||late>6||type<1||type>3)throw new AssertionError("range");
  }
  System.out.println("IntoxicationRules OK: guaranteed thresholds, 4-9 second event intervals, all three hallucination types; 12s blindness above 85%, 1 point/5s decay.");
 }
}
