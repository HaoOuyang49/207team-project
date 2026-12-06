package use_case.suggest_recipes;

import entity.Recipe;

import java.util.ArrayList;
import java.util.List;

// Returns canned recipes instead of calling the real recipe service, and
// records what it was asked for so tests can check the query that was built.
public class InMemoryRecipeDataAccess implements RecipeDataAccessInterface {

    private final List<Recipe> recipes = new ArrayList<>();
    private List<String> lastIngredientsRequested = List.of();
    private int lastMaxResultsRequested;
    private boolean unavailable;

    @Override
    public List<Recipe> findByIngredients(List<String> ingredientNames, int maxResults) {
        lastIngredientsRequested = List.copyOf(ingredientNames);
        lastMaxResultsRequested = maxResults;

        if (unavailable) {
            throw new IllegalStateException("Recipe service unavailable.");
        }

        List<Recipe> result = new ArrayList<>();
        for (Recipe recipe : recipes) {
            if (result.size() == maxResults) {
                break;
            }
            result.add(recipe);
        }
        return List.copyOf(result);
    }

    public void addRecipe(Recipe recipe) {
        recipes.add(recipe);
    }

    public void setUnavailable(boolean unavailable) {
        this.unavailable = unavailable;
    }

    public List<String> getLastIngredientsRequested() {
        return lastIngredientsRequested;
    }

    public int getLastMaxResultsRequested() {
        return lastMaxResultsRequested;
    }
}
