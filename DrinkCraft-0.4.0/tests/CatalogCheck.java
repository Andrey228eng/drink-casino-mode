import ru.drinkcraft.Catalog;
import java.util.*;
public class CatalogCheck {
    public static void main(String[] args) {
        HashSet<String> names=new HashSet<>(); int[] machines=new int[4],seals=new int[5];
        for(int i=0;i<Catalog.COUNT;i++){
            Catalog.Drink d=Catalog.DRINKS[i];
            if(d==null||d.id!=i||!names.add(d.ru)||d.parent>=i||d.machine<0||d.machine>=4||d.ticks<=0||d.seconds<=0||d.flavor<0||d.flavor>=Catalog.INGREDIENTS.length||d.alcohol<=0||d.alcohol>100||d.effect<0||d.effect>12)throw new AssertionError("Invalid recipe "+i);
            if(d.seal>=0){if(d.seal<5||d.seal>9)throw new AssertionError("Bad seal");seals[d.seal-5]++;}
            machines[d.machine]++;
        }
        for(int n:machines)if(n==0)throw new AssertionError("Empty station");
        for(int n:seals)if(n==0)throw new AssertionError("Unused seal");
        System.out.println("Catalog OK: "+names.size()+" unique drinks; station distribution="+Arrays.toString(machines)+"; seal use="+Arrays.toString(seals)+"; no cyclic/forward recipes.");
    }
}
