package ru.drinkcraft;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.NonNullList;
import net.minecraftforge.registries.IForgeRegistry;

/** Same ingredients in the tabletop and bar station. Hand-crafted drinks have normal
 * quality; the station retains timed production and quality bonuses. */
public final class CocktailRecipes {
    private CocktailRecipes(){}
    private static final java.util.List<IRecipe> REGISTERED=new java.util.ArrayList<>();
    public static void unlock(net.minecraft.entity.player.EntityPlayer player){if(!player.world.isRemote)player.unlockRecipes(REGISTERED);}
    public static void register(IForgeRegistry<IRecipe> registry){
        for(Catalog.Drink drink:Catalog.DRINKS){
            if(drink.machine!=3)continue;
            NonNullList<Ingredient> ingredients=NonNullList.create();
            for(ItemStack item:drink.costs()){
                ItemStack unit=item.copy();unit.setCount(1);
                for(int n=0;n<item.getCount();n++)ingredients.add(Ingredient.fromStacks(unit.copy()));
            }
            IRecipe recipe=new ShapelessRecipes("drinkcraft:cocktails",DrinkItem.make(drink.id,1),ingredients);
            recipe.setRegistryName(new net.minecraft.util.ResourceLocation(DrinkCraft.ID,"cocktail_"+drink.id));registry.register(recipe);REGISTERED.add(recipe);
        }
    }
}
