import ru.drinkcraft.Catalog;
import ru.drinkcraft.VillageRules;
import java.util.HashSet;
public class VillageRecipesCheck {
    public static void main(String[] args){
        int empty=0,eligible=0;
        for(int i=0;i<100;i++){int limit=VillageRules.limit(i);if(limit==0)empty++;else if(limit==1)eligible++;else throw new AssertionError("Village limit > 1");}
        if(empty!=25||eligible!=75)throw new AssertionError("Village eligibility");
        int vaults=0,cellars=0;
        for(int i=0;i<100;i++){int d=VillageRules.basementDepth(i);if(d==VillageRules.BASEMENT_DEPTH)cellars++;else if(d!=0)throw new AssertionError("Invalid basement depth");}
        if(cellars!=50)throw new AssertionError("Basement chance");
        for(int i=0;i<100;i++)if(VillageRules.vault(i))vaults++;
        if(vaults!=25)throw new AssertionError("Vault chance");
        int depth=VillageRules.BASEMENT_DEPTH;
        for(int y=-depth;y<=10;y++){
            if(VillageRules.localY(y,depth)<0||VillageRules.localY(y,depth)>=11+depth)throw new AssertionError("Outside combined structure");
        }
        if(VillageRules.localY(0,0)!=0||VillageRules.localY(0,depth)!=depth)throw new AssertionError("Old structure fallback");
        for(int actualDepth:new int[]{0,depth})for(net.minecraft.util.EnumFacing facing:net.minecraft.util.EnumFacing.HORIZONTALS){
            net.minecraft.world.gen.structure.StructureBoundingBox box=net.minecraft.world.gen.structure.StructureBoundingBox.getComponentToAddBoundingBox(0,64,0,0,-actualDepth,0,11,11+actualDepth,11,facing);
            if(box.getXSize()!=11||box.getZSize()!=11||box.minY!=64-actualDepth||box.maxY!=74)throw new AssertionError("Rotated bounding box "+facing);
        }
        HashSet<String> variants=new HashSet<>();int cocktails=0;
        for(Catalog.Drink d:Catalog.DRINKS)if(d.machine==3){
            cocktails++;
            if(d.parent<0||d.parent>=d.id)throw new AssertionError("Missing or cyclic base for "+d.ru);
            // All drinks share sugar, so base+flavor+seal must identify the
            // shapeless recipe uniquely; otherwise vanilla chooses only one.
            String key=d.parent+"/"+d.flavor+"/"+d.seal;
            if(!variants.add(key))throw new AssertionError("Ambiguous cocktail "+d.id);
        }
        if(cocktails!=33)throw new AssertionError("Expected 33 cocktail recipes");
        Catalog.Drink berry=Catalog.DRINKS[14];
        if(berry.machine!=3||berry.parent!=1||berry.flavor!=4||berry.seal!=-1)throw new AssertionError("Vodka/berry/sugar");
        System.out.println("VillageRecipes OK: 25/75 gate, 50% cellar, 25% vault variant, both rotated depth variants, shared one-piece limit, 33 unique acyclic tabletop cocktails, vodka/blueberry/sugar.");
    }
}
