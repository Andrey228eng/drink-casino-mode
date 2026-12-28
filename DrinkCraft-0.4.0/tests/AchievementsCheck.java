import ru.drinkcraft.Achievements;
import java.util.HashSet;
public class AchievementsCheck {
 public static void main(String[] args) {
  int[] thresholds={1,8,20,40,60,80};
  if(Achievements.COUNT!=11||Achievements.TITLE.length!=11||Achievements.CONDITION.length!=11||Achievements.ITEM_RU.length!=11||Achievements.ABILITY.length!=11)throw new AssertionError("metadata");
  HashSet<String> unique=new HashSet<>();
  for(String name:Achievements.ITEM_RU)if(!unique.add(name))throw new AssertionError("duplicate reward item");
  for(int i=0;i<thresholds.length;i++)if(Achievements.qualifies(i,thresholds[i]-1,0,false,false,false)||!Achievements.qualifies(i,thresholds[i],0,false,false,false))throw new AssertionError("threshold "+i);
  for(int i=0;i<16;i++){
   if(Achievements.qualifies(6,0,i,false,false,false)!=((i&8)!=0))throw new AssertionError("mixing");
   if(Achievements.qualifies(7,0,i,false,false,false)!=(i==15))throw new AssertionError("workshop");
  }
  for(int i=8;i<11;i++)if(Achievements.qualifies(i,80,15,false,false,false)||!Achievements.qualifies(i,0,0,i==8,i==9,i==10))throw new AssertionError("special "+i);
  System.out.println("Achievements OK: 11 distinct rewards; collection thresholds, station flags, and special conditions.");
 }
}
