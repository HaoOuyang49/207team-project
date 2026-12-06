package use_case.suggest_recipes;

import entity.PantryItem;

import java.util.List;

public interface PantryIngredientsDataAccessInterface {

    List<PantryItem> getItemsInPantry();
}
