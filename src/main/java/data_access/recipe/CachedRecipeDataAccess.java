package data_access.recipe;

import entity.Recipe;
import use_case.suggest_recipes.RecipeDataAccessInterface;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Stands in front of another RecipeDataAccessInterface and remembers answers it has
// already seen; repeated lookups for the same ingredients cost no quota.
public class CachedRecipeDataAccess implements RecipeDataAccessInterface {

    private final RecipeDataAccessInterface delegate;
    private final Map<String, List<Recipe>> cache = new HashMap<>();

    public CachedRecipeDataAccess(RecipeDataAccessInterface delegate) {
        this.delegate = delegate;
    }

    @Override
    public List<Recipe> findByIngredients(List<String> ingredientNames, int maxResults) {
        final String key = cacheKey(ingredientNames, maxResults);
        final List<Recipe> remembered = cache.get(key);

        if (remembered != null) {
            return remembered;
        }

        final List<Recipe> fresh = delegate.findByIngredients(ingredientNames, maxResults);
        cache.put(key, fresh);
        return fresh;
    }

    // The order of the names is part of the key on purpose: it carries the
    // expiry ranking, and a different order is a different request.
    private String cacheKey(List<String> ingredientNames, int maxResults) {
        return String.join(",", ingredientNames) + "#" + maxResults;
    }
}
