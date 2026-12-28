import ru.drinkcraft.IntoxicationRules;
public class IntoxicationRulesCheck {
 public static void main(String[] args) {
  if(!IntoxicationRules.firstVision(34,35)||IntoxicationRules.firstVision(35,36)||IntoxicationRules.firstVision(0,34)||!IntoxicationRules.firstJoke(19,20)||IntoxicationRules.firstJoke(20,21))throw new AssertionError("thresholds");
  for(int n=-10000;n<=10000;n++) {
   int early=IntoxicationRules.interval(35,n),late=IntoxicationRules.interval(65,n),type=IntoxicationRules.visionType(n);
   if(early<6||early>9||late<4||late>6||type<1||type>3)throw new AssertionError("range");
  }
  System.out.println("IntoxicationRules OK: guaranteed thresholds, 4-9 second event intervals, all three hallucination types.");
 }
}
