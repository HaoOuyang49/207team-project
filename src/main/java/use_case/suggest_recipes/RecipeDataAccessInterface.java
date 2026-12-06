package use_case.suggest_recipes;

import entity.Recipe;

import java.util.List;

public interface RecipeDataAccessInterface {

    List<Recipe> findByIngredients(List<String> ingredientNames, int maxResults);
}
